package com.sites.step_def.ExcelTool;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.apache.poi.xssf.streaming.SXSSFWorkbook;

import java.io.*;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.file.*;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * ExcelProcessor
 *  - Girdi: <inputDir> altındaki tüm .xlsx (ilk sheet okunur)
 *  - Zorunlu kolonlar: Stock Code (aka Barcode/Barkod), Buying Price, Stock Amount
 *  - Opsiyonel kolonlar: Branch Name, Label
 *  - Kurallar (eşik T):
 *      * Aynı barkod için \u2265 T olanlar varsa: bu satırlar arasından en düşük Buying Price'a sahip TEK satır EnDusukFiyatlar.xlsx'a yazılır. < T olanlar yazılmaz.
 *      * Hiçbiri \u2265 T değilse: grubun TÜM satırları StokBitenler.xlsx'a yazılır.
 *      * Tek dosyada geçmesi durumu da aynı mantıkla kapsanır.
 *  - Çıktı kolonları: Branch Name, Stock Code, Label, Buying Price, Stock Amount, Source File
 */
public class ExcelComparator {

    /** Ana akış: oku → grupla/uygula → yaz. */
    public void process(Path inputDir, int threshold, Path outEnDusuk, Path outBiten) throws IOException {
        List<Path> files = listXlsxFiles(inputDir);
        if (files.isEmpty()) {
            System.out.println("Uyarı: Girdi klasöründe .xlsx bulunamadı: " + inputDir);
            return;
        }
        // Çıktıların tekrar girdiye karışmasını önle
        files = files.stream()
                .filter(p -> !p.equals(outEnDusuk))
                .filter(p -> !p.equals(outBiten))
                .collect(Collectors.toList());

        System.out.println("Okunacak dosya sayısı: " + files.size());

        List<StockRecord> all = new ArrayList<>();
        for (Path f : files) {
            List<StockRecord> rows = readFirstSheetXlsx(f);
            all.addAll(rows);
            System.out.println("Okundu: " + f.getFileName() + " → " + rows.size() + " satır");
        }

        AggregationResult agg = aggregate(all, threshold);
//        System.out.println("EnDusukFiyatlar seçilen satır: " + agg.enDusukFiyatlar.size());
//        System.out.println("StokBitenler satır: " + agg.stokBitenler.size());


        System.out.println("Barkod eşleşme dağılımı (kaç farklı Excel dosyasında görüldü):");
        agg.fileMatchStats.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .forEach(e -> {
                    int kacDosya = e.getKey();
                    long kacBarkod = e.getValue();
                    System.out.println(" - " + kacBarkod + " barkod " + kacDosya + " excelde eşleşti");
                });
        // İsterseniz aynı klasöre bir özet dosyası da bırakın:
        try {
            java.nio.file.Path statsTxt = outEnDusuk.getParent().resolve("EslesmeOzet.txt");
            java.util.List<String> ozet = new java.util.ArrayList<>();
            ozet.add("EnDusukFiyatlar seçilen satır: " + agg.enDusukFiyatlar.size());
            ozet.add("StokBitenler satır: " + agg.stokBitenler.size());
            ozet.add("Barkod eşleşme dağılımı (kaç farklı Excel dosyasında görüldü):");


            agg.fileMatchStats.entrySet().stream()
                    .sorted(java.util.Map.Entry.comparingByKey())
                    .forEach(e -> ozet.add(" - " + e.getValue() + " barkod " + e.getKey() + " excelde eşleşti"));

//            for (String line : ozet) {
//                System.out.println(line);
//            }

            java.nio.file.Path txt = outEnDusuk.getParent().resolve("EslesmeOzet.txt");
            java.nio.file.Files.write(txt, ozet, java.nio.charset.StandardCharsets.UTF_8);
            System.out.println("EslesmeOzet -> " + txt);
        } catch (Exception ignore) {}


        writeToXlsx(agg.enDusukFiyatlar, outEnDusuk, "EnDusukFiyatlar");
        writeToXlsx(agg.stokBitenler, outBiten, "StokBitenler");

        System.out.println("Tamamlandı.\nEnDusukFiyatlar → " + outEnDusuk + "\nStokBitenler → " + outBiten);
    }

    // -------------------- Okuma --------------------
    private List<Path> listXlsxFiles(Path dir) throws IOException {
        if (!Files.exists(dir)) return Collections.emptyList();
        try (Stream<Path> s = Files.walk(dir)) {
            return s.filter(p -> Files.isRegularFile(p) && p.toString().toLowerCase(Locale.ROOT).endsWith(".xlsx"))
                    .sorted()
                    .collect(Collectors.toList());
        }
    }

