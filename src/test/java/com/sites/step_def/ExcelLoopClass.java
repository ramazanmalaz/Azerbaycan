//package com.sites.step_def;
//import org.apache.poi.ss.usermodel.*;
//import org.apache.poi.openxml4j.exceptions.InvalidFormatException;
//
//import java.io.IOException;
//import java.io.InputStream;
//import java.nio.file.Files;
//import java.nio.file.Path;
//import java.util.Locale;
//public class ExcelLoopClass {
//    public static final DataFormatter FORMATTER = new DataFormatter();
//
//    private ExcelLoopClass() {}
//
//    @FunctionalInterface
//    public interface LoopStarterSilent {
//        /**
//         * @param sheet                 ilk sheet (açık)
//         * @param evaluator             formula evaluator
//         * @param columnIndex           hedef sütun index (0-based)
//         * @param headerRowOneBased     header satırı (Excel 1-based)
//         * @param startRowOneBased      başlangıç (Excel 1-based, zaten clamp edilmiş)
//         * @param lastRowOneBased       son veri satırı (Excel 1-based) veya headerRowOneBased if no data
//         * @param dataRowCount          header altındaki dolu hücre sayısı (non-empty)
//         */
//        void start(Sheet sheet, FormulaEvaluator evaluator, int columnIndex,
//                   int headerRowOneBased, int startRowOneBased, int lastRowOneBased, int dataRowCount) throws Exception;
//    }
//
//    /**
//     * Sessiz starter. Caller hiçbir dönüş/exception kontrolü yapmaz.
//     *
//     * Behavior:
//     * - header bulunamaz veya dosya açılamazsa sessizce geri döner (hiçbir çıktı yok).
//     * - startRowOneBased minimum header altındaki ilk veri satırı olacak şekilde clamp edilir.
//     * - dataRowCount = header altındaki dolu hücre sayısı.
//     * - Caller'a start(...) çağrılır; caller döngüsünü bu bilgilerle kendi istediği gibi yazar.
//     */
//    public static void openAndRunLoopSilent(String excelPath, String columnHeader, int startRowOneBased, LoopStarterSilent starter) {
//        if (excelPath == null || columnHeader == null || starter == null) return;
//
//        try (InputStream is = Files.newInputStream(Path.of(excelPath));
//             Workbook wb = WorkbookFactory.create(is)) {
//
//            Sheet sheet = wb.getSheetAt(0);
//            if (sheet == null) return;
//
//            HeadCol head = findHeaderAndColumn(sheet, columnHeader);
//            if (head == null) return;
//
//            int headerZero = head.headerRowIndex;
//            int columnIndex = head.columnIndex;
//            int firstDataZero = headerZero + 1; // 0-based
//            int firstDataOneBased = firstDataZero + 1;
//            int headerRowOneBased = headerZero + 1;
//
//            FormulaEvaluator evaluator = wb.getCreationHelper().createFormulaEvaluator();
//            int lastDataZero = findLastRowWithData(sheet, columnIndex, firstDataZero, evaluator);
//            int lastRowOneBased = (lastDataZero == -1) ? headerRowOneBased : (lastDataZero + 1);
//
//            int dataRowCount = countNonEmptyRows(sheet, columnIndex, firstDataZero, evaluator);
//
//            // clamp başlangıç: en az ilk veri satırı olmalı (header altındaki ilk satır)
//            int startClamped = Math.max(startRowOneBased, firstDataOneBased);
//
//            // Çağır
//            starter.start(sheet, evaluator, columnIndex, headerRowOneBased, startClamped, lastRowOneBased, dataRowCount);
//
//        } catch (InvalidFormatException | IOException e) {
//            // SESSİZ: hata yutuluyor (kullanıcı istemedikçe çıktı yok)
//        } catch (Exception e) {
//            // starter içinden gelen exception'lar da sessiz yutulur
//        }
//    }
//
//    // --- yardımcılar ---
//    private static final class HeadCol {
//        final int headerRowIndex;
//        final int columnIndex;
//        HeadCol(int r, int c) { headerRowIndex = r; columnIndex = c; }
//    }
//
//    private static HeadCol findHeaderAndColumn(Sheet sheet, String columnName) {
//        String normTarget = normalize(columnName);
//        int first = sheet.getFirstRowNum();
//        int last = sheet.getLastRowNum();
//        int scanTo = Math.min(last, first + 50);
//        for (int r = first; r <= scanTo; r++) {
//            Row row = sheet.getRow(r);
//            if (row == null) continue;
//            int lastCell = Math.max(0, row.getLastCellNum());
//            for (int c = 0; c < lastCell; c++) {
//                Cell cell = row.getCell(c);
//                String text = cell == null ? "" : FORMATTER.formatCellValue(cell);
//                if (text != null && !text.isBlank()) {
//                    String normCell = normalize(text);
//                    if (normCell.contains(normTarget) || normTarget.contains(normCell)) {
//                        return new HeadCol(r, c);
//                    }
//                }
//            }
//        }
//        return null;
//    }
//
//    private static int findLastRowWithData(Sheet sheet, int columnIndex, int startRowZeroBased, FormulaEvaluator evaluator) {
//        int lastFound = -1;
//        int maxRow = sheet.getLastRowNum();
//        for (int r = startRowZeroBased; r <= maxRow; r++) {
//            Row row = sheet.getRow(r);
//            if (row == null) continue;
//            Cell cell = row.getCell(columnIndex);
//            String v = FORMATTER.formatCellValue(cell, evaluator);
//            if (v != null && !v.trim().isEmpty()) lastFound = r;
//        }
//        return lastFound;
//    }
//
//    private static int countNonEmptyRows(Sheet sheet, int columnIndex, int startRowZeroBased, FormulaEvaluator evaluator) {
//        int count = 0;
//        int maxRow = sheet.getLastRowNum();
//        for (int r = startRowZeroBased; r <= maxRow; r++) {
//            Row row = sheet.getRow(r);
//            if (row == null) continue;
//            Cell cell = row.getCell(columnIndex);
//            String v = FORMATTER.formatCellValue(cell, evaluator);
//            if (v != null && !v.trim().isEmpty()) count++;
//        }
//        return count;
//    }
//
//    private static String normalize(String s) {
//        if (s == null) return "";
//        String t = s.trim().toLowerCase(Locale.ROOT);
//        return t.replaceAll("[:\\-]+", " ").replaceAll("\\s+", " ");
//    }
//}