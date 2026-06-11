package com.sites.step_def.PttAvm;

import java.io.StringReader;
import java.net.URI;
import java.net.http.*;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Base64;
import java.util.logging.*;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;

import com.sites.utilities.ConfigReader;
import org.w3c.dom.*;
import org.xml.sax.InputSource;

/**
 * PttProductPriceStockSender
 * - Amaç: tek ürün için aynı istekte Quantity (stok) ve PriceWithVAT (KDV dahil fiyat) göndermek.
 * - ConfigReader.get("PttApiUser"), ConfigReader.get("PttApiPass"), ConfigReader.get("PttEndPoint") kullanılmalıdır.
 *
 * Not: UpdateProductsStockPrice dokümanda stok ve fiyat güncellemesi için kullanılacağı ve "sadece gönderdiğin alanı güncelle" kuralı
 * olduğu belirtilmiştir. (Entegrasyon Kılavuz Dokümanı). :contentReference[oaicite:4]{index=4}
 */
public class PttProductPriceStockSender {
    private static final Logger logger = Logger.getLogger(PttProductPriceStockSender.class.getName());
    private final HttpClient httpClient;
    private final String endpoint;
    private final String apiUser;
    private final String apiPass;

    public PttProductPriceStockSender() {
        // Basit logger formatı
        Logger root = Logger.getLogger("");
        for (Handler h : root.getHandlers()) h.setFormatter(new SimpleFormatter());
        logger.setLevel(Level.FINE);

        this.endpoint = firstNonNull(ConfigReader.get("PttEndPoint"), "https://ws.pttavm.com:93/service.svc");
        this.apiUser = ConfigReader.get("PttApiUser");
        this.apiPass = ConfigReader.get("PttApiPass");

        this.httpClient = HttpClient.newBuilder()
                .version(HttpClient.Version.HTTP_1_1)
                .connectTimeout(Duration.ofSeconds(20))
                .build();

        logger.fine(() -> "Initialized. endpoint=" + endpoint);
    }

    // ---------------- DTO ----------------
    public static class PttProduct {
        public String productName;
        public String barcode;
        public Double priceWithVat;
        public Integer vatRate;
        public Integer stockQuantity;
        public Boolean active;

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

    // ---------------- Parser (satırdan) ----------------
    /**
     * Beklenen satır formatı (tab-separe): ÜrünAdı, Barkod, Marka, KategoriId, KategoriAdı,
     * KDV Hariç Fiyat, KDV Dahil Fiyat, KDV Oranı, stok adedi, guncel KDL İsatis fiyati, Aktif
     */
    public static PttProduct parseFromRow(String row) {
        String[] cols = row.split("\t", -1);
        if (cols.length < 11) {
            throw new IllegalArgumentException("Satır kolon sayısı yetersiz: " + cols.length);
        }
        PttProduct p = new PttProduct();
        p.productName = cols[0].trim();
        p.barcode = cols[1].trim();
        p.priceWithVat = safeParseDouble(cols[6]);
        p.vatRate = safeParseIntNullable(cols[7]);
        p.stockQuantity = safeParseIntNullable(cols[8]);
        p.active = safeParseBoolean(cols[10]);
        return p;
    }

    // ---------------- Public: gönderme (stock + priceWithVat) ----------------
    /**
     * Tek ürün için stok ve KDV dahil fiyat gönderir (gönderilen alanlar: Barcode, PriceWithVAT, Quantity, opsiyonel VATRate/Active)
     * Döner: trackingId
     */
    public String sendSingleProductPriceAndStock(PttProduct product) throws Exception {
        logger.fine(() -> "sendSingleProductPriceAndStock started for barcode=" + product.barcode);

        // Validasyon
        validate(product);

        // SOAP oluştur (sadece gereken alanları gönderiyoruz)
        String soap = buildEnvelopePriceAndStock(product);
        logger.fine(() -> "SOAP envelope (truncated): " + truncate(soap, 1000));

        // HTTP isteği
        String basic = basicAuth(firstNonNull(apiUser, ""), firstNonNull(apiPass, ""));
        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(endpoint))
                .timeout(Duration.ofSeconds(60))
                .header("Content-Type", "text/xml;charset=UTF-8")
                .header("SOAPAction", "http://tempuri.org/IService/UpdateProductsStockPrice")
                .header("Authorization", "Basic " + basic)
                .POST(HttpRequest.BodyPublishers.ofString(soap, StandardCharsets.UTF_8))
                .build();

