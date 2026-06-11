package com.sites.step_def.TeknookXml;


import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

/**
 * Excel ile ilgili tekrarlayan işleri toplayan yardımcı sınıf:
 *  - Workbook açma
 *  - Header satırından index map'i çıkarma
 *  - Hücreyi güvenli biçimde String'e çevirme
 *  - Stok kodu / barkod normalize etme
 *  - Header'ı case-insensitive ve "contains" mantığı ile bulma
 */
public final class ExcelUtils {

    private static final DataFormatter DATA_FORMATTER = new DataFormatter(Locale.US);

    private ExcelUtils() {
    }

    /**
     * Verilen path'ten sadece-okunur Workbook açar.
     */
    public static Workbook openWorkbook(Path path) throws IOException {
        InputStream is = Files.newInputStream(path);
        return new XSSFWorkbook(is);
    }

    /**
     * Header satırından "tam header metni -> index" map'i üretir.
     * Örn: "Stock Code" -> 1, "Source File" -> 5
     */
    public static Map<String, Integer> buildColumnIndexMap(Row headerRow) {
        Map<String, Integer> map = new LinkedHashMap<>();
        for (Cell cell : headerRow) {
            String name = getCellString(cell);
            if (name != null && !name.isBlank()) {
                map.put(name.trim(), cell.getColumnIndex());
            }
        }
        return map;
    }

    /**
     * Header isimlerini "küçük harf, trim" formuna normalleştirip,
     * içinde belirli bir pattern geçen ilk kolonu bulur.
     *
     * Örn:
     *   findColumnIndex(cols, "stock code", "stok kodu", "barcode")
     */
    public static Integer findColumnIndex(Map<String, Integer> cols, String... candidates) {
        if (cols == null || cols.isEmpty()) return null;
        if (candidates == null) return null;

        // Header'ları normalize et (lowercase)
        Map<String, Integer> normalized = new LinkedHashMap<>();
        for (Map.Entry<String, Integer> e : cols.entrySet()) {
            String key = e.getKey();
            String norm = key == null ? "" : key.trim().toLowerCase(Locale.ROOT);
            normalized.put(norm, e.getValue());
        }

        for (String candidate : candidates) {
            if (candidate == null) continue;
            String candNorm = candidate.trim().toLowerCase(Locale.ROOT);
            // önce tam eşleşme
            for (Map.Entry<String, Integer> e : normalized.entrySet()) {
                if (e.getKey().equals(candNorm)) {
                    return e.getValue();
                }
            }
            // sonra "contains"
            for (Map.Entry<String, Integer> e : normalized.entrySet()) {
                if (e.getKey().contains(candNorm)) {
                    return e.getValue();
                }
            }
        }

        return null;
    }

    /**
     * Hücre değerini güvenli şekilde String'e çevirir.
     *
     * Önemli:
     *  - Sayısal hücreleri BigDecimal + toPlainString ile çeviriyoruz
     *    (8.68171E+12 -> 8681710000000)
     *  - Boolean/Date/text için DataFormatter kullanıyoruz.
     */
    public static String getCellString(Cell cell) {
        if (cell == null) return null;

        CellType type = cell.getCellType();
        if (type == CellType.FORMULA) {
            type = cell.getCachedFormulaResultType();
        }

        if (type == CellType.NUMERIC) {
            BigDecimal bd = BigDecimal.valueOf(cell.getNumericCellValue());
            return bd.toPlainString();
        }

        if (type == CellType.BOOLEAN) {
            return Boolean.toString(cell.getBooleanCellValue());
        }

        String value = DATA_FORMATTER.formatCellValue(cell);
        return (value != null && !value.isBlank()) ? value.trim() : null;
    }

    /**
     * Kolon map'i içinden isme göre hücreyi okur.
     */
    public static String getCellString(Row row,
                                       Map<String, Integer> colIndexMap,
                                       String columnName) {

        if (colIndexMap == null || columnName == null) return null;

        // Önce exact key
        Integer idx = colIndexMap.get(columnName);
        if (idx == null) {
            // header ismi birebir uymuyorsa, findColumnIndex ile arayalım
            idx = findColumnIndex(colIndexMap, columnName);
        }
        if (idx == null) return null;

        Cell cell = row.getCell(idx);
        return getCellString(cell);
    }

    /**
     * Master Excel'deki "Stock Code" gibi alanları normalize eder:
     *  - null / boş ise null döner
     *  - trim
     *  - başındaki tek tırnakı atar
     *  - başındaki '.' + rakam ise noktayı atar
     *  - sondaki ".0" varsa atar ("123.0" -> "123")
     */
    public static String normalizeMainStockCode(String raw) {
        if (raw == null) return null;
        String s = raw.trim();
        if (s.isEmpty()) return null;

        if (s.startsWith("'")) {
            s = s.substring(1);
        }
        if (s.startsWith(".") && s.length() > 1 && Character.isDigit(s.charAt(1))) {
            s = s.substring(1);
        }
        if (s.endsWith(".0")) {
            s = s.substring(0, s.length() - 2);
        }
        return s;
    }

    /**
     * Leading zeros (başındaki 0'ları) kaldırır:
     *  "00664" -> "664", "0000" -> "0"
     *
     * Özellikle Oksit tarafında:
     *   master.StockCode = "00664"   -> "664"
     *   oksit.barcode    = "664"
     */
    public static String removeLeadingZeros(String raw) {
        if (raw == null) return null;
        String s = raw.trim();
        if (s.isEmpty()) return s;

        int i = 0;
        while (i < s.length() && s.charAt(i) == '0') {
            i++;
        }
        String noZeros = s.substring(i);
        return noZeros.isEmpty() ? "0" : noZeros;
    }
}
