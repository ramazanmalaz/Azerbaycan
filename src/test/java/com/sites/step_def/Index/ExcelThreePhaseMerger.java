package com.sites.step_def.Index;// ExcelThreePhaseMerger.java
//
// Java 11 + Apache POI (poi, poi-ooxml) ile çalışacak.
// - Sadece GLOBALKOD ile eşleştirme yapar (KOD fallback YOK).
// - Stok değeri **STOK** sütunundan alınır (eğer STOK yoksa YOL fallback).
// - Fiyat OZEL_NUM (OZEL) sütunundan alınır ve iki ondalıklı numeric olarak yazılır.
// - Output: Barkod | Label | Buying Price | Currency | Stock Amount | GlobalKod
// - Çalıştırma: ExcelThreePhaseMerger.method(pathKatalog, outputPathIndex);
//
// Öğrenciye notlar: her önemli adım // yorumuyla açıklanmıştır.

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.*;
import java.nio.file.*;
import java.text.Normalizer;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class ExcelThreePhaseMerger {

    // basit veri tutucular
    private static class BarkodRec { String barcode; String label; String globalKod; }
    private static class PriceRec  { Double price; String currency; }
    private static class StockRec  { String stokRaw; } // stok raw metin

    // public method (kullanım: ExcelThreePhaseMerger.method(pathKatalog, outputPathIndex);)
    public static void method(String ExcellerPath, String ExcelCreatePath) {
        Objects.requireNonNull(ExcellerPath, "ExcellerPath null olamaz");
        Objects.requireNonNull(ExcelCreatePath, "ExcelCreatePath null olamaz");

        Path folder = Paths.get(ExcellerPath);
        if (!Files.isDirectory(folder)) throw new IllegalArgumentException("ExcellerPath bir klasör olmalı: " + ExcellerPath);

        Path outPath = resolveOutputPath(ExcelCreatePath);

        try {
            // klasörde ilgili dosyaları bul
            Path barkodPath = findFileByKeywords(folder, Arrays.asList("barkod", "barcode"));
            Path fiyatPath  = findFileByKeywords(folder, Arrays.asList("fiyat", "price"));
            Path stockPath  = findFileByKeywords(folder, Arrays.asList("stok", "stock"));

//            System.out.println("[INFO] Found files -> barkod: " + (barkodPath==null ? "NOT FOUND" : barkodPath.toAbsolutePath())
//                    + ", fiyat: " + (fiyatPath==null ? "NOT FOUND" : fiyatPath.toAbsolutePath())
//                    + ", stock: " + (stockPath==null ? "NOT FOUND" : stockPath.toAbsolutePath()));

            if (barkodPath == null) throw new IllegalStateException("IndexBarkod.xlsx bulunamadı.");
            if (fiyatPath == null) throw new IllegalStateException("IndexFiyat.xlsx bulunamadı.");
            if (stockPath == null) throw new IllegalStateException("IndexStock.xlsx bulunamadı.");

            // read all input maps
            Map<String,BarkodRec> barkodMap = readBarkod(barkodPath.toFile());  // key = normalized GLOBALKOD
            Map<String,PriceRec> fiyatMap  = readFiyat(fiyatPath.toFile());    // key = normalized KOD
            Map<String,StockRec> stockMap  = readStock(stockPath.toFile());    // key = normalized KOD

            // debug / quick checks
//            System.out.println("[DEBUG] Sizes -> barkod=" + barkodMap.size() + ", fiyat=" + fiyatMap.size() + ", stock=" + stockMap.size());
            printSampleKeys("BARKOD sample keys", barkodMap.keySet(), 10);
            printSampleKeys("STOCK sample keys", stockMap.keySet(), 20);

            // STEP 1: initial output (barkod-only)
            createInitialOutputFromBarkod(barkodMap, outPath);

            // STEP 2: fill price & stock ONLY by GLOBALKOD
            fillPriceAndStockIntoOutput(outPath, fiyatMap, stockMap);

//            System.out.println("[DONE] Output oluşturuldu: " + outPath.toAbsolutePath());

        } catch (Exception ex) {
            throw new RuntimeException("İşlem sırasında hata: " + ex.getMessage(), ex);
        }
    }

    // ------------------------------
    // STEP 1 - initial output (barkod-only)
    // ------------------------------
    private static void createInitialOutputFromBarkod(Map<String,BarkodRec> barkodMap, Path outPath) throws IOException {
        try (Workbook wb = new XSSFWorkbook()) {
            Sheet sh = wb.createSheet("Merged");
            Row h = sh.createRow(0);
            String[] headers = {"Barkod", "Label", "Buying Price", "Currency", "Stock Amount", "GlobalKod"};
            for (int i = 0; i < headers.length; i++) h.createCell(i).setCellValue(headers[i]);

            int r = 1;
            for (BarkodRec br : barkodMap.values()) {
                Row row = sh.createRow(r++);
                row.createCell(0).setCellValue(nullSafe(br.barcode));
                row.createCell(1).setCellValue(nullSafe(br.label));
                row.createCell(2).setCellValue(""); // price -> doldurulacak
                row.createCell(3).setCellValue(""); // currency
                row.createCell(4).setCellValue(""); // stock -> doldurulacak
                row.createCell(5).setCellValue(nullSafe(br.globalKod));
            }

            // autosize (hata gelirse ignore)
            for (int i = 0; i < headers.length; i++) {
                try { sh.autoSizeColumn(i); } catch (Exception ignore) {}
            }

            try (OutputStream os = Files.newOutputStream(outPath)) {
                wb.write(os);
            }
        }
//        System.out.println("[STEP1] Initial output (barkod-only) oluşturuldu: " + outPath);
    }

    // ------------------------------
    // STEP 2 - fill price & stock by GLOBALKOD only
    // ------------------------------
    private static void fillPriceAndStockIntoOutput(Path outPath, Map<String,PriceRec> fiyatMap, Map<String,StockRec> stockMap) throws Exception {
        try (Workbook wb = WorkbookFactory.create(new FileInputStream(outPath.toFile()))) {
            Sheet sh = wb.getSheetAt(0);
            if (sh == null) throw new IllegalStateException("Output sheet bulunamadı");

            Row header = sh.getRow(0);
            int idxGlobal = findIdx(header, "global");
            if (idxGlobal < 0) idxGlobal = 5; // created by us, 5. sütun GlobalKod

            // price formatting (2 decimals)
            DataFormat df = wb.createDataFormat();
            CellStyle priceStyle = wb.createCellStyle();
            priceStyle.setDataFormat(df.getFormat("#,##0.00"));

            DataFormatter fmt = new DataFormatter();
            int last = sh.getLastRowNum();

            int unmatchedPrice = 0;
            int unmatchedStock = 0;

            for (int i = 1; i <= last; i++) {
                Row row = sh.getRow(i);
                if (row == null) continue;

                // 1) oku ve normalize et
                String rawGlobal = safeCellStr(row, idxGlobal, fmt);
                String normGlobal = normalizeKey(rawGlobal);

                // Debug: hangi keylerle denendiğini görmek için (opsiyonel, çok ayrıntılı)
//                System.out.println("[ROW " + i + "] rawGlobal='" + rawGlobal + "' -> normGlobal='" + normGlobal + "'");

                // 2) fiyat lookup (sadece normGlobal)
                double priceVal = 0.0;
                String currencyVal = "";
                if (!normGlobal.isEmpty()) {
                    PriceRec pr = fiyatMap.get(normGlobal);
                    if (pr != null && pr.price != null) {
                        priceVal = pr.price;
                        currencyVal = nullSafe(pr.currency);
//                        System.out.println("  -> Price found for GLOBALKOD");
                    } else {
                        unmatchedPrice++;
//                        System.out.println("  -> Price NOT found for GLOBALKOD");
                    }
                } else {
                    unmatchedPrice++;
//                    System.out.println("  -> GLOBALKOD empty, price default 0.00");
                }

                // 3) stok lookup (Sadece GLOBALKOD kullan) --- CRITICAL: use STOK column in stockMap
                int stockVal = 0;
                if (!normGlobal.isEmpty()) {
                    StockRec sr = stockMap.get(normGlobal);
                    if (sr != null && sr.stokRaw != null && !sr.stokRaw.trim().isEmpty()) {
                        stockVal = parseStockValue(sr.stokRaw); // parse "100+" -> 100
//                        System.out.println("  -> Stock found for GLOBALKOD: raw='" + sr.stokRaw + "', parsed=" + stockVal);
                    } else {
                        unmatchedStock++;
//                        System.out.println("  -> Stock NOT found for GLOBALKOD");
                    }
                } else {
                    unmatchedStock++;
//                    System.out.println("  -> GLOBALKOD empty, stock default 0");
                }

                // 4) yaz
                Cell priceCell = row.getCell(2);
                if (priceCell == null) priceCell = row.createCell(2);
                priceCell.setCellValue(priceVal);
                priceCell.setCellStyle(priceStyle);

                Cell curCell = row.getCell(3);
                if (curCell == null) curCell = row.createCell(3);
                curCell.setCellValue(currencyVal);

                Cell stockCell = row.getCell(4);
                if (stockCell == null) stockCell = row.createCell(4);
                stockCell.setCellValue(stockVal);
            }

            // kaydet
            try (OutputStream os = Files.newOutputStream(outPath)) {
                wb.write(os);
            }

//            System.out.println("[STEP2] Doldurma tamam. unmatchedPrice=" + unmatchedPrice + ", unmatchedStock=" + unmatchedStock);
        }
    }

    // ------------------------------
    // READERS (okuma)
    // ------------------------------
    // read IndexBarkod: BARCODE, AD, GLOBALKOD
    private static Map<String,BarkodRec> readBarkod(File f) throws Exception {
        Map<String,BarkodRec> map = new LinkedHashMap<>();
        try (Workbook wb = WorkbookFactory.create(new FileInputStream(f))) {
            Sheet sh = wb.getSheetAt(0);
            Iterator<Row> it = sh.rowIterator();
            if (!it.hasNext()) return map;
            Row header = it.next();

            int idxBarcode = findIdx(header, "barcode"); if (idxBarcode < 0) idxBarcode = findIdx(header, "barkod");
            int idxGlobal  = findIdx(header, "global"); // GLOBALKOD araması
            int idxAd      = findIdx(header, "ad"); if (idxAd < 0) idxAd = findIdx(header, "label");

//            System.out.println("[READ BARKOD] idxBarcode=" + idxBarcode + ", idxGlobal=" + idxGlobal + ", idxAd=" + idxAd);

            DataFormatter df = new DataFormatter();
            int rowCount = 0;
            while (it.hasNext()) {
                Row row = it.next(); rowCount++;
                if (row == null) continue;
                String g = safeCellStr(row, idxGlobal, df);
                if (g == null || g.trim().isEmpty()) continue; // GLOBALKOD zorunlu
                BarkodRec br = new BarkodRec();
                br.barcode = safeCellStr(row, idxBarcode, df);
                br.label = safeCellStr(row, idxAd, df);
                br.globalKod = g.trim();
                map.put(normalizeKey(br.globalKod), br);
            }
//            System.out.println("[READ BARKOD] rows read=" + rowCount + ", map.size=" + map.size());
        }
        return map;
    }

    // read IndexFiyat: KOD, OZEL_NUM (OZEL), PB
    private static Map<String,PriceRec> readFiyat(File f) throws Exception {
        Map<String,PriceRec> map = new HashMap<>();
        try (Workbook wb = WorkbookFactory.create(new FileInputStream(f))) {
            Sheet sh = wb.getSheetAt(0);
            Iterator<Row> it = sh.rowIterator();
            if (!it.hasNext()) return map;
            Row header = it.next();

            int idxKod  = findIdx(header, "kod");
            int idxOzel = findIdx(header, "ozel_num"); if (idxOzel < 0) idxOzel = findIdx(header, "ozel");
            int idxPb   = findIdx(header, "pb"); if (idxPb < 0) idxPb = findIdx(header, "currency");

//            System.out.println("[READ FIYAT] idxKod=" + idxKod + ", idxOzel=" + idxOzel + ", idxPb=" + idxPb);

            DataFormatter df = new DataFormatter();
            int rowCount=0;
            while (it.hasNext()) {
                Row row = it.next(); rowCount++;
                if (row == null) continue;
                String kod = safeCellStr(row, idxKod, df);
                if (kod == null || kod.trim().isEmpty()) continue;
                String rawPrice = safeCellStr(row, idxOzel, df);
                Double parsed = tryParseDoubleLenient(rawPrice);
                PriceRec pr = new PriceRec();
                pr.price = parsed != null ? parsed : 0.0;
                pr.currency = safeCellStr(row, idxPb, df);
                map.put(normalizeKey(kod), pr);
            }
//            System.out.println("[READ FIYAT] rows read=" + rowCount + ", map.size=" + map.size());
        }
        return map;
    }

    // read IndexStock: KOD, prefer STOK column (CRITICAL FIX), fallback to YOL if STOK missing
    private static Map<String,StockRec> readStock(File f) throws Exception {
        Map<String,StockRec> map = new HashMap<>();
        try (Workbook wb = WorkbookFactory.create(new FileInputStream(f))) {
            Sheet sh = wb.getSheetAt(0);
            Iterator<Row> it = sh.rowIterator();
            if (!it.hasNext()) return map;
            Row header = it.next();

            int idxKod = findIdx(header, "kod");
            // CRITICAL: öncelikle STOK sütununu arıyoruz
            int idxStok = findIdx(header, "stok");
            int idxYol  = findIdx(header, "yol");

//            System.out.println("[READ STOCK] idxKod=" + idxKod + ", idxStok=" + idxStok + ", idxYol=" + idxYol);

            DataFormatter df = new DataFormatter();
            int rowCount = 0;
            while (it.hasNext()) {
                Row row = it.next(); rowCount++;
                if (row == null) continue;
                String kod = safeCellStr(row, idxKod, df);
                if (kod == null || kod.trim().isEmpty()) continue;
                // STOK öncelik: STOK varsa onu al, yoksa YOL al (fallback)
                String stokRaw = "";
                if (idxStok >= 0) stokRaw = safeCellStr(row, idxStok, df);
                if ((stokRaw == null || stokRaw.trim().isEmpty()) && idxYol >= 0) stokRaw = safeCellStr(row, idxYol, df);

                StockRec sr = new StockRec();
                sr.stokRaw = stokRaw;
                map.put(normalizeKey(kod), sr);
            }
//            System.out.println("[READ STOCK] rows read=" + rowCount + ", map.size=" + map.size());
            // sample keys printing for debug
            int i = 0;
            for (String k : map.keySet()) {
                if (i++ >= 40) break;
//                System.out.println("  [STOCK KEY] '" + k + "'");
            }
        }
        return map;
    }

    // ------------------------------
    // Helper util'ler
    // ------------------------------
    // başlık satırında contains mantığıyla sütun bulur (case-insensitive)
    private static int findIdx(Row header, String keyword) {
        if (header == null || keyword == null) return -1;
        String kw = keyword.toLowerCase(Locale.ROOT);
        for (Cell c : header) {
            String txt = cellToString(c).toLowerCase(Locale.ROOT);
            if (txt.contains(kw)) return c.getColumnIndex();
        }
        return -1;
    }

    private static String cellToString(Cell c) {
        if (c == null) return "";
        DataFormatter df = new DataFormatter();
        String s = df.formatCellValue(c);
        return s == null ? "" : s.trim();
    }

    private static String safeCellStr(Row row, int idx, DataFormatter fmt) {
        if (row == null || idx < 0) return "";
        Cell c = row.getCell(idx);
        if (c == null) return "";
        return fmt.formatCellValue(c).trim();
    }

    // normalizeKey: BOM/control chars, NBSP, unicode normalize, collapse spaces, uppercase
    private static String normalizeKey(String s) {
        if (s == null) return "";
        String t = s.replaceAll("[\\uFEFF\\p{C}]", ""); // kontrol karakterleri temizle
        t = t.replace('\u00A0', ' ');                    // NBSP -> space
        t = Normalizer.normalize(t, Normalizer.Form.NFKC);
        t = t.replaceAll("\\s+", " ").trim().toUpperCase(Locale.ROOT);
        return t;
    }

    // "100+" veya "100 pcs" veya "100.0" -> 100
    private static int parseStockValue(String raw) {
        if (raw == null) return 0;
        String s = raw.replace("+", "").trim();
        // bazen "100,00" veya "100.0" olabilir -> extract leading digits
        String num = extractLeadingNumber(s);
        if (num.isEmpty()) return 0;
        try { return Integer.parseInt(num); } catch (Exception e) { return 0; }
    }

    private static String extractLeadingNumber(String s) {
        if (s == null) return "";
        s = s.trim();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < s.length(); i++) {
            char ch = s.charAt(i);
            if (Character.isDigit(ch)) sb.append(ch);
            else { if (sb.length() > 0) break; }
        }
        return sb.toString();
    }

    // price parser: "1.234,56", "73,16", "73.16" -> Double
    private static Double tryParseDoubleLenient(String raw) {
        if (raw == null) return null;
        String s = raw.trim().replace("\u00A0", "").replace(" ", "");
        if (s.contains(".") && s.contains(",")) { s = s.replace(".", ""); s = s.replace(",", "."); }
        else if (s.contains(",")) s = s.replace(",", ".");
        s = s.replaceAll("[^0-9.\\-]", "");
        try { return Double.parseDouble(s); } catch (Exception e) { return null; }
    }

    private static String nullSafe(String s) { return s == null ? "" : s; }

    // output path creation: klasör verilirse dosya adı auto oluşturulur
    private static Path resolveOutputPath(String outParam) {
        Path p = Paths.get(outParam);
        if (Files.exists(p) && Files.isDirectory(p)) return p.resolve(generateFileName());
        String s = outParam.replace("\\", "/");
        if (s.endsWith("/") || !s.toLowerCase().endsWith(".xlsx")) {
            Path dir = p;
            try { Files.createDirectories(dir); } catch (Exception ignored) {}
            return dir.resolve(generateFileName());
        }
        return p;
    }

    private static String generateFileName() {
        String projectName = "Index";
        LocalDateTime now = LocalDateTime.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("ddMMyyyy_HHmm");
        return projectName + "_" + now.format(formatter) + ".xlsx";
    }

    // klasörde anahtar kelime ile dosya bulur (barkod, fiyat, stock vb)
    private static Path findFileByKeywords(Path folder, List<String> keywords) throws IOException {
        try (DirectoryStream<Path> ds = Files.newDirectoryStream(folder)) {
            for (Path p : ds) {
                if (!Files.isRegularFile(p)) continue;
                String name = p.getFileName().toString().toLowerCase(Locale.ROOT);
                if (!(name.endsWith(".xlsx") || name.endsWith(".xls"))) continue;
                for (String kw : keywords) if (name.contains(kw.toLowerCase(Locale.ROOT))) return p;
            }
        }
        return null;
    }

    // küçük yardımcı: sample anahtarları yazdır
    private static void printSampleKeys(String title, Collection<String> keys, int max) {
//        System.out.println("[" + title + "] count=" + keys.size());
        int i=0;
        for (String k : keys) {
            if (i++ >= max) break;
            System.out.println("  * '" + k + "'");
        }
    }
}
