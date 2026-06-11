package com.sites.step_def.ExcelTool;


import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.usermodel.Workbook;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;



public class ExcelToolkit {

    public static void checkExcelContent(String dosyaYolu, String dosyaIsimPrefix) throws Exception {
        File folder = new File(dosyaYolu);
        File[] matchingFiles = folder.listFiles((dir, name) -> name.startsWith(dosyaIsimPrefix) && name.endsWith(".xlsx"));

        if (matchingFiles == null || matchingFiles.length == 0) {
            throw new Exception("Dosya bulunamadı: " + dosyaIsimPrefix);
        }

        // En güncel veya ilk bulunan eşleşen dosyayı alıyoruz
        File excelFile = matchingFiles[0];

        try (FileInputStream fis = new FileInputStream(excelFile);
             Workbook workbook = WorkbookFactory.create(fis)) {

            Sheet sheet = workbook.getSheetAt(0); // İlk sayfayı kontrol et
            boolean hasData = false;

            // İlk 5 satırı kontrol et (0'dan 4'e kadar)
            for (int i = 0; i < 5; i++) {
                Row row = sheet.getRow(i);
                if (row != null) {
                    for (Cell cell : row) {
                        // Hücre boş değilse ve içeriği sadece boşluktan ibaret değilse veri var kabul et
                        if (cell.getCellType() != CellType.BLANK &&
                                (cell.getCellType() != CellType.STRING || !cell.getStringCellValue().trim().isEmpty())) {
                            hasData = true;
                            break;
                        }
                    }
                }
                if (hasData) break;
            }

            if (!hasData) {
                // İstediğin özel hata mesajı
                throw new Exception("Dosya siteden indirilemedi. İşlemler durduruldu. (Dosya: " + excelFile.getName() + ")");
            }

        } catch (IOException e) {
            throw new Exception("Dosya okunurken hata oluştu: " + e.getMessage());
        }
    }
}
