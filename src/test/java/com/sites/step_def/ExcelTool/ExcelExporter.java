package com.sites.step_def.ExcelTool;


import com.sites.step_def.ProductInfo;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import java.io.FileOutputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

public class ExcelExporter {
    public String export(List<ProductInfo> products, String outputDir, String BranchName) throws Exception {
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("Products");

        // Başlık satırı
        Row headerRow = sheet.createRow(0);
        String[] headers = {"Barkod", "Label", "Buying Price", "Currency", "Stock Amount"};
        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
        }

        // Veriler
        int rowNum = 1;
        for (ProductInfo p : products) {
            Row row = sheet.createRow(rowNum++);
            row.createCell(0).setCellValue(p.getBarkod());
            row.createCell(1).setCellValue(p.getLabel());
            row.createCell(2).setCellValue(p.getBuyingPrice());
            row.createCell(3).setCellValue(p.getcurrency());
            row.createCell(4).setCellValue(p.getStockAmount());
        }

        // Otomatik sütun genişliği
        for (int i = 0; i < headers.length; i++) {
            sheet.autoSizeColumn(i);
        }

        // Dosya adı formatı: branchName_YYYYMMDD_HHmm.xlsx
        String branchName=BranchName;
        String timestamp = new SimpleDateFormat("ddMMyyyy_HHmm").format(new Date());
        String fileName = branchName + "_" + timestamp + ".xlsx";

        try (FileOutputStream fileOut = new FileOutputStream(outputDir + "/" + fileName)) {

            workbook.write(fileOut);
        }
        workbook.close();
        return fileName;
    }
}

