package com.sites.step_def;

import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.w3c.dom.Document;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.*;
import java.nio.ByteBuffer;
import java.nio.charset.*;
import java.nio.file.*;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * ExcelMergerSimple (REVISED)
 *
 * - Tüm .xls / .xlsx / XML-Spreadsheet-2003 (XML) / HTML-table / CSV türlerini algılar.
 * - BOM ve encoding tespiti yapar (UTF-8, UTF-16LE, UTF-16BE, ASCII).
 * - Eğer dosya OLE2 (binary .xls) ise HSSFWorkbook ile açar.
 * - Eğer .xlsx (zip) ise XSSFWorkbook ile açar.
 * - Eğer text tabanlı ise önce XML parse denenir, sonra HTML table parse, en son CSV/TSV parse.
 *
 * İçinde 5 farklı "merge" metodu var (farklı kullanım senaryoları için).
 *
 * KULLANIM: main() altındaki örneğe bak.
 */
public class ExcelMergerSimple {

    // ---------- Dosya tipleri için imza kontrolü ----------
    private static final byte[] OLE2_MAGIC = new byte[]{(byte)0xD0, (byte)0xCF, 0x11, (byte)0xE0, (byte)0xA1, (byte)0xB1, 0x1A, (byte)0xE1};
    private static final byte[] ZIP_MAGIC = new byte[]{0x50, 0x4B, 0x03, 0x04}; // PK..

    private enum FileKind { OLE2, ZIP, XML_TEXT, HTML_TEXT, CSV_TEXT, UNKNOWN }

    // ----------------- PUBLIC MERGE METHODS (5 varyant) -----------------

    /**
     * Variant 1: Tek satırlı kolay merge. (Küçük-orta dosya setleri)
     */
    public void mergeSimple(Path sourceDir, Path targetFile) throws Exception {
        List<Path> files = listExcelFiles(sourceDir);
        LinkedHashSet<String> headers = collectHeadersAuto(files);
        writeMergedByHeaders(files, targetFile, new ArrayList<>(headers));
    }

    /**
     * Variant 2: Dedicate detection + robust parsing (en güvende olan).
     */
    public void mergeWithDetection(Path sourceDir, Path targetFile) throws Exception {
        List<Path> files = listExcelFiles(sourceDir);
        LinkedHashSet<String> headers = new LinkedHashSet<>();
        for (Path f : files) {
            try {
                headers.addAll(extractHeadersRobust(f));
            } catch (Exception e) {
                System.err.println("⚠️ Header okunamadı -> " + f.getFileName() + " : " + e.getMessage());
            }
        }
        writeMergedByHeaders(files, targetFile, new ArrayList<>(headers));
    }

    /**
     * Variant 3: Streaming-friendly (okuma normal, yazma SXSSFWorkbook önerilir; burada XSSF ile basit).
     */
    public void mergeStreaming(Path sourceDir, Path targetFile) throws Exception {
        // Not: burada yine detection kullanıyoruz; ancak çıktı büyükse SXSSFWorkbook tercih et.
        mergeWithDetection(sourceDir, targetFile);
    }

    /**
     * Variant 4: Merge ve kaynak dosya adını her satıra ekle (hangi dosyadan geldiğini tutmak için).
     */
    public void mergeIncludeSourceColumn(Path sourceDir, Path targetFile) throws Exception {
        List<Path> files = listExcelFiles(sourceDir);
        LinkedHashSet<String> headers = new LinkedHashSet<>();
        for (Path f : files) {
            try {
                headers.addAll(extractHeadersRobust(f));
            } catch (Exception e) {
                System.err.println("⚠️ Header okunamadı -> " + f.getFileName() + " : " + e.getMessage());
            }
        }
        // add extra column at last
        List<String> headerList = new ArrayList<>(headers);
        headerList.add("SourceFile");
        // now write rows, adding source filename to each row
        writeMergedWithSource(files, targetFile, headerList);
    }

    /**
     * Variant 5: Modular flow - collect headers, then write - exposes two-step API.
     */
    public void mergeModular(Path sourceDir, Path targetFile) throws Exception {
        List<Path> files = listExcelFiles(sourceDir);
        List<String> headerList = new ArrayList<>(collectHeadersAuto(files));
        writeMergedByHeaders(files, targetFile, headerList);
    }

    // ----------------- Helper methods -----------------

