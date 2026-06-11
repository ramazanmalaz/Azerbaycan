package com.sites.step_def.TeknookXml;


import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;

import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * KadiogluFull20251022_0402.xlsx dosyasını okuyup,
 * Barkod -> Product map'i oluşturan sınıf.
 *
 * Eşleşme:
 *   master.StockCode (normalizeMainStockCode ile normalize edilmiş)
 *      == Kadioglu.Barkod (Excel'de ne yazıyorsa, trim'lenmiş hali)
 */
public class KadiogluCatalog {

    private final Map<String, Product> productsByBarcode = new HashMap<>();

    public KadiogluCatalog(Path excelPath) throws Exception {
        load(excelPath);
    }

    /**
     * Master tarafındaki Stock Code'a göre Product döner.
     */
    public Product findByMainStockCode(String mainStockCode) {
        if (mainStockCode == null) return null;
        return productsByBarcode.get(mainStockCode);
    }

    private void load(Path excelPath) throws Exception {
        try (Workbook workbook = ExcelUtils.openWorkbook(excelPath)) {
            Sheet sheet = workbook.getSheet("Products");
            if (sheet == null) {
                throw new IllegalStateException("Kadioglu Excel'de 'Products' sheet'i bulunamadı.");
            }

            Row headerRow = sheet.getRow(0);
            if (headerRow == null) {
                throw new IllegalStateException("Kadioglu 'Products' sheet'inde header satırı yok.");
            }

            Map<String, Integer> cols = ExcelUtils.buildColumnIndexMap(headerRow);

            int idxBarkod       = ExcelUtils.findColumnIndex(cols, "barkod");
            int idxUrunKodu     = ExcelUtils.findColumnIndex(cols, "urunkodu", "urun kodu");
            int idxUrunAciklama = ExcelUtils.findColumnIndex(cols, "urunaciklama", "ürün açıklama");
            int idxDurum        = ExcelUtils.findColumnIndex(cols, "durum");
            int idxMarka        = ExcelUtils.findColumnIndex(cols, "marka");
            int idxAnaKategori  = ExcelUtils.findColumnIndex(cols, "anakategori", "ana kategori");
            int idxAraKategori  = ExcelUtils.findColumnIndex(cols, "arakategori", "ara kategori");
            int idxAltKategori  = ExcelUtils.findColumnIndex(cols, "altkategori", "alt kategori");
            int idxFiyat        = ExcelUtils.findColumnIndex(cols, "fiyat");
            int idxKdv          = ExcelUtils.findColumnIndex(cols, "kdv");
            int idxDoviz        = ExcelUtils.findColumnIndex(cols, "doviz", "döviz");
            int idxStok         = ExcelUtils.findColumnIndex(cols, "stok");
            int idxBirim        = ExcelUtils.findColumnIndex(cols, "birim");
            int idxGorselKucuk  = ExcelUtils.findColumnIndex(cols, "gorselkucuk", "görselkucuk");
            int idxGorselBuyuk  = ExcelUtils.findColumnIndex(cols, "gorselbuyuk", "görselbuyuk");
            int idxGorselKucuk2 = ExcelUtils.findColumnIndex(cols, "gorselkucuk2");
            int idxGorselBuyuk2 = ExcelUtils.findColumnIndex(cols, "gorselbuyuk2");
            int idxAciklama2    = ExcelUtils.findColumnIndex(cols, "urunaciklama2");
            int idxAciklama3    = ExcelUtils.findColumnIndex(cols, "urunaciklama3");
            int idxAciklama4    = ExcelUtils.findColumnIndex(cols, "urunaciklama4");
            int idxDetayGenel   = ExcelUtils.findColumnIndex(cols, "urundetaylarigenel");
            int idxDetay        = ExcelUtils.findColumnIndex(cols, "urundetaylari");

            int lastRow = sheet.getLastRowNum();
            for (int i = 1; i <= lastRow; i++) {
                Row row = sheet.getRow(i);
                if (row == null) continue;

                String barkod = ExcelUtils.getCellString(row.getCell(idxBarkod));
                if (barkod == null || barkod.isBlank()) {
                    continue;
                }
                barkod = barkod.trim();

                Product p = new Product();
                p.barcode      = barkod;
                p.stockCode    = ExcelUtils.getCellString(row.getCell(idxUrunKodu));
                p.label        = ExcelUtils.getCellString(row.getCell(idxUrunAciklama));
                p.status       = ExcelUtils.getCellString(row.getCell(idxDurum));
                p.brand        = ExcelUtils.getCellString(row.getCell(idxMarka));
                p.brandId      = null;
                p.mainCategory = ExcelUtils.getCellString(row.getCell(idxAnaKategori));
                p.category     = ExcelUtils.getCellString(row.getCell(idxAraKategori));
                p.subCategory  = ExcelUtils.getCellString(row.getCell(idxAltKategori));
                p.buyingPrice  = null;
                p.price1       = ExcelUtils.getCellString(row.getCell(idxFiyat));
                p.tax          = ExcelUtils.getCellString(row.getCell(idxKdv));
                p.currencyAbbr = ExcelUtils.getCellString(row.getCell(idxDoviz));
                p.stockAmount  = ExcelUtils.getCellString(row.getCell(idxStok));
                p.stockType    = ExcelUtils.getCellString(row.getCell(idxBirim));
                p.warranty     = null;
                p.picture1Path = ExcelUtils.getCellString(row.getCell(idxGorselKucuk));
                p.picture2Path = ExcelUtils.getCellString(row.getCell(idxGorselBuyuk));
                p.picture3Path = ExcelUtils.getCellString(row.getCell(idxGorselKucuk2));
                p.picture4Path = ExcelUtils.getCellString(row.getCell(idxGorselBuyuk2));
                p.dm3          = null;

                StringBuilder details = new StringBuilder();
                appendIfNotEmpty(details, ExcelUtils.getCellString(row.getCell(idxAciklama2)));
                appendIfNotEmpty(details, ExcelUtils.getCellString(row.getCell(idxAciklama3)));
                appendIfNotEmpty(details, ExcelUtils.getCellString(row.getCell(idxAciklama4)));
                appendIfNotEmpty(details, ExcelUtils.getCellString(row.getCell(idxDetayGenel)));
                appendIfNotEmpty(details, ExcelUtils.getCellString(row.getCell(idxDetay)));
                p.details = details.length() > 0 ? details.toString() : null;

                productsByBarcode.put(p.barcode, p);
            }
        }
    }

    private void appendIfNotEmpty(StringBuilder sb, String part) {
        if (part == null || part.isBlank()) return;
        if (sb.length() > 0) {
            sb.append("<br/>");
        }
        sb.append(part);
    }
}
