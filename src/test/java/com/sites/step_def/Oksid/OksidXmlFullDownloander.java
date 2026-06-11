package com.sites.step_def.Oksid;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.streaming.SXSSFWorkbook;
import org.jsoup.Jsoup;

import javax.xml.stream.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;

/**
 * Robust exporter: reads an XML (repeating product tag, e.g. <item>) and writes all data to XLSX.
 * - Two-pass: collect headers (scan entire XML), then export
 * - Handles nested <specs><spec><specName>/<specValue>...</spec> -> spec:<name> columns
 * - If a cell value > 32766 chars -> write to external file and store path in cell
 */
public class OksidXmlFullDownloander {

    private static final int EXCEL_CELL_CHAR_LIMIT = 32766; // safe limit for Excel
    private static final String DEFAULT_PRODUCT_TAG = "item";

    public static Path export(Path xmlPath, Path outputDir, String outputFileName) throws Exception {
        if (xmlPath == null) throw new IllegalArgumentException("xmlPath is null");
        if (!Files.exists(xmlPath)) throw new FileNotFoundException("XML file not found: " + xmlPath);
        Files.createDirectories(outputDir);

        // 1) detect product tag
        String productTag = detectProductTag(xmlPath);
        if (productTag == null) productTag = DEFAULT_PRODUCT_TAG;
        System.out.println("Detected product tag: " + productTag);

        // 2) collect all headers by scanning the entire XML once
        LinkedHashSet<String> headersSet = collectAllHeaders(xmlPath, productTag);
        if (headersSet.isEmpty()) {
            // fallback minimal headers
            headersSet.add("stockCode");
            headersSet.add("label");
        }
        // ensure combined specs column exists
        if (!headersSet.contains("specs_combined")) headersSet.add("specs_combined");

        List<String> headers = new ArrayList<>(headersSet);
        System.out.println("Headers collected: " + headers.size());

        // 3) create workbook and sheet
        Path outFile = outputDir.resolve(outputFileName.endsWith(".xlsx") ? outputFileName : outputFileName + ".xlsx");
        try (SXSSFWorkbook wb = new SXSSFWorkbook(100)) {
            Sheet sheet = wb.createSheet("products");
            // header row
            Row headerRow = sheet.createRow(0);
            CellStyle boldStyle = wb.createCellStyle();
            Font f = wb.createFont();
            f.setBold(true);
            boldStyle.setFont(f);
            for (int i = 0; i < headers.size(); i++) {
                Cell c = headerRow.createCell(i);
                c.setCellStyle(boldStyle);
                c.setCellValue(headers.get(i));
            }

            // 4) second pass: write rows
            performExport(xmlPath, productTag, headers, sheet, wb, outputDir);

            // autosize few columns (be careful performance-wise)
            int colsToAutosize = Math.min(headers.size(), 30);
            for (int i = 0; i < colsToAutosize; i++) {
                try {
                    sheet.autoSizeColumn(i);
                } catch (Throwable ignored) {}
            }

            // write to disk
            try (OutputStream os = Files.newOutputStream(outFile)) {
                wb.write(os);
            }
            wb.dispose();
        }
        System.out.println("Export finished: " + outFile.toAbsolutePath());
        return outFile;
    }

    private static String detectProductTag(Path xmlPath) {
        try {
            String head = readHead(xmlPath, 10000).toLowerCase(Locale.ROOT);
            String[] candidates = {"<item", "<urun", "<urunler", "<product", "<products", "<record", "<row"};
            for (String c : candidates) {
                if (head.contains(c)) {
                    return c.replace("<", "");
                }
            }
        } catch (Exception ex) {
            System.out.println("detectProductTag failed: " + ex.getMessage());
        }
        return null;
    }

    private static String readHead(Path p, int maxChars) throws IOException {
        try (InputStream in = Files.newInputStream(p);
             BufferedReader br = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
            char[] buf = new char[maxChars];
            int r = br.read(buf, 0, maxChars);
            return r <= 0 ? "" : new String(buf, 0, r);
        }
    }

    private static LinkedHashSet<String> collectAllHeaders(Path xmlPath, String productTag) throws Exception {
        LinkedHashSet<String> headers = new LinkedHashSet<>();
        XMLInputFactory factory = XMLInputFactory.newInstance();
        try (InputStream in = Files.newInputStream(xmlPath)) {
            XMLStreamReader reader = factory.createXMLStreamReader(in, "UTF-8");
            while (reader.hasNext()) {
                int ev = reader.next();
                if (ev == XMLStreamConstants.START_ELEMENT && reader.getLocalName().equals(productTag)) {
                    Map<String, String> item = readItemToMap(reader, productTag);
                    if (item != null) {
                        headers.addAll(item.keySet());
                    }
                }
            }
            reader.close();
        }
        return headers;
    }

