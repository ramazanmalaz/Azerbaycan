package com.sites.pages;


import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.File;
import java.io.FileInputStream;
import java.util.LinkedHashMap;
import java.util.Map;

public class StokListesiManager {
    public void excelEkle(File excelDosyasi){
        try (FileInputStream fis = new FileInputStream(excelDosyasi)) {
            Workbook workbook;


            try {
                workbook = WorkbookFactory.create(fis);
            } catch (Exception e) {
                System.err.println("Geçersiz Excel dosyası: " + excelDosyasi.getName());
                return;
            }

            if (excelDosyasi.getName().endsWith(".xlsx")) {
                workbook = new XSSFWorkbook(fis); // .xlsx dosyaları için
            } else if (excelDosyasi.getName().endsWith(".xls")) {
                workbook = new HSSFWorkbook(fis); // .xls dosyaları için
            } else {
                System.out.println("Desteklenmeyen dosya türü: " + excelDosyasi.getName());
                return;
            }

            // Geri kalan işlem: sayfaları gez, hücreleri oku vs.
            Sheet sheet = workbook.getSheetAt(0);
            // ...

            workbook.close();

        } catch (Exception e) {
            e.printStackTrace();

        }
    }


}


