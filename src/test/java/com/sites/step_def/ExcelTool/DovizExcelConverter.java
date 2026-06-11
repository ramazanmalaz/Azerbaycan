package com.sites.step_def.ExcelTool;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.w3c.dom.Document;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.Normalizer;
import java.util.Locale;

import static com.sites.step_def.TcmbIndicativeRates.fetchXml;
import static com.sites.step_def.TcmbIndicativeRates.getLastColumnRate;

public class DovizExcelConverter {

    // === KOLON ADLARI (case-insensitive) ===
    static final String COL_BARCODE = "Barkod";
    static final String COL_LABEL   = "Label";
    static final String COL_PRICE   = "Buying Price";
    static final String COL_CCY     = "Currency";
    static final String COL_STOCK   = "Stock Amount";

    // Kur okuma ve çıktı hassasiyetleri
    static final int FX_SCALE  = 4; // kurları 4 hane
    static final int OUT_SCALE = 2; // TL tutar 2 hane

    // ---- Örnek kullanım (istersen kaldır) ----
//    public static void main(String[] args) throws Exception {
//
//
//        String pathInput  = "C:\\Users\\Yns\\Desktop\\excelFile\\test3..xlsx";
//        String outDir     = "C:\\Users\\Yns\\Desktop\\Yedekler"; // sadece klasör
//
//// giriş dosyasının ismini al
//        Path inputPath = Paths.get(pathInput);
//        String fileName = inputPath.getFileName().toString(); // "test3.xlsx"
//
////        System.out.println("Input file: " + inputPath);
//
//// çıkış pathini klasör + dosya adı şeklinde oluştur
//        Path outputXlsx = Paths.get(outDir, fileName);
//
//// Yedekler klasörü yoksa oluştur
//        Files.createDirectories(Paths.get(outDir));
//
//
//        convertExcelWithFx(pathInput, outDir);
//        System.out.println("Bitti ✅");
//    }



    public static void convertExcelWithFx(String inputPath, String outDirOrFile) throws Exception {
        Path in  = Paths.get(inputPath);
        // Kurları SENİN sınıfından alıyoruz
        Document doc = fetchXml(); // TCMB XML'i indirir
        BigDecimal usd = BigDecimal.valueOf(getLastColumnRate(doc, "USD"));
        BigDecimal eur = BigDecimal.valueOf(getLastColumnRate(doc, "EUR"));

        // ---- ÇIKIŞ YOLU HESABI (klasör mü, dosya mı?) ----
        Path outCandidate = Paths.get(outDirOrFile);
        Path out; // gerçek .xlsx dosya yolu

        if (Files.exists(outCandidate) && Files.isDirectory(outCandidate)) {
            // Var olan klasör: içine giriş dosyasının adını ekle
            out = outCandidate.resolve(in.getFileName().toString());
        } else if (!outDirOrFile.toLowerCase(Locale.ROOT).endsWith(".xlsx")) {
            // Yok ama .xlsx değil → klasör gibi kabul et, oluştur ve dosya adını ekle
            Files.createDirectories(outCandidate);
            out = outCandidate.resolve(in.getFileName().toString());
        } else {
            // Doğrudan .xlsx dosya adı verilmiş
            Path parent = outCandidate.getParent();
            if (parent != null) Files.createDirectories(parent);
            out = outCandidate;
        }

        System.out.println("OUTPUT FILE  → " + out); // debug
        convertToTRYExcel(in, out, usd, eur);
    }

