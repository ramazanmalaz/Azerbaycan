package com.sites.step_def.Kadioglu;

import com.sites.step_def.ProductInfo;
import org.w3c.dom.*;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;



    public class XmlFetcherKadioglu {

        public List<ProductInfo> fetch(String xmlContent, String branchName) throws Exception {
            List<ProductInfo> products = new ArrayList<>();

            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document doc = builder.parse(new ByteArrayInputStream(xmlContent.getBytes(StandardCharsets.UTF_8)));
            doc.getDocumentElement().normalize();

            NodeList urunList = doc.getElementsByTagName("Urun");

            for (int i = 0; i < urunList.getLength(); i++) {
                Element urunElement = (Element) urunList.item(i);

                String barkod = getTagValue(urunElement, "Barkod");
                String label = getTagValue(urunElement, "UrunAciklama");
                double buyingPrice = parseDoubleSafe(getTagValue(urunElement, "Fiyat"));
                int stockAmount = parseIntSafe(getTagValue(urunElement, "Stok"));
                String currency=getTagValue(urunElement, "DovizTuru");



//                if (stockAmount == 0) stockAmount = -1; // senin kuralına uygun

                products.add(new ProductInfo(barkod, label, buyingPrice, stockAmount, currency));
            }

            return products;
        }

        private String getTagValue(Element element, String tagName) {
            NodeList nlList = element.getElementsByTagName(tagName);
            if (nlList != null && nlList.getLength() > 0) {
                Node node = nlList.item(0);
                if (node != null && node.getFirstChild() != null) {
                    return node.getFirstChild().getNodeValue().trim();
                }
            }
            return "";
        }

        private double parseDoubleSafe(String value) {
            if (value == null || value.isEmpty()) return 0.0;
            try {
                return Double.parseDouble(value.replace(",", "."));
            } catch (NumberFormatException e) {
                return 0.0;
            }
        }

        private int parseIntSafe(String value) {
            if (value == null || value.isEmpty()) return 0;
            try {
                return Integer.parseInt(value);
            } catch (NumberFormatException e) {
                return 0;
            }
        }
    }