    // list .xls and .xlsx files (sorted)
    private List<Path> listExcelFiles(Path sourceDir) throws IOException {
        if (!Files.isDirectory(sourceDir)) throw new IllegalArgumentException("sourceDir must be dir: " + sourceDir);
        try (Stream<Path> s = Files.list(sourceDir)) {
            return s.filter(p -> !Files.isDirectory(p))
                    .filter(p -> p.getFileName().toString().toLowerCase().matches(".*\\.(xls|xlsx)$"))
                    .sorted()
                    .collect(Collectors.toList());
        }
    }

    // Collect headers automatically: robust approach
    private LinkedHashSet<String> collectHeadersAuto(List<Path> files) {
        LinkedHashSet<String> headers = new LinkedHashSet<>();
        for (Path f : files) {
            try {
                headers.addAll(extractHeadersRobust(f));
            } catch (Exception e) {
                System.err.println("⚠️ Header okunamadı -> " + f.getFileName() + " : " + e.getMessage());
            }
        }
        return headers;
    }

    // Write merged file given headerList. Uses XSSFWorkbook for output.
    private void writeMergedByHeaders(List<Path> files, Path targetFile, List<String> headerList) throws Exception {
        if (Files.exists(targetFile) && Files.isDirectory(targetFile))
            throw new IOException("Target must be a file path, not a directory: " + targetFile);

        Workbook targetWb = new XSSFWorkbook();
        Sheet sheet = targetWb.createSheet("Merged");
        Row h = sheet.createRow(0);
        for (int i = 0; i < headerList.size(); i++) h.createCell(i).setCellValue(headerList.get(i));
        int outRow = 1;

        for (Path f : files) {
            List<Map<String, String>> rows = extractDataRobust(f);
            for (Map<String, String> map : rows) {
                Row r = sheet.createRow(outRow++);
                for (int i = 0; i < headerList.size(); i++) {
                    r.createCell(i).setCellValue(map.getOrDefault(headerList.get(i), ""));
                }
            }
        }

        // autosize (küçük-makro olmayan setlerde OK)
        for (int i = 0; i < headerList.size(); i++) {
            try { sheet.autoSizeColumn(i); } catch (Exception ignore) {}
        }

        try (OutputStream os = Files.newOutputStream(targetFile)) {
            targetWb.write(os);
        }
        targetWb.close();
        System.out.println("Merged written to: " + targetFile.toAbsolutePath());
    }

    // write merged with source filename column
    private void writeMergedWithSource(List<Path> files, Path targetFile, List<String> headerList) throws Exception {
        if (Files.exists(targetFile) && Files.isDirectory(targetFile))
            throw new IOException("Target must be a file path, not a directory: " + targetFile);

        Workbook wb = new XSSFWorkbook();
        Sheet sheet = wb.createSheet("Merged");
        Row h = sheet.createRow(0);
        for (int i = 0; i < headerList.size(); i++) h.createCell(i).setCellValue(headerList.get(i));

        int outRow = 1;
        for (Path f : files) {
            List<Map<String, String>> rows = extractDataRobust(f);
            for (Map<String, String> map : rows) {
                Row r = sheet.createRow(outRow++);
                for (int i = 0; i < headerList.size() - 1; i++) {
                    r.createCell(i).setCellValue(map.getOrDefault(headerList.get(i), ""));
                }
                // last column = source filename
                r.createCell(headerList.size() - 1).setCellValue(f.getFileName().toString());
            }
        }

        try (OutputStream os = Files.newOutputStream(targetFile)) { wb.write(os); }
        wb.close();
        System.out.println("Merged with source written to: " + targetFile.toAbsolutePath());
    }

    // ----------------- Robust extraction (detection + parsing) -----------------

    // Extract headers robustly from various formats
    private List<String> extractHeadersRobust(Path file) throws Exception {
        FileKind kind = detectFileKind(file);
        switch (kind) {
            case OLE2:
                return headersFromBinaryXls(file);
            case ZIP:
                return headersFromXlsx(file);
            case XML_TEXT:
                return parseXmlSpreadsheetHeaders(file);
            case HTML_TEXT:
                return parseHtmlTableHeaders(file);
            case CSV_TEXT:
                return parseCsvHeaders(file);
            default:
                throw new IOException("Unknown file kind for headers: " + file.getFileName());
        }
    }

