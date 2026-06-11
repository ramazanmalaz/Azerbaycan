package com.sites.step_def.TeknookXml;


import org.w3c.dom.Document;
import org.w3c.dom.Element;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import java.io.StringWriter;
import java.util.List;

/**
 * Product listesini alıp tek bir <items> XML'e çeviren sınıf.
 * DOM kullanıyoruz; string biriktirme hataları ortadan kalkıyor.
 */
public class XmlExporter {

    public String export(List<Product> products) throws Exception {
        DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
        DocumentBuilder db         = dbf.newDocumentBuilder();
        Document doc               = db.newDocument();

        Element root = doc.createElement("items");
        doc.appendChild(root);

        for (Product p : products) {
            Element item = doc.createElement("item");
            root.appendChild(item);

            add(doc, item, "stockCode",    p.stockCode);
            add(doc, item, "label",        p.label);
            add(doc, item, "status",       p.status);
            add(doc, item, "brand",        p.brand);
            add(doc, item, "brandId",      p.brandId);
            add(doc, item, "barcode",      p.barcode);
            add(doc, item, "mainCategory", p.mainCategory);
            add(doc, item, "category",     p.category);
            add(doc, item, "subCategory",  p.subCategory);
            add(doc, item, "buyingPrice",  p.buyingPrice);
            add(doc, item, "price1",       p.price1);
            add(doc, item, "tax",          p.tax);
            add(doc, item, "currencyAbbr", p.currencyAbbr);
            add(doc, item, "stockAmount",  p.stockAmount);
            add(doc, item, "stockType",    p.stockType);
            add(doc, item, "warranty",     p.warranty);
            add(doc, item, "picture1Path", p.picture1Path);
            add(doc, item, "picture2Path", p.picture2Path);
            add(doc, item, "picture3Path", p.picture3Path);
            add(doc, item, "picture4Path", p.picture4Path);
            add(doc, item, "dm3",          p.dm3);
            add(doc, item, "details",      p.details);
        }

        TransformerFactory tf = TransformerFactory.newInstance();
        Transformer tr        = tf.newTransformer();
        tr.setOutputProperty(OutputKeys.ENCODING, "UTF-8");
        tr.setOutputProperty(OutputKeys.INDENT,   "yes");
        tr.setOutputProperty("{http://xml.apache.org/xslt}indent-amount", "2");

        StringWriter sw = new StringWriter();
        tr.transform(new DOMSource(doc), new StreamResult(sw));
        return sw.toString();
    }

    private void add(Document doc, Element parent, String tag, String value) {
        Element el = doc.createElement(tag);
        el.setTextContent(value != null ? value : "");
        parent.appendChild(el);
    }
}
