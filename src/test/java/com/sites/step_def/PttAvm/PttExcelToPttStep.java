package com.sites.step_def.PttAvm;


import com.sites.step_def.DesktopPathResolver;
import com.sites.step_def.LastStepDef;
import com.sites.utilities.ConfigReader;
import io.cucumber.java.en.Then;
import org.apache.poi.ss.usermodel.*;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.File;
import java.io.FileInputStream;
import java.io.StringReader;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.URI;
import java.net.http.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.time.Duration;
import java.time.Instant;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.*;
import org.w3c.dom.*;
import org.xml.sax.InputSource;

import static com.sites.step_def.LastStepDef.sonDegistirilenDosyayiBul;

/**
 * Cucumber step that reads an Excel file and sends product price+stock updates to PTT AVM API.
 *
 * Requirements:
 * - Apache POI (poi-ooxml) on classpath.
 * - ConfigReader.get("PttEndPoint"), ConfigReader.get("PttApiUser"), ConfigReader.get("PttApiPass") should exist.
 *
 * Behavior:
 * - Flexible header detection (barkod/barcode/ürün kod, fiyat/güncel satış/kdv dahil, stok/stok adedi, aktif/durum)
 * - Normalizes prices robustly (handles 21,115.0008 style inputs)
 * - Formats price to 2 decimals when sending
 * - Batch up to 1000 products per request
 * - Duplicate guard: same SOAP body not sent within 5 minutes
 * - Retry on 429/5xx with exponential backoff
 * - Sends WS-Security UsernameToken with plain Password (matches the original working approach)
 * - Sends HTTP Basic Auth header as well (kept for compatibility)
 */
public class PttExcelToPttStep {
    private static final Logger logger = Logger.getLogger(PttExcelToPttStep.class.getName());

    // Duplicate guard (process-local). Use Redis for distributed systems.
    private static final Map<String, Instant> recentRequests = new ConcurrentHashMap<>();

    private final HttpClient httpClient;
    private final String endpoint;
    private final String apiUser;
    private final String apiPass;

    // Rules from PTT doc (enforce in code)
    private static final int MAX_PRODUCTS_PER_REQUEST = 1000;
    private static final Duration DUPLICATE_BLOCK = Duration.ofMinutes(5);
    private static final int MAX_STOCK = 9999;
    private static final int MIN_STOCK = 0;
    private static final Set<Integer> ALLOWED_VAT = Set.of(0, 1, 10, 20);

    public PttExcelToPttStep() {
        // Basic logger formatting
        Logger root = Logger.getLogger("");
        for (Handler h : root.getHandlers()) h.setFormatter(new SimpleFormatter());
        logger.setLevel(Level.INFO);

        this.endpoint = firstNonNull(ConfigReader.get("PttEndPoint"), "https://ws.pttavm.com:93/service.svc");
        this.apiUser = ConfigReader.get("PttApiUser");
        this.apiPass = ConfigReader.get("PttApiPass");

        this.httpClient = HttpClient.newBuilder()
                .version(HttpClient.Version.HTTP_1_1)
                .connectTimeout(Duration.ofSeconds(30))
                .build();
    }

    // ---------------- DTO ----------------
    public static class PttProduct {
        public String productName;
        public String barcode;
        public BigDecimal priceWithVat; // null => not provided
        public Integer vatRate; // null => not provided
        public Integer stockQuantity; // null => not provided
        public Boolean active; // null => not provided

        @Override
        public String toString() {
            return "PttProduct{" +
                    "barcode='" + barcode + '\'' +
                    ", priceWithVat=" + priceWithVat +
                    ", vatRate=" + vatRate +
                    ", stockQuantity=" + stockQuantity +
                    ", active=" + active +
                    '}';
        }
    }




