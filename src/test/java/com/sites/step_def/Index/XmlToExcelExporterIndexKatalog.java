package com.sites.step_def.Index;


 import com.sites.utilities.ConfigReader;
 import org.w3c.dom.*;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.*;
import java.net.URL;
import java.net.HttpURLConnection;
import java.util.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.apache.poi.ss.usermodel.*;

    public class XmlToExcelExporterIndexKatalog {

        /**
         * Dışarıdan çağrılacak metot.
         * @param excelPath kaydedilecek Excel dosya yolu (ör: "C:/temp/index_products.xlsx")
         * @throws Exception hata fırlatılır — caller handle etsin
         */
        public static void exportIndexXmlToExcel(String excelPath) throws Exception {
            // 1) ConfigReader'dan URL al
            String xmlUrl = ConfigReader.get("IndexKatalogIndex");
            if (xmlUrl == null || xmlUrl.isEmpty()) {
                throw new IllegalStateException("ConfigReader.get(\"IndexXml\") returned empty URL.");
            }

            // 2) XML'i indir ve DOM parse et
            Document doc = loadXmlFromUrl(xmlUrl);

            // 3) URUN düğümlerini bul ve tüm sütun başlıklarını topla
            NodeList kategoriNodes = doc.getElementsByTagName("KATEGORI");
            List<ProductRow> rows = new ArrayList<>();
            // set to preserve insertion but avoid duplicates -> kullan LinkedHashSet
            Set<String> headers = new LinkedHashSet<>();

            // Sabit başlıklar (kategori/grup/urun temel alanları)
            headers.add("KATEGORI@KOD");
            headers.add("KATEGORI@TANIM");
            headers.add("GRUP@KOD");
            headers.add("GRUP@TANIM");
            // URUN attribute örnekleri ve sabit childlar (genel olarak ekleyelim; olmayanlar boş kalır)
            headers.add("URUN@KOD");
            headers.add("URUN@AD");
            headers.add("URUN@MARKA");
            headers.add("URUN@GLOBALKOD");
            headers.add("URUN@SIRKETKOD");
            headers.add("VERGI");
            headers.add("RESIM");
            headers.add("RESIM_DETAY");

            for (int i = 0; i < kategoriNodes.getLength(); i++) {
                Element kategoriEl = (Element) kategoriNodes.item(i);
                String kategoriKod = kategoriEl.getAttribute("KOD");
                String kategoriTanim = kategoriEl.getAttribute("TANIM");

                // GRUP içinde URUN'leri tara
                NodeList grupNodes = kategoriEl.getElementsByTagName("GRUP");
                for (int g = 0; g < grupNodes.getLength(); g++) {
                    Element grupEl = (Element) grupNodes.item(g);
                    String grupKod = grupEl.getAttribute("KOD");
                    String grupTanim = grupEl.getAttribute("TANIM");

                    // URUN düğümleri (sadece doğrudan GRUP altındaki URUN'ler için)
                    NodeList urunNodes = grupEl.getElementsByTagName("URUN");
                    for (int u = 0; u < urunNodes.getLength(); u++) {
                        Element urunEl = (Element) urunNodes.item(u);

                        // Eğer nested deeper URUN varsa (ör. başka GRUP içinde), bu getElementsByTagName döngüsü
                        // parent ilişkisini kontrol etmek isteyebilirsin; burada GRUP.getElementsByTagName alıyor — genelde
                        // URUN doğrudan GRUP'un child'ı olur. Bu yaklaşım örnek XML'e uygundur.

                        ProductRow row = new ProductRow();

                        // Kategori/Grup bilgileri
                        row.put("KATEGORI@KOD", kategoriKod);
                        row.put("KATEGORI@TANIM", kategoriTanim);
                        row.put("GRUP@KOD", grupKod);
                        row.put("GRUP@TANIM", grupTanim);

                        // URUN attributes
                        NamedNodeMap attrs = urunEl.getAttributes();
                        for (int a = 0; a < attrs.getLength(); a++) {
                            Attr attr = (Attr) attrs.item(a);
                            String name = attr.getName();
                            String value = attr.getValue();
                            String header = "URUN@" + name;
                            headers.add(header);
                            row.put(header, value);
                        }

                        // Sabit alt elemanlar (VERGI, RESIM, RESIM_DETAY)
                        String vergi = textContentOfFirstChild(urunEl, "VERGI");
                        String resim = textContentOfFirstChild(urunEl, "RESIM");
                        String resimDetay = textContentOfFirstChild(urunEl, "RESIM_DETAY");
                        row.put("VERGI", vergi);
                        row.put("RESIM", resim);
                        row.put("RESIM_DETAY", resimDetay);

                        // OZELLIK içindeki OZL'leri al ve her TANIM'ı ayrı sütun yap
                        Element ozelilikEl = getFirstChildElement(urunEl, "OZELLIK");
                        if (ozelilikEl != null) {
                            NodeList ozlList = ozelilikEl.getElementsByTagName("OZL");
                            for (int oi = 0; oi < ozlList.getLength(); oi++) {
                                Element ozl = (Element) ozlList.item(oi);
                                String tanim = ozl.getAttribute("TANIM");
                                String deger = ozl.getAttribute("DEGER");
                                if ((tanim == null || tanim.isEmpty()) && ozl.hasChildNodes()) {
                                    // bazen TANIM child text içinde olabilir; ama örnekte attribute kullanılmış.
                                    tanim = ozl.getAttribute("TANIM"); // fallback
                                }
                                if (tanim == null || tanim.isEmpty()) {
                                    // güvenlik: eğer TANIM yoksa benzersiz bir başlık oluştur
                                    tanim = "OZL_UNKNOWN_" + oi;
                                }
                                // sanitize header (dosya/sütun isimlerinde sorun olmaması için)
                                String safeHeader = sanitizeHeader(tanim);
                                headers.add(safeHeader);
                                // Eğer aynı TANIM birden fazla OZL varsa, var olan değer ile birleştir (virgülle)
                                String existing = row.get(safeHeader);
                                if (existing == null || existing.isEmpty()) {
                                    row.put(safeHeader, deger);
                                } else {
                                    row.put(safeHeader, existing + " | " + deger);
                                }
                            }
                        }

                        rows.add(row);
                    } // URUN
                } // GRUP
            } // KATEGORI

            // 4) Excel yaz (Apache POI)
            writeRowsToExcel(new ArrayList<>(headers), rows, excelPath);
        }

        // -------------------------
        // Yardımcı metotlar
        // -------------------------
//
//        private static Document loadXmlFromUrl(String xmlUrl) throws Exception {
//            URL url = new URL(xmlUrl);
//            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
//            conn.setRequestMethod("GET");
//            conn.setConnectTimeout(15_000);
//            conn.setReadTimeout(15_000);
//            int status = conn.getResponseCode();
//            if (status != HttpURLConnection.HTTP_OK) {
//                throw new IOException("Failed to fetch XML. HTTP status: " + status);
//            }
//            try (InputStream is = conn.getInputStream()) {
//                DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
//                dbf.setNamespaceAware(false);
//                dbf.setIgnoringComments(true);
//                dbf.setIgnoringElementContentWhitespace(true);
//                DocumentBuilder db = dbf.newDocumentBuilder();
//                return db.parse(is);
//            }
//        }


        private static Document loadXmlFromUrl(String xmlUrl) throws Exception {

            if (xmlUrl == null || xmlUrl.isBlank()) {
                throw new IllegalArgumentException("XML URL boş!");
            }

            // URL trim + güvenli oluşturma
            URL url = new URL(xmlUrl.trim());

            HttpURLConnection conn = (HttpURLConnection) url.openConnection();

            conn.setRequestMethod("GET");
            conn.setConnectTimeout(20000);
            conn.setReadTimeout(20000);

            // 🔴 API'lerin çoğu bunu ister
            conn.setRequestProperty("User-Agent", "Mozilla/5.0");
            conn.setRequestProperty("Accept", "application/xml");
            conn.setRequestProperty("Accept-Language", "en-US,en;q=0.9");
            conn.setRequestProperty("Connection", "keep-alive");

            int status = conn.getResponseCode();

            if (status != HttpURLConnection.HTTP_OK) {

                InputStream errorStream = conn.getErrorStream();
                String errorMessage = "";

                if (errorStream != null) {
                    errorMessage = new String(errorStream.readAllBytes());
                }

                throw new IOException(
                        "XML fetch failed. HTTP=" + status +
                                " URL=" + xmlUrl +
                                " ServerMessage=" + errorMessage
                );
            }

            try (InputStream is = conn.getInputStream()) {
                DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
                dbf.setNamespaceAware(false);
                DocumentBuilder db = dbf.newDocumentBuilder();
                return db.parse(is);
            }
        }

        private static String textContentOfFirstChild(Element parent, String tagName) {
            Element el = getFirstChildElement(parent, tagName);
            if (el == null) return "";
            String txt = el.getTextContent();
            return txt == null ? "" : txt.trim();
        }

        private static Element getFirstChildElement(Element parent, String tagName) {
            NodeList list = parent.getElementsByTagName(tagName);
            if (list.getLength() == 0) return null;
            // ensure it's a direct child of parent (optional)
            for (int i = 0; i < list.getLength(); i++) {
                Node n = list.item(i);
                if (n.getParentNode() == parent) {
                    return (Element) n;
                }
            }
            // fallback: return first found
            return (Element) list.item(0);
        }

        private static String sanitizeHeader(String raw) {
            // Basit temizleme: boşlukları underscore, özel karakterleri kaldır
            if (raw == null) return "";
            String s = raw.trim().replaceAll("[\\r\\n]+", " ");
            s = s.replaceAll("\\s+", "_");
            s = s.replaceAll("[\\\\/:*?\"<>|]", "");
            // limit uzunluğu
            if (s.length() > 100) s = s.substring(0, 100);
            return s;
        }

        private static void writeRowsToExcel(List<String> headers, List<ProductRow> rows, String excelPath) throws IOException {
            try (Workbook wb = new XSSFWorkbook()) {
                Sheet sheet = wb.createSheet("INDEX_PRODUCTS");

                // Header row
                Row headerRow = sheet.createRow(0);
                int c = 0;
                for (String h : headers) {
                    Cell cell = headerRow.createCell(c++);
                    cell.setCellValue(h);
                }

                // Data rows
                int r = 1;
                for (ProductRow pr : rows) {
                    Row row = sheet.createRow(r++);
                    for (int i = 0; i < headers.size(); i++) {
                        String col = headers.get(i);
                        String val = pr.get(col);
                        if (val != null) {
                            Cell cell = row.createCell(i);
                            cell.setCellValue(val);
                        }
                    }
                }

                // Kolon genişliklerini autosize et (basit)
                for (int i = 0; i < headers.size(); i++) {
                    sheet.autoSizeColumn(i);
                    // autoSizeColumn çok fazla kolonda yavaş olabilir; istersen belli bir limit uygula.
                }

                // Dosyayı kaydet
                try (FileOutputStream fos = new FileOutputStream(excelPath)) {
                    wb.write(fos);
                }
            }
        }

        // Basit key-value holder for a row
        private static class ProductRow {
            private final Map<String, String> map = new HashMap<>();
            void put(String key, String value) {
                map.put(key, value == null ? "" : value);
            }
            String get(String key) {
                return map.get(key);
            }
        }
    }


