//package com.sites.step_def;
//
//
//import org.w3c.dom.*;
//import javax.xml.parsers.*;
//import java.io.*;
//import java.net.*;
//import java.nio.file.*;
//import java.util.*;
//import org.apache.poi.ss.usermodel.*;
//import org.apache.poi.xssf.usermodel.XSSFWorkbook;
//
///**
// * IndexExcelCreator
// *
// * Kullanım:
// *  - config.properties içinde IndexStock, IndexFiyat, IndexBarkod tanımlı olmalı.
// *  - Main içinde createIndexExcel(outputPath) çağrılarak çalıştırılır.
// *
// * Akış (kullanıcının istediği sıraya göre):
// *  1) Stock XML'i oku -> urunKod -> stok map oluştur
// *  2) Fiyat XML'i oku  -> urunKod -> fiyat (PriceInfo) map oluştur
// *  3) Barkod XML'i oku -> her URUN için urunKod, barcode, label al; product oluştur
// *     - Barkod XML'de bulunan urunKod'lar için daha önce read edilen stok ve fiyatlar bağlanır.
// *     - Eğer Stock veya Fiyat XML'de olup Barkod XML'de olmayan urunKod'lar varsa, onlar da sonuç listesine eklenir (barcode boş olabilir).
// *
// * Excel sütunları: Barkod, Label, Buying Price, Currency, Stock Amount
// *
// * Not: Buying Price olarak PriceInfo.musteri kullanıldı (özelleştirilebilir).
// */
//public class IndexExcelCreator {
//
//    // Basit config reader (config.propertiiiiies projenin kökünde)
//    static class ConfigReader {i
//        private static Properties props = new Properties();İ