    // ---------------- Cucumber step ----------------
    @Then("Send Excel to PttAVM via API")
    public void sendExcelToPttAVMViaAPI() throws Exception {
        System.err.println("PttAvm Stock guncelleme");
        LastStepDef lastStepDef=new LastStepDef();
        Path desktop = DesktopPathResolver.getDesktopDirectory();
        String outputDirPath2 = desktop.resolve("LatestStockList").toString();
        String refFilePtt = outputDirPath2+"\\PttAvm";

        String excelPath= sonDegistirilenDosyayiBul(refFilePtt);
        // Excel path can be passed as a system property or change here to a fixed path for tests

        System.out.println("PttAvm Sisteme yükleme yapılacak excel : "+ excelPath);
        logger.info("Reading Excel: " + excelPath);

        List<PttProduct> products = readProductsFromExcel(excelPath);
        logger.info("Products read: " + products.size());

        if (products.isEmpty()) {
            logger.warning("No products found in Excel. Exiting step.");
            return;
        }

        // Send in batches (<=1000)
        List<List<PttProduct>> batches = splitIntoBatches(products, MAX_PRODUCTS_PER_REQUEST);
        int batchIndex = 0;
        for (List<PttProduct> batch : batches) {
            final int bi = batchIndex++;
            // validate batch items individually
            for (PttProduct p : batch) validateProductForSend(p);
            String soap = buildEnvelopeForProducts(batch);
            logger.info(() -> "Sending batch " + bi + " size=" + batch.size());
            // send with retry + duplicate guard
            sendEnvelopeWithRetries(soap);
            // optional small pause between batches to be gentle with the API
            Thread.sleep(500);
        }
        logger.info("All batches submitted.");
    }

    // ---------------- Excel reading ----------------
    private List<PttProduct> readProductsFromExcel(String excelPath) throws Exception {
        List<PttProduct> result = new ArrayList<>();
        File f = new File(excelPath);
        if (!f.exists()) {
            throw new IllegalArgumentException("Excel file not found: " + excelPath);
        }

        try (FileInputStream fis = new FileInputStream(f);
             Workbook wb = WorkbookFactory.create(fis)) {

            Sheet sheet = wb.getSheetAt(0);
            if (sheet == null) return result;

            // find header row (first non-empty)
            int headerRowNum = 0;
            Row header = sheet.getRow(headerRowNum);
            if (header == null) throw new IllegalArgumentException("Excel header row missing");

            Map<String, Integer> cols = mapHeaderIndexes(header);
            DataFormatter fmt = new DataFormatter();

            for (int r = headerRowNum + 1; r <= sheet.getLastRowNum(); r++) {
                Row row = sheet.getRow(r);
                if (row == null) continue;

                String barcodeRaw = getCellString(row, cols.get("barkod"), fmt);
                if (barcodeRaw == null || barcodeRaw.isBlank()) continue; // skip incomplete row

                PttProduct p = new PttProduct();
                p.barcode = barcodeRaw.trim();

                // price
                String priceRaw = getCellString(row, cols.get("fiyat"), fmt);
                if (priceRaw != null && !priceRaw.isBlank()) {
                    BigDecimal price = parsePriceString(priceRaw);
                    p.priceWithVat = price == null ? null : price.setScale(2, RoundingMode.HALF_UP);
                }

                // vat
                String vatRaw = getCellString(row, cols.get("vat"), fmt);
                if (vatRaw == null) {
                    // try typical column KDV Orani present index
                    vatRaw = getCellString(row, cols.get("vat_alt"), fmt);
                }
                if (vatRaw != null && !vatRaw.isBlank()) {
                    try { p.vatRate = Integer.parseInt(vatRaw.replaceAll("[^0-9]", "")); } catch (Exception ex) { p.vatRate = null; }
                }

                // stock
                String stockRaw = getCellString(row, cols.get("stok"), fmt);
                if (stockRaw != null && !stockRaw.isBlank()) {
                    try { p.stockQuantity = Integer.parseInt(stockRaw.replaceAll("[^0-9-]", "")); } catch (Exception ex) { p.stockQuantity = null; }
                }

                // active
                String activeRaw = getCellString(row, cols.get("aktif"), fmt);
                if (activeRaw != null && !activeRaw.isBlank()) {
                    String v = activeRaw.trim().toLowerCase();
                    p.active = v.equals("true") || v.equals("1") || v.equals("evet") || v.equals("yes");
                }

                result.add(p);
            }
        }
        return result;
    }

    private Map<String, Integer> mapHeaderIndexes(Row header) {
        Map<String, Integer> map = new HashMap<>();
        for (Cell c : header) {
            String raw = c == null ? "" : c.getStringCellValue().trim().toLowerCase();
            if (raw.contains("barkod") || raw.contains("barcode") || raw.contains("ürün kod") || raw.contains("ürünkod") || raw.contains("ürün kodu")) {
                map.put("barkod", c.getColumnIndex());
            } else if (raw.contains("kdv dahil") || raw.contains("güncel") || raw.contains("guncel") || raw.contains("satis") || raw.contains("satış") || raw.contains("fiyat")) {
                map.put("fiyat", c.getColumnIndex());
            } else if (raw.contains("kdv oran") || raw.contains("kdv oranı") || raw.equals("kdv")) {
                map.put("vat", c.getColumnIndex());
                map.put("vat_alt", c.getColumnIndex());
            } else if (raw.contains("stok") || raw.contains("miktar") || raw.contains("amount")) {
                map.put("stok", c.getColumnIndex());
            } else if (raw.contains("aktif") || raw.contains("durum")) {
                map.put("aktif", c.getColumnIndex());
            }
        }
        return map;
    }

