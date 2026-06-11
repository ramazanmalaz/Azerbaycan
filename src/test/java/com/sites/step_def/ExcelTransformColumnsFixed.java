package com.sites.step_def;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.usermodel.Row.MissingCellPolicy;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.*;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.text.ParseException;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Geliştirilmiş sürüm:
 * - Başlığa göre sütunları otomatik tespit eder (varsa).
 * - "20+" -> 20 olarak işler.
 * - "0,60000000" gibi ondalıkları normalize edip double olarak parse eder.
 * - Miktarı int (yuvarla) ve fiyatı double olarak yazar.
 */
public class ExcelTransformColumnsFixed {

    public static class Options {
        public boolean inputHasHeader = true;
        public int sheetIndex = 0;

        // Eğer header bulunamazsa kullanılacak fallback indeksler (0-based)
        public int fallback_miktarCol = 0;      // Miktar (stok amount)
        public int fallback_fiyatCol = 1;       // Fiyat (buying price)
        public int fallback_skFiyatCol = 2;     // SK.Fiyat (yoksa kullanma)
        public int fallback_kurCol = 3;         // Kur Kodu (yoksa kullanma)

        // Miktar için dönüş davranışı: "truncate","round","floor"
        public String miktarRounding = "round";

        // Eğer parse edemezsek yazılacak varsayılanlar:
        public int defaultMiktar = 0;
        public double defaultFiyat = 0.0;

        // Otomatik genişletme
        public int autosizeColumnsUpTo = 6;
    }