    /** Asıl dönüştürme işini yapar. */
    public static void convertToTRYExcel(Path inputXlsx,
                                         Path outputXlsx,
                                         BigDecimal usdRate,
                                         BigDecimal eurRate) throws Exception {

        if (!Files.exists(inputXlsx)) {
            throw new IllegalArgumentException("Girdi bulunamadı: " + inputXlsx);
        }
        Files.createDirectories(outputXlsx.getParent());

        try (FileInputStream fis = new FileInputStream(inputXlsx.toFile());
             Workbook inWb = new XSSFWorkbook(fis);
             Workbook outWb = new XSSFWorkbook()) {

            Sheet in  = inWb.getSheetAt(0);
            Sheet out = outWb.createSheet(in.getSheetName());

            // TL biçimi
            DataFormat fmt = outWb.createDataFormat();
// ₺ işareti yok, binlik ayırıcı yok, 2 hane
            CellStyle numericNoSymbol = outWb.createCellStyle();
            numericNoSymbol.setDataFormat(fmt.getFormat("0.00"));

            // Başlık
            Row headerIn = in.getRow(in.getFirstRowNum());
            if (headerIn == null) throw new IllegalStateException("Başlık satırı yok.");

            int cBarcode = findColumnIndex(headerIn, COL_BARCODE);
            int cLabel   = findColumnIndex(headerIn, COL_LABEL);
            int cPrice   = findColumnIndex(headerIn, COL_PRICE);
            int cCcy     = findColumnIndex(headerIn, COL_CCY);
            int cStock   = findColumnIndex(headerIn, COL_STOCK);

            Row headerOut = out.createRow(0);
            copyCell(headerIn.getCell(cBarcode), headerOut.createCell(0));
            copyCell(headerIn.getCell(cLabel),   headerOut.createCell(1));
            copyCell(headerIn.getCell(cPrice),   headerOut.createCell(2)); // TL'ye çevrilmiş/veya aynı
            copyCell(headerIn.getCell(cCcy),     headerOut.createCell(3)); // TL olduysa "TL", değilse aynen
            copyCell(headerIn.getCell(cStock),   headerOut.createCell(4));

            DataFormatter df = new DataFormatter(Locale.ROOT);
            int outRowIdx = 1;

            for (int r = in.getFirstRowNum() + 1; r <= in.getLastRowNum(); r++) {
                Row rowIn = in.getRow(r);
                if (rowIn == null) continue;

                String barcode = df.formatCellValue(rowIn.getCell(cBarcode)).trim();
                String label   = df.formatCellValue(rowIn.getCell(cLabel)).trim();
                String ccyRaw  = df.formatCellValue(rowIn.getCell(cCcy)).trim();
                String stock   = df.formatCellValue(rowIn.getCell(cStock)).trim();
                BigDecimal price = readBigDecimal(rowIn.getCell(cPrice), df);

                CCY currency = detectCcy(ccyRaw);
                BigDecimal outPrice = price;
                String outCcy = ccyRaw; // TL/TRY ise AYNI bırak

                if (currency == CCY.USD) {
                    outPrice = price.multiply(usdRate).setScale(OUT_SCALE, RoundingMode.HALF_UP);
                    outCcy = "TL";
                } else if (currency == CCY.EUR) {
                    outPrice = price.multiply(eurRate).setScale(OUT_SCALE, RoundingMode.HALF_UP);
                    outCcy = "TL";
                } else if (currency == CCY.TL) {
                    // dokunma
                    outPrice = price.setScale(OUT_SCALE, RoundingMode.HALF_UP);
                } else {
                    // bilinmeyen
                    outPrice = price.setScale(OUT_SCALE, RoundingMode.HALF_UP);
                    System.err.println("Uyarı: tanınmayan para birimi: '" + ccyRaw + "' (satır " + (r + 1) + ")");
                }

                Row rowOut = out.createRow(outRowIdx++);
                rowOut.createCell(0).setCellValue(barcode);
                rowOut.createCell(1).setCellValue(label);

                Cell priceCell = rowOut.createCell(2);
                priceCell.setCellValue(outPrice.setScale(OUT_SCALE, RoundingMode.HALF_UP).doubleValue());
// her zaman sembolsüz, binliksiz 0.00 formatı uygula
                priceCell.setCellStyle(numericNoSymbol);

// Para birimi ayrı sütunda düz "TL" yazılsın (diğerleri aynı kalsın)
                rowOut.createCell(3).setCellValue(
                        "TL".equalsIgnoreCase(outCcy) || detectCcy(outCcy) == CCY.TL ? "TL" : outCcy
                );

                if (isNumeric(stock)) {
                    try { rowOut.createCell(4).setCellValue(Double.parseDouble(stock)); }
                    catch (NumberFormatException e) { rowOut.createCell(4).setCellValue(stock); }
                } else {
                    rowOut.createCell(4).setCellValue(stock);
                }
            }

            for (int i = 0; i < 5; i++) out.autoSizeColumn(i);

            try (FileOutputStream fos = new FileOutputStream(outputXlsx.toFile())) {
                outWb.write(fos);
            }
        }
    }

