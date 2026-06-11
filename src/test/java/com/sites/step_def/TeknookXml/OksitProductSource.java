//package com.sites.step_def.TeknookXml;
//
//
//
//import org.apache.poi.ss.usermodel.*;
//import org.apache.poi.xssf.usermodel.XSSFWorkbook;
//
//import java.io.InputStream;
//import java.nio.file.Files;
//import java.nio.file.Path;
//import java.util.*;
//
///**
// * OksidFull20251022_0402 (1).xlsx içindeki products sheet'ini okuyup
// * MASTER Stock Code -> Product map'i oluşturan sınıf.
// *
// * Kural:
// *   master.StockCode = Oksit.barcode değerinin sola 0 ile 13 haneye pad edilmiş hali
// *   Örn: barcode = "210254065" -> masterKey = "0000210254065"
// */
//public class OksitProductSource {
//
//    private final Map<String, Product> productsByMasterStockCode = new HashMap<>();
//
//    public OksitProductSource(Path oksitExcelPath) throws Exception {
//        load(oksitExcelPath);
//    }
//
//    public Product findByStockCode(String stockCode) {
//        return productsByMasterStockCode.get(stockCode);
//    }
//
//    private void load(Path excelPath) throws Exception {
//
//        try (InputStream is = Files.newInputStream(excelPath);
//             Workbook workbook = new XSSFWorkbook(is)) {
//
//            Sheet sheet = workbook.getSheet("products");
//            if (sheet == null) {
//                throw new IllegalStateException("Oksit Excelinde 'products' sheet'i yok.");
//            }
//
//            Row headerRow = sheet.getRow(0);
//            Map<String, Integer> colIndex = ExcelUtils.buildColumnIndexMap(headerRow);
//            DataFormatter formatter = new DataFormatter(Locale.US);
//
//            for (int rowIndex = 1; rowIndex <= sheet.getLastRowNum(); rowIndex++) {
//                Row row = sheet.getRow(rowIndex);
//                if (row == null) continue;
//
//                String barcode = ExcelUtils.getCellString(row, colIndex, "barcode", formatter);
//                if (barcode == null || barcode.isEmpty()) continue;
//
//                // Master Excel'deki Stock Code, barkodun 13 haneye pad edilmiş hali:
//                // "210254065" -> "0000210254065"
//                String masterKey = ExcelUtils.leftPadToLength(barcode, 13);
//
//                Product p = new Product();
//                p.stockCode    = ExcelUtils.getCellString(row, colIndex, "stockCode", formatter);
//                p.label        = ExcelUtils.getCellString(row, colIndex, "label", formatter);
//                p.status       = ExcelUtils.getCellString(row, colIndex, "status", formatter);
//                p.brand        = ExcelUtils.getCellString(row, colIndex, "brand", formatter);
//                p.brandId      = ExcelUtils.getCellString(row, colIndex, "brandId", formatter);
//                p.barcode      = barcode;
//                p.mainCategory = ExcelUtils.getCellString(row, colIndex, "mainCategory", formatter);
//                p.category     = ExcelUtils.getCellString(row, colIndex, "category", formatter);
//                p.subCategory  = ExcelUtils.getCellString(row, colIndex, "subCategory", formatter);
//                p.buyingPrice  = ExcelUtils.getCellString(row, colIndex, "buyingPrice", formatter);
//                p.price1       = ExcelUtils.getCellString(row, colIndex, "price1", formatter);
//                p.tax          = ExcelUtils.getCellString(row, colIndex, "tax", formatter);
//                p.currencyAbbr = ExcelUtils.getCellString(row, colIndex, "currencyAbbr", formatter);
//                p.stockAmount  = ExcelUtils.getCellString(row, colIndex, "stockAmount", formatter);
//                p.stockType    = ExcelUtils.getCellString(row, colIndex, "stockType", formatter);
//                p.warranty     = ExcelUtils.getCellString(row, colIndex, "warranty", formatter);
//                p.picture1Path = ExcelUtils.getCellString(row, colIndex, "picture1Path", formatter);
//                p.picture2Path = ExcelUtils.getCellString(row, colIndex, "picture2Path", formatter);
//                p.picture3Path = ExcelUtils.getCellString(row, colIndex, "picture3Path", formatter);
//                p.picture4Path = ExcelUtils.getCellString(row, colIndex, "picture4Path", formatter);
//                p.dm3          = ExcelUtils.getCellString(row, colIndex, "dm3", formatter);
//                p.details      = ExcelUtils.getCellString(row, colIndex, "details", formatter);
//
//                productsByMasterStockCode.put(masterKey, p);
//            }
//        }
//    }
//}