    /** Ana metod */
    public static void transform(String inputPath, String outputPath, String branchName, Options opt) throws Exception {
        Objects.requireNonNull(inputPath);
        Objects.requireNonNull(outputPath);
        Objects.requireNonNull(branchName);
        if (opt == null) opt = new Options();

        try (InputStream is = new BufferedInputStream(new FileInputStream(inputPath));
             Workbook inWb = WorkbookFactory.create(is);
             Workbook outWb = new XSSFWorkbook()) {

            DataFormatter fmt = new DataFormatter();
            FormulaEvaluator eval = inWb.getCreationHelper().createFormulaEvaluator();

            Sheet inSh = inWb.getSheetAt(opt.sheetIndex);
            if (inSh == null) throw new IllegalStateException("Girdi çalışma kitabında sayfa yok.");

            // header tespiti
            Map<String, Integer> headerMap = new HashMap<>();
            int headerRowIdx = inSh.getFirstRowNum();
            if (opt.inputHasHeader) {
                Row header = inSh.getRow(headerRowIdx);
                if (header != null) {
                    for (Cell cell : header) {
                        String txt = fmt.formatCellValue(cell, eval);
                        if (txt == null) continue;
                        String key = normalizeHeader(txt);
                        headerMap.put(key, cell.getColumnIndex());
                    }
                }
            }

            // aradığımız sütun isimleri için lookup (Türkçe/İngilizce varyantları)
            Integer idxMiktar = findHeaderIndex(headerMap, Arrays.asList("miktar","quantity","amount","stock amount","stock_amount"));
            Integer idxFiyat = findHeaderIndex(headerMap, Arrays.asList("fiyat","price","buying price","buying_price","buyingprice"));
            Integer idxSkFiyat = findHeaderIndex(headerMap, Arrays.asList("sk.fiyat","sk.fiyat","sk fiyat","skprice","sk_price","sk.fiyat"));
            Integer idxKur = findHeaderIndex(headerMap, Arrays.asList("kur kodu","currency","currency code","kur"));

            // fallback
            if (idxMiktar == null) idxMiktar = opt.fallback_miktarCol;
            if (idxFiyat == null) idxFiyat = opt.fallback_fiyatCol;
            if (idxSkFiyat == null) idxSkFiyat = opt.fallback_skFiyatCol;
            if (idxKur == null) idxKur = opt.fallback_kurCol;

            // çıktı sheet ve başlıklar
            Sheet outSh = outWb.createSheet("Sonuc");
            Row headerOut = outSh.createRow(0);
            headerOut.createCell(0).setCellValue("Branch Name");
            headerOut.createCell(1).setCellValue("Stock Code"); // senin önceki yapıya göre bu değişebilir
            headerOut.createCell(2).setCellValue("Label");
            headerOut.createCell(3).setCellValue("Buying Price");
            headerOut.createCell(4).setCellValue("Stock Amount");

            // okuma baş satırı
            int startRow = opt.inputHasHeader ? headerRowIdx + 1 : headerRowIdx;
            int outRowIdx = 1;

            for (int r = startRow; r <= inSh.getLastRowNum(); r++) {
                Row inRow = inSh.getRow(r);
                if (inRow == null) continue;

                // STOK KODU: burada senin eski kodda kullanılan bir sütun olabilir. Ben örnek olarak stok kodunu
                // girişin ilk önemli sütunundan alıyorum. Eğer farklıysa, headerMap'den uygun başlığı bulup değiştir.
                // Bu satırı ihtiyacına göre özelleştir.
                String stockCode = fmt.formatCellValue(inRow.getCell(0, MissingCellPolicy.CREATE_NULL_AS_BLANK), eval).trim();

                // Miktar (input kolonu idxMiktar)
                String rawMiktar = fmt.formatCellValue(inRow.getCell(idxMiktar, MissingCellPolicy.CREATE_NULL_AS_BLANK), eval);
                int miktar = parseMiktarToInt(rawMiktar, opt);

                // Fiyat (input kolonu idxFiyat) -> double
                String rawFiyat = fmt.formatCellValue(inRow.getCell(idxFiyat, MissingCellPolicy.CREATE_NULL_AS_BLANK), eval);
                double fiyat = parseToDoubleNormalized(rawFiyat, opt.defaultFiyat);

                // Label: önceki mantıkta 2 sütunu birleştiriyordun; burada biz örnek olarak
                // label = kol1(1) + " " + kol2(2) gibi alacağız (senin isteğine göre uyarlayabilirsin)
                String partA = fmt.formatCellValue(inRow.getCell(1, MissingCellPolicy.CREATE_NULL_AS_BLANK), eval).trim();
                String partB = fmt.formatCellValue(inRow.getCell(2, MissingCellPolicy.CREATE_NULL_AS_BLANK), eval).trim();
                String label = joinParts(partA, partB, " ");

                // yaz
                Row outRow = outSh.createRow(outRowIdx++);
                outRow.createCell(0, CellType.STRING).setCellValue(branchName);
                outRow.createCell(1, CellType.STRING).setCellValue(stockCode == null ? "" : stockCode);
                outRow.createCell(2, CellType.STRING).setCellValue(label);
                outRow.createCell(3, CellType.NUMERIC).setCellValue(fiyat);
                outRow.createCell(4, CellType.NUMERIC).setCellValue(miktar);
            }

            // Autosize
            for (int c = 0; c < Math.min(opt.autosizeColumnsUpTo, 10); c++) outSh.autoSizeColumn(c);

            // Kaydet
            File out = new File(outputPath);
            if (out.getParentFile() != null) out.getParentFile().mkdirs();
            try (OutputStream os = new BufferedOutputStream(new FileOutputStream(out))) {
                outWb.write(os);
            }
        }
    }

    // ---------------- helper'lar ----------------

    private static String normalizeHeader(String s) {
        if (s == null) return "";
        String t = s.trim().toLowerCase(Locale.ROOT);
        t = t.replaceAll("[^a-z0-9çğıöşü._ ]",""); // türkçe karakterlere izin
        t = t.replaceAll("\\s+", " ");
        return t;
    }

    private static Integer findHeaderIndex(Map<String,Integer> headerMap, List<String> candidates) {
        for (String c : candidates) {
            String nc = normalizeHeader(c);
            if (headerMap.containsKey(nc)) return headerMap.get(nc);
        }
        // farklı varyantlara bak: başlıklardan herhangi biri içinde candidate geçiyorsa (contains)
        for (Map.Entry<String,Integer> e : headerMap.entrySet()) {
            String key = e.getKey();
            for (String c : candidates) {
                if (key.contains(normalizeHeader(c))) return e.getValue();
            }
        }
        return null;
    }

