package com.sites.step_def.Index;// ExcelThreePhaseMerger.java
// Java 11 - Excel merge with GLOBALKOD-first matching and XML fallback lookups
//
// Açıklama (öğrenciye):
// Bu sınıf üç Excel dosyasını birleştirir: IndexBarkod.xlsx (referans, içerir GLOBALKOD),
// IndexFiyat.xlsx (fiyatlar) ve IndexStock.xlsx (stok).
// Eğer fiyat veya stok Excel'de yoksa yedek olarak ConfigReader'in verdiği XML URL'ine istek atılır
// ve <URUN KOD="..."> elemanından veri alınmaya çalışılır.
// Eğer xml'de GLOBALKOD ile bulunamazsa ikinci deneme olarak stok/fiyat dosyasındaki KOD ile aranır.
// İkinci denemede eşleşme olursa terminale kırmızı bir uyarı yazılır.
// Sonuç: Index_ddMMyyyy_HHmm.xlsx oluşturulur.
//
// Bağımlılıklar: Apache POI (poi, poi-ooxml). Java 11 (HttpClient).
//
// Kullanım örneği (başka bir sınıftan):
// ExcelThreePhaseMerger.method(pathKatalog, outputPathIndex);
//

import com.sites.utilities.ConfigReader;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.w3c.dom.*;
import javax.xml.parsers.*;
import java.io.*;
import java.net.URI;
import java.net.http.*;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class ExcelThreePhaseMerger1 {

    // ---------------------------
    // Helper data holder classes
    // ---------------------------
    private static class BarkodRec {
        String barcode;
        String label;
        String globalKod;
    }

    private static class PriceRec {
        String priceRaw; // keep raw to format later
        String currency;
    }

    private static class StockRec {
        String stockRaw;
    }

    // ---------------------------
    // Public API
    // ---------------------------
    public static void method(String ExcellerPath, String ExcelCreatePath) {
        Objects.requireNonNull(ExcellerPath, "ExcellerPath null olamaz");
        Objects.requireNonNull(ExcelCreatePath, "ExcelCreatePath null olamaz");

        Path folder = Paths.get(ExcellerPath);
        if (!Files.isDirectory(folder)) throw new IllegalArgumentException("ExcellerPath bir klasör olmalıdır: " + ExcellerPath);

        // Resolve output path (if given folder -> create file with Index_ddMMyyyy_HHmm.xlsx)
        Path outPath = resolveOutputPath(ExcelCreatePath);

        try {
            // find the three excel files in the folder
            Path barkodPath = findFileByKeywords(folder, Arrays.asList("barkod", "barcode"));
            Path fiyatPath  = findFileByKeywords(folder, Arrays.asList("fiyat", "price"));
            Path stockPath  = findFileByKeywords(folder, Arrays.asList("stok", "stock"));

            if (barkodPath == null || fiyatPath == null || stockPath == null) {
                throw new IllegalStateException("Gerekli excel dosyaları bulunamadı. Bulunanlar: barkod=" + (barkodPath!=null) + ", fiyat=" + (fiyatPath!=null) + ", stock=" + (stockPath!=null));
            }

            // Read the excel files into memory maps
            Map<String, BarkodRec> barkodMap = readBarkod(barkodPath.toFile()); // key: normalized GLOBALKOD
            Map<String, PriceRec> fiyatMap   = readFiyat(fiyatPath.toFile());   // key: normalized KOD
            Map<String, StockRec> stockMap   = readStock(stockPath.toFile());   // key: normalized KOD

            // We'll lazily fetch the XML fallbacks only if needed, and cache results.
            String stockXmlUrl = null;
            String fiyatXmlUrl = null;
            try {
                // ConfigReader.get("IndexStock") should return a URL string — kullanıcının projesinde hazır.
                stockXmlUrl = ConfigReader.get("IndexStock");
            } catch (Exception e) {
                // Eğer ConfigReader yoksa veya hata veriyorsa, devam et ve xml aramalarında yok say.
                System.err.println("[WARN] ConfigReader.get(\"IndexStock\") çağrısında hata: " + e.getMessage());
            }
            try {
                fiyatXmlUrl = ConfigReader.get("IndexFiyat");
            } catch (Exception e) {
                System.err.println("[WARN] ConfigReader.get(\"IndexFiyat\") çağrısında hata: " + e.getMessage());
            }

            Map<String, String> stockXmlMap = null; // KOD -> STOK (from xml)
            Map<String, String> fiyatXmlMap = null; // KOD -> OZEL (from xml)

            // Prepare output workbook
            try (Workbook outWb = new XSSFWorkbook()) {
                Sheet outSheet = outWb.createSheet("Merged");

                // Header row
                Row header = outSheet.createRow(0);
                String[] headers = {"Barkod", "Label", "Buying Price", "Currency", "Stock Amount", "GlobalKod"};
                for (int i = 0; i < headers.length; i++) header.createCell(i).setCellValue(headers[i]);

                int r = 1;
                // Iterate over barkodMap (global-first)
                for (String globalKey : barkodMap.keySet()) {
                    BarkodRec brec = barkodMap.get(globalKey);

                    // Try to find price and stock for this product.
                    // Primary matching: fiyatMap/stockMap use 'KOD' keys; we assume that in those files KOD matches GLOBALKOD.
                    // If not present, we will check fallback XMLs (using GLOBALKOD first).
                    String foundPriceRaw = null;
                    String foundCurrency = "";
                    String foundStockRaw = null;

                    // 1) Try direct lookup in fiyatMap by GLOBALKOD
                    PriceRec pr = fiyatMap.getOrDefault(globalKey, null);
                    if (pr != null) {
                        foundPriceRaw = pr.priceRaw;
                        foundCurrency = pr.currency;
                    }

                    // 2) Try direct lookup in stockMap by GLOBALKOD
                    StockRec sr = stockMap.getOrDefault(globalKey, null);
                    if (sr != null) {
                        foundStockRaw = sr.stockRaw;
                    }

                    // If either price or stock missing, consult XML fallback(s)
                    // For efficiency: lazily fetch and parse XML only when needed
                    if ((foundStockRaw == null || foundStockRaw.trim().isEmpty()) && stockXmlUrl != null) {
                        if (stockXmlMap == null) {
                            // fetch and parse xml into map
                            stockXmlMap = fetchXmlMap(stockXmlUrl, new String[] {"STOK", "stok"}); // try these attribute names
                        }
                        // first try by GLOBALKOD
                        String xmlVal = stockXmlMap.get(normalizeKey(globalKey));
                        if (xmlVal != null) {
                            foundStockRaw = xmlVal;
                        } else {
                            // second attempt: try match using stockMap keys (i.e., the KOD values from stock excel)
                            // We will iterate stockMap keys for a candidate that equals globalKey? The requirement was:
                            // "if no global match, try stock code as second attempt and if matched print red"
                            // Here we attempt: check if stockXmlMap has an entry for any of the stockMap keys that equal normalized globalKey's alternate.
                            // But practically we will try to look up by the stockMap key corresponding to this product if it exists.
                            // If stockMap contains an entry where its key == some other form, attempt using that key:
                            // We'll attempt searching xml by the (non-normalized) KOD values present in stockMap for this product (if any).
                            // Simpler: we will attempt lookup using same globalKey but also try keys in stockMap where normalize(key) equals normalize(globalKey) - already covered.
                            // So as per your instruction, we will also attempt to search xml by *stock file's KOD* for the same product:
                            // If stockMap contains any entry whose normalized key equals normalized globalKey -> already covered.
                            // The user wanted: if globalKod not found, try "stock kod" as second attempt and if matched, print red.
                            // We'll implement: iterate over stockMap.keySet(), if stockMapKey equals normalizedGlobalKey? that's redundant.
                            // More pragmatic: try exact lookup in XML by the stock excel keys that are not equal to globalKey,
                            // and if match found for some stockKey, print red.
                            for (String stockKeyCandidate : stockMap.keySet()) {
                                // Skip the obvious one
                                if (normalizeKey(stockKeyCandidate).equals(normalizeKey(globalKey))) continue;
                                String xmlVal2 = stockXmlMap.get(normalizeKey(stockKeyCandidate));
                                if (xmlVal2 != null) {
                                    // Found a match by stockKeyCandidate — treat as second-attempt match.
                                    foundStockRaw = xmlVal2;
                                    // print red warning with details (user requested terminal red)
                                    System.err.println("\u001B[31m[UYARI] GLOBALKOD ile XML match bulunamadı; yerine STOCK KOD ile eşleşme bulundu: stockKey="
                                            + stockKeyCandidate + " -> globalKeyAttempt=" + globalKey + "\u001B[0m");
                                    break;
                                }
                            }
                        }
                    }

                    // Price fallback via XML if missing
                    if ((foundPriceRaw == null || foundPriceRaw.trim().isEmpty()) && fiyatXmlUrl != null) {
                        if (fiyatXmlMap == null) {
                            // fetch and parse xml for price attribute (try several attribute names used in different exports)
                            fiyatXmlMap = fetchXmlMap(fiyatXmlUrl, new String[] {"OZEL_NUM","OZEL","OZELNUM","PRICE","Fiyat"});
                        }
                        String xmlPrice = fiyatXmlMap.get(normalizeKey(globalKey));
                        if (xmlPrice != null) {
                            foundPriceRaw = xmlPrice;
                        } else {
                            // second attempt: try stock KODs as second key for price xml as well
                            for (String priceKeyCandidate : fiyatMap.keySet()) {
                                if (normalizeKey(priceKeyCandidate).equals(normalizeKey(globalKey))) continue;
                                String xmlPrice2 = fiyatXmlMap.get(normalizeKey(priceKeyCandidate));
                                if (xmlPrice2 != null) {
                                    foundPriceRaw = xmlPrice2;
                                    System.err.println("\u001B[31m[UYARI] GLOBALKOD ile fiyat XML match bulunamadı; STOCK/FİYAT KOD ile eşleşme bulundu: key="
                                            + priceKeyCandidate + " -> globalKeyAttempt=" + globalKey + "\u001B[0m");
                                    break;
                                }
                            }
                        }
                    }

                    // Final fallbacks: if still missing, use defaults
                    if (foundStockRaw == null || foundStockRaw.trim().isEmpty()) {
                        foundStockRaw = "0"; // default if not found anywhere
                    } else {
                        // normalize stock: remove + and leave only integer part
                        foundStockRaw = foundStockRaw.replace("+", "").trim();
                        // if it's like "100+ / 200" or has spaces, take first token that is a number
                        foundStockRaw = extractLeadingNumber(foundStockRaw);
                        if (foundStockRaw.isEmpty()) foundStockRaw = "0";
                    }

                    if (foundPriceRaw == null || foundPriceRaw.trim().isEmpty()) {
                        foundPriceRaw = "0.00"; // default if not found
                    } else {
                        // normalize price formats like "73,16" or "1.234,56"
                        Double parsed = tryParseDoubleLenient(foundPriceRaw);
                        if (parsed == null) parsed = 0.0;
                        // format to two decimals string
                        foundPriceRaw = String.format(Locale.ROOT, "%.2f", parsed);
                    }

                    // Build output row
                    Row outRow = outSheet.createRow(r++);
                    outRow.createCell(0).setCellValue(nullSafe(brec.barcode));
                    outRow.createCell(1).setCellValue(nullSafe(brec.label));
                    // Price numeric
                    try {
                        double priceDouble = Double.parseDouble(foundPriceRaw.replace(",", "."));
                        outRow.createCell(2).setCellValue(priceDouble);
                    } catch (Exception e) {
                        // if parse fails write as text
                        outRow.createCell(2).setCellValue(foundPriceRaw);
                    }
                    outRow.createCell(3).setCellValue(""); // Currency: optional; if you want currency, you can get from fich pr.currency earlier
                    outRow.createCell(4).setCellValue(nullSafe(foundStockRaw));
                    outRow.createCell(5).setCellValue(nullSafe(brec.globalKod));
                }

                // autosize (XSSF is safe here for moderate rows)
                for (int i = 0; i < 6; i++) {
                    try {
                        outSheet.autoSizeColumn(i);
                        int max = 60 * 256;
                        if (outSheet.getColumnWidth(i) > max) outSheet.setColumnWidth(i, max);
                    } catch (Exception ex) {
                        outSheet.setColumnWidth(i, 20 * 256);
                    }
                }

                // write workbook to disk
                try (OutputStream os = Files.newOutputStream(outPath)) {
                    outWb.write(os);
                }
            }

            System.out.println("Merge tamamlandı: " + outPath.toAbsolutePath());

        } catch (Exception ex) {
            throw new RuntimeException("İşlem sırasında hata: " + ex.getMessage(), ex);
        }
    }

    // ---------------------------
    // Helper methods
    // ---------------------------

    // Normalize keys for consistent matching (trim, uppercase, remove control chars)
    private static String normalizeKey(String s) {
        if (s == null) return "";
        String t = s.replaceAll("[\\uFEFF\\p{C}]", "");
        t = t.replace('\u00A0', ' ');
        t = t.trim().replaceAll("\\s+", " ").toUpperCase(Locale.ROOT);
        return t;
    }

    // Read IndexBarkod.xlsx (we look for GLOBALKOD, BARCODE, AD/Label)
    private static Map<String, BarkodRec> readBarkod(File f) throws Exception {
        Map<String, BarkodRec> map = new LinkedHashMap<>();
        try (Workbook wb = WorkbookFactory.create(new FileInputStream(f))) {
            Sheet sh = wb.getSheetAt(0);
            Iterator<Row> it = sh.rowIterator();
            if (!it.hasNext()) return map;
            Row header = it.next();

            int idxBarcode = findIdx(header, "barcode"); if (idxBarcode < 0) idxBarcode = findIdx(header, "barkod");
            int idxGlobal  = findIdx(header, "global");  // GLOBALKOD veya globalkod
            int idxAd      = findIdx(header, "ad"); if (idxAd < 0) idxAd = findIdx(header, "label");

            DataFormatter fmt = new DataFormatter();
            while (it.hasNext()) {
                Row row = it.next();
                String glob = safeCellStr(row, idxGlobal, fmt);
                if (glob == null || glob.trim().isEmpty()) continue;
                BarkodRec br = new BarkodRec();
                br.barcode = safeCellStr(row, idxBarcode, fmt);
                br.label = safeCellStr(row, idxAd, fmt);
                br.globalKod = glob.trim();
                map.put(normalizeKey(br.globalKod), br);
            }
        }
        return map;
    }

    // Read IndexFiyat.xlsx (find KOD, OZEL_NUM or OZEL)
    private static Map<String, PriceRec> readFiyat(File f) throws Exception {
        Map<String, PriceRec> map = new HashMap<>();
        try (Workbook wb = WorkbookFactory.create(new FileInputStream(f))) {
            Sheet sh = wb.getSheetAt(0);
            Iterator<Row> it = sh.rowIterator();
            if (!it.hasNext()) return map;
            Row header = it.next();

            int idxKod  = findIdx(header, "kod");
            int idxOzel = findIdx(header, "ozel_num"); if (idxOzel < 0) idxOzel = findIdx(header, "ozel");
            int idxPB   = findIdx(header, "pb");

            DataFormatter fmt = new DataFormatter();
            while (it.hasNext()) {
                Row row = it.next();
                String kod = safeCellStr(row, idxKod, fmt);
                if (kod == null || kod.trim().isEmpty()) continue;
                PriceRec pr = new PriceRec();
                pr.priceRaw = safeCellStr(row, idxOzel, fmt);
                pr.currency = safeCellStr(row, idxPB, fmt);
                map.put(normalizeKey(kod), pr);
            }
        }
        return map;
    }

    // Read IndexStock.xlsx (find KOD, STOK)
    private static Map<String, StockRec> readStock(File f) throws Exception {
        Map<String, StockRec> map = new HashMap<>();
        try (Workbook wb = WorkbookFactory.create(new FileInputStream(f))) {
            Sheet sh = wb.getSheetAt(0);
            Iterator<Row> it = sh.rowIterator();
            if (!it.hasNext()) return map;
            Row header = it.next();

            int idxKod = findIdx(header, "kod");
            int idxSto = findIdx(header, "stok"); if (idxSto < 0) idxSto = findIdx(header, "stock");

            DataFormatter fmt = new DataFormatter();
            while (it.hasNext()) {
                Row row = it.next();
                String kod = safeCellStr(row, idxKod, fmt);
                if (kod == null || kod.trim().isEmpty()) continue;
                StockRec sr = new StockRec();
                sr.stockRaw = safeCellStr(row, idxSto, fmt);
                map.put(normalizeKey(kod), sr);
            }
        }
        return map;
    }

    // Given a header row, find index by contains (case-insensitive)
    private static int findIdx(Row header, String keyword) {
        if (header == null || keyword == null) return -1;
        String kw = keyword.toLowerCase();
        for (Cell c : header) {
            String txt = cellToString(c).toLowerCase();
            if (txt.contains(kw)) return c.getColumnIndex();
        }
        return -1;
    }

    // Convert Cell to String safely
    private static String cellToString(Cell c) {
        if (c == null) return "";
        DataFormatter df = new DataFormatter();
        String s = df.formatCellValue(c);
        if (s == null) return "";
        return s.trim();
    }

    // Safe read of cell with DataFormatter
    private static String safeCellStr(Row row, int idx, DataFormatter fmt) {
        if (row == null || idx < 0) return "";
        Cell c = row.getCell(idx);
        if (c == null) return "";
        return fmt.formatCellValue(c).trim();
    }

    // Parse lenient double values like "1.234,56" or "73,16"
    private static Double tryParseDoubleLenient(String s) {
        if (s == null) return null;
        String t = s.trim();
        if (t.isEmpty()) return null;
        // Remove spaces and non-breaking space
        t = t.replace("\u00A0", "").replace(" ", "");
        // If contains both '.' and ',', assume '.' is thousand sep, remove dots, then replace comma with dot
        if (t.contains(".") && t.contains(",")) {
            t = t.replace(".", "");
            t = t.replace(",", ".");
        } else if (t.contains(",")) {
            t = t.replace(",", ".");
        }
        try {
            return Double.parseDouble(t);
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    // Extract leading integer-like token (for stock normalization)
    private static String extractLeadingNumber(String s) {
        if (s == null) return "";
        s = s.trim();
        // remove plus
        s = s.replace("+", "");
        // get first token of digits
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < s.length(); i++) {
            char ch = s.charAt(i);
            if (Character.isDigit(ch)) sb.append(ch);
            else {
                if (sb.length() > 0) break;
            }
        }
        return sb.toString();
    }

    // Try parse double safely
    private static Double tryParseDouble(String s) {
        try {
            return Double.parseDouble(s);
        } catch (Exception e) { return null; }
    }

    private static String nullSafe(String s) { return s == null ? "" : s; }

    // Determine output path: if ExcelCreatePath is a directory or does not end with .xlsx -> create file inside
    private static Path resolveOutputPath(String outParam) {
        Path p = Paths.get(outParam);
        if (Files.exists(p) && Files.isDirectory(p)) return p.resolve(generateFileName());
        String s = outParam.replace("\\","/");
        if (s.endsWith("/") || !s.toLowerCase().endsWith(".xlsx")) {
            Path dir = p;
            try { Files.createDirectories(dir); } catch (Exception ignored) {}
            return dir.resolve(generateFileName());
        }
        return p;
    }

    // Generate Index_ddMMyyyy_HHmm.xlsx
    private static String generateFileName() {
        String projectName = "Index";
        LocalDateTime now = LocalDateTime.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("ddMMyyyy_HHmm");
        String formattedDateTime = now.format(formatter);
        return projectName + "_" + formattedDateTime + ".xlsx";
    }

    // Find file in folder by keywords
    private static Path findFileByKeywords(Path folder, List<String> keywords) throws IOException {
        try (DirectoryStream<Path> ds = Files.newDirectoryStream(folder)) {
            for (Path p : ds) {
                if (!Files.isRegularFile(p)) continue;
                String name = p.getFileName().toString().toLowerCase();
                if (!(name.endsWith(".xlsx") || name.endsWith(".xls"))) continue;
                for (String kw : keywords) if (name.contains(kw.toLowerCase())) return p;
            }
        }
        return null;
    }

    // Fetch XML from a URL and parse into a map of KOD->attributeValue
    // names: array of attribute names to try in order (e.g. {"STOK","stok"})
    private static Map<String,String> fetchXmlMap(String urlString, String[] attributeNames) {
        Map<String,String> map = new HashMap<>();
        if (urlString == null || urlString.trim().isEmpty()) return map;

        try {
            HttpClient client = HttpClient.newHttpClient();
            HttpRequest req = HttpRequest.newBuilder().uri(URI.create(urlString)).GET().build();
            HttpResponse<InputStream> resp = client.send(req, HttpResponse.BodyHandlers.ofInputStream());
            if (resp.statusCode() != 200) {
                System.err.println("[WARN] XML fetch returned status: " + resp.statusCode() + " for URL: " + urlString);
                return map;
            }

            // Parse XML
            DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
            dbf.setNamespaceAware(false);
            DocumentBuilder db = dbf.newDocumentBuilder();
            Document doc = db.parse(resp.body());
            doc.getDocumentElement().normalize();

            // Find all URUN nodes
            NodeList nl = doc.getElementsByTagName("URUN");
            for (int i = 0; i < nl.getLength(); i++) {
                Node n = nl.item(i);
                if (n.getNodeType() != Node.ELEMENT_NODE) continue;
                Element el = (Element) n;
                String kod = el.getAttribute("KOD");
                if (kod == null || kod.trim().isEmpty()) continue;

                // try attribute names in order
                String val = null;
                for (String attr : attributeNames) {
                    if (el.hasAttribute(attr)) {
                        val = el.getAttribute(attr);
                        if (val != null && !val.trim().isEmpty()) break;
                    }
                }
                if (val != null) {
                    map.put(normalizeKey(kod), val.trim());
                }
            }
        } catch (Exception ex) {
            System.err.println("[WARN] XML fetch/parse hata: " + ex.getMessage() + " for URL: " + urlString);
        }
        return map;
    }
}
