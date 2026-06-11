package com.sites.step_def.ExcelTool;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.*;

public class ExcelProcessor {

    private Workbook workbook;
    Sheet sheet;
    private String filePath;

    public ExcelProcessor(String filePath) throws IOException {
        this.filePath = filePath;
        FileInputStream fis = new FileInputStream(filePath);
        workbook = new XSSFWorkbook(fis);
        sheet = workbook.getSheetAt(0);
        fis.close();
    }

    // Başlık satırı haric, 2.satırdan (index=1) son satıra kadar,
    // her satır için ilk 3 sütun verisini string[] olarak döner
    public String[] getFirst3ColumnsOfRow(int rowIndex) {
        Row row = sheet.getRow(rowIndex);
        if (row == null) return new String[]{"", "", ""};

        String[] result = new String[3];
        for (int i = 2; i < 3; i++) {
            Cell cell = row.getCell(i);
            result[i] = (cell == null) ? "" : cell.toString();
        }
        return result;
    }

    // Aynı satırın son sütununa veri yaz (varsa mevcut en son sütunun hemen yanına)
    public void writeDataToLastColumn(int rowIndex, String data) {
        Row row = sheet.getRow(rowIndex);
        if (row == null) row = sheet.createRow(rowIndex);

        int lastCellNum = row.getLastCellNum();
        if (lastCellNum < 0) lastCellNum = 0; // satır boşsa

        Cell cell = row.createCell(lastCellNum);
        cell.setCellValue(data);
    }

    // Değişiklikleri kaydet
    public void save() throws IOException {
        FileOutputStream fos = new FileOutputStream(filePath);
        workbook.write(fos);
        fos.close();
        workbook.close();
    }

    public static void main(String[] args) throws IOException {
        String path = "path/to/excel.xlsx";
        ExcelProcessor processor = new ExcelProcessor(path);

        int firstDataRow = 1; // 0 başlık satırı, 1 = 2.satır (Excel’de satırlar 0’dan başlar)
        int lastRow = processor.sheet.getLastRowNum();

        for (int i = firstDataRow; i <= lastRow; i++) {
            // İlk 3 sütun verisi al
            String[] first3Cols = processor.getFirst3ColumnsOfRow(i);
            System.out.printf("Satır %d için ilk 3 sütun: %s, %s, %s\n", i+1, first3Cols[0], first3Cols[1], first3Cols[2]);

            // Burada kendi WebDriver methodunu çağırıp veri çek
            // Örnek olarak fake veri
            String webData = "WebVeri_" + (i + 1);

            // Veriyi aynı satırda son sütuna yaz
            processor.writeDataToLastColumn(i, webData);
        }

        // Dosyayı kaydet
        processor.save();
    }
}