    private static String joinParts(String a, String b, String sep) {
        if (a == null) a = "";
        if (b == null) b = "";
        a = a.trim();
        b = b.trim();
        if (a.isEmpty()) return b;
        if (b.isEmpty()) return a;
        return a + sep + b;
    }

    /** Miktarı güvenli şekilde integer'a çevirir
     *  - "20+" -> 20
     *  - " 4 " -> 4
     *  - "3,0" -> 3
     *  - "3.000,00" -> 3000
     */
    private static int parseMiktarToInt(String raw, Options opt) {
        if (raw == null) return opt.defaultMiktar;
        String s = raw.trim();
        if (s.isEmpty()) return opt.defaultMiktar;

        // Eğer '+' varsa (ör: "20+") => sayı kısmını al
        if (s.contains("+")) {
            s = s.substring(0, s.indexOf('+')).trim();
        }

        // Eğer aralık "10-20" ise genelde sol ucu alabiliriz
        if (s.contains("-")) {
            String left = s.split("-",2)[0].trim();
            s = left;
        }

        // normalize decimal-like string -> double
        Double d = parseToDoubleNormalizedNullable(s);
        if (d == null) return opt.defaultMiktar;

        // rounding mode
        long val;
        switch (opt.miktarRounding == null ? "round" : opt.miktarRounding.toLowerCase(Locale.ROOT)) {
            case "floor":
                val = (long) Math.floor(d);
                break;
            case "ceil":
                val = (long) Math.ceil(d);
                break;
            default:
                val = Math.round(d);
        }
        if (val > Integer.MAX_VALUE) return opt.defaultMiktar;
        if (val < Integer.MIN_VALUE) return opt.defaultMiktar;
        return (int) val;
    }

    /** Normalize edip parse eder; hata olursa defaultValue döner */
    private static double parseToDoubleNormalized(String raw, double defaultValue) {
        Double d = parseToDoubleNormalizedNullable(raw);
        return d == null ? defaultValue : d;
    }

    private static Double parseToDoubleNormalizedNullable(String raw) {
        if (raw == null) return null;
        String s = raw.trim();
        if (s.isEmpty()) return null;

        // Temizle: para sembolleri ve metinleri çıkar
        s = s.replace("\u00A0", " ").trim();
        s = s.replaceAll("[\\p{Sc}]",""); // para sembolleri
        s = s.replaceAll("[A-Za-zİıŞşĞğÜüÖöÇç%]",""); // alfabe gibi sembolleri çıkar (Kur Kodu hariç)
        s = s.replaceAll("\\s+", "");
        if (s.isEmpty()) return null;

        // Eğer sadece sayı ve + - . , karakterleri varsa devam
        // Kural: hem '.' hem ',' varsa son görülen işareti ondalık ayırıcı kabul et.
        int lastDot = s.lastIndexOf('.');
        int lastComma = s.lastIndexOf(',');

        try {
            if (lastDot >= 0 && lastComma >= 0) {
                // her ikisi varsa
                if (lastComma > lastDot) {
                    // comma is decimal separator => remove dots (thousands), replace comma with dot
                    s = s.replace(".", "");
                    s = s.replace(',', '.');
                } else {
                    // dot is decimal separator => remove commas
                    s = s.replace(",", "");
                }
            } else if (lastComma >= 0) {
                // only comma present => treat comma as decimal separator
                s = s.replace(',', '.');
            } else {
                // only dot or none -> keep
            }

            // artık s java-parsable double (nokta decimal)
            // eğer string sonunda bir plus veya başka karakter kaldıysa temizle
            s = s.replaceAll("[^0-9+\\-\\.eE]", "");
            // strip stray plus signs except leading plus
            s = s.replaceAll("^\\+", "");
            if (s.isEmpty()) return null;

            // parse
            BigDecimal bd = new BigDecimal(s);
            return bd.doubleValue();
        } catch (Exception e) {
            // son çare: NumberFormat ile dene
            try {
                NumberFormat nf = NumberFormat.getInstance(Locale.getDefault());
                Number n = nf.parse(raw);
                return n.doubleValue();
            } catch (ParseException pe) {
                return null;
            }
        }
    }
}
