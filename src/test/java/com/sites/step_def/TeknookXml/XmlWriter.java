//package com.sites.step_def.TeknookXml;
//
//
//
//import org.w3c.dom.Document;
//import org.w3c.dom.Element;
//
//import javax.xml.parsers.DocumentBuilder;
//import javax.xml.parsers.DocumentBuilderFactory;
//import javax.xml.transform.OutputKeys;
//import javax.xml.transform.Transformer;
//import javax.xml.transform.TransformerFactory;
//import javax.xml.transform.dom.DOMSource;
//import javax.xml.transform.stream.StreamResult;
//import java.io.StringWriter;
//import java.nio.charset.StandardCharsets;
//import java.nio.file.Files;
//import java.nio.file.Path;
//import java.nio.file.Paths;
//import java.util.List;
//
//
//import org.w3c.dom.Document;
//import org.w3c.dom.Element;
//
//import javax.xml.parsers.DocumentBuilder;
//import javax.xml.parsers.DocumentBuilderFactory;
//import javax.xml.transform.OutputKeys;
//import javax.xml.transform.Transformer;
//import javax.xml.transform.TransformerFactory;
//import javax.xml.transform.dom.DOMSource;
//import javax.xml.transform.stream.StreamResult;
//import java.io.StringWriter;
//import java.util.List;
//
///**
// * Product listesini tek bir <items> XML'ine çeviren sınıf.
// * Kırmızı çizili alanlar (price2..5 vs.) özellikle eklenmiyor.
// */
//public class XmlWriter {
//
//    public XmlWriter() throws Exception {
//    }
//
//    public String writeProductsAsXml(List<Product> products) throws Exception {
//
//        DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
//        DocumentBuilder db = dbf.newDocumentBuilder();
//        Document doc = db.newDocument();
//
//        Element itemsEl = doc.createElement("items");
//        doc.appendChild(itemsEl);
//
//        for (Product p : products) {
//            Element item = doc.createElement("item");
//            itemsEl.appendChild(item);
//
//            add(doc, item, "stockCode",    p.stockCode);
//            add(doc, item, "label",        p.label);
//            add(doc, item, "status",       p.status);
//            add(doc, item, "brand",        p.brand);
//            add(doc, item, "brandId",      p.brandId);
//            add(doc, item, "barcode",      p.barcode);
//            add(doc, item, "mainCategory", p.mainCategory);
//            add(doc, item, "category",     p.category);
//            add(doc, item, "subCategory",  p.subCategory);
//            add(doc, item, "buyingPrice",  p.buyingPrice);
//            add(doc, item, "price1",       p.price1);
//            // price2..5 yok
//            add(doc, item, "tax",          p.tax);
//            add(doc, item, "currencyAbbr", p.currencyAbbr);
//            add(doc, item, "stockAmount",  p.stockAmount);
//            add(doc, item, "stockType",    p.stockType);
//            add(doc, item, "warranty",     p.warranty);
//            add(doc, item, "picture1Path", p.picture1Path);
//            add(doc, item, "picture2Path", p.picture2Path);
//            add(doc, item, "picture3Path", p.picture3Path);
//            add(doc, item, "picture4Path", p.picture4Path);
//            add(doc, item, "dm3",          p.dm3);
//            add(doc, item, "details",      p.details);
//
//            // specs vs. bu senaryoda yok; istersek burada ekleriz.
//        }
//
//        // Document -> String
//        TransformerFactory tf = TransformerFactory.newInstance();
//        Transformer t = tf.newTransformer();
//        t.setOutputProperty(OutputKeys.ENCODING, "UTF-8");
//        t.setOutputProperty(OutputKeys.INDENT, "yes");
//        t.setOutputProperty("{http://xml.apache.org/xslt}indent-amount", "2");
//
//        StringWriter sw = new StringWriter();
//        t.transform(new DOMSource(doc), new StreamResult(sw));
//        return sw.toString();
//    }
//
//    private void add(Document doc, Element parent, String tag, String value) {
//        Element el = doc.createElement(tag);
//        el.setTextContent(value != null ? value : "");
//        parent.appendChild(el);
//    }
//
//    public static void main(String[] args) throws Exception {
//        Path masterPath = Paths.get("C:\\Users\\Yns\\Downloads\\EnDusukFiyatlar_TamListe (2).xlsx");
//        Path kadiogluPath = Paths.get("C:\\Users\\Yns\\Downloads\\KadiogluFull20251022_0402.xlsx");
//        Path oksitPath = Paths.get("C:\\Users\\Yns\\Downloads\\OksidFull20251022_0402 (1).xlsx");
//
//        // 1) Kaynak Excelleri yükle
//        KadiogluProductSource kadiogluSource = new KadiogluProductSource(kadiogluPath);
//        OksitProductSource oksitSource = new OksitProductSource(oksitPath);
//
//        // 2) Master excel'i işle
//        MasterListProcessor processor = new MasterListProcessor(kadiogluSource, oksitSource);
//        List<Product> products = processor.buildProductList(masterPath);
//
//        // 3) XML üret
//        XmlWriter xmlWriter = new XmlWriter();
//        String xml = xmlWriter.writeProductsAsXml(products);
//
//        // 4) Dosyaya yaz
//        Path outPath = Paths.get("C:\\Users\\Yns\\Downloads\\", "combined-products.xml");
//        Files.createDirectories(outPath.getParent());
//        Files.write(outPath, xml.getBytes(StandardCharsets.UTF_8));
//
//        System.out.println("XML üretildi: " + outPath.toAbsolutePath());
//    }
//}
//
