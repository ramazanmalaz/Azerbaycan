package com.sites.step_def.Index;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.w3c.dom.*;
import javax.xml.parsers.*;
import java.io.*;
import java.net.URL;
import java.util.*;

public class XmlToExcelExporterIndexBarkod {

    /**
     * XML içeriğini (URL veya dosya yolu olabilir) Excel'e aktarır.
     * @param excelPath Çıktı dosyası yolu (ör: "C:\\output\\IndexBarkod.xlsx")
     * @param xmlPath XML dosyası ya da URL (ör: "https://....xml")
     */
    public static void exportIndexXmlToExcel(String xmlPath, String excelPath) throws Exception {
        if (xmlPath == null || xmlPath.trim().isEmpty()) {
            throw new IllegalArgumentException("XML yolu veya URL boş olamaz!");
        }

        xmlPath = xmlPath.trim();

        System.out.println("🔍 XML Kaynağı: " + xmlPath);
        InputStream inputStream;

        // URL mi dosya mı otomatik algıla
        if (xmlPath.startsWith("http://") || xmlPath.startsWith("https://")) {
            URL url = new URL(xmlPath);
            inputStream = url.openStream();
        } else {
            File xmlFile = new File(xmlPath);
            if (!xmlFile.exists()) {
                throw new FileNotFoundException("XML dosyası bulunamadı: " + xmlFile.getAbsolutePath());
            }
            inputStream = new FileInputStream(xmlFile);
        }

        // XML parse et
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        DocumentBuilder builder = factory.newDocumentBuilder();
        Document doc = builder.parse(inputStream);
        doc.getDocumentElement().normalize();

        List<Map<String, String>> dataList = new ArrayList<>();
        Set<String> allKeys = new LinkedHashSet<>();

        NodeList kategoriList = doc.getElementsByTagName("KATEGORI");
        for (int i = 0; i < kategoriList.getLength(); i++) {
            Element kategori = (Element) kategoriList.item(i);
            String kategoriKod = kategori.getAttribute("KOD");
            String kategoriTanim = kategori.getAttribute("TANIM");

            NodeList grupList = kategori.getElementsByTagName("GRUP");
            for (int j = 0; j < grupList.getLength(); j++) {
                Element grup = (Element) grupList.item(j);
                String grupKod = grup.getAttribute("KOD");
                String grupTanim = grup.getAttribute("TANIM");

                NodeList urunList = grup.getElementsByTagName("URUN");
                for (int k = 0; k < urunList.getLength(); k++) {
                    Element urun = (Element) urunList.item(k);
                    Map<String, String> urunMap = new LinkedHashMap<>();

                    urunMap.put("KategoriKod", kategoriKod);
                    urunMap.put("KategoriTanim", kategoriTanim);
                    urunMap.put("GrupKod", grupKod);
                    urunMap.put("GrupTanim", grupTanim);

                    // URUN attribute’ları
                    NamedNodeMap attrMap = urun.getAttributes();
                    for (int a = 0; a < attrMap.getLength(); a++) {
                        Node attr = attrMap.item(a);
                        urunMap.put(attr.getNodeName(), attr.getNodeValue());
                    }

                    // URUN alt elementleri
                    NodeList childNodes = urun.getChildNodes();
                    for (int c = 0; c < childNodes.getLength(); c++) {
                        Node node = childNodes.item(c);
                        if (node.getNodeType() == Node.ELEMENT_NODE) {
                            Element el = (Element) node;
                            if (el.getTagName().equalsIgnoreCase("OZELLIK")) {
                                NodeList ozlList = el.getElementsByTagName("OZL");
                                List<String> ozellikler = new ArrayList<>();
                                for (int z = 0; z < ozlList.getLength(); z++) {
                                    Element ozl = (Element) ozlList.item(z);
                                    String tanim = ozl.getAttribute("TANIM");
                                    String deger = ozl.getAttribute("DEGER");
                                    ozellikler.add(tanim + ": " + deger);
                                }
                                urunMap.put("Ozellikler", String.join("; ", ozellikler));
                            } else {
                                urunMap.put(el.getTagName(), el.getTextContent().trim());
                            }
                        }
                    }

                    dataList.add(urunMap);
                    allKeys.addAll(urunMap.keySet());
                }
            }
        }

        // Excel oluştur
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("IndexBarkod");
        int rowNum = 0;

        // Başlık satırı
        Row headerRow = sheet.createRow(rowNum++);
        int colNum = 0;
        for (String key : allKeys) {
            Cell cell = headerRow.createCell(colNum++);
            cell.setCellValue(key);
        }

        // Veriler
        for (Map<String, String> urun : dataList) {
            Row row = sheet.createRow(rowNum++);
            int c = 0;
            for (String key : allKeys) {
                Cell cell = row.createCell(c++);
                cell.setCellValue(urun.getOrDefault(key, ""));
            }
        }

        for (int i = 0; i < allKeys.size(); i++) {
            sheet.autoSizeColumn(i);
        }

        // Excel kaydet
        try (FileOutputStream fileOut = new FileOutputStream(excelPath)) {
            workbook.write(fileOut);
        }
        workbook.close();
        inputStream.close();

        System.out.println("✅ Export başarılı: " + excelPath);
    }
}