    private List<StockRecord> readFirstSheetXlsx(Path file) {
        List<StockRecord> list = new ArrayList<>();
        try (InputStream in = Files.newInputStream(file); Workbook wb = new XSSFWorkbook(in)) {
            if (wb.getNumberOfSheets() == 0) return list;
            Sheet sheet = wb.getSheetAt(0);
            int headerRowIdx = findFirstNonEmptyRow(sheet);
            if (headerRowIdx < 0) return list;
            Row headerRow = sheet.getRow(headerRowIdx);
            HeaderResolver resolver = HeaderResolver.fromHeaderRow(headerRow);

            for (int r = headerRowIdx + 1; r <= sheet.getLastRowNum(); r++) {
                Row row = sheet.getRow(r);
                if (row == null) continue;

                String code = getCellString(row, resolver.idxStockCode);
                if (isBlank(code)) continue; // barkod zorunlu
                String label = resolver.idxLabel >= 0 ? getCellString(row, resolver.idxLabel) : null;
                String branch = resolver.idxBranchName >= 0 ? getCellString(row, resolver.idxBranchName) : null;

                BigDecimal price = parsePrice(getCellString(row, resolver.idxBuyingPrice));
                Integer amount = parseIntSafe(getCellString(row, resolver.idxStockAmount));
                if (price == null || amount == null) continue; // bozuk satır

                list.add(new StockRecord(trimToNull(code), trimToNull(label), price, amount,
                        trimToNull(branch), file.getFileName().toString()));
            }
        } catch (Exception ex) {
            System.err.println("Okuma hatası (atlandı): " + file + " -> " + ex.getMessage());
        }
        return list;
    }

    // -------------------- Agregasyon / Kurallar --------------------
    private AggregationResult aggregate(List<StockRecord> all, int threshold) {
        Map<String, List<StockRecord>> byCode = all.stream()
                .filter(r -> r.barkod != null && !r.barkod.isBlank())
                .collect(Collectors.groupingBy(r -> r.barkod.trim()));
        Map<Integer, Long> stats = new TreeMap<>();
        List<StockRecord> enDusuk = new ArrayList<>();
        List<StockRecord> biten = new ArrayList<>();

        for (Map.Entry<String, List<StockRecord>> e : byCode.entrySet()) {
            List<StockRecord> group = e.getValue();

// 1) Bu barkodun kaç farklı dosyada geçtiğini hesapla (aynı dosyada yinelenen satırları 1 sayar)
            int distinctFileCount = (int) group.stream()
                    .map(r -> r.sourceFile == null ? "" : r.sourceFile)
                    .collect(java.util.stream.Collectors.toSet())
                    .size();

// 2) İstatistik haritasına işle
            stats.merge(distinctFileCount, 1L, Long::sum);


//            List<StockRecord> group = e.getValue();
            List<StockRecord> geT = group.stream().filter(r -> r.stockAmount >= threshold).collect(Collectors.toList());
            if (geT.isEmpty()) {
                // Hiçbiri \u2265 T değilse: tümünü StokBitenler'e
                biten.addAll(group);
            } else {
                // \u2265 T olanlar arasından en düşük Buying Price'a sahip TEK satır
                StockRecord best = geT.stream()
                        .min(Comparator
                                .comparing((StockRecord r) -> r.buyingPrice)
                                .thenComparing((StockRecord r) -> -r.stockAmount) // fiyat eşitse miktarı yüksek olan
                                .thenComparing(r -> Optional.ofNullable(r.sourceFile).orElse(""))
                        ).orElse(null);
                if (best != null) enDusuk.add(best);
                // < T satırlar hiçbir yere eklenmez (iş kuralı)
            }
        }

        Comparator<StockRecord> outOrder = Comparator
                .comparing((StockRecord r) -> r.barkod, Comparator.nullsLast(String::compareTo))
                .thenComparing(r -> r.buyingPrice)
                .thenComparing(r -> Optional.ofNullable(r.sourceFile).orElse(""));

        enDusuk.sort(outOrder);
        biten.sort(outOrder);

        return new AggregationResult(enDusuk, biten, stats);

    }

