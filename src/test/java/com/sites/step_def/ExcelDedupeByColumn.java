//package com.sites.step_def;
//
//import org.apache.poi.ss.usermodel.*;
//import org.apache.poi.ss.usermodel.Row.MissingCellPolicy;
//import org.apache.poi.xssf.usermodel.XSSFWorkbook;
//
//import java.io.*;
//import java.util.*;
//
///**
// * Tek bir Excel'de, belirtilen sütunu (varsayılan: ilk sütun, index=0) anahtar alıp,
// * tekrar eden satırları (ilk görülen hariç) filtreler ve yeni bir XLSX'e yazar.
// */
//public class ExcelDedupeByColumn {
//
//    public static class Options {
//        public int keyColumnIndex = 0;         // hangi sütun? (0=ilk sütun)
//        public boolean hasHeader = true;       // ilk satır başlık mı?
//        public boolean trimKey = true;         // anahtarı trim et
//        public boolean caseInsensitive = false;// a/A farkı olmasın
//        public boolean skipEmptyKeys = false;  // anahtar boşsa satırı atla
//        public boolean keepFirst = true;       // true: ilkini tut, false: sonuncuyu tut
//        public int autosizeColumnsUpTo = 50;   // otomatik genişletilecek max kolon sayısı
//    }
//
//    public static void dedupe(String inputPath, String outputPath, Options opt) throws Exception {
//        Objects.requireNonNull(inputPath, "inputPath boş olamaz");
//        Objects.requireNonNull(outputPath, "outputPath boş olamaz");
//        if (opt == null) opt = new Options();
//
//        try (InputStream is = new BufferedInputStream(new FileInputStream(inputPath));
//             Workbook inWb = WorkbookFactory.create(is);
//             Workbook outWb = new XSSFWorkbook()) {
//
//            DataFormatter fmt = new DataFormatter();
//            FormulaEvaluator eval = inWb.getCreationHelper().createFormulaEvaluator();
//
//            Sheet inSh = inWb.getNumberOfSheets() > 0 ? inWb.getSheetAt(0) : null;
//            if (inSh == null) throw new IllegalStateException("Girdi çalışma kitabında sayfa yok.");
//
//            Sheet outSh = outWb.createSheet("Sonuc");
//
//            int outRowIndex = 0;
//            int firstRowIndex = inSh.getFirstRowNum();
//            int lastRowIndex  = inSh.getLastRowNum();
//
//            // Header varsa, direkt kopyala
//            int dataStartRow = firstRowIndex;
//            if (opt.hasHeader && firstRowIndex <= lastRowIndex) {
//                Row headerIn = inSh.getRow(firstRowIndex);
//                Row headerOut = outSh.createRow(outRowIndex++);
//                copyRowValues(headerIn, headerOut, fmt, eval);
//                dataStartRow = firstRowIndex + 1;
//            }
//
//            if (opt.keepFirst) {
//                // İlk görüleni tut: seen set'i kullan
//                LinkedHashSet<String> seen = new LinkedHashSet<>();
//                for (int r = dataStartRow; r <= lastRowIndex; r++) {
//                    Row row = inSh.getRow(r);
//                    if (row == null) continue;
//                    String key = getKeyString(row, opt.keyColumnIndex, fmt, eval, opt.trimKey, opt.caseInsensitive);
//
//                    if (opt.skipEmptyKeys && (key == null || key.isEmpty())) continue;
//
//                    // add() true ise ilk kez görüldü demektir -> kopyala
//                    if (seen.add(key)) {
//                        Row outRow = outSh.createRow(outRowIndex++);
//                        copyRowValues(row, outRow, fmt, eval);
//                    }
//                }
//            } else {
//                // Son görüleni tut: önce her key için son index'i bul, sonra o satırları yaz
//                Map<String, Integer> lastIndexByKey = new LinkedHashMap<>();
//                for (int r = dataStartRow; r <= lastRowIndex; r++) {
//                    Row row = inSh.getRow(r);
//                    if (row == null) continue;
//                    String key = getKeyString(row, opt.keyColumnIndex, fmt, eval, opt.trimKey, opt.caseInsensitive);
//                    if (opt.skipEmptyKeys && (key == null || key.isEmpty())) continue;
//                    lastIndexByKey.put(key, r);
//                }
//                for (int r = dataStartRow; r <= lastRowIndex; r++) {
//                    Row row = inSh.getRow(r);
//                    if (row == null) continue;
//                    String key = getKeyString(row, opt.keyColumnIndex, fmt, eval, opt.trimKey, opt.caseInsensitive);
//                    if (opt.skipEmptyKeys && (key == null || key.isEmpty())) continue;
//                    Integer lastIdx = lastIndexByKey.get(key);
//                    if (lastIdx != null && lastIdx == r) {
//                        Row outRow = outSh.createRow(outRowIndex++);
//                        copyRowValues(row, outRow, fmt, eval);
//                    }
//                }
//            }
//
//            // Bir miktar otomatik genişletme
//            int maxCol = guessMaxColumn(inSh);
//            for (int c = 0; c < Math.min(maxCol + 1, opt.autosizeColumnsUpTo); c++) {
//                outSh.autoSizeColumn(c);
//            }
//
//            File outFile = new File(outputPath);
//            outFile.getParentFile().mkdirs();
//            try (OutputStream os = new BufferedOutputStream(new FileOutputStream(outFile))) {
//                outWb.write(os);
//            }
//        }
//    }
//
//    private static String getKeyString(Row row, int keyCol, DataFormatter fmt, FormulaEvaluator eval,
//                                       boolean trim, boolean caseInsensitive) {
//        Cell cell = row.getCell(keyCol, MissingCellPolicy.RETURN_BLANK_AS_NULL);
//        String val = (cell == null) ? "" : fmt.formatCellValue(cell, eval);
//        if (val == null) val = "";
//        if (trim) val = val.trim();
//        return caseInsensitive ? val.toLowerCase(Locale.ROOT) : val;
//    }
//
//    private static void copyRowValues(Row in, Row out, DataFormatter fmt, FormulaEvaluator eval) {
//        if (in == null) return;
//        short lastCell = in.getLastCellNum();
//        if (lastCell < 0) lastCell = 0;
//
//        for (int c = 0; c < lastCell; c++) {
//            Cell src = in.getCell(c, MissingCellPolicy.CREATE_NULL_AS_BLANK);
//            Cell dst = out.createCell(c);
//            copyCellValue(src, dst, fmt, eval);
//        }
//    }
//
//    private static void copyCellValue(Cell src, Cell dst, DataFormatter fmt, FormulaEvaluator eval) {
//        if (src == null) {
//            dst.setBlank();
//            return;
//        }
//        CellType type = src.getCellType();
//        switch (type) {
//            case STRING:
//                dst.setCellValue(src.getStringCellValue());
//                break;
//            case NUMERIC:
//                if (DateUtil.isCellDateFormatted(src)) {
//                    dst.setCellValue(src.getDateCellValue());
//                } else {
//                    dst.setCellValue(src.getNumericCellValue());
//                }
//                break;
//            case BOOLEAN:
//                dst.setCellValue(src.getBooleanCellValue());
//                break;
//            case FORMULA:
//                // Formülün sonucunu yaz (metin/sayı/tarih vs.)
//                CellValue cv = eval.evaluate(src);
//                if (cv == null) {
//                    dst.setBlank();
//                } else {
//                    switch (cv.getCellType()) {
//                        case STRING:  dst.setCellValue(cv.getStringValue()); break;
//                        case NUMERIC: dst.setCellValue(cv.getNumberValue()); break;
//                        case BOOLEAN: dst.setCellValue(cv.getBooleanValue()); break;
//                        default:      dst.setBlank();
//                    }
//                }
//                break;
//            case BLANK:
//            case ERROR:
//            default:
//                // Güvenli yaklaşım: formatlanmış metin yaz
//                String txt = fmt.formatCellValue(src, eval);
//                if (txt == null) txt = "";
//                dst.setCellValue(txt);
//                break;
//        }
//    }
//
//    private static int guessMaxColumn(Sheet sh) {
//        int max = 0;
//        for (Row r : sh) {
//            if (r != null && r.getLastCellNum() > max) {
//                max = r.getLastCellNum();
//            }
//        }
//        return Math.max(0, max - 1);
//    }
//
//    // Küçük bir main örneği:
////    public static void main(String[] args) throws Exception {
////        String desktop = System.getProperty("user.home") + File.separator + "Desktop";
////        String input  = desktop + File.separator + "excelFile" + File.separator + "kaynak.xlsx"; // GİRİŞ EXCEL
////        String output = desktop + File.separator + "excelFile" + File.separator + "benim_sonuc.xlsx"; // ÇIKIŞ EXCEL (senin verdiğin ad)
////
////        Options opt = new Options();
////        opt.keyColumnIndex = 0;      // İlk sütun
////        opt.hasHeader = true;        // İlk satır başlık ise true
////        opt.trimKey = true;
////        opt.caseInsensitive = false; // a/A fark etmesin istiyorsan true
////        opt.skipEmptyKeys = false;   // Anahtar boşsa atla istiyorsan true
////        opt.keepFirst = true;        // İlkini tut (true). Sonuncuyu tutmak istersen false.
////
////        dedupe(input, output, opt);
////        System.out.println("Bitti: " + output);
//
////    }
//}
