package com.sites.step_def.Index;


import org.w3c.dom.*;
import javax.xml.parsers.*;
import java.io.*;
import java.net.URL;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import com.sites.utilities.ConfigReader;

public class XmlToExcelExporterIndexStock {

    /**
     * IndexStock XML'ini indirir, parse eder ve verilen excelPath'e kaydeder.
     * @param excelPath Oluşturulacak Excel dosyasının tam yolu (örn: "C:/data/index_stock.xlsx")
     */
    public static void exportIndexStockToExcel(String excelPath) {
        try {
            // 1. URL'yi ConfigReader'dan çek
            String xmlUrl = ConfigReader.get("IndexStock");
            if (xmlUrl == null || xmlUrl.isEmpty()) {
                throw new IllegalArgumentException("IndexStock URL ConfigReader'da bulunamadı!");
            }

            // 2. XML'i parse et
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document doc = builder.parse(new URL(xmlUrl).openStream());
            doc.getDocumentElement().normalize();

            NodeList urunList = doc.getElementsByTagName("URUN");

            // 3. Excel dosyasını oluştur
            Workbook workbook = new XSSFWorkbook();
            Sheet sheet = workbook.createSheet("IndexStock");

            // 4. Başlık satırı
            Row headerRow = sheet.createRow(0);
            headerRow.createCell(0).setCellValue("KOD");
            headerRow.createCell(1).setCellValue("STOK");
            headerRow.createCell(2).setCellValue("YOL");
            headerRow.createCell(3).setCellValue("SIRKET");

            // 5. XML verilerini Excel'e yaz
            for (int i = 0; i < urunList.getLength(); i++) {
                Node node = urunList.item(i);
                if (node.getNodeType() == Node.ELEMENT_NODE) {
                    Element e = (Element) node;
                    Row row = sheet.createRow(i + 1);

                    row.createCell(0).setCellValue(e.getAttribute("KOD"));
                    row.createCell(1).setCellValue(e.getAttribute("STOK"));
                    row.createCell(2).setCellValue(e.getAttribute("YOL"));
                    row.createCell(3).setCellValue(e.getAttribute("SIRKET"));
                }
            }

            // 6. Otomatik sütun genişliği
            for (int i = 0; i < 4; i++) {
                sheet.autoSizeColumn(i);
            }

            // 7. Dosyayı kaydet
            try (FileOutputStream fileOut = new FileOutputStream(excelPath)) {
                workbook.write(fileOut);
            }
            workbook.close();

            System.out.println("Excel dosyası başarıyla oluşturuldu: " + excelPath);

        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("XML'den Excel'e aktarım başarısız oldu: " + e.getMessage());
        }
    }
}