    // -------------------- Yazma --------------------
    private void writeToXlsx(List<StockRecord> rows, Path target, String sheetName) {
        try (SXSSFWorkbook wb = new SXSSFWorkbook(200); OutputStream out = Files.newOutputStream(createParentAndReturn(target))) {
            Sheet sheet = wb.createSheet(sheetName);
            DataFormat dataFormat = wb.createDataFormat();
            // header
            Row h = sheet.createRow(0);
            write(h, 0, "Branch Name");
            write(h, 1, "Stock Code");
            write(h, 2, "Label");
            write(h, 3, "Buying Price");
            write(h, 4, "Stock Amount");
            write(h, 5, "Source File");
            write(h, 6, "Alış Fiyatı");

            CellStyle priceStyle = wb.createCellStyle();
            priceStyle.setDataFormat(dataFormat.getFormat("#,##0.00"));
            int r = 1;
            for (StockRecord rec : rows) {
                Row row = sheet.createRow(r++);
                write(row, 0, rec.branchName);
                write(row, 1, rec.barkod);
                write(row, 2, rec.label);
                BigDecimal rule1Result = rec.buyingPrice.add(new BigDecimal("80"))
                        .divide(new BigDecimal("0.4"), 4, RoundingMode.HALF_UP);

                // DEĞİŞİKLİK: Fiyat stili uygulandı
                writeNumeric2(row, 3, rule1Result, priceStyle);
//                writeNumeric(row, 3, rec.buyingPrice);
                writeNumeric(row, 4, rec.stockAmount);
                write(row, 5, rec.sourceFile);
                BigDecimal rule2Result = rec.buyingPrice.divide(new BigDecimal("0.8"), 4, RoundingMode.HALF_UP);
                writeNumeric2(row, 6, rule2Result, priceStyle); // İndeks 6
            }
            autoSizeColumns(sheet, 7);
            wb.write(out);
            wb.dispose();
        } catch (Exception ex) {
            throw new RuntimeException("Yazma hatası: " + target + " -> " + ex.getMessage(), ex);
        }
    }



    // -------------------- Yardımcılar --------------------

    private static void writeNumeric2(Row row, int c, BigDecimal val, CellStyle style) {
        Cell cell = row.createCell(c, CellType.NUMERIC);
        cell.setCellValue(val == null ? 0d : val.setScale(4, RoundingMode.HALF_UP).doubleValue());
        if (style != null) {
            cell.setCellStyle(style); // Stili uygula
        }
    }
    private static void writeNumeric2(Row row, int c, Integer val) {
        Cell cell = row.createCell(c, CellType.NUMERIC);
        cell.setCellValue(val == null ? 0 : val);
    }

    private static class AggregationResult {
        final List<StockRecord> enDusukFiyatlar;
        final List<StockRecord> stokBitenler;

        final Map<Integer, Long> fileMatchStats; // <-- YENİ: "kaç dosyada görüldü" dağılımı
        AggregationResult(List<StockRecord> e, List<StockRecord> b, Map<Integer, Long> stats) {
            this.enDusukFiyatlar = e;
            this.stokBitenler = b;
            this.fileMatchStats = stats;
        }
    }

    static class StockRecord {
        String barkod;
        String label;
        BigDecimal buyingPrice;
        int stockAmount;
        String branchName;
        String sourceFile;
        StockRecord(String barkod, String label, BigDecimal buyingPrice, int stockAmount, String branchName, String sourceFile) {
            this.barkod = barkod; this.label = label; this.buyingPrice = buyingPrice; this.stockAmount = stockAmount; this.branchName = branchName; this.sourceFile = sourceFile;
        }
    }

    private static class HeaderResolver {
        final int idxStockCode, idxBuyingPrice, idxStockAmount, idxBranchName, idxLabel;
        private HeaderResolver(int c, int p, int a, int b, int l) { idxStockCode = c; idxBuyingPrice = p; idxStockAmount = a; idxBranchName = b; idxLabel = l; }
        static HeaderResolver fromHeaderRow(Row header) {
            Map<String,Integer> map = new HashMap<>();
            for (int c = header.getFirstCellNum(); c < header.getLastCellNum(); c++) {
                Cell cell = header.getCell(c);
                String name = getCellString(cell);
                if (name != null) map.put(normalize(name), c);
            }
            int idxCode = firstIndex(map, new String[]{"stockcode","barcode","barkod","stokcode","stok_kodu","urunkodu","ürünkodu"});
            int idxPrice = firstIndex(map, new String[]{"buyingprice","purchaseprice","price","alışfiyatı","alisfiyati","fiyat"});
            int idxAmount = firstIndex(map, new String[]{"stockamount","stokmiktar","stok","miktar","quantity","qty"});
            int idxBranch = firstIndex(map, new String[]{"branchnet","branchname","branch","bayikanali","bayi","şube","sube"});
            int idxLabel = firstIndex(map, new String[]{"label","etiket","urunadi","ürünadı","productname","name","description"});
            if (idxCode < 0 || idxPrice < 0 || idxAmount < 0) {
                throw new IllegalStateException("Zorunlu kolon(lar) bulunamadı. En az Stock Code, Buying Price, Stock Amount başlıkları gerekli.");
            }
            return new HeaderResolver(idxCode, idxPrice, idxAmount, idxBranch, idxLabel);
        }
        private static int firstIndex(Map<String,Integer> map, String[] keys) { for (String k: keys) { Integer i = map.get(k); if (i != null) return i; } return -1; }
        private static String normalize(String s) {
            String t = s == null ? "" : s.trim().toLowerCase(Locale.ROOT);
            t = t.replaceAll("[\\s_]+","");
            t = t.replace("ç","c").replace("ğ","g").replace("ı","i").replace("ö","o").replace("ş","s").replace("ü","u");
            return t;
        }
    }