    // Extract data rows robustly
    private List<Map<String, String>> extractDataRobust(Path file) throws Exception {
        FileKind kind = detectFileKind(file);
        switch (kind) {
            case OLE2:
                return dataFromBinaryXls(file);
            case ZIP:
                return dataFromXlsx(file);
            case XML_TEXT:
                return parseXmlSpreadsheetData(file);
            case HTML_TEXT:
                return parseHtmlTableData(file);
            case CSV_TEXT:
                return parseCsvData(file);
            default:
                throw new IOException("Unknown file kind for data: " + file.getFileName());
        }
    }

    // ---------- detection helpers ----------

    private FileKind detectFileKind(Path file) throws IOException {
        // read first up to 16 bytes
        byte[] head = new byte[16];
        try (InputStream is = Files.newInputStream(file)) {
            int read = is.read(head);
            if (read < 0) read = 0;
        } catch (Exception e) {
            throw new IOException("Cannot read file header: " + e.getMessage(), e);
        }

        if (startsWith(head, OLE2_MAGIC)) return FileKind.OLE2;
        if (startsWith(head, ZIP_MAGIC)) return FileKind.ZIP;

        // check for BOMs and xml/HTML characters
        Charset detected = detectCharsetFromBom(head);
        String snippet = readSnippet(file, detected);

        if (snippet == null) return FileKind.UNKNOWN;
        String low = snippet.trim().toLowerCase();
        if (low.startsWith("<?xml") || low.contains("<ss:workbook") || low.contains("<workbook") || low.contains("<worksheet")) return FileKind.XML_TEXT;
        if (low.startsWith("<html") || low.contains("<table") || low.contains("<!doctype html")) return FileKind.HTML_TEXT;
        if (low.contains(",") || low.contains(";") || low.contains("\t")) return FileKind.CSV_TEXT;

        return FileKind.UNKNOWN;
    }

    private boolean startsWith(byte[] data, byte[] magic) {
        if (data == null || data.length < magic.length) return false;
        for (int i = 0; i < magic.length; i++) {
            if (data[i] != magic[i]) return false;
        }
        return true;
    }

    // detect simple BOM-based charset
    private Charset detectCharsetFromBom(byte[] head) {
        if (head.length >= 3 && (head[0] & 0xFF) == 0xEF && (head[1] & 0xFF) == 0xBB && (head[2] & 0xFF) == 0xBF)
            return StandardCharsets.UTF_8;
        if (head.length >= 2 && (head[0] & 0xFF) == 0xFF && (head[1] & 0xFF) == 0xFE)
            return StandardCharsets.UTF_16LE;
        if (head.length >= 2 && (head[0] & 0xFF) == 0xFE && (head[1] & 0xFF) == 0xFF)
            return StandardCharsets.UTF_16BE;
        // fallback: try UTF-8 (most likely) but also consider windows-1254/ANSI if needed
        return StandardCharsets.UTF_8;
    }

    // read a small snippet of file with given charset (handles BOM)
    private String readSnippet(Path file, Charset cs) {
        try {
            byte[] bytes = Files.readAllBytes(file);
            // if UTF-16LE/BE BOM present, let new String handle it; otherwise specify charset
            return new String(bytes, cs);
        } catch (Exception e) {
            return null;
        }
    }

    // ---------- Binary .xls and .xlsx parsing ----------

    private List<String> headersFromBinaryXls(Path file) throws IOException {
        try (InputStream is = Files.newInputStream(file); Workbook wb = new HSSFWorkbook(is)) {
            return headersFromWorkbook(wb);
        }
    }
    private List<Map<String, String>> dataFromBinaryXls(Path file) throws IOException {
        try (InputStream is = Files.newInputStream(file); Workbook wb = new HSSFWorkbook(is)) {
            return dataFromWorkbook(wb);
        }
    }

    private List<String> headersFromXlsx(Path file) throws IOException {
        try (InputStream is = Files.newInputStream(file); Workbook wb = new XSSFWorkbook(is)) {
            return headersFromWorkbook(wb);
        }
    }
    private List<Map<String, String>> dataFromXlsx(Path file) throws IOException {
        try (InputStream is = Files.newInputStream(file); Workbook wb = new XSSFWorkbook(is)) {
            return dataFromWorkbook(wb);
        }
    }

