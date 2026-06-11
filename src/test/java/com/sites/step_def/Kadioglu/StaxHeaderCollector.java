package com.sites.step_def.Kadioglu;


import javax.xml.stream.XMLInputFactory;
import javax.xml.stream.XMLStreamConstants;
import javax.xml.stream.XMLStreamReader;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

/**
 * Product tag adı verilir (ör "Urun"). Bu tag içinde element path'lerini ve attribute'ları toplar.
 */
public class StaxHeaderCollector {

    public static List<String> collectHeaders(Path xmlFile, String productTag) throws Exception {
        if (productTag == null || productTag.isEmpty()) {
            throw new IllegalArgumentException("productTag cannot be null");
        }

        LinkedHashSet<String> headers = new LinkedHashSet<>();
        XMLInputFactory factory = XMLInputFactory.newInstance();

        try (InputStream in = Files.newInputStream(xmlFile)) {
            XMLStreamReader r = factory.createXMLStreamReader(in, "UTF-8");
            List<String> path = new ArrayList<>();
            boolean inProduct = false;
            String productName = null;
            int productDepth = -1;

            while (r.hasNext()) {
                int ev = r.next();
                if (ev == XMLStreamConstants.START_ELEMENT) {
                    String local = r.getLocalName();
                    path.add(local);

                    if (!inProduct && local.equalsIgnoreCase(productTag)) {
                        inProduct = true;
                        productName = local;
                        productDepth = path.size() - 1;
                    } else if (inProduct) {
                        int from = productDepth + 1;
                        if (from < path.size()) {
                            String key = String.join(".", path.subList(from, path.size()));
                            headers.add(key);
                            // attributes
                            for (int a = 0; a < r.getAttributeCount(); a++) {
                                String attrName = r.getAttributeLocalName(a);
                                headers.add(key + "@" + attrName);
                            }
                        }
                    }
                } else if (ev == XMLStreamConstants.END_ELEMENT) {
                    String local = r.getLocalName();
                    if (inProduct && productName != null && local.equalsIgnoreCase(productName)) {
                        inProduct = false;
                        productName = null;
                        productDepth = -1;
                    }
                    if (!path.isEmpty()) path.remove(path.size() - 1);
                } else if (ev == XMLStreamConstants.CHARACTERS || ev == XMLStreamConstants.CDATA) {
                    // optionally capture leaf text as header if nobody added
                    if (inProduct) {
                        int from = productDepth + 1;
                        if (from < path.size()) {
                            String key = String.join(".", path.subList(from, path.size()));
                            headers.add(key);
                        }
                    }
                }
            }
            r.close();
        }

        return new ArrayList<>(headers);
    }
}