    private static int findFirstNonEmptyRow(Sheet sheet) {
        for (int r = sheet.getFirstRowNum(); r <= sheet.getLastRowNum(); r++) {
            Row row = sheet.getRow(r);
            if (row == null) continue;
            for (int c = row.getFirstCellNum(); c < row.getLastCellNum(); c++) {
                Cell cell = row.getCell(c);
                if (cell != null && cell.getCellType() != CellType.BLANK && !getCellString(cell).isBlank()) return r;
            }
        }
        return -1;
    }

    private static String getCellString(Row row, int idx) { if (idx < 0) return ""; return getCellString(row.getCell(idx)); }
    private static String getCellString(Cell cell) {
        if (cell == null) return "";
        switch (cell.getCellType()) {
            case STRING: return cell.getStringCellValue();
            case NUMERIC:
                if (DateUtil.isCellDateFormatted(cell)) return cell.getDateCellValue().toString();
                double d = cell.getNumericCellValue();
                if (Math.floor(d) == d) return String.valueOf((long)d); else return String.valueOf(d);
            case BOOLEAN: return String.valueOf(cell.getBooleanCellValue());
            case FORMULA:
                try { return cell.getStringCellValue(); } catch (IllegalStateException e) { try { return String.valueOf(cell.getNumericCellValue()); } catch (Exception ignore) { return ""; } }
            default: return "";
        }
    }

    private static boolean isBlank(String s) { return s == null || s.trim().isEmpty(); }
    private static String trimToNull(String s) { return isBlank(s) ? null : s.trim(); }

    private static Integer parseIntSafe(String raw) {
        if (raw == null) return null;
        String s = raw.trim(); if (s.isEmpty()) return null;
        s = s.replaceAll("[^0-9-]", "");
        if (s.isEmpty() || s.equals("-")) return null;
        try { return Integer.parseInt(s); } catch (Exception e) { return null; }
    }

    /** Para: 1.234,56 / 1,234.56 / 1234,56 / 1234.56 desteği */
    private static BigDecimal parsePrice(String raw) {
        if (raw == null) return null;
        String s = raw.trim(); if (s.isEmpty()) return null;
        s = s.replace("\u00A0", " ");
        s = s.replaceAll("[\\p{Sc} ]", "");
        s = s.replaceAll("[^0-9,.-]", "");
        if (s.isEmpty() || s.equals("-")) return null;
        int lastDot = s.lastIndexOf('.');
        int lastComma = s.lastIndexOf(',');
        if (lastDot >= 0 && lastComma >= 0) {
            if (lastComma > lastDot) { s = s.replace(".", ""); s = s.replace(",", "."); }
            else { s = s.replace(",", ""); }
        } else if (lastComma >= 0) { s = s.replace(",", "."); }
        else { if (s.matches(".*\\.\\d{3}$") && !s.matches(".*\\.\\d{1,2}$")) s = s.replace(".", ""); }
        try { return new BigDecimal(s); } catch (NumberFormatException e) { return null; }
    }

    private static void write(Row row, int c, String val) { Cell cell = row.createCell(c, CellType.STRING); cell.setCellValue(val == null ? "" : val); }
    private static void writeNumeric(Row row, int c, BigDecimal val) { Cell cell = row.createCell(c, CellType.NUMERIC); cell.setCellValue(val == null ? 0d : val.setScale(4, RoundingMode.HALF_UP).doubleValue()); }
    private static void writeNumeric(Row row, int c, Integer val) { Cell cell = row.createCell(c, CellType.NUMERIC); cell.setCellValue(val == null ? 0 : val); }
    private static void autoSizeColumns(Sheet sheet, int colCount) { for (int i=0;i<colCount;i++) { try { sheet.autoSizeColumn(i); } catch (Exception ignore) {} } }
    private static Path createParentAndReturn(Path target) throws IOException { Path parent = target.getParent(); if (parent != null) Files.createDirectories(parent); return target; }
}