    private List<String> headersFromWorkbook(Workbook wb) {
        Sheet s = wb.getSheetAt(0);
        Row hr = s.getRow(0);
        List<String> hlist = new ArrayList<>();
        if (hr == null) return hlist;
        for (Cell c : hr) hlist.add(getCellStringValue(c).trim());
        return hlist;
    }
    private List<Map<String,String>> dataFromWorkbook(Workbook wb) {
        Sheet s = wb.getSheetAt(0);
        Row headerRow = s.getRow(0);
        List<Map<String,String>> res = new ArrayList<>();
        if (headerRow == null) return res;
        int last = s.getLastRowNum();
        for (int r = 1; r <= last; r++) {
            Row row = s.getRow(r);
            if (row == null) continue;
            Map<String,String> map = new HashMap<>();
            for (int ci = 0; ci < headerRow.getLastCellNum(); ci++) {
                String header = getCellStringValue(headerRow.getCell(ci)).trim();
                String value = getCellStringValue(row.getCell(ci));
                if (!header.isEmpty()) map.put(header, value);
            }
            res.add(map);
        }
        return res;
    }

    // ---------- XML Spreadsheet 2003 parsing ----------
    private List<String> parseXmlSpreadsheetHeaders(Path file) throws Exception {
        Document doc = readXmlDocument(file);
        // look for <Row> first row and <Data> elements within
        org.w3c.dom.NodeList rows = doc.getElementsByTagName("Row");
        if (rows.getLength() == 0) return Collections.emptyList();
        org.w3c.dom.Element first = (org.w3c.dom.Element) rows.item(0);
        org.w3c.dom.NodeList dataNodes = first.getElementsByTagName("Data");
        List<String> headers = new ArrayList<>();
        for (int i = 0; i < dataNodes.getLength(); i++) headers.add(dataNodes.item(i).getTextContent().trim());
        return headers;
    }

    private List<Map<String,String>> parseXmlSpreadsheetData(Path file) throws Exception {
        Document doc = readXmlDocument(file);
        org.w3c.dom.NodeList rows = doc.getElementsByTagName("Row");
        List<Map<String,String>> result = new ArrayList<>();
        if (rows.getLength() < 2) return result;
        // header
        List<String> headers = parseXmlSpreadsheetHeaders(file);
        for (int r = 1; r < rows.getLength(); r++) {
            org.w3c.dom.Element row = (org.w3c.dom.Element) rows.item(r);
            org.w3c.dom.NodeList dataNodes = row.getElementsByTagName("Data");
            Map<String,String> map = new HashMap<>();
            for (int c = 0; c < dataNodes.getLength() && c < headers.size(); c++) {
                map.put(headers.get(c), dataNodes.item(c).getTextContent().trim());
            }
            result.add(map);
        }
        return result;
    }

    private Document readXmlDocument(Path file) throws Exception {
        DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
        dbf.setIgnoringElementContentWhitespace(true);
        DocumentBuilder db = dbf.newDocumentBuilder();
        try (InputStream is = Files.newInputStream(file)) {
            return db.parse(is);
        }
    }

    // ---------- HTML table parsing (Jsoup) ----------
    private List<String> parseHtmlTableHeaders(Path file) throws IOException {
        String content = readFileAsStringWithBomAuto(file);
        org.jsoup.nodes.Document doc = Jsoup.parse(content);
        Element table = doc.selectFirst("table");
        if (table == null) return Collections.emptyList();
        Elements ths = table.select("tr").first().select("th,td");
        List<String> headers = new ArrayList<>();
        for (Element th : ths) headers.add(th.text().trim());
        return headers;
    }

    private List<Map<String,String>> parseHtmlTableData(Path file) throws IOException {
        String content = readFileAsStringWithBomAuto(file);
        org.jsoup.nodes.Document doc = Jsoup.parse(content);
        Element table = doc.selectFirst("table");
        List<Map<String,String>> result = new ArrayList<>();
        if (table == null) return result;
        Elements rows = table.select("tr");
        if (rows.isEmpty()) return result;
        // header row = first tr
        Elements headerCells = rows.get(0).select("th,td");
        List<String> headers = headerCells.stream().map(Element::text).map(String::trim).collect(Collectors.toList());
        for (int i = 1; i < rows.size(); i++) {
            Elements cols = rows.get(i).select("td,th");
            Map<String,String> map = new HashMap<>();
            for (int c = 0; c < cols.size() && c < headers.size(); c++) {
                map.put(headers.get(c), cols.get(c).text().trim());
            }
            result.add(map);
        }
        return result;
    }

