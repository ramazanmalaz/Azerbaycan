package com.sites.step_def.ExcelTool;

/*
 * ExcelMatcher.java
 *
 * Açıklama (Türkçe):
 * Bu sınıf, iki Excel dosyası arasında sütun başlıklarına göre eşleme yapar.
 * Kaynak (path1) Excel'inden belirttiğiniz "eslesmeSutun" değerine göre hedef (path2)
 * Excel'inde arama yapar; eğer eşleşme varsa kaynaktaki "changeReferans" sütunundaki değeri
 * hedef Excel'deki "degistirilecekSutun" sütununa yazar (varsa üzerine yazar, yoksa sütun oluşturur).
 *
 * Kullanım örneği (senin verdiğin örnek için):
 * matchAndReplace("C:/data/excel1.xlsx", "barkod", "buying price",
 *                 "C:/data/excel2.xlsx", "code", "satis price");
 *
 * Notlar:
 * - Başlık aramaları büyük/küçük harf duyarsızdır ve baştaki/sondaki boşluklar kırpılır.
 * - Hedef dosya yazılmadan önce orijinal dosyanın bir yedeği timestamp ile oluşturulur.
 * - Hedefte birden fazla satır aynı arama değerine sahipse, hepsi güncellenir.
 * - Hücre türleri korunmaya çalışılır: kaynak hücre sayısalsa hedefe numeric olarak yazılır,
 *   aksi halde metin olarak yazılır.
 * - Büyük dosyalar için performans iyileştirmesi (streaming) tavsiye edilir.
 *
 * Gerekli Maven bağımlılıkları (pom.xml):
 *
 * <dependencies>
 *   <dependency>
 *     <groupId>org.apache.poi</groupId>
 *     <artifactId>poi</artifactId>
 *     <version>5.2.3</version>
 *   </dependency>
 *   <dependency>
 *     <groupId>org.apache.poi</groupId>
 *     <artifactId>poi-ooxml</artifactId>
 *     <version>5.2.3</version>
 *   </dependency>
 * </dependencies>
 */

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.usermodel.CellType;

import java.io.*;
import java.nio.file.*;
import java.text.SimpleDateFormat;
import java.util.*;

public class ExcelMatcher {