    // ================== Yardımcılar ==================

    /** double → BigDecimal(4 hane) */
    private static BigDecimal scale4FromDouble(double d) {
        return BigDecimal.valueOf(d).setScale(FX_SCALE, RoundingMode.HALF_UP);
    }

    /** Başlık satırında isme göre kolon index’i bul (case-insensitive). */
    private static int findColumnIndex(Row header, String name) {
        DataFormatter df = new DataFormatter(Locale.ROOT);
        for (int c = header.getFirstCellNum(); c < header.getLastCellNum(); c++) {
            String h = df.formatCellValue(header.getCell(c)).trim();
            if (h.equalsIgnoreCase(name)) return c;
        }
        throw new IllegalStateException("Kolon bulunamadı: " + name);
    }

    /** Güvenli BigDecimal okuma (TR/EN ondalık toleranslı) */
    private static BigDecimal readBigDecimal(Cell cell, DataFormatter df) {
        if (cell == null) return BigDecimal.ZERO.setScale(OUT_SCALE, RoundingMode.HALF_UP);
        if (cell.getCellType() == CellType.NUMERIC) {
            return BigDecimal.valueOf(cell.getNumericCellValue());
        }
        String raw = df.formatCellValue(cell).trim();
        if (raw.isEmpty()) return BigDecimal.ZERO;

        raw = raw.replaceAll("[^0-9,.-]", "");
        int lastComma = raw.lastIndexOf(',');
        int lastDot   = raw.lastIndexOf('.');
        char decSep;
        if (lastComma >= 0 && lastDot >= 0) decSep = (lastComma > lastDot) ? ',' : '.';
        else if (lastComma >= 0) decSep = ',';
        else decSep = '.';

        String normalized = raw.replace(decSep == ',' ? "." : ",", "");
        normalized = normalized.replace(decSep, '.');

        try { return new BigDecimal(normalized); }
        catch (Exception e) { return BigDecimal.ZERO; }
    }

    private static boolean isNumeric(String s) {
        if (s == null || s.isEmpty()) return false;
        return s.matches("[-+]?\\d*\\.?\\d+");
    }

    /** Para birimi sezimi: USD/EUR/TL yaygın varyantları */
    private static CCY detectCcy(String s) {
        if (s == null) return CCY.UNKNOWN;
        String t = stripDiacritics(s).toUpperCase(Locale.ROOT).trim();

        if (t.equals("USD") || t.equals("US$") || t.equals("$")) return CCY.USD;
        if (t.contains("DOLLAR") || t.contains("DOLAR") || t.contains("ABD DOLAR") || t.contains("AMERIKAN DOLAR"))
            return CCY.USD;

        if (t.equals("EUR") || t.equals("EURO") || t.contains("€") || t.contains("AVRO")) return CCY.EUR;

        if (t.equals("TL") || t.equals("TRY") || t.equals("YTL") || t.contains("₺")
                || t.contains("TURK LIRASI") || t.contains("TURKISH LIRA"))
            return CCY.TL;

        return CCY.UNKNOWN;
    }

    private enum CCY { USD, EUR, TL, UNKNOWN }

    /** Diakritikleri kaldır (LİRASI → LIRASI) */
    private static String stripDiacritics(String s) {
        String n = Normalizer.normalize(s, Normalizer.Form.NFD);
        return n.replaceAll("\\p{InCombiningDiacriticalMarks}+", "");
    }

    /** Basit hücre kopyası (başlık için yeterli). */
    private static void copyCell(Cell src, Cell dst) {
        if (src == null || dst == null) return;
            switch (src.getCellType()) {
                case STRING:
                    dst.setCellValue(src.getStringCellValue());
                    break;
                case NUMERIC:
                    dst.setCellValue(src.getNumericCellValue());
                    break;
                case BOOLEAN:
                    dst.setCellValue(src.getBooleanCellValue());
                    break;
                default:
                    dst.setCellValue(src.toString());
                    break;
            }

        }
    }




