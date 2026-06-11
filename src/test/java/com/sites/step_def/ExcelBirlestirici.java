//package com.sites.step_def;
//
//import org.apache.poi.ss.usermodel.Cell;
//import org.apache.poi.ss.usermodel.DataFormatter;
//import org.apache.poi.ss.usermodel.Row;
//import org.apache.poi.ss.usermodel.Sheet;
//import org.apache.poi.ss.usermodel.Workbook;
//import org.apache.poi.ss.usermodel.WorkbookFactory;
//import org.apache.poi.xssf.usermodel.XSSFWorkbook;
//import org.jsoup.Jsoup;
//import org.jsoup.nodes.Document;
//import org.jsoup.nodes.Element;
//import org.jsoup.select.Elements;
//
//import java.io.BufferedInputStream;
//import java.io.File;
//import java.io.FileInputStream;
//import java.io.FileOutputStream;
//import java.io.InputStream;
//import java.io.IOException;
//import java.nio.charset.StandardCharsets;
//import java.nio.file.Files;
//import java.util.ArrayList;
//import java.util.Arrays;
//import java.util.List;
//
//public class ExcelBirlestirici {
//
//    public static void birlestirKlasorde(String klasorPath, String ciktiDosyaYolu) {
//        File klasor = new File(klasorPath);
//        if (!klasor.exists() || !klasor.isDirectory()) {
//            System.err.println("Geçersiz klasör: " + klasorPath);
//            return;
//        }
//
//        File[] excelDosyalari = klasor.listFiles(f ->
//                f.isFile()
//                        && (f.getName().toLowerCase().endsWith(".xls") || f.getName().toLowerCase().endsWith(".xlsx"))
//                        && !f.getName().startsWith("~$")
//        );
//
//        if (excelDosyalari == null || excelDosyalari.length == 0) {
//            System.out.println("Klasörde Excel dosyası bulunamadı.");
//            return;
//        }
//
//        List<List<String>> tumSatirlar = new ArrayList<>();
//        List<String> headerRef = null;
//
//        for (File dosya : excelDosyalari) {
//            System.out.println("İşleniyor: " + dosya.getName());
//            try {
//                FileType type = detectFileType(dosya);
//                List<List<String>> rows;
//
//                switch (type) {
//                    case OOXML:
//                    case OLE2:
//                        rows = readRowsFromExcelUsingPOI(dosya);
//                        break;
//                    case HTML:
//                        rows = readRowsFromHtml(dosya);
//                        break;
//                    case CSV:
//                        rows = readRowsFromCsv(dosya);
//                        break;
//                    default:
//                        // fallback: önce POI dene, olmazsa html dene
//                        rows = readRowsFromExcelUsingPOI(dosya);
//                        if (rows.isEmpty()) rows = readRowsFromHtml(dosya);
//                        break;
//                }
//
//                if (rows == null || rows.isEmpty()) {
//                    System.out.println(" - Dosyadan satır alınamadı: " + dosya.getName());
//                    continue;
//                }
//
//                if (headerRef == null) {
//                    headerRef = rows.get(0);
//                    tumSatirlar.addAll(rows);
//                } else {
//                    if (rows.get(0).equals(headerRef)) {
//                        tumSatirlar.addAll(rows.subList(1, rows.size()));
//                    } else {
//                        tumSatirlar.addAll(rows);
//                    }
//                }
//
//            } catch (Exception ex) {
//                System.err.println("Dosya işlenirken hata: " + dosya.getName() + " -> " + ex.getMessage());
//                ex.printStackTrace();
//            }
//        }
//
//        try {
//            writeRowsToXlsx(tumSatirlar, ciktiDosyaYolu);
//            System.out.println("Birleştirme tamamlandı: " + ciktiDosyaYolu);
//        } catch (Exception e) {
//            System.err.println("Çıktı yazılırken hata: " + e.getMessage());
//            e.printStackTrace();
//        }
//    }
//
//    // POI ile güvenli okuma (WorkbookFactory otomatik format algılar)
//    private static List<List<String>> readRowsFromExcelUsingPOI(File file) {
//        List<List<String>> rows = new ArrayList<>();
//        try (InputStream is = new BufferedInputStream(new FileInputStream(file));
//             Workbook workbook = WorkbookFactory.create(is)) {
//            DataFormatter formatter = new DataFormatter();
//            Sheet sheet = workbook.getSheetAt(0);
//            int maxRow = sheet.getLastRowNum();
//            for (int r = 0; r <= maxRow; r++) {
//                Row row = sheet.getRow(r);
//                if (row == null) {
//                    rows.add(new ArrayList<>());
//                    continue;
//                }
//                int lastCell = row.getLastCellNum();
//                if (lastCell < 0) lastCell = 0;
//                List<String> rowVals = new ArrayList<>();
//                for (int c = 0; c < lastCell; c++) {
//                    Cell cell = row.getCell(c, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK);
//                    rowVals.add(formatter.formatCellValue(cell));
//                }
//                rows.add(rowVals);
//            }
//        } catch (org.apache.poi.poifs.filesystem.NotOLE2FileException ne) {
//            // .xls uzantılı ama gerçek OLE2 değil — boş dön (fallback yapılır)
//            System.err.println("Not OLE2 (muhtemelen HTML/CSV masquerading as .xls): " + file.getName());
//        } catch (IOException ioe) {
//            System.err.println("IO hatası: " + file.getName() + " -> " + ioe.getMessage());
//        } catch (Exception e) {
//            System.err.println("POI okuma hatası: " + file.getName() + " -> " + e.getMessage());
//        }
//        return rows;
//    }
//
//    private static List<List<String>> readRowsFromHtml(File file) throws IOException {
//        List<List<String>> rows = new ArrayList<>();
//        Document doc = Jsoup.parse(file, "UTF-8");
//        Element table = doc.selectFirst("table");
//        if (table == null) return rows;
//        Elements tr = table.select("tr");
//        for (Element row : tr) {
//            List<String> rowVals = new ArrayList<>();
//            Elements ths = row.select("th");
//            Elements tds = row.select("td");
//            if (!ths.isEmpty()) {
//                for (Element th : ths) rowVals.add(th.text());
//            } else {
//                for (Element td : tds) rowVals.add(td.text());
//            }
//            rows.add(rowVals);
//        }
//        return rows;
//    }
//
//    private static List<List<String>> readRowsFromCsv(File file) throws IOException {
//        List<List<String>> rows = new ArrayList<>();
//        List<String> lines = Files.readAllLines(file.toPath(), StandardCharsets.UTF_8);
//        if (lines.isEmpty()) return rows;
//        char delim = detectDelimiter(lines);
//        for (String line : lines) {
//            String[] parts = line.split(Character.toString(delim), -1);
//            rows.add(new ArrayList<>(Arrays.asList(parts)));
//        }
//        return rows;
//    }
//
//    private static char detectDelimiter(List<String> lines) {
//        int comma=0, semi=0, tab=0;
//        int limit = Math.min(lines.size(), 5);
//        for (int i=0; i<limit; i++) {
//            String s = lines.get(i);
//            comma += countChar(s, ',');
//            semi += countChar(s, ';');
//            tab += countChar(s, '\t');
//        }
//        if (comma >= semi && comma >= tab) return ',';
//        if (semi >= comma && semi >= tab) return ';';
//        return '\t';
//    }
//
//    private static int countChar(String s, char c) {
//        int cnt = 0;
//        for (char ch : s.toCharArray()) if (ch == c) cnt++;
//        return cnt;
//    }
//
//    private static void writeRowsToXlsx(List<List<String>> allRows, String outputPath) throws IOException {
//        try (XSSFWorkbook workbook = new XSSFWorkbook()) {
//            org.apache.poi.ss.usermodel.Sheet sheet = workbook.createSheet("Birlestirilmis");
//            for (int r=0; r<allRows.size(); r++) {
//                org.apache.poi.ss.usermodel.Row row = sheet.createRow(r);
//                List<String> vals = allRows.get(r);
//                for (int c=0; c<vals.size(); c++) {
//                    row.createCell(c).setCellValue(vals.get(c));
//                }
//            }
//            try (FileOutputStream fos = new FileOutputStream(outputPath)) {
//                workbook.write(fos);
//            }
//        }
//    }
//
//    private enum FileType { OOXML, OLE2, HTML, CSV, UNKNOWN }
//
//    // Dosya tip tespiti
//    private static FileType detectFileType(File f) throws IOException {
//        try (InputStream is = new BufferedInputStream(new FileInputStream(f))) {
//            byte[] head = new byte[16];
//            int read = is.read(head);
//            if (read <= 0) return FileType.UNKNOWN;
//
//            // PK (zip) -> .xlsx
//            if (read >= 2 && head[0] == 'P' && head[1] == 'K') return FileType.OOXML;
//
//            // OLE2 signature
//            byte[] ole = new byte[] {(byte)0xD0, (byte)0xCF, 0x11, (byte)0xE0, (byte)0xA1, (byte)0xB1, 0x1A, (byte)0xE1};
//            if (read >= 8) {
//                boolean isOle = true;
//                for (int i = 0; i < 8; i++) {
//                    if (head[i] != ole[i]) { isOle = false; break; }
//                }
//                if (isOle) return FileType.OLE2;
//            }
//
//            // HTML/XML detection
//            String utf8 = new String(head, 0, Math.max(0, read), StandardCharsets.UTF_8).toLowerCase();
//            String utf16le = "";
//            try { utf16le = new String(head, 0, Math.max(0, read), StandardCharsets.UTF_16LE).toLowerCase(); } catch (Exception ignored) {}
//            if (utf8.contains("<table") || utf8.contains("<html") || utf8.contains("<?xml")
//                    || utf16le.contains("<table") || utf16le.contains("<html") || utf16le.contains("<?xml")) {
//                return FileType.HTML;
//            }
//
//            // printable -> CSV
//            boolean printable = true;
//            for (int i = 0; i < read; i++) {
//                int b = head[i] & 0xFF;
//                if (b < 9 || (b > 13 && b < 32)) { printable = false; break; }
//            }
//            if (printable) return FileType.CSV;
//        }
//        return FileType.UNKNOWN;
//    }
//
//
//}