    private String getCellString(Row r, Integer idx, DataFormatter fmt) {
        if (idx == null) return null;
        Cell c = r.getCell(idx);
        if (c == null) return null;
        // DataFormatter preserves display value and avoids scientific notation in most normal cases
        String s = fmt.formatCellValue(c);
        return s == null ? null : s.trim();
    }

    // Robust price parsing
    // Excel'den gelen fiyatları normalize edip BigDecimal'a çevirir
    // Excel'den gelen string -> BigDecimal, kesin 2 haneli noktalı
    private BigDecimal parsePriceString(String raw) {
        if (raw == null) return null;
        // Remove currency symbols and whitespace
        String s = raw.replaceAll("[₺\\s]", "");

        // Remove thousands separators: either dot or comma
        // Detect last separator as decimal
        int lastComma = s.lastIndexOf(',');
        int lastDot = s.lastIndexOf('.');

        if (lastComma > lastDot) {
            // comma is decimal separator
            s = s.replace(".", ""); // remove dots as thousand
            s = s.replace(',', '.'); // convert comma decimal to dot
        } else if (lastDot > lastComma) {
            // dot is decimal separator
            s = s.replace(",", ""); // remove commas as thousand
        } else {
            // only one separator or none
            s = s.replace(",", "."); // replace single comma with dot
        }

        try {
            BigDecimal bd = new BigDecimal(s);
            return bd.setScale(2, RoundingMode.HALF_UP);
        } catch (Exception ex) {
            logger.warning("Price parse failed for '" + raw + "' -> normalized='" + s + "'");
            return null;
        }
    }

    // Nokta veya virgül ondalık ayırıcı, binlik ayırıcıyı doğru normalize eder
    private String normalizeNumberString(String s) {
        if (s == null || s.isEmpty()) return s;
        int lastDot = s.lastIndexOf('.');
        int lastComma = s.lastIndexOf(',');

        boolean hasDot = lastDot >= 0;
        boolean hasComma = lastComma >= 0;

        if (hasDot && hasComma) {
            if (lastComma > lastDot) { // comma decimal
                s = s.replace(".", "");
                s = s.replace(",", ".");
            } else { // dot decimal
                s = s.replace(",", "");
            }
        } else if (hasComma) {
            int after = s.length() - lastComma - 1;
            if (after <= 2) s = s.replace(",", "."); // decimal
            else s = s.replace(",", "");             // binlik
        } else if (hasDot) {
            int after = s.length() - lastDot - 1;
            if (after > 2) s = s.replace(".", "");   // binlik
        }
        return s;
    }



    // ---------------- Envelope builder / sender ----------------
    private String buildEnvelopeForProducts(List<PttProduct> list) {
        StringBuilder sb = new StringBuilder();
        sb.append("<?xml version=\"1.0\" encoding=\"utf-8\"?>")
                .append("<soapenv:Envelope xmlns:soapenv=\"http://schemas.xmlsoap.org/soap/envelope/\" ")
                .append("xmlns:tem=\"http://tempuri.org/\" ")
                .append("xmlns:ept=\"http://schemas.datacontract.org/2004/07/ePttAVMService.Model.Requests\">");

        // WS-Security Header: plain Password (PasswordText) - matches working original
        sb.append("<soapenv:Header>");
        sb.append("<o:Security xmlns:o=\"http://docs.oasis-open.org/wss/2004/01/oasis-200401-wss-wssecurity-secext-1.0.xsd\" soapenv:mustUnderstand=\"1\">");
        sb.append("<o:UsernameToken>");
        sb.append("<o:Username>").append(escapeXml(firstNonNull(apiUser, ""))).append("</o:Username>");
        sb.append("<o:Password>").append(escapeXml(firstNonNull(apiPass, ""))).append("</o:Password>");
        sb.append("</o:UsernameToken>");
        sb.append("</o:Security>");
        sb.append("</soapenv:Header>");

        sb.append("<soapenv:Body>");
        sb.append("<tem:UpdateProductsStockPrice>");
        sb.append("<tem:items xmlns:a=\"http://schemas.datacontract.org/2004/07/ePttAVMService\" xmlns:i=\"http://www.w3.org/2001/XMLSchema-instance\">");

        for (PttProduct p : list) {
            sb.append("<ept:ProductStockPriceRequest>");
            sb.append("<ept:Barcode>").append(escapeXml(p.barcode)).append("</ept:Barcode>");
            if (p.priceWithVat != null) sb.append("<ept:PriceWithVAT>").append(formatPrice(p.priceWithVat)).append("</ept:PriceWithVAT>");
            if (p.vatRate != null) sb.append("<ept:VATRate>").append(p.vatRate).append("</ept:VATRate>");
            if (p.stockQuantity != null) sb.append("<ept:Quantity>").append(p.stockQuantity).append("</ept:Quantity>");
            if (p.active != null) sb.append("<ept:Active>").append(p.active).append("</ept:Active>");
            sb.append("</ept:ProductStockPriceRequest>");
        }

        sb.append("</tem:items>");
        sb.append("</tem:UpdateProductsStockPrice>");
        sb.append("</soapenv:Body>");
        sb.append("</soapenv:Envelope>");

        return sb.toString();
    }

