package com.sites.step_def.Oksid;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.select.Elements;
import org.w3c.dom.*;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.zip.GZIPInputStream;

public class OksitXmlFullDownload {

    private static final int MAX_REDIRECTS = 5;

//    public static void main(String[] args) throws Exception {
//        String xmlUrl = "https://www.oksid.com.tr/services/bayixmlgenel.php?key=d948853d-9dd4-dd91-0616-310e545570f5&p=ideasoft&d=1";
//        String xmlContent = downloadXml(xmlUrl, 0);
//        List<Map<String, String>> items = parseXml(xmlContent);
//        exportToExcel(items, "output.xlsx");
//        System.out.println("✅ XML başarıyla Excel'e aktarıldı.");
//    }

    // XML indir
    public static String downloadXml(String urlStr, int redirectCount) throws Exception {
        if (redirectCount > MAX_REDIRECTS) {
            throw new IOException("Too many redirects: " + urlStr);
        }

        URL url = new URL(urlStr);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();

        conn.setRequestProperty("Accept", "application/xml, text/xml, text/html, */*;q=0.1");
        conn.setRequestProperty("User-Agent", "Mozilla/5.0 (Java) XmlFetcher/1.0");
        conn.setRequestProperty("Accept-Encoding", "gzip");
        conn.setConnectTimeout(10 * 1000);
        conn.setReadTimeout(10 * 1000);
        conn.setInstanceFollowRedirects(false);
        conn.setRequestMethod("GET");

        int status = conn.getResponseCode();

        if (status == HttpURLConnection.HTTP_MOVED_TEMP
                || status == HttpURLConnection.HTTP_MOVED_PERM
                || status == HttpURLConnection.HTTP_SEE_OTHER) {
            String newUrl = conn.getHeaderField("Location");
            if (newUrl == null) throw new IOException("Redirect without Location header");
            URL redirectUrl = new URL(url, newUrl);
            conn.disconnect();
            return downloadXml(redirectUrl.toString(), redirectCount + 1);
        }

        if (status != HttpURLConnection.HTTP_OK) {
            InputStream err = conn.getErrorStream();
            if (err == null) err = conn.getInputStream();
            String debug = readStreamToString(err);
            throw new IOException("HTTP error: " + status + " url: " + urlStr + " snippet: " + (debug == null ? "" : debug.substring(0, Math.min(800, debug.length()))));
        }

        InputStream in = conn.getInputStream();
        if ("gzip".equalsIgnoreCase(conn.getContentEncoding())) {
            in = new GZIPInputStream(in);
        }

        String body = readStreamToString(in);

        String contentType = conn.getContentType();
        if (contentType != null && contentType.toLowerCase().contains("xml")) {
            return body;
        }

        String trimmed = body.stripLeading();
        if (trimmed.startsWith("<?xml") || trimmed.startsWith("<root") || trimmed.startsWith("<item")) {
            return body;
        }

        // HTML içerikten XML bulmaya çalış
        Document js = Jsoup.parse(body, urlStr);
        Elements aLinks = js.select("a[href]");
        for (org.jsoup.nodes.Element a : aLinks) {
            String href = a.attr("abs:href");
            if (href.toLowerCase().contains(".xml")) {
                return downloadXml(href, redirectCount + 1);
            }
        }

        return body;
    }

    private static String readStreamToString(InputStream in) throws IOException {
        if (in == null) return "";
        try (BufferedReader br = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = br.readLine()) != null) {
                sb.append(line).append('\n');
            }
            return sb.toString();
        }
    }

    // XML parse et
    public static List<Map<String, String>> parseXml(String xmlContent) throws Exception {
        List<Map<String, String>> itemList = new ArrayList<>();

        DocumentBuilderFactory dbFactory = DocumentBuilderFactory.newInstance();
        DocumentBuilder dBuilder = dbFactory.newDocumentBuilder();
        InputStream is = new ByteArrayInputStream(xmlContent.getBytes(StandardCharsets.UTF_8));
        org.w3c.dom.Document doc = dBuilder.parse(is);
        doc.getDocumentElement().normalize();

        NodeList items = doc.getElementsByTagName("item");

        for (int i = 0; i < items.getLength(); i++) {
            Element item = (Element) items.item(i);
            Map<String, String> dataMap = new LinkedHashMap<>();

            NodeList children = item.getChildNodes();
            for (int j = 0; j < children.getLength(); j++) {
                Node node = children.item(j);
                if (node.getNodeType() == Node.ELEMENT_NODE) {
                    if (node.getNodeName().equals("specs")) {
                        NodeList specs = ((Element) node).getElementsByTagName("spec");
                        for (int k = 0; k < specs.getLength(); k++) {
                            Element spec = (Element) specs.item(k);
                            String specName = getTagValue(spec, "specName");
                            String specValue = getTagValue(spec, "specValue");
                            if (specName != null && specValue != null) {
                                dataMap.put("spec_" + specName.trim(), specValue.trim());
                            }
                        }
                    } else {
                        dataMap.put(node.getNodeName(), node.getTextContent().trim());
                    }
                }
            }

            itemList.add(dataMap);
        }

        return itemList;
    }

    private static String getTagValue(Element parent, String tagName) {
        NodeList nodes = parent.getElementsByTagName(tagName);
        if (nodes.getLength() > 0) {
            return nodes.item(0).getTextContent().trim();
        }
        return null;
    }

    // Excel'e yaz
    public static void exportToExcel(List<Map<String, String>> items, String fileName) throws IOException {
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("XML Export");

        if (items.isEmpty()) return;

        Set<String> headersSet = new LinkedHashSet<>();
        for (Map<String, String> map : items) {
            headersSet.addAll(map.keySet());
        }

        List<String> headers = new ArrayList<>(headersSet);

        Row headerRow = sheet.createRow(0);
        for (int i = 0; i < headers.size(); i++) {
            headerRow.createCell(i).setCellValue(headers.get(i));
        }

        for (int i = 0; i < items.size(); i++) {
            Row row = sheet.createRow(i + 1);
            Map<String, String> data = items.get(i);
            for (int j = 0; j < headers.size(); j++) {
                String value = data.getOrDefault(headers.get(j), "");
                row.createCell(j).setCellValue(value);
            }
        }

        for (int i = 0; i < headers.size(); i++) {
            sheet.autoSizeColumn(i);
        }

        try (FileOutputStream fileOut = new FileOutputStream(fileName)) {
            workbook.write(fileOut);
        }

        workbook.close();
    }
}
