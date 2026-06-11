package com.sites.step_def.Kadioglu;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.streaming.SXSSFWorkbook;

import javax.xml.stream.XMLInputFactory;
import javax.xml.stream.XMLStreamConstants;
import javax.xml.stream.XMLStreamReader;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.text.SimpleDateFormat;
import java.util.*;

/**
 * productTag param: Urun gibi.
 */
public class StaxToXlsxExporter {

    public static Path export(Path xmlFile, List<String> headers, String productTag, String outputDir) throws Exception {
        if (headers == null || headers.isEmpty()) throw new IllegalArgumentException("headers empty");
        XMLInputFactory factory = XMLInputFactory.newInstance();
        int rowNum = 1;

        try (SXSSFWorkbook wb = new SXSSFWorkbook(100)) {
            wb.setCompressTempFiles(true);
            Sheet sh = wb.createSheet("Products");

            Row hr = sh.createRow(0);
            for (int c = 0; c < headers.size(); c++) {
                Cell cell = hr.createCell(c, CellType.STRING);
                cell.setCellValue(headers.get(c));
            }

            Map<String, Integer> headerIndex = new HashMap<>();
            for (int i = 0; i < headers.size(); i++) headerIndex.put(headers.get(i), i);

            try (InputStream in = Files.newInputStream(xmlFile)) {
                XMLStreamReader r = factory.createXMLStreamReader(in, "UTF-8");
                List<String> path = new ArrayList<>();
                boolean inProduct = false;
                String productName = null;
                int productDepth = -1;
                Map<String, List<String>> collected = null;

                while (r.hasNext()) {
                    int ev = r.next();
                    if (ev == XMLStreamConstants.START_ELEMENT) {
                        String local = r.getLocalName();
                        path.add(local);

                        if (!inProduct && local.equalsIgnoreCase(productTag)) {
                            inProduct = true;
                            productName = local;
                            productDepth = path.size() - 1;
                            collected = new LinkedHashMap<>();
                        } else if (inProduct && collected != null) {
                            int from = productDepth + 1;
                            if (from < path.size()) {
                                String key = String.join(".", path.subList(from, path.size()));
                                // ensure key present
                                collected.computeIfAbsent(key, k -> new ArrayList<>());
                                // attributes
                                for (int a = 0; a < r.getAttributeCount(); a++) {
                                    String attrName = r.getAttributeLocalName(a);
                                    String attrKey = key + "@" + attrName;
                                    String attrVal = r.getAttributeValue(a);
                                    collected.computeIfAbsent(attrKey, k -> new ArrayList<>()).add(attrVal == null ? "" : attrVal);
                                }
                            }
                        }
                    } else if (ev == XMLStreamConstants.CHARACTERS || ev == XMLStreamConstants.CDATA) {
                        if (inProduct && collected != null) {
                            String t = r.getText();
                            if (t != null) {
                                t = t.trim();
                                if (!t.isEmpty()) {
                                    int from = productDepth + 1;
                                    if (from < path.size()) {
                                        String key = String.join(".", path.subList(from, path.size()));
                                        collected.computeIfAbsent(key, k -> new ArrayList<>()).add(t);
                                    }
                                }
                            }
                        }
                    } else if (ev == XMLStreamConstants.END_ELEMENT) {
                        String local = r.getLocalName();
                        if (inProduct && productName != null && local.equalsIgnoreCase(productName)) {
                            // write row
                            Row row = sh.createRow(rowNum++);
                            for (Map.Entry<String, List<String>> e : collected.entrySet()) {
                                String key = e.getKey();
                                int col = headerIndex.getOrDefault(key, -1);
                                if (col >= 0) {
                                    String joined = String.join(" | ", e.getValue());
                                    Cell c = row.createCell(col, CellType.STRING);
                                    c.setCellValue(joined);
                                }
                            }
                            // reset
                            collected = null;
                            inProduct = false;
                            productName = null;
                            productDepth = -1;
                        }
                        if (!path.isEmpty()) path.remove(path.size() - 1);
                    }
                }
                r.close();
            }

            String timestamp = new SimpleDateFormat("yyyyMMdd_HHmm").format(new Date());
            Path out = Path.of(outputDir, "KadiogluFull" + timestamp + ".xlsx");
            try (FileOutputStream fos = new FileOutputStream(out.toFile())) {
                wb.write(fos);
            }
            wb.dispose();
            return out;
        }
    }
}
