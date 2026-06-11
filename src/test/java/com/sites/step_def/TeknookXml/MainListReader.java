package com.sites.step_def.TeknookXml;


import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * EnDusukFiyatlar_TamListe (2).xlsx dosyasını okuyup
 * MainRow listesi üreten sınıf.
 *
 * Sheet adı: "EnDusukFiyatlar"
 */
public class MainListReader {

    public List<MainRow> read(Path excelPath) throws Exception {
        List<MainRow> result = new ArrayList<>();

        try (Workbook workbook = ExcelUtils.openWorkbook(excelPath)) {
            Sheet sheet = workbook.getSheet("EnDusukFiyatlar");
            if (sheet == null) {
                sheet = workbook.getSheetAt(0); // fallback
            }
            if (sheet == null) {
                throw new IllegalStateException("Master Excel'de sheet bulunamadı.");
            }

            Row headerRow = sheet.getRow(0);
            if (headerRow == null) {
                throw new IllegalStateException("Master sheet'te header satırı yok.");
            }

            Map<String, Integer> cols = ExcelUtils.buildColumnIndexMap(headerRow);

            int idxStockCode   = ExcelUtils.findColumnIndex(cols, "stock code");
            int idxLabel       = ExcelUtils.findColumnIndex(cols, "label");
            int idxSourceFile  = ExcelUtils.findColumnIndex(cols, "source file");
            int idxBuyingPrice = ExcelUtils.findColumnIndex(cols, "alış fiyatı", "buying price");
            int idxStockAmount = ExcelUtils.findColumnIndex(cols, "stock amount");

            int lastRow = sheet.getLastRowNum();
            for (int i = 1; i <= lastRow; i++) {
                Row row = sheet.getRow(i);
                if (row == null) continue;

                String rawCode = ExcelUtils.getCellString(row.getCell(idxStockCode));
                String stockCode = ExcelUtils.normalizeMainStockCode(rawCode);
                if (stockCode == null || stockCode.isEmpty()) {
                    continue;
                }

                String label       = ExcelUtils.getCellString(row.getCell(idxLabel));
                String sourceFile  = ExcelUtils.getCellString(row.getCell(idxSourceFile));
                String buyingPrice = ExcelUtils.getCellString(row.getCell(idxBuyingPrice));
                String stockAmount = ExcelUtils.getCellString(row.getCell(idxStockAmount));

                result.add(new MainRow(stockCode, label, sourceFile, buyingPrice, stockAmount));
            }
        }

        return result;
    }
}