    /**
     * path1: kaynak Excel dosyası
     * eslesmeSutun: kaynakta eşleme yapılacak sütun başlığı (ör: "barkod")
     * changeReferans: kaynakta alınacak değer sütun başlığı (ör: "buying price")
     * path2: hedef Excel dosyası
     * aranaSutun: hedefte arama yapılacak sütun başlığı (ör: "code")
     * degistirilecekSutun: hedefte bu sütunun değeri kaynaktaki değere göre değiştirilecek (ör: "satis price")
     */
    public static void matchAndReplace(String path1,
                                       String eslesmeSutun,
                                       String changeReferans,
                                       String path2,
                                       String aranaSutun,
                                       String degistirilecekSutun) throws Exception {

        // Normalize header names for case-insensitive compare
        String eslesmeNorm = normalize(eslesmeSutun);
        String changeRefNorm = normalize(changeReferans);
        String aramaNorm = normalize(aranaSutun);
        String degistirNorm = normalize(degistirilecekSutun);

        // ---------- Açılır: Dosyaların varlığı ve hedef için yedek ----------
        Path p1 = Paths.get(path1);
        Path p2 = Paths.get(path2);
        if (!Files.exists(p1)) throw new FileNotFoundException("Kaynak dosya bulunamadı: " + path1);

        // Eğer hedef dosya yoksa yeni bir workbook oluşturacağız; varsa önce yedek al
        boolean targetExists = Files.exists(p2);
        String backupPath = null;
        if (targetExists) {
            String time = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
            String ext = getExtension(path2);
            backupPath = path2.replaceFirst("\\." + ext + "$", "") + "_backup_" + time + "." + ext;
            Files.copy(p2, Paths.get(backupPath), StandardCopyOption.REPLACE_EXISTING);
            System.out.println("Hedef dosyanın yedeği oluşturuldu: " + backupPath);
        }

        // ---------- Kaynak workbook'u aç ----------
        Workbook wb1;
        try (InputStream is1 = Files.newInputStream(p1)) {
            wb1 = WorkbookFactory.create(is1);
        }
        Sheet sheet1 = wb1.getSheetAt(0);
        if (sheet1 == null) throw new IllegalStateException("Kaynak Excel'de hiç sayfa yok: " + path1);

        // Başlık satırını al (ilk satır: index 0)
        Row headerRow1 = sheet1.getRow(0);
        if (headerRow1 == null) throw new IllegalStateException("Kaynak Excel başlık satırı (0) boş: " + path1);

        Map<String, Integer> headerIndex1 = headerMap(headerRow1);
        if (!headerIndex1.containsKey(eslesmeNorm))
            throw new IllegalArgumentException("Kaynakta eslesmeSutun bulunamadı: " + eslesmeSutun);
        if (!headerIndex1.containsKey(changeRefNorm))
            throw new IllegalArgumentException("Kaynakta changeReferans bulunamadı: " + changeReferans);

        int eslesmeIdx = headerIndex1.get(eslesmeNorm);
        int changeRefIdx = headerIndex1.get(changeRefNorm);

        // ---------- Hedef workbook'u aç (veya oluştur) ----------
        Workbook wb2;
        Sheet sheet2;
        if (targetExists) {
            try (InputStream is2 = Files.newInputStream(p2)) {
                wb2 = WorkbookFactory.create(is2);
            }
            sheet2 = wb2.getSheetAt(0);
            if (sheet2 == null) sheet2 = wb2.createSheet("Sheet1");
        } else {
            wb2 = WorkbookFactory.create(false); // boş workbook
            sheet2 = wb2.createSheet("Sheet1");
            // Eğer hedef yoksa başlık satırı oluşturmak mantıklı olabilir; ama burada boş bırakıyoruz.
        }

        // Hedef başlık satırı (yarat veya al)
        Row headerRow2 = sheet2.getRow(0);
        if (headerRow2 == null) headerRow2 = sheet2.createRow(0);
        Map<String, Integer> headerIndex2 = headerMap(headerRow2);

        // Eğer hedefte arama veya değiştirilecek sütun yoksa hata ver (arama olmalı), değiştirilecek sütun yoksa ekle
        if (!headerIndex2.containsKey(aramaNorm))
            throw new IllegalArgumentException("Hedefte aranaSutun bulunamadı: " + aranaSutun);
        if (!headerIndex2.containsKey(degistirNorm)) {
            // ekle sondan
            int newIdx = headerRow2.getLastCellNum() == -1 ? 0 : headerRow2.getLastCellNum();
            Cell c = headerRow2.createCell(newIdx, CellType.STRING);
            c.setCellValue(degistirilecekSutun);
            headerIndex2.put(degistirNorm, newIdx);
        }

        int aramaIdx = headerIndex2.get(aramaNorm);
        int degistirIdx = headerIndex2.get(degistirNorm);

        DataFormatter formatter = new DataFormatter();
        FormulaEvaluator evaluator = wb1.getCreationHelper().createFormulaEvaluator();

        // ---------- Hedef üzerinde index oluştur (arama değerine göre) ----------
        Map<String, List<Row>> targetIndexMap = new HashMap<>();
        int lastRow2 = sheet2.getLastRowNum();
        for (int r = 1; r <= lastRow2; r++) {
            Row row = sheet2.getRow(r);
            if (row == null) continue;
            Cell keyCell = row.getCell(aramaIdx);
            String key = formatter.formatCellValue(keyCell).trim();
            if (key.isEmpty()) continue;
            targetIndexMap.computeIfAbsent(key, k -> new ArrayList<>()).add(row);
        }

        // ---------- Kaynakı dolaş ve hedefte eşleşenleri güncelle ----------
        int updates = 0;
        int matchedSourceCount = 0;
        int sourceLast = sheet1.getLastRowNum();
        for (int r = 1; r <= sourceLast; r++) {
            Row srcRow = sheet1.getRow(r);
            if (srcRow == null) continue;
            Cell srcKeyCell = srcRow.getCell(eslesmeIdx);
            String key = formatter.formatCellValue(srcKeyCell).trim();
            if (key.isEmpty()) continue;

            Cell srcValueCell = srcRow.getCell(changeRefIdx);
            if (srcValueCell == null) continue;

            List<Row> targets = targetIndexMap.get(key);
            if (targets == null || targets.isEmpty()) continue;
            matchedSourceCount++;

            // for each matching target row, update the degistirIdx cell
            for (Row tgtRow : targets) {
                Cell tgtCell = tgtRow.getCell(degistirIdx);
                if (tgtCell == null) tgtCell = tgtRow.createCell(degistirIdx);

                // preserve numeric if source is numeric
                CellType st = srcValueCell.getCellType();
                if (st == CellType.FORMULA) {
                    // evaluate formula to get resulting type/value
                    CellValue evaluated = evaluator.evaluate(srcValueCell);
                    if (evaluated == null) {
                        tgtCell.setCellValue("");
                    } else {
                        switch (evaluated.getCellType()) {
                            case NUMERIC:
                                tgtCell.setCellValue(evaluated.getNumberValue());
                                break;
                            case BOOLEAN:
                                tgtCell.setCellValue(evaluated.getBooleanValue());
                                break;
                            case STRING:
                                tgtCell.setCellValue(evaluated.getStringValue());
                                break;
                            default:
                                tgtCell.setCellValue(formatter.formatCellValue(srcValueCell));
                        }
                    }
                } else if (st == CellType.NUMERIC) {
                    tgtCell.setCellValue(srcValueCell.getNumericCellValue());
                } else if (st == CellType.BOOLEAN) {
                    tgtCell.setCellValue(srcValueCell.getBooleanCellValue());
                } else {
                    String sval = formatter.formatCellValue(srcValueCell);
                    tgtCell.setCellValue(sval);
                }
                updates++;
            }
        }

        // ---------- Kaydet (hedef) ----------
        try (OutputStream os = Files.newOutputStream(p2, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING)) {
            wb2.write(os);
        }

        // Close workbooks
        wb1.close();
        wb2.close();

        System.out.println("İşlem tamamlandı. Güncellenen hücre sayısı: " + updates + ". Kaynak satırlarında eşleşen satır sayısı: " + matchedSourceCount + ".");
        if (backupPath != null) System.out.println("Hedefin yedeği: " + backupPath);
    }

    // ---------------- Yardımcı metotlar ----------------
    private static Map<String, Integer> headerMap(Row headerRow) {
        Map<String, Integer> map = new HashMap<>();
        DataFormatter df = new DataFormatter();
        short last = headerRow.getLastCellNum();
        if (last < 0) return map;
        for (int c = 0; c < last; c++) {
            Cell cell = headerRow.getCell(c);
            String val = df.formatCellValue(cell).trim();
            if (!val.isEmpty()) map.put(normalize(val), c);
        }
        return map;
    }

    private static String normalize(String s) {
        return s == null ? "" : s.trim().toLowerCase(Locale.ROOT);
    }

    private static String getExtension(String path) {
        int i = path.lastIndexOf('.');
        if (i == -1) return "xlsx";
        return path.substring(i + 1);
    }

    // ---------------- Basit main örneği ----------------
    public static void main(String[] args) throws Exception {
        // Örnek çağrı - senin örnek veriler için:
        // matchAndReplace("C:/yol/excel1.xlsx", "barkod", "buying price",
        //                 "C:/yol/excel2.xlsx", "code", "satis price");


    }
}

