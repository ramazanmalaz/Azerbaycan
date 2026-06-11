//package com.sites.step_def.TeknookXml;
//
//import org.apache.poi.ss.usermodel.*;
//import org.apache.poi.xssf.usermodel.XSSFWorkbook;
//
//import java.io.InputStream;
//import java.nio.file.Files;
//import java.nio.file.Path;
//import java.util.ArrayList;
//import java.util.List;
//import java.util.Map;
//
///**
// * EnDusukFiyatlar_TamListe (1).xlsx dosyasını okuyup
// * her satır için doğru kaynaktan (Kadioglu / Oksit) Product bulan sınıf.
// */
//public class MasterListProcessor {
//
//    private final KadiogluProductSource kadiogluSource;
//    private final OksitProductSource oksitSource;
//
//    public MasterListProcessor(KadiogluProductSource kadiogluSource,
//                               OksitProductSource oksitSource) {
//        this.kadiogluSource = kadiogluSource;
//        this.oksitSource = oksitSource;
//    }
//
//    /**
//     * Master excel'i okuyup, kaynaklarına göre Product listesini döner.
//     */
//    public List<Product> buildProductList(Path masterExcelPath) throws Exception {
//        List<Product> result = new ArrayList<>();
//
//        try (InputStream is = Files.newInputStream(masterExcelPath);
//             Workbook workbook = new XSSFWorkbook(is)) {
//
//            Sheet sheet = workbook.getSheetAt(0); // tek sheet varsayıyoruz
//            Row headerRow = sheet.getRow(0);
//            Map<String, Integer> colIndex = ExcelUtils.buildColumnIndexMap(headerRow);
//            DataFormatter formatter = new DataFormatter();
//
//            for (int rowIndex = 1; rowIndex <= sheet.getLastRowNum(); rowIndex++) {
//                Row row = sheet.getRow(rowIndex);
//                if (row == null) continue;
//
//                String stockCode = ExcelUtils.getCellString(row, colIndex, "Stock Code", formatter);
//                if (stockCode == null || stockCode.isEmpty()) continue;
//
//                String sourceFile = ExcelUtils.getCellString(row, colIndex, "Source File", formatter);
//                if (sourceFile == null || sourceFile.isEmpty()) continue;
//
//                Product p = null;
//
//                if (sourceFile.startsWith("Kadioglu")) {
//                    // Bu satır Kadioglu kaynağından
//                    p = kadiogluSource.findByStockCode(stockCode);
//                } else if (sourceFile.startsWith("Oksit")) {
//                    // Bu satır Oksit kaynağından
//                    p = oksitSource.findByStockCode(stockCode);
//                }
//
//                // İlgili kaynakta ürün bulunamamış olabilir; o zaman loglayıp geçiyoruz
//                if (p != null) {
//                    result.add(p);
//                } else {
//                    System.err.println("Uyarı: Stock Code '" + stockCode
//                            + "' için kaynak '" + sourceFile + "' içinde ürün bulunamadı.");
//                }
//            }
//        }
//
//        return result;
//    }
//}
