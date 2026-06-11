//package com.sites.step_def;
//
//import org.apache.poi.ss.usermodel.*;
//import org.apache.poi.xssf.usermodel.XSSFWorkbook;
//
//import java.io.*;
//import java.nio.file.Files;
//import java.nio.file.Path;
//import java.util.Locale;
//public class ExcelSimpleProcessor {
//
//    private static final DataFormatter FORMATTER = new DataFormatter(Locale.ROOT);
//
//    /**
//     * Path to .xlsx, headerName is the exact header text (case-insensitive match).
//     */
//    public void process(String excelPath, String headerName) throws Exception {
//        Path p = Path.of(excelPath);
//        if (!Files.exists(p)) throw new FileNotFoundException("File not found: " + excelPath);
//
//        // Aç ve workbook oluştur
//        try (InputStream fis = Files.newInputStream(p);
//             Workbook wb = new XSSFWorkbook(fis)) {
//
//            Sheet sheet = wb.getSheetAt(0); // ilk sayfayı kullan
//            if (sheet == null) throw new IllegalStateException("Workbook has no sheets: " + excelPath);
//
//            int headerRowIndex = 0;
//            int dataStartRow = 1;
//
//            int colIndex = findColumnIndexByHeader(sheet, headerRowIndex, headerName);
//            if (colIndex < 0) {
//                throw new IllegalArgumentException("Header not found (case-insensitive): '" + headerName + "'");
//            }
//
//            int lastRow = sheet.getLastRowNum();
//            for (int r = dataStartRow; r <= lastRow; r++) {
//                Row row = sheet.getRow(r);
//                if (row == null) continue;
//
//                Cell cell = row.getCell(colIndex, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK);
//                String raw = FORMATTER.formatCellValue(cell).trim();
//                if (raw.isEmpty()) continue;
//
//                Double parsed = parseStringToDoubleSafe(raw);
//                if (parsed == null) {
//                    // Eğer parse edilemiyorsa atla (istenirse -1 yazılabilir)
//                    System.err.println("Row " + (r+1) + ": could not parse '" + raw + "' - skipping");
//                    continue;
//                }
//
//                double computed = (parsed + 80.0) / 0.4;
//
//                double rounded = roundHalfUpTwoDecimals(computed);
//
//                // yaz: iki ondalıklı string formatı
//                String outStr = String.format(Locale.ROOT, "%.2f", rounded);
//                cell.setCellValue(outStr);
//            }
//
//            // workbook'u aynı dosyaya yaz
//            try (OutputStream fos = Files.newOutputStream(p)) {
//                wb.write(fos);
//            }
//        }
//    }
//
//    private int findColumnIndexByHeader(Sheet sheet, int headerRowIndex, String headerName) {
//        Row headerRow = sheet.getRow(headerRowIndex);
//        if (headerRow == null) return -1;
//        String want = headerName == null ? "" : headerName.trim().toLowerCase(Locale.ROOT);
//        for (Cell c : headerRow) {
//            String h = FORMATTER.formatCellValue(c).trim().toLowerCase(Locale.ROOT);
//            if (h.equals(want)) return c.getColumnIndex();
//        }
//        return -1;
//    }
//
//    /**
//     * Güvenli parse: destekler 1.234,56  veya 1234.56 gibi formatları.
//     * Eğer parse edilemezse null döner.
//     */
//    private Double parseStringToDoubleSafe(String s) {
//        if (s == null) return null;
//        String t = s.trim();
//        if (t.isEmpty()) return null;
//
//        // sadece rakam, ondalık ayırıcısı, eksi ve binlik ayırıcı izin ver
//        String cleaned = t.replaceAll("[^0-9,.-]", "");
//        if (cleaned.isEmpty()) return null;
//
//        int lastDot = cleaned.lastIndexOf('.');
//        int lastComma = cleaned.lastIndexOf(',');
//
//        String normalized;
//        if (lastDot >= 0 && lastComma >= 0) {
//            // ikisi varsa hangisi sondaki? sondaki decimal separator
//            if (lastDot > lastComma) {
//                normalized = cleaned.replace(",", ""); // dot decimal
//            } else {
//                normalized = cleaned.replace(".", "").replace(',', '.'); // comma decimal
//            }
//        } else if (lastComma >= 0) {
//            normalized = cleaned.replace(',', '.');
//        } else {
//            normalized = cleaned;
//        }
//
//        try {
//            return Double.parseDouble(normalized);
//        } catch (NumberFormatException ex) {
//            return null;
//        }
//    }
//
//    private double roundHalfUpTwoDecimals(double v) {
//        // BigDecimal ile HALF_UP
//        java.math.BigDecimal bd = java.math.BigDecimal.valueOf(v);
//        bd = bd.setScale(2, java.math.RoundingMode.HALF_UP);
//        return bd.doubleValue();
//    }
//}
////Nasıl çalıştırırsın (örnek main)
////java
////Kodu kopyala
////public class Main {
////    public static void main(String[] args) {
////        try {
////            String path = "C:/Users/Yns/Desktop/excelFile/oksit_10082025_1530.xlsx";
////            String header = "Buying Price"; // tam başlık text'i (case-insensitive)
////            ExcelBuyingPriceSimpleProcessor p = new ExcelBuyingPriceSimpleProcessor();
////            p.process(path, header);
////            System.out.println("Done.");
////        } catch (Exception e) {
////            e.printStackTrace();
////        }
////    }
//