        logger.fine("Sending request to PTT endpoint.");
        HttpResponse<String> resp = httpClient.send(req, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        logger.fine(() -> "HTTP status: " + resp.statusCode());
        logger.fine(() -> "Response (truncated): " + truncate(resp.body(), 2000));

        if (resp.statusCode() >= 200 && resp.statusCode() < 300) {
            String trackingId = extractXmlTag(resp.body(), "TrackingId");
            if (trackingId == null || trackingId.isBlank()) {
                logger.warning("TrackingId bulunamadı - response incelenmeli.");
                throw new RuntimeException("PTT servisi TrackingId dönmedi.");
            }
            logger.info(() -> "Submitted. TrackingId=" + trackingId);
            return trackingId;
        } else {
            logger.severe(() -> "PTT servis hatası HTTP " + resp.statusCode());
            throw new RuntimeException("PTT servis hata: HTTP " + resp.statusCode() + " - " + truncate(resp.body(), 2000));
        }
    }

    // ---------------- Validation ----------------
    private void validate(PttProduct p) {
        if (p.barcode == null || p.barcode.isBlank()) {
            logger.severe("Barcode boş.");
            throw new IllegalArgumentException("Barcode zorunludur.");
        }
        if (p.barcode.length() > 250) {
            logger.severe("Barcode 250'den uzun.");
            throw new IllegalArgumentException("Barcode 250 karakterden uzun olamaz.");
        }
        boolean hasPrice = p.priceWithVat != null;
        boolean hasStock = p.stockQuantity != null;
        if (!hasPrice && !hasStock) {
            logger.severe("En az bir alan (stok veya fiyat) sağlanmalı.");
            throw new IllegalArgumentException("En az bir alan (stok veya fiyat) sağlanmalıdır.");
        }
        if (hasPrice && p.priceWithVat < 0) {
            logger.severe("priceWithVat negatif.");
            throw new IllegalArgumentException("Fiyat negatif olamaz.");
        }
        if (hasStock && p.stockQuantity < 0) {
            logger.severe("stok negatif.");
            throw new IllegalArgumentException("Stok negatif olamaz.");
        }
        logger.fine(() -> "Validation passed for " + p.barcode);
    }

