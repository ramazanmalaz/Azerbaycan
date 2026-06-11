//package com.sites.step_def.TeknookXml;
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
// * KadiogluFull20251022_0402.xlsx içindeki Products sheet'ini okuyup
// * Barkod -> Product map'i oluşturan sınıf.
// *
// * Ana Excel'de Kadioglu satırları için eşleşme:
// *   master.Stock Code == Kadioglu.Barkod
// */
//public class KadiogluProductSource {
//
//    private final Map<String, Product> productsByMasterStockCode = new HashMap<>();
//
//    public KadiogluProductSource(Path kadiogluExcelPath) throws Exception {
//        load(kadiogluExcelPath);
//    }
//
//    /**
//     * Master Excel'deki Stock Code değerine göre ürün getirir.
//     * (Stock Code = Barkod)
//     */
//    public Product findByStockCode(String stockCode) {
//        return productsByMasterStockCode.get(stockCode);
//    }
//
//    private void load(Path excelPath) throws Exception {
//        try (InputStream is = Files.newInputStream(excelPath);
//             Workbook workbook = new XSSFWorkbook(is)) {
//
//            Sheet sheet = workbook.getSheet("Products");
//            if (sheet == null) {
//                throw new IllegalStateException("Kadioglu Excelinde 'Products' sheet'i yok.");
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
//                // Barkod master Stock Code ile birebir eşleşiyor.
//                String barcode = ExcelUtils.getCellString(row, colIndex, "Barkod", formatter);
//                if (barcode == null || barcode.isEmpty()) continue;
//
//                Product p = new Product();
//                p.barcode      = barcode;
//                p.stockCode    = ExcelUtils.getCellString(row, colIndex, "UrunKodu", formatter);
//                p.label        = ExcelUtils.getCellString(row, colIndex, "UrunAciklama", formatter);
//                p.status       = ExcelUtils.getCellString(row, colIndex, "Durum", formatter);
//                p.brand        = ExcelUtils.getCellString(row, colIndex, "Marka", formatter);
//                p.brandId      = null; // bu excelde yok
//                p.mainCategory = ExcelUtils.getCellString(row, colIndex, "AnaKategori", formatter);
//                p.category     = ExcelUtils.getCellString(row, colIndex, "AraKategori", formatter);
//                p.subCategory  = ExcelUtils.getCellString(row, colIndex, "AltKategori", formatter);
//                p.buyingPrice  = null; // istersen Fiyat'tan türetebilirsin
//                p.price1       = ExcelUtils.getCellString(row, colIndex, "Fiyat", formatter);
//                p.tax          = ExcelUtils.getCellString(row, colIndex, "KDV", formatter);
//                p.currencyAbbr = ExcelUtils.getCellString(row, colIndex, "DovizTuru", formatter);
//                p.stockAmount  = ExcelUtils.getCellString(row, colIndex, "Stok", formatter);
//                p.stockType    = ExcelUtils.getCellString(row, colIndex, "Birim", formatter);
//                p.warranty     = null; // bu excelde yok
//                p.picture1Path = ExcelUtils.getCellString(row, colIndex, "GorselKucuk", formatter);
//                p.picture2Path = ExcelUtils.getCellString(row, colIndex, "GorselBuyuk", formatter);
//                p.picture3Path = ExcelUtils.getCellString(row, colIndex, "GorselKucuk2", formatter);
//                p.picture4Path = ExcelUtils.getCellString(row, colIndex, "GorselBuyuk2", formatter);
//                p.dm3          = null; // Kadioglu'da yok
//
//                // details: birden fazla kolonun birleşimi
//                p.details      = buildDetails(row, colIndex, formatter);
//
//                productsByMasterStockCode.put(barcode, p);
//            }
//        }
//    }
//
//    private String buildDetails(Row row,
//                                Map<String, Integer> colIndex,
//                                DataFormatter formatter) {
//
//        List<String> parts = new ArrayList<>();
//        for (String colName : Arrays.asList("UrunAciklama2", "UrunAciklama3", "UrunAciklama4",
//                "UrunDetaylariGenel", "UrunDetaylari")) {
//            String val = ExcelUtils.getCellString(row, colIndex, colName, formatter);
//            if (val != null && !val.isEmpty()) {
//                parts.add(val);
//            }
//        }
//        return parts.isEmpty() ? null : String.join("<br/>", parts);
//    }
//}