    /**
     * Read a single <productTag>...</productTag> into a flattened map.
     * Consumes the stream until the matching end element.
     */
    private static Map<String, String> readItemToMap(XMLStreamReader cursor, String productTag) throws XMLStreamException {
        Map<String, String> map = new LinkedHashMap<>();
        // cursor is currently at START_ELEMENT for productTag
        while (cursor.hasNext()) {
            int ev = cursor.next();
            if (ev == XMLStreamConstants.START_ELEMENT) {
                String name = cursor.getLocalName();
                if ("specs".equalsIgnoreCase(name)) {
                    Map<String, String> specs = readSpecs(cursor);
                    // combined
                    String combined = specs.entrySet().stream()
                            .map(e -> e.getKey() + "=" + optionalString(e.getValue()))
                            .reduce((a, b) -> a + " ; " + b).orElse("");
                    map.put("specs_combined", combined);
                    for (Map.Entry<String,String> e : specs.entrySet()) {
                        String header = "spec:" + sanitizeHeader(e.getKey());
                        map.put(header, optionalString(e.getValue()));
                    }
                } else if ("details".equalsIgnoreCase(name) || "description".equalsIgnoreCase(name)) {
                    String txt = readElementText(cursor);
                    String cleaned = cleanHtml(txt);
                    map.put(name, cleaned);
                } else {
                    String txt = readElementText(cursor);
                    map.put(name, optionalString(txt));
                }
            } else if (ev == XMLStreamConstants.END_ELEMENT) {
                if (cursor.getLocalName().equals(productTag)) {
                    break;
                }
            }
        }
        return map;
    }

    private static Map<String, String> readSpecs(XMLStreamReader cursor) throws XMLStreamException {
        Map<String, String> specs = new LinkedHashMap<>();
        while (cursor.hasNext()) {
            int ev = cursor.next();
            if (ev == XMLStreamConstants.START_ELEMENT && "spec".equalsIgnoreCase(cursor.getLocalName())) {
                String specName = null, specValue = null;
                while (cursor.hasNext()) {
                    int ev2 = cursor.next();
                    if (ev2 == XMLStreamConstants.START_ELEMENT) {
                        String ln = cursor.getLocalName();
                        String txt = readElementText(cursor);
                        if ("specName".equalsIgnoreCase(ln)) specName = txt;
                        else if ("specValue".equalsIgnoreCase(ln)) specValue = txt;
                    } else if (ev2 == XMLStreamConstants.END_ELEMENT && "spec".equalsIgnoreCase(cursor.getLocalName())) {
                        break;
                    }
                }
                if (specName != null) specs.put(specName, specValue == null ? "" : specValue);
            } else if (ev == XMLStreamConstants.END_ELEMENT && "specs".equalsIgnoreCase(cursor.getLocalName())) {
                break;
            }
        }
        return specs;
    }

    // read element text including nested text and CDATA
    private static String readElementText(XMLStreamReader reader) throws XMLStreamException {
        StringBuilder sb = new StringBuilder();
        while (reader.hasNext()) {
            int ev = reader.next();
            if (ev == XMLStreamConstants.CHARACTERS || ev == XMLStreamConstants.CDATA) {
                sb.append(reader.getText());
            } else if (ev == XMLStreamConstants.START_ELEMENT) {
                sb.append(readElementText(reader));
            } else if (ev == XMLStreamConstants.END_ELEMENT) {
                break;
            }
        }
        return sb.toString().trim();
    }

    private static String sanitizeHeader(String s) {
        if (s == null) return "";
        return s.trim().replaceAll("[\\r\\n]+"," ").replaceAll("\\s{2,}", " ").replaceAll("[\\\\/:*?\"<>|]", "_");
    }

    private static String optionalString(String s) { return s == null ? "" : s; }

    private static String cleanHtml(String html) {
        if (html == null) return "";
        return Jsoup.parse(html).text().trim();
    }

    private static void performExport(Path xmlPath, String productTag, List<String> headers,
                                      Sheet sheet, SXSSFWorkbook wb, Path outputDir) throws Exception {
        XMLInputFactory factory = XMLInputFactory.newInstance();
        int rowIndex = 1;
        try (InputStream in = Files.newInputStream(xmlPath)) {
            XMLStreamReader reader = factory.createXMLStreamReader(in, "UTF-8");
            while (reader.hasNext()) {
                int ev = reader.next();
                if (ev == XMLStreamConstants.START_ELEMENT && reader.getLocalName().equals(productTag)) {
                    Map<String, String> item = readItemToMap(reader, productTag);
                    if (item == null) continue;
                    Row row = sheet.createRow(rowIndex++);
                    for (int ci = 0; ci < headers.size(); ci++) {
                        String key = headers.get(ci);
                        String val = item.getOrDefault(key, "");
                        if (val == null) val = "";

                        Cell cell = row.createCell(ci);
                        // if too long -> external file
                        if (val.length() > EXCEL_CELL_CHAR_LIMIT) {
                            Path longDir = outputDir.resolve("long-values");
                            Files.createDirectories(longDir);
                            String safeFileName = "row-" + (rowIndex-1) + "-" + sanitizeHeader(key) + ".txt";
                            Path out = longDir.resolve(safeFileName);
                            Files.write(out, val.getBytes(StandardCharsets.UTF_8));
                            cell.setCellValue("[LONG_TEXT_FILE] " + out.toAbsolutePath().toString());
                        } else {
                            if (looksNumeric(val)) {
                                try {
                                    double d = Double.parseDouble(val.replace(",", "."));
                                    cell.setCellValue(d);
                                } catch (NumberFormatException nfe) {
                                    cell.setCellValue(val);
                                }
                            } else {
                                cell.setCellValue(val);
                            }
                        }
                    }
                }
            }
            reader.close();
        }
    }

    private static boolean looksNumeric(String s) {
        if (s == null) return false;
        s = s.trim();
        if (s.isEmpty()) return false;
        return s.matches("^-?\\d+(?:[\\.,]\\d+)?$");
    }
}
