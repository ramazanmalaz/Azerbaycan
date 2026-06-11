package com.sites.step_def.ExcelTool;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.SimpleDateFormat;
import java.util.*;

/**
 * Excel VLOOKUP benzeri eşleşme/güncelleme sınıfı.
 */
// ... imports and class declarations remain the same ...

public class ExcelDuseyAraSilmeden {

    public enum ColumnType {
        STRING, DOUBLE, INT
    }

    public static void mergeExcel(
            String sourceFile,
            String refFile,
            String sourceKeyCol,
            String refKeyCol,
            Map<String, String> columnMap,
            Map<String, ColumnType> columnTypes,
            Set<String> zeroFillRefColumnsIfNoMatch
    ) throws Exception {

        // === Güvenlik kontrolü: Anahtar sütunlar güncellenemez ===
        if (columnMap.containsKey(sourceKeyCol) || columnMap.containsValue(refKeyCol)) {
            throw new IllegalArgumentException("Eşleştirme yapılan sütunlar (sourceKeyCol/refKeyCol) columnMap içinde olmamalı!");
        }

        // === 1. Kaynak Excel verisini Map olarak oku ===
        Map<String, Map<String, String>> sourceData = new HashMap<>();
        try (FileInputStream fis = new FileInputStream(sourceFile);
             Workbook workbook = new XSSFWorkbook(fis)) {

            Sheet sheet = workbook.getSheetAt(0);
            Row headerRow = sheet.getRow(0);
            Map<String, Integer> colIndex = getColumnIndexMap(headerRow);

            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null) continue;

                Cell keyCell = row.getCell(colIndex.get(sourceKeyCol));
                if (keyCell == null) continue;

                // Sadece eşleştirme için sıfır sil
                String key = safeCellToString(keyCell).replaceFirst("^0+(?!$)", "");
                if (key.isEmpty()) continue;

                Map<String, String> values = new HashMap<>();
                for (String srcCol : columnMap.keySet()) {
                    String actualSrcCol = srcCol.endsWith(" COPY") ? srcCol.replace(" COPY", "") : srcCol;
                    Integer idx = colIndex.get(actualSrcCol);
                    if (idx != null) {
                        Cell c = row.getCell(idx);
                        values.put(srcCol, safeCellToString(c));
                    }
                }

                sourceData.put(key, values);
            }
        }

        // === 2. Referans Excel üzerinde güncelleme yap ===
        try (FileInputStream fis = new FileInputStream(refFile);
             Workbook workbook = new XSSFWorkbook(fis)) {

            Sheet sheet = workbook.getSheetAt(0);
            Row headerRow = sheet.getRow(0);
            Map<String, Integer> colIndex = getColumnIndexMap(headerRow);
            int refKeyIdx = colIndex.get(refKeyCol);

            // Stilleri oluştur
            DataFormat dataFormat = workbook.createDataFormat();

            CellStyle styleDouble = workbook.createCellStyle();
            styleDouble.setDataFormat(dataFormat.getFormat("0.00"));

            CellStyle styleInt = workbook.createCellStyle();
            styleInt.setDataFormat(dataFormat.getFormat("0"));

            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null) continue;

                Cell keyCell = row.getCell(refKeyIdx);
                if (keyCell == null) continue;

                // Sadece eşleştirme için sıfır sil
                String key = safeCellToString(keyCell).replaceFirst("^0+(?!$)", "");
                if (key.isEmpty()) continue;

                Map<String, String> values = sourceData.get(key);
                if (values == null){
                    // Bu satır için, senin belirlediğin referans sütunlara 0 yaz
                    for (String refCol : zeroFillRefColumnsIfNoMatch) {
                        Integer idx = colIndex.get(refCol);
                        if (idx == null) continue; // referans Excel’de yoksa atla

                        ColumnType type = columnTypes.getOrDefault(refCol, ColumnType.STRING);

                        if (type == ColumnType.DOUBLE || type == ColumnType.INT) {
                            writeCell(row, idx, "0", type, styleInt, styleDouble);
                        }
                    }
                    // Bu satır için normal işlemi (kaynak değerleri yazma) yapmıyoruz
                    continue;
                };

                for (Map.Entry<String, String> entry : columnMap.entrySet()) {
                    String srcCol = entry.getKey();
                    String refCol = entry.getValue();
                    Integer idx = colIndex.get(refCol);
                    if (idx == null) continue;

                    String rawVal = values.getOrDefault(srcCol, "");
                    ColumnType type = columnTypes.getOrDefault(refCol, ColumnType.STRING);

                    writeCell(row, idx, rawVal, type, styleInt, styleDouble);
                }
            }

            // === 3. Yeni dosyaya kaydet ===
            Path refPath = Paths.get(refFile);
            String baseName = refPath.getFileName().toString().replaceFirst("[.][^.]+$", "");
            String ext = refPath.toString().substring(refPath.toString().lastIndexOf('.'));

            String timestamp = new SimpleDateFormat("ddMMyyyy_HHmm", new Locale("tr", "TR")).format(new Date());