    // ---------- CSV/TSV parsing ----------
    private List<String> parseCsvHeaders(Path file) throws IOException {
        List<String[]> rows = parseCsvLike(file);
        if (rows.isEmpty()) return Collections.emptyList();
        return Arrays.stream(rows.get(0)).map(String::trim).collect(Collectors.toList());
    }

    private List<Map<String,String>> parseCsvData(Path file) throws IOException {
        List<String[]> rows = parseCsvLike(file);
        List<Map<String,String>> res = new ArrayList<>();
        if (rows.size() < 2) return res;
        String[] headers = rows.get(0);
        for (int r = 1; r < rows.size(); r++) {
            String[] cols = rows.get(r);
            Map<String,String> map = new HashMap<>();
            for (int c = 0; c < cols.length && c < headers.length; c++) {
                map.put(headers[c].trim(), cols[c].trim());
            }
            res.add(map);
        }
        return res;
    }

    // very simple CSV/TSV detection and split (no quote handling)
    private List<String[]> parseCsvLike(Path file) throws IOException {
        String content = readFileAsStringWithBomAuto(file);
        String[] lines = content.split("\\r?\\n");
        String sep = "\t";
        int maxTabs = Arrays.stream(lines).mapToInt(l -> l.length() - l.replace("\t", "").length()).max().orElse(0);
        if (maxTabs == 0) {
            int maxCommas = Arrays.stream(lines).mapToInt(l -> l.length() - l.replace(",", "").length()).max().orElse(0);
            if (maxCommas > 0) sep = ",";
            else {
                int maxSemi = Arrays.stream(lines).mapToInt(l -> l.length() - l.replace(";", "").length()).max().orElse(0);
                if (maxSemi > 0) sep = ";";
                else sep = ","; // fallback
            }
        }
        List<String[]> rows = new ArrayList<>();
        for (String line : lines) rows.add(line.split(sep, -1));
        return rows;
    }

    // ---------- Utility ----------

    // read entire file content as string, handling BOM and encoding detection automatically
    private String readFileAsStringWithBomAuto(Path file) throws IOException {
        byte[] bytes = Files.readAllBytes(file);
        if (bytes.length >= 3 && (bytes[0] & 0xFF) == 0xEF && (bytes[1] & 0xFF) == 0xBB && (bytes[2] & 0xFF) == 0xBF) {
            return new String(bytes, StandardCharsets.UTF_8);
        }
        if (bytes.length >= 2 && (bytes[0] & 0xFF) == 0xFF && (bytes[1] & 0xFF) == 0xFE) {
            // UTF-16LE BOM
            return new String(bytes, StandardCharsets.UTF_16LE);
        }
        if (bytes.length >= 2 && (bytes[0] & 0xFF) == 0xFE && (bytes[1] & 0xFF) == 0xFF) {
            // UTF-16BE BOM
            return new String(bytes, StandardCharsets.UTF_16BE);
        }
        // fallback: try UTF-8, if that yields weird chars we could fallback to windows-1254
        return new String(bytes, StandardCharsets.UTF_8);
    }

    private String getCellStringValue(Cell c) {
        if (c == null) return "";
        switch (c.getCellType()) {
            case STRING: return c.getStringCellValue();
            case NUMERIC:
                if (DateUtil.isCellDateFormatted(c)) return c.getDateCellValue().toString();
                double d = c.getNumericCellValue();
                if (d == Math.rint(d)) return String.valueOf((long)d);
                return String.valueOf(d);
            case BOOLEAN: return String.valueOf(c.getBooleanCellValue());
            case FORMULA:
                try { return c.getStringCellValue(); } catch (Exception e) { return String.valueOf(c.getNumericCellValue()); }
            default: return "";
        }
    }

    // ---------- Example main usage ----------
    public static void main(String[] args) throws Exception {
        Path src = Paths.get("C:", "Users", "Homex", "Desktop", "excelFile", "Denge");
        Path out = Paths.get("C:", "Users", "Homex", "Desktop",  "MergedResult.xlsx");

        ExcelMergerSimple merger = new ExcelMergerSimple();

        // Choose variant desired:
        merger.mergeWithDetection(src, out);
        // or merger.mergeSimple(src, out);
        // or merger.mergeIncludeSourceColumn(src, out);
        // or merger.mergeModular(src, out);
    }
}
