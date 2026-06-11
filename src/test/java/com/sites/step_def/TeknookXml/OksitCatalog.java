package com.sites.step_def.TeknookXml;


import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;

import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

/**
 * Oksit Excel'ini okuyup, barcode -> Product map'i oluşturan sınıf.
 *
 * Eşleşme mantığı:
 *   master.StockCode normalizeMainStockCode() ile normalize edilir.
 *   Sonra:
 *     1) direkt map.get(stockCode)
 *     2) leading zeros kırpılmış haliyle map.get(removeLeadingZeros(stockCode))
 *
 * Böylece:
 *   master: "00664" -> "00664" ve "664" denenir
 *   oksit:  barcode = "664"    -> eşleşme çalışır
 */
public class OksitCatalog {

    private final Map<String, Product> productsByBarcodeKey = new HashMap<>();

    public OksitCatalog(Path excelPath) throws Exception {
        load(excelPath);
    }

    /**
     * Master tarafındaki Stock Code'a göre Product döner.
     */
    public Product findByMainStockCode(String mainStockCode) {
        if (mainStockCode == null) return null;

        // 1) direkt
        Product p = productsByBarcodeKey.get(mainStockCode);
        if (p != null) return p;

        // 2) leading zeros kırpılmış hali
        String noZeros = ExcelUtils.removeLeadingZeros(mainStockCode);
        if (!noZeros.equals(mainStockCode)) {
            p = productsByBarcodeKey.get(noZeros);
            if (p != null) return p;
        }

        return null;
    }

    private void load(Path excelPath) throws Exception {
        try (Workbook workbook = ExcelUtils.openWorkbook(excelPath)) {
            // Çoğu Oksit dosyasında sheet adı "products" ama garanti olsun diye:
            Sheet sheet = workbook.getSheet("products");
            if (sheet == null) {
                sheet = workbook.getSheetAt(0); // fallback: ilk sheet
            }
            if (sheet == null) {
                throw new IllegalStateException("Oksit Excel'de sheet bulunamadı.");
            }

            Row headerRow = sheet.getRow(0);
            if (headerRow == null) {
                throw new IllegalStateException("Oksit sheet'inde header satırı yok.");
            }

            Map<String, Integer> cols = ExcelUtils.buildColumnIndexMap(headerRow);

            int idxBarcode      = ExcelUtils.findColumnIndex(cols, "barcode", "barkod");
            int idxStockCode    = ExcelUtils.findColumnIndex(cols, "stockcode", "stok kodu");
            int idxLabel        = ExcelUtils.findColumnIndex(cols, "label", "ürün adı", "urunaciklama");
            int idxStatus       = ExcelUtils.findColumnIndex(cols, "status", "durum");
            int idxBrand        = ExcelUtils.findColumnIndex(cols, "brand", "marka");
            int idxBrandId      = ExcelUtils.findColumnIndex(cols, "brandid");
            int idxMainCategory = ExcelUtils.findColumnIndex(cols, "maincategory", "ana kategori");
            int idxCategory     = ExcelUtils.findColumnIndex(cols, "category", "kategori");
            int idxSubCategory  = ExcelUtils.findColumnIndex(cols, "subcategory", "alt kategori");
            int idxBuyingPrice  = ExcelUtils.findColumnIndex(cols, "buyingprice");
            int idxPrice1       = ExcelUtils.findColumnIndex(cols, "price1", "fiyat");
            int idxTax          = ExcelUtils.findColumnIndex(cols, "tax", "kdv");
            int idxCurrency     = ExcelUtils.findColumnIndex(cols, "currencyabbr", "döviz", "doviz");
            int idxStockAmount  = ExcelUtils.findColumnIndex(cols, "stockamount", "stok");
            int idxStockType    = ExcelUtils.findColumnIndex(cols, "stocktype", "birim");
            int idxWarranty     = ExcelUtils.findColumnIndex(cols, "warranty", "garanti");
            int idxPic1         = ExcelUtils.findColumnIndex(cols, "picture1path", "resim1");
            int idxPic2         = ExcelUtils.findColumnIndex(cols, "picture2path", "resim2");
            int idxPic3         = ExcelUtils.findColumnIndex(cols, "picture3path", "resim3");
            int idxPic4         = ExcelUtils.findColumnIndex(cols, "picture4path", "resim4");
            int idxDm3          = ExcelUtils.findColumnIndex(cols, "dm3");
            int idxDetails      = ExcelUtils.findColumnIndex(cols, "details", "açıklama");

            int lastRow = sheet.getLastRowNum();
            for (int i = 1; i <= lastRow; i++) {
                Row row = sheet.getRow(i);
                if (row == null) continue;

                String barcode = ExcelUtils.getCellString(row.getCell(idxBarcode));
                if (barcode == null || barcode.isBlank()) continue;
                barcode = barcode.trim();

                Product p = new Product();
                p.barcode      = barcode;
                p.stockCode    = ExcelUtils.getCellString(row.getCell(idxStockCode));
                p.label        = ExcelUtils.getCellString(row.getCell(idxLabel));
                p.status       = ExcelUtils.getCellString(row.getCell(idxStatus));
                p.brand        = ExcelUtils.getCellString(row.getCell(idxBrand));
                p.brandId      = ExcelUtils.getCellString(row.getCell(idxBrandId));
                p.mainCategory = ExcelUtils.getCellString(row.getCell(idxMainCategory));
                p.category     = ExcelUtils.getCellString(row.getCell(idxCategory));
                p.subCategory  = ExcelUtils.getCellString(row.getCell(idxSubCategory));
                p.buyingPrice  = ExcelUtils.getCellString(row.getCell(idxBuyingPrice));
                p.price1       = ExcelUtils.getCellString(row.getCell(idxPrice1));
                p.tax          = ExcelUtils.getCellString(row.getCell(idxTax));
                p.currencyAbbr = ExcelUtils.getCellString(row.getCell(idxCurrency));
                p.stockAmount  = ExcelUtils.getCellString(row.getCell(idxStockAmount));
                p.stockType    = ExcelUtils.getCellString(row.getCell(idxStockType));
                p.warranty     = ExcelUtils.getCellString(row.getCell(idxWarranty));
                p.picture1Path = ExcelUtils.getCellString(row.getCell(idxPic1));
                p.picture2Path = ExcelUtils.getCellString(row.getCell(idxPic2));
                p.picture3Path = ExcelUtils.getCellString(row.getCell(idxPic3));
                p.picture4Path = ExcelUtils.getCellString(row.getCell(idxPic4));
                p.dm3          = ExcelUtils.getCellString(row.getCell(idxDm3));
                p.details      = ExcelUtils.getCellString(row.getCell(idxDetails));

                // Map'e hem tam barkod, hem de leading-zeros kırpılmış haliyle ekle
                productsByBarcodeKey.put(barcode, p);

                String noZeros = ExcelUtils.removeLeadingZeros(barcode);
                if (!noZeros.equals(barcode)) {
                    productsByBarcodeKey.put(noZeros, p);
                }
            }
        }
    }
}
