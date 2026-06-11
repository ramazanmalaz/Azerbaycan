package com.sites.step_def.Index;

import org.w3c.dom.*;
import javax.xml.parsers.*;
import java.io.*;
import java.net.URL;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import com.sites.utilities.ConfigReader;

public class XmlToExcelExporterIndexFiyat {

    /**
     * IndexFiyat XML'ini ConfigReader'dan alır, parse eder ve verilen excelPath'e yazar.
     * @param excelPath Excel dosyasının tam yolu (örn: "C:/temp/index_fiyat.xlsx")
     */
    public static void exportIndexFiyatToExcel(String excelPath) {
        Workbook workbook = null;
        try {
            // 1) URL'yi ConfigReader'dan al
            String xmlUrl = ConfigReader.get("IndexFiyat");
            if (xmlUrl == null || xmlUrl.trim().isEmpty()) {
                throw new IllegalArgumentException("ConfigReader'da 'IndexFiyat' bulunamadı veya boş.");
            }

            // 2) XML'i parse et
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            // Güvenlik için dış DTD/Entity engelle
            factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document doc = builder.parse(new URL(xmlUrl).openStream());
            doc.getDocumentElement().normalize();

            NodeList urunList = doc.getElementsByTagName("URUN");

            // 3) Excel oluştur
            workbook = new XSSFWorkbook();
            Sheet sheet = workbook.createSheet("IndexFiyat");

            // 4) Başlık satırı
            Row header = sheet.createRow(0);
            int c = 0;
            header.createCell(c++).setCellValue("KOD");
            header.createCell(c++).setCellValue("OZEL");
            header.createCell(c++).setCellValue("OZEL_NUM");
            header.createCell(c++).setCellValue("BAYI");
            header.createCell(c++).setCellValue("BAYI_NUM");
            header.createCell(c++).setCellValue("MUSTERI");
            header.createCell(c++).setCellValue("MUSTERI_NUM");
            header.createCell(c++).setCellValue("PB");
            header.createCell(c++).setCellValue("SIRKET");

            // 5) Satırları doldur
            for (int i = 0; i < urunList.getLength(); i++) {
                Node node = urunList.item(i);
                if (node.getNodeType() != Node.ELEMENT_NODE) continue;
                Element e = (Element) node;
                Row row = sheet.createRow(i + 1);
                int col = 0;

                String kod = e.getAttribute("KOD");
                String ozel = e.getAttribute("OZEL");
                String bayi = e.getAttribute("BAYI");
                String musteri = e.getAttribute("MUSTERI");
                String pb = e.getAttribute("PB");
                String sirket = e.getAttribute("SIRKET");

                row.createCell(col++).setCellValue(kod != null ? kod : "");
                row.createCell(col++).setCellValue(ozel != null ? ozel : "");
                // OZEL -> numeric
                Double ozelNum = tryParseDecimal(ozel);
                if (ozelNum != null) {
                    row.createCell(col++).setCellValue(ozelNum);
                } else {
                    row.createCell(col++).setCellValue("");
                }

                row.createCell(col++).setCellValue(bayi != null ? bayi : "");
                Double bayiNum = tryParseDecimal(bayi);
                if (bayiNum != null) {
                    row.createCell(col++).setCellValue(bayiNum);
                } else {
                    row.createCell(col++).setCellValue("");
                }

                row.createCell(col++).setCellValue(musteri != null ? musteri : "");
                Double musteriNum = tryParseDecimal(musteri);
                if (musteriNum != null) {
                    row.createCell(col++).setCellValue(musteriNum);
                } else {
                    row.createCell(col++).setCellValue("");
                }

                row.createCell(col++).setCellValue(pb != null ? pb : "");
                row.createCell(col++).setCellValue(sirket != null ? sirket : "");
            }

            // 6) Kolon genişlikleri otomatik ayar
            for (int i = 0; i < 9; i++) {
                sheet.autoSizeColumn(i);
            }

            // 7) Dizini oluştur (varsa) ve dosyayı yaz
            File outFile = new File(excelPath);
            File parent = outFile.getParentFile();
            if (parent != null && !parent.exists()) {
                if (!parent.mkdirs()) {
                    System.err.println("Uyarı: çıktı dizini oluşturulamadı: " + parent.getAbsolutePath());
                }
            }

            try (FileOutputStream fos = new FileOutputStream(outFile)) {
                workbook.write(fos);
            }

            System.out.println("Excel başarıyla oluşturuldu: " + outFile.getAbsolutePath());

        } catch (Exception ex) {
            ex.printStackTrace();
            System.err.println("exportIndexFiyatToExcel hata: " + ex.getMessage());
        } finally {
            if (workbook != null) {
                try { workbook.close(); } catch (IOException ignore) {}
            }
        }
    }

    /**
     * XML'deki ondalık noktasının ',' şeklinde geldiği durumlar için basit parse denemesi.
     * Örn "3,4400" -> 3.44
     * Eğer parse başarısızsa null döner.
     */
    private static Double tryParseDecimal(String s) {
        if (s == null) return null;
        s = s.trim();
        if (s.isEmpty()) return null;

        // Bazı alanlarda binlik ayırıcı olabilir; genelde örnekte yok.
        // Önce boşlukları temizle
        s = s.replace("\u00A0", "").trim();

        // Eğer içinde virgül varsa ondalık ayırıcı olduğunu varsay, virgülü nokta yap
        // Ayrıca olası nokta varsa (ör: 1.234,56) önce noktaları kaldır sonra virgülü noktaya çevir.
        try {
            if (s.contains(",") && s.contains(".")) {
                // Örn "1.234,56" -> "1234.56"
                s = s.replace(".", "").replace(",", ".");
            } else if (s.contains(",")) {
                s = s.replace(",", ".");
            }
            // Son olarak parse
            return Double.parseDouble(s);
        } catch (NumberFormatException nfe) {
            return null;
        }
    }
}