    // ---------------- SOAP envelope builder (Barcode + PriceWithVAT + Quantity) ----------------
    private String buildEnvelopePriceAndStock(PttProduct p) {
        String apiUser = ConfigReader.get("PttApiUser");
        String apiPass = ConfigReader.get("PttApiPass");

        StringBuilder sb = new StringBuilder();
        sb.append("<?xml version=\"1.0\" encoding=\"utf-8\"?>")
                .append("<soapenv:Envelope xmlns:soapenv=\"http://schemas.xmlsoap.org/soap/envelope/\" ")
                .append("xmlns:tem=\"http://tempuri.org/\" ")
                .append("xmlns:ept=\"http://schemas.datacontract.org/2004/07/ePttAVMService.Model.Requests\">");

        // WS-Security header (dokümandaki örneğe uygun)
        sb.append("<soapenv:Header>")
                .append("<o:Security xmlns:o=\"http://docs.oasis-open.org/wss/2004/01/oasis-200401-wss-wssecurity-secext-1.0.xsd\" soapenv:mustUnderstand=\"1\">")
                .append("<o:UsernameToken>");
        sb.append("<o:Username>").append(escapeXml(firstNonNull(apiUser, ""))).append("</o:Username>");
        sb.append("<o:Password>").append(escapeXml(firstNonNull(apiPass, ""))).append("</o:Password>");
        sb.append("</o:UsernameToken>");
        sb.append("</o:Security>")
                .append("</soapenv:Header>");

        // Body: yalnızca Barcode, PriceWithVAT, Quantity (ve opsiyonel VATRate/Active)
        sb.append("<soapenv:Body>")
                .append("<tem:UpdateProductsStockPrice>")
                .append("<tem:items>");

        sb.append("<ept:ProductStockPriceRequest>");
        sb.append("<ept:Barcode>").append(escapeXml(p.barcode)).append("</ept:Barcode>");
        if (p.priceWithVat != null) sb.append("<ept:PriceWithVAT>").append(p.priceWithVat).append("</ept:PriceWithVAT>");
        if (p.vatRate != null) sb.append("<ept:VATRate>").append(p.vatRate).append("</ept:VATRate>");
        if (p.stockQuantity != null) sb.append("<ept:Quantity>").append(p.stockQuantity).append("</ept:Quantity>");
        if (p.active != null) sb.append("<ept:Active>").append(p.active).append("</ept:Active>");
        sb.append("</ept:ProductStockPriceRequest>");

        sb.append("</tem:items>")
                .append("</tem:UpdateProductsStockPrice>")
                .append("</soapenv:Body>")
                .append("</soapenv:Envelope>");

        return sb.toString();
    }

    // ---------------- XML helpers ----------------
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
            logger.log(Level.WARNING, "XML parse hatası: " + ex.getMessage(), ex);
            return null;
        }
    }

    // ---------------- util ----------------
    private static String basicAuth(String user, String pass) {
        String token = (user == null ? "" : user) + ":" + (pass == null ? "" : pass);
        return Base64.getEncoder().encodeToString(token.getBytes(StandardCharsets.UTF_8));
    }

    private static String truncate(String s, int max) {
        if (s == null) return null;
        if (s.length() <= max) return s;
        return s.substring(0, max) + "...(truncated)";
    }

    private static Double safeParseDouble(String s) {
        if (s == null) return null;
        s = s.trim();
        if (s.isEmpty()) return null;
        try { return Double.parseDouble(s.replace(",", ".")); } catch (NumberFormatException ex) { return null; }
    }

    private static Integer safeParseIntNullable(String s) {
        if (s == null) return null;
        s = s.trim();
        if (s.isEmpty()) return null;
        try { return Integer.valueOf(s); } catch (NumberFormatException ex) { return null; }
    }

    private static Boolean safeParseBoolean(String s) {
        if (s == null) return null;
        s = s.trim().toLowerCase();
        if (s.equals("true") || s.equals("1") || s.equals("evet")) return Boolean.TRUE;
        if (s.equals("false") || s.equals("0") || s.equals("hayir")) return Boolean.FALSE;
        return null;
    }

    private static String escapeXml(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                .replace("\"", "&quot;").replace("'", "&apos;");
    }

    private static String firstNonNull(String candidate, String fallback) {
        return (candidate != null && !candidate.isBlank()) ? candidate : fallback;
    }

    // ---------------- demo main ----------------
    public static void main(String[] args) {
        String sample = "TREND Sens Cds-300 Standart Dedektör Soketi\t86900181001\tTrend\t3500\tKilit\t245.41\t299.5\t20\t3\t285\tTRUE";
        try {
            PttProductPriceStockSender sender = new PttProductPriceStockSender();
            PttProduct p = parseFromRow(sample);
            logger.info("Parsed product: " + p);
            String trackingId = sender.sendSingleProductPriceAndStock(p);
            logger.info("TrackingId: " + trackingId);
        } catch (Exception ex) {
            logger.log(Level.SEVERE, "Hata: " + ex.getMessage(), ex);
        }
    }
}