//          String timestamp = new SimpleDateFormat("HHmmddMMyy", new Locale("tr", "TR")).format(new Date());
            String newFileName = baseName + "_" + timestamp + ext;
            Path newPath = refPath.getParent().resolve(newFileName);

            try (FileOutputStream fos = new FileOutputStream(newPath.toFile())) {
                workbook.write(fos);
            }

            System.err.println("✅ Yeni dosya oluşturuldu: " + newPath);
        }
    }

    private static Map<String, Integer> getColumnIndexMap(Row headerRow) {
        Map<String, Integer> map = new HashMap<>();
        for (Cell cell : headerRow) {
            map.put(cell.toString().trim(), cell.getColumnIndex());
        }
        return map;
    }

    private static String safeCellToString(Cell cell) {
        if (cell == null) return "";
        switch (cell.getCellType()) {
            case STRING:
                return cell.getStringCellValue().trim();
            case NUMERIC:
                double num = cell.getNumericCellValue();
                if (num == (long) num) {
                    return String.valueOf((long) num);
                } else {
                    return String.valueOf(num);
                }
            case BOOLEAN:
                return String.valueOf(cell.getBooleanCellValue());
            default:
                return "";
        }
    }

    private static void writeCell(Row row, int colIdx, String rawVal, ColumnType type, CellStyle styleInt, CellStyle styleDouble) {
        Cell cell = row.getCell(colIdx);
        if (cell == null) {
            cell = row.createCell(colIdx);
        }

        try {
            switch (type) {
                case STRING:
                    cell.setCellValue(rawVal == null ? "" : rawVal);
                    break;

                case DOUBLE:
                    if (rawVal == null || rawVal.isBlank()) {
                        cell.setBlank();
                    } else {
                        BigDecimal bd = new BigDecimal(rawVal.replace(",", "."));
                        bd = bd.setScale(2, RoundingMode.HALF_UP);
                        cell.setCellValue(bd.doubleValue());
                        cell.setCellStyle(styleDouble);
                    }
                    break;

                case INT:
                    if (rawVal == null || rawVal.isBlank()) {
                        cell.setBlank();
                    } else {
                        int intVal = (int) Double.parseDouble(rawVal.replace(",", "."));
                        cell.setCellValue(intVal);
                        cell.setCellStyle(styleInt);
                    }
                    break;
            }
        } catch (Exception e) {
            cell.setCellValue(rawVal == null ? "" : rawVal);
        }
    }

    public static void main(String[] args) throws Exception {
        String sourceFile = "C:\\Users\\Yns\\Desktop\\LatestStockList\\EnDusukFiyatlar_TamListe.xlsx";
        String refFile = "C:\\Users\\Yns\\Desktop\\LatestStockList\\Trendyol\\Trendyol_Referans.xlsx";

        String sourceKeyCol = "Stock Code";
        String refKeyCol = "Barkod";

        Map<String, String> columnMap = new HashMap<>();
        columnMap.put("Buying Price", "Trendyol'da Satılacak Fiyat (KDV Dahil)");
        columnMap.put("Buying Price COPY", "Piyasa Satış Fiyatı (KDV Dahil)");
        columnMap.put("Stock Amount", "Ürün Stok Adedi");

        Map<String, ColumnType> columnTypes = new HashMap<>();
        columnTypes.put("Trendyol'da Satılacak Fiyat (KDV Dahil)", ColumnType.DOUBLE);
        columnTypes.put("Piyasa Satış Fiyatı (KDV Dahil)", ColumnType.DOUBLE);
        columnTypes.put("Ürün Stok Adedi", ColumnType.INT);

//        mergeExcel(sourceFile, refFile, sourceKeyCol, refKeyCol, columnMap, columnTypes);
    }
}