    // Format price to 2 decimal places, no thousand separators
    private String formatPrice(BigDecimal price) {
        if (price == null) return null;
        return price.setScale(2, RoundingMode.HALF_UP).toPlainString();
    }



    // ---------------- send with retries + duplicate guard ----------------
    private void sendEnvelopeWithRetries(String soap) throws Exception {
        String bodyHash = sha256Base64(soap);
        Instant last = recentRequests.get(bodyHash);
        if (last != null && Instant.now().isBefore(last.plus(DUPLICATE_BLOCK))) {
            throw new RuntimeException("Aynı içerik 5 dakika içinde tekrar gönderilemez (duplicate guard).");
        }

        HttpRequest.Builder rb = HttpRequest.newBuilder()
                .uri(URI.create(endpoint))
                .timeout(Duration.ofSeconds(60))
                .header("Content-Type", "text/xml;charset=UTF-8")
                .header("SOAPAction", "http://tempuri.org/IService/UpdateProductsStockPrice")
                .POST(HttpRequest.BodyPublishers.ofString(soap, StandardCharsets.UTF_8));

        // Keep Basic Auth for compatibility (some setups require both)
        String basic = basicAuth(firstNonNull(apiUser, ""), firstNonNull(apiPass, ""));
        if (basic != null && !basic.isBlank()) rb.header("Authorization", "Basic " + basic);

        HttpRequest req = rb.build();

        int maxRetries = 3;
        long backoff = 1000;
        for (int attempt = 1; attempt <= maxRetries; attempt++) {
            final int a = attempt;
            logger.fine(() -> "Attempt " + a + " sending SOAP");
            try {
                HttpResponse<String> resp = httpClient.send(req, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
                int status = resp.statusCode();
                String body = resp.body();
                logger.fine(() -> "HTTP " + status);
                if (status >= 200 && status < 300) {
                    // success: parse response for trackingId and log
                    UpdateResult ur = parseUpdateResponse(body);
                    logger.info("PTT response: " + ur);
                    recentRequests.put(bodyHash, Instant.now());
                    return;
                } else if (status == 429 || status >= 500) {
                    if (attempt == maxRetries) {
                        throw new RuntimeException("PTT servis hata HTTP " + status + " - " + truncate(body, 2000));
                    }
                    logger.warning("Transient error HTTP " + status + " - backoff and retry");
                    Thread.sleep(backoff + jitterMillis(200));
                    backoff *= 2;
                    continue;
                } else {
                    String msg = tryExtractMessage(body);
                    throw new RuntimeException("PTT servis hata HTTP " + status + " - " + msg);
                }
            } catch (java.net.ConnectException | java.net.http.HttpTimeoutException ex) {
                if (attempt == maxRetries) throw ex;
                logger.warning("Network error: " + ex.getMessage() + " - retrying");
                Thread.sleep(backoff + jitterMillis(200));
                backoff *= 2;
            }
        }
        throw new RuntimeException("PTT gönderimi başarısız oldu (tüm denemeler).");
    }

    private static class UpdateResult {
        public boolean success;
        public String message;
        public String trackingId;
        public int count;
        @Override public String toString() {
            return "UpdateResult{success=" + success + ", trackingId=" + trackingId + ", count=" + count + ", message=" + message + "}";
        }
    }

    private UpdateResult parseUpdateResponse(String xml) {
        UpdateResult r = new UpdateResult();
        try {
            DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
            dbf.setNamespaceAware(true);
            DocumentBuilder db = dbf.newDocumentBuilder();
            Document doc = db.parse(new InputSource(new StringReader(xml)));
            r.trackingId = getFirstText(doc, "TrackingId");
            String s = getFirstText(doc, "Success");
            r.success = s != null && (s.equalsIgnoreCase("true") || s.equals("1"));
            r.message = getFirstText(doc, "Message");
            try { r.count = Integer.parseInt(getFirstText(doc, "CountOfProductsToBeProcessed")); } catch (Exception ex) { r.count = 0; }
            return r;
        } catch (Exception ex) {
            String fault = extractXmlTag(xml, "Fault");
            r.success = false;
            r.message = fault != null ? fault : ("Parse error: " + ex.getMessage());
            return r;
        }
    }

    // ---------------- validations ----------------
    private void validateProductForSend(PttProduct p) {
        if (p.barcode == null || p.barcode.isBlank()) throw new IllegalArgumentException("Barcode zorunludur.");
        if (p.barcode.length() > 250) throw new IllegalArgumentException("Barcode 250 karakteri geçemez.");
        if (p.priceWithVat == null && p.stockQuantity == null && p.vatRate == null && p.active == null) {
            throw new IllegalArgumentException("En az bir alan (fiyat veya stok veya VAT veya active) sağlanmalı.");
        }
        if (p.vatRate != null && !ALLOWED_VAT.contains(p.vatRate)) throw new IllegalArgumentException("VATRate sadece " + ALLOWED_VAT + " olabilir. gönderilen=" + p.vatRate);
        if (p.priceWithVat != null) {
            if (p.priceWithVat.compareTo(new BigDecimal("1")) <= 0) throw new IllegalArgumentException("PriceWithVAT 1'den büyük olmalı. gönderilen=" + p.priceWithVat);
        }
        if (p.stockQuantity != null) {
            if (p.stockQuantity < MIN_STOCK) p.stockQuantity = MIN_STOCK;
            if (p.stockQuantity > MAX_STOCK) p.stockQuantity = MAX_STOCK;
        }
    }

    // ---------------- small utils ----------------
    private static List<List<PttProduct>> splitIntoBatches(List<PttProduct> items, int batchSize) {
        List<List<PttProduct>> batches = new ArrayList<>();
        for (int i = 0; i < items.size(); i += batchSize) {
            int to = Math.min(items.size(), i + batchSize);
            batches.add(new ArrayList<>(items.subList(i, to)));
        }
        return batches;
    }

    private static String escapeXml(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                .replace("\"", "&quot;").replace("'", "&apos;");
    }

    private static String truncate(String s, int max) {
        if (s == null) return null;
        if (s.length() <= max) return s;
        return s.substring(0, max) + "...(truncated)";
    }

    private static String getFirstText(Document doc, String localName) {
        NodeList nl = doc.getElementsByTagNameNS("*", localName);
        if (nl.getLength() > 0) return nl.item(0).getTextContent();
        nl = doc.getElementsByTagName(localName);
        if (nl.getLength() > 0) return nl.item(0).getTextContent();
        return null;
    }

    private static String extractXmlTag(String xml, String tagLocalName) {
        try {
            DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
            dbf.setNamespaceAware(true);
            DocumentBuilder db = dbf.newDocumentBuilder();
            Document doc = db.parse(new InputSource(new StringReader(xml)));
            NodeList nodes = doc.getElementsByTagNameNS("*", tagLocalName);
            if (nodes.getLength() > 0) return nodes.item(0).getTextContent();
            nodes = doc.getElementsByTagName(tagLocalName);
            if (nodes.getLength() > 0) return nodes.item(0).getTextContent();
            return null;
        } catch (Exception ex) {
            logger.finer("XML parse error: " + ex.getMessage());
            return null;
        }
    }

    private static String tryExtractMessage(String xml) {
        String m = extractXmlTag(xml, "Message");
        if (m != null) return m;
        String f = extractXmlTag(xml, "Fault");
        if (f != null) return f;
        return truncate(xml, 500);
    }

    private static String basicAuth(String user, String pass) {
        String token = (user == null ? "" : user) + ":" + (pass == null ? "" : pass);
        return Base64.getEncoder().encodeToString(token.getBytes(StandardCharsets.UTF_8));
    }

    private static String sha256Base64(String s) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] d = md.digest(s.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(d);
        } catch (Exception ex) {
            return Integer.toHexString(s.hashCode());
        }
    }

    private static long jitterMillis(int max) {
        return (long) (Math.random() * max);
    }

    private static String firstNonNull(String a, String b) {
        return (a != null && !a.isBlank()) ? a : b;
    }



}