//        static {
//            Path p = Paths.get("config.properties");
//            try (InputStream in = Files.newInputStream(p)) {
//                props.load(in);
//            } catch (Exception e) {
//                System.err.println("config.properties okunamadı veya bulunamadı: " + e.getMessage());
//            }
//        }
//        public static String get(String key) { return props.getProperty(key); }
//    }
//
//    // Ürün veri tutucu
//    public static class Product {
//        public String urunKod;
//        public String barcode;
//        public String label;
//        public String buyingPrice;
//        public String currency;
//        public String stockAmount;
//
//        public Product(String urunKod) { this.urunKod = urunKod; }
//    }
//
//    // Fiyat bilgisi tutucu
//    public static class PriceInfo {
//        public String ozel, bayi, musteri, pb;
//    }
//
//    /**
//     * İstediğin tek metod: verilen output path'e Excel yazar.
//     * public instance method olarak tanımlandı (isteğin üzerine).
//     */
//    public void createIndexExcel(String outExcelPath) {
//        try {
//            // 0) Konfigürasyon URL'lerini al
//            String urlStock  = ConfigReader.get("IndexStock");
//            String urlFiyat  = ConfigReader.get("IndexFiyat");
//            String urlBarkod = ConfigReader.get("IndexBarkod");
//
//            if (urlStock == null || urlFiyat == null || urlBarkod == null) {
//                System.err.println("Lütfen config.properties içinde IndexStock, IndexFiyat, IndexBarkod tanımlayın.");
//                return;
//            }
//
//            // 1) STOCK: önce stok XML'ini çek ve map oluştur (urunKod -> stok)
//            Document docStock = fetchXml(urlStock);
//            Map<String, String> stockMap = parseStock(docStock);
//            System.out.println("Stock map loaded, entries: " + stockMap.size());
//
//            // 2) FIYAT: fiyat XML'ini çek ve map oluştur (urunKod -> PriceInfo)
//            Document docFiyat = fetchXml(urlFiyat);
//            Map<String, PriceInfo> priceMap = parseFiyat(docFiyat);
//            System.out.println("Price map loaded, entries: " + priceMap.size());
//
//            // 3) BARKOD: barkod XML'ini çek ve ürünleri oluştur, stok ve fiyat bağla
//            Document docBarkod = fetchXml(urlBarkod);
//
//            // Haritalar: urunKod -> Product, barcode -> urunKod (ters)
//            Map<String, Product> urunKodToProduct = new LinkedHashMap<>();
//            Map<String, String> barcodeToUrunKod = new HashMap<>();
//
//            // Parse barkod XML ve oluştur
//            parseBarkodAndBuildProducts(docBarkod, urunKodToProduct, barcodeToUrunKod, stockMap, priceMap);
//
//            // 4) Eğer stockMap veya priceMap'te olup barkod xml'de olmayan urunKod'lar varsa
//            //    onları da ekle (barcode ve label boş olabilir)
//            addMissingFromStockAndPrice(urunKodToProduct, stockMap, priceMap);
//
//            // 5) Excel oluştur
//            List<Product> finalList = new ArrayList<>(urunKodToProduct.values());
//            writeExcel(finalList, outExcelPath);
//
//            // 6) Raporlama
//            long emptyStock = finalList.stream().filter(p -> p.stockAmount == null || p.stockAmount.isEmpty()).count();
//            System.out.println("Excel oluşturuldu: " + outExcelPath + " | Toplam ürün: " + finalList.size()
//                    + " | Stok boş: " + emptyStock);
//
//        } catch (Exception ex) {
//            System.err.println("Hata: " + ex.getMessage());
//            ex.printStackTrace();
//        }
//    }
//
//    // ------------------ Yardımcı metodlar ------------------
//
//    // HTTP GET ile XML fetch edip Document döner
//    private static Document fetchXml(String urlStr) throws Exception {
//        System.out.println("Fetching XML: " + urlStr);
//        URL url = new URL(urlStr);
//        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
//        conn.setConnectTimeout(15000);
//        conn.setReadTimeout(20000);
//        conn.setRequestMethod("GET");
//        int code = conn.getResponseCode();
//        if (code != 200) {
//            throw new IOException("HTTP " + code + " for " + urlStr);
//        }
//        try (InputStream in = conn.getInputStream()) {
//            DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
//            dbf.setNamespaceAware(false);
//            DocumentBuilder db = dbf.newDocumentBuilder();
//            return db.parse(in);
//        }
//    }
//
//    // Stock parse: genelde <URUN KOD="..." STOK="..."/>
//    private static Map<String, String> parseStock(Document doc) {
//        Map<String, String> map = new HashMap<>();
//        NodeList nodes = doc.getElementsByTagName("URUN");
//        for (int i = 0; i < nodes.getLength(); i++) {
//            Element e = (Element) nodes.item(i);
//            String key = firstNonEmptyAttr(e, "KOD", "URUNKOD", "GLOBALKOD");
//            if (key == null || key.isEmpty()) {
//                // fallback: try any attribute containing 'kod' or 'barcode'
//                NamedNodeMap attrs = e.getAttributes();
//                for (int a = 0; a < attrs.getLength(); a++) {
//                    Node at = attrs.item(a);
//                    String name = at.getNodeName().toLowerCase();
//                    if (name.contains("kod") || name.contains("barcode") || name.contains("ean")) {
//                        key = at.getNodeValue(); break;
//                    }
//                }
//            }
//            if (key == null) continue;
//            String stok = e.getAttribute("STOK");
//            if (stok == null || stok.isEmpty()) {
//                NodeList sn = e.getElementsByTagName("STOK");
//                if (sn.getLength() > 0) stok = sn.item(0).getTextContent();
//            }
//            map.put(key.trim(), stok == null ? "" : stok.trim());
//        }
//        return map;
//    }
//
//    // Price parse: <URUN KOD="..." MUSTERI="..." PB="USD"/>
//    private static Map<String, PriceInfo> parseFiyat(Document doc) {
//        Map<String, PriceInfo> map = new HashMap<>();
//        NodeList nodes = doc.getElementsByTagName("URUN");
//        for (int i = 0; i < nodes.getLength(); i++) {
//            Element e = (Element) nodes.item(i);
//            String key = firstNonEmptyAttr(e, "KOD", "URUNKOD", "GLOBALKOD");
//            if (key == null) {
//                NamedNodeMap attrs = e.getAttributes();
//                for (int a = 0; a < attrs.getLength(); a++) {
//                    Node at = attrs.item(a);
//                    if (at.getNodeName().toLowerCase().contains("kod")) { key = at.getNodeValue(); break; }
//                }
//            }
//            if (key == null) continue;
//            PriceInfo pi = new PriceInfo();
//            pi.ozel = e.getAttribute("OZEL");
//            pi.bayi = e.getAttribute("BAYI");
//            pi.musteri = e.getAttribute("MUSTERI");
//            pi.pb = e.getAttribute("PB");
//            if ((pi.musteri == null || pi.musteri.isEmpty()) && e.getElementsByTagName("MUSTERI").getLength()>0) {
//                pi.musteri = e.getElementsByTagName("MUSTERI").item(0).getTextContent();
//            }
//            map.put(key.trim(), pi);
//        }
//        return map;
//    }
//
//    // Barkod XML parse: burada urunKod->Product oluşturulur ve varsa stok/fiyat eklenir
//    private static void parseBarkodAndBuildProducts(Document doc,
//                                                    Map<String, Product> urunKodToProduct,
//                                                    Map<String, String> barcodeToUrunKod,
//                                                    Map<String, String> stockMap,
//                                                    Map<String, PriceInfo> priceMap) {
//        NodeList nodes = doc.getElementsByTagName("URUN");
//        for (int i = 0; i < nodes.getLength(); i++) {
//            Element e = (Element) nodes.item(i);
//            // URUN KOD'i farklı attribute isimleriyle gelebilir -> esnek al
//            String urunKod = firstNonEmptyAttr(e, "KOD", "URUNKOD", "GLOBALKOD");
//            if (urunKod == null || urunKod.isEmpty()) {
//                // fallback tüm attribute'larda 'kod' geçeni al
//                NamedNodeMap attrs = e.getAttributes();
//                for (int a = 0; a < attrs.getLength(); a++) {
//                    Node at = attrs.item(a);
//                    if (at.getNodeName().toLowerCase().contains("kod")) { urunKod = at.getNodeValue(); break; }
//                }
//            }
//            if (urunKod == null || urunKod.isEmpty()) continue;
//
//            String barcode = firstNonEmptyAttr(e, "BARCODE", "EAN", "UPC", "GLOBALKOD");
//            if (barcode == null) {
//                NodeList bn = e.getElementsByTagName("BARCODE");
//                if (bn.getLength() > 0) barcode = bn.item(0).getTextContent();
//            }
//            String label = firstNonEmptyAttr(e, "AD", "NAME", "TITLE");
//            if (label == null) {
//                NodeList an = e.getElementsByTagName("AD");
//                if (an.getLength() > 0) label = an.item(0).getTextContent();
//            }
//
//            Product p = new Product(urunKod.trim());
//            p.barcode = barcode == null ? "" : barcode.trim();
//            p.label = label == null ? "" : label.trim();
//
//            // Stock bağlama (stockMap urunKod -> stok)
//            if (stockMap.containsKey(urunKod)) p.stockAmount = stockMap.get(urunKod);
//
//            // Price bağlama (priceMap urunKod -> PriceInfo)
//            if (priceMap.containsKey(urunKod)) {
//                PriceInfo pi = priceMap.get(urunKod);
//                p.buyingPrice = pi.musteri;
//                p.currency = pi.pb;
//            }
//
//            urunKodToProduct.put(urunKod, p);
//            if (p.barcode != null && !p.barcode.isEmpty()) {
//                barcodeToUrunKod.putIfAbsent(p.barcode, urunKod);
//            }
//        }
//    }
//
//    // Stock veya Price'ta olup Barkod XML'de olmayan urunKod'ları ekle
//    private static void addMissingFromStockAndPrice(Map<String, Product> urunKodToProduct,
//                                                    Map<String, String> stockMap,
//                                                    Map<String, PriceInfo> priceMap) {
//        // From stock
//        for (Map.Entry<String, String> e : stockMap.entrySet()) {
//            String kod = e.getKey();
//            if (!urunKodToProduct.containsKey(kod)) {
//                Product p = new Product(kod);
//                p.stockAmount = e.getValue();
//                // price varsa ekle
//                if (priceMap.containsKey(kod)) {
//                    PriceInfo pi = priceMap.get(kod);
//                    p.buyingPrice = pi.musteri;
//                    p.currency = pi.pb;
//                }
//                urunKodToProduct.put(kod, p);
//            }
//        }
//        // From price (in case some price entries not in stock)
//        for (Map.Entry<String, PriceInfo> e : priceMap.entrySet()) {
//            String kod = e.getKey();
//            if (!urunKodToProduct.containsKey(kod)) {
//                Product p = new Product(kod);
//                p.buyingPrice = e.getValue().musteri;
//                p.currency = e.getValue().pb;
//                urunKodToProduct.put(kod, p);
//            }
//        }
//    }
//
//    // Excel yazma
//    private static void writeExcel(List<Product> list, String outPath) throws IOException {
//        try (Workbook wb = new XSSFWorkbook()) {
//            Sheet sheet = wb.createSheet("IndexProducts");
//            int rownum = 0;
//            Row header = sheet.createRow(rownum++);
//            String[] cols = {"Barkod", "Label", "Buying Price", "Currency", "Stock Amount"};
//            for (int c = 0; c < cols.length; c++) header.createCell(c).setCellValue(cols[c]);
//
//            DataFormat df = wb.createDataFormat();
//            CellStyle numStyle = wb.createCellStyle();
//            numStyle.setDataFormat(df.getFormat("#,##0.00"));
//
//            for (Product p : list) {
//                Row r = sheet.createRow(rownum++);
//                r.createCell(0).setCellValue(nvl(p.barcode));
//                r.createCell(1).setCellValue(nvl(p.label));
//                if (p.buyingPrice != null && tryParseDouble(p.buyingPrice) != null) {
//                    Cell c = r.createCell(2);
//                    c.setCellValue(tryParseDouble(p.buyingPrice));
//                    c.setCellStyle(numStyle);
//                } else {
//                    r.createCell(2).setCellValue(nvl(p.buyingPrice));
//                }
//                r.createCell(3).setCellValue(nvl(p.currency));
//                r.createCell(4).setCellValue(nvl(p.stockAmount));
//            }
//
//            for (int i = 0; i < cols.length; i++) sheet.autoSizeColumn(i);
//            try (OutputStream out = Files.newOutputStream(Paths.get(outPath))) {
//                wb.write(out);
//            }
//        }
//    }
//
//    // yardımcılar
//    private static String firstNonEmptyAttr(Element e, String... names) {
//        for (String n : names) {
//            if (e.hasAttribute(n)) {
//                String v = e.getAttribute(n);
//                if (v != null && !v.trim().isEmpty()) return v.trim();
//            }
//        }
//        return null;
//    }
//
//    private static String nvl(String s) { return s == null ? "" : s; }
//
//    private static Double tryParseDouble(String s) {
//        if (s == null) return null;
//        String norm = s.trim().replace(".", "").replace(",", ".");
//        try { return Double.parseDouble(norm); } catch (Exception ex) { return null; }
//    }
//
//    // ---------------- Main örneği ----------------
//    public static void main(String[] args) {
//        // Örnek: istediğin path'i buraya ver
//        String out = "C:\\Users\\Homex\\Downloads\\index_products1.xlsx";
//
//        IndexExcelCreator creator = new IndexExcelCreator();
//        creator.createIndexExcel(out);
//        // Program bitiminde index_products1.xlsx oluşmalı (ve konsolda rapor görülmeli)
//    }
//}
