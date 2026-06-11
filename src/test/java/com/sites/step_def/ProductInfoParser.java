package com.sites.step_def;


import org.w3c.dom.*;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class ProductInfoParser {
    public List<ProductInfo> parse(String xmlContent) throws Exception {
        List<ProductInfo> products = new ArrayList<>();

        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        DocumentBuilder builder = factory.newDocumentBuilder();
        Document doc = builder.parse(new ByteArrayInputStream(xmlContent.getBytes(StandardCharsets.UTF_8)));
        doc.getDocumentElement().normalize();

        NodeList items = doc.getElementsByTagName("item");

        for (int i = 0; i < items.getLength(); i++) {
            Element item = (Element) items.item(i);

            String stockCode = getTagValue(item, "barcode");
            String label = getTagValue(item, "label");
            double buyingPrice = Double.parseDouble(getTagValue(item, "buyingPrice"));
            int stockAmount = Integer.parseInt(getTagValue(item, "stockAmount"));
            String currency=getTagValue(item, "currencyAbbr");
           // if (stockAmount == 0) stockAmount = -1; // -1 kontrolü

            products.add(new ProductInfo(stockCode, label, buyingPrice, stockAmount, currency));
        }

        return products;
    }

    private String getTagValue(Element element, String tagName) {
        NodeList nodeList = element.getElementsByTagName(tagName);
        if (nodeList.getLength() > 0 && nodeList.item(0) != null) {
            return nodeList.item(0).getTextContent();
        }
        return "";
    }
}
