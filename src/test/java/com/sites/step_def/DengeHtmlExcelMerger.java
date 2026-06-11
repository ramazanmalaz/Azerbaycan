package com.sites.step_def;


import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * DengeHtmlExcelMerger
 *
 * Bu sınıf, senin paylaştığın Denge ürün listesi .xls dosyalarını
 * (aslında UTF-16 HTML tablo) alır, içlerindeki veri satırlarını
 * alt alta ekler ve tek bir gerçek .xlsx dosyası üretir.
 *
 * Basit mantık:
 * - Klasördeki .xls dosyalarını bul
 * - Her dosyayı text (HTML) olarak oku
 * - Jsoup ile <table> içindeki <tbody><tr> satırlarını gez
 * - Gerçek veri satırlarını (No, Açıklama, Özel Fiyat, Sk Fiyat, PB, Stok)
 *   index bazlı al
 * - Çıktıda sadece bir header satırı yaz, sonra tüm satırları alt alta ekle
 */
public class DengeHtmlExcelMerger {

    // Çıktıda kullanmak istediğimiz sabit header listesi
    private static final List<String> HEADER = Arrays.asList(
            "No", "Açıklama", "Özel Fiyat", "Sk Fiyat", "PB", "Stok"
    );

    /**
     * Ana metot:
     *  - sourceDir içindeki .xls dosyalarını okur
     *  - targetFile'a tek bir .xlsx olarak yazar
     */
    public void mergeDengeHtmlExcels(Path sourceDir, Path targetFile) throws Exception {
        // 1) Klasör kontrolü
        if (!Files.isDirectory(sourceDir)) {
            throw new IllegalArgumentException("sourceDir bir klasör olmalı: " + sourceDir);
        }

        // 2) Klasördeki .xls dosyalarını listele (sadece dosya, klasör değil)
        List<Path> files;
        try (Stream<Path> s = Files.list(sourceDir)) {
            files = s.filter(p -> !Files.isDirectory(p))
                    .filter(p -> p.getFileName().toString().toLowerCase().endsWith(".xls"))
                    .sorted()
                    .collect(Collectors.toList());
        }

        if (files.isEmpty()) {
            System.out.println("Klasörde .xls dosyası bulunamadı: " + sourceDir);
            return;
        }

        // 3) Çıkış için gerçek bir XSSFWorkbook oluştur
        Workbook wb = new XSSFWorkbook();
        Sheet sheet = wb.createSheet("Merged");

        // 4) Header satırını bir kere yaz
        Row headerRow = sheet.createRow(0);
        for (int i = 0; i < HEADER.size(); i++) {
            headerRow.createCell(i).setCellValue(HEADER.get(i));
        }

        int outRowIndex = 1; // data satırları 1. satırdan itibaren (0 = header)

        // 5) Her dosya için sırayla işle
        for (Path f : files) {
            System.out.println("İşleniyor: " + f.getFileName());

            try {
                // Dosyayı string (HTML) olarak oku (UTF-16 / UTF-8 BOM destekli)
                String html = readFileAsStringWithBomAuto(f);

                // HTML parse
                org.jsoup.nodes.Document doc = Jsoup.parse(html);

                // İlk tabloyu bul
                Element table = doc.selectFirst("table");
                if (table == null) {
                    System.err.println("⚠️ Tablo bulunamadı, atlanıyor: " + f.getFileName());
                    continue;
                }

                // Önce tbody içindeki tr'leri al, yoksa tüm tr'leri kullan
                Elements bodyRows = table.select("tbody > tr");
                if (bodyRows.isEmpty()) {
                    bodyRows = table.select("tr");
                }

                // Her satırı kontrol et
                for (Element tr : bodyRows) {
                    Elements tds = tr.select("td");

                    // Çok az kolon varsa (0–3) muhtemelen dekor satır (boş vb.)
                    if (tds.size() < 2) continue;

                    // 0. kolon = No; genellikle sayıyla başlıyor
                    String no = safeText(tds, 0);
                    if (no.isEmpty()) {
                        // No boşsa, muhtemelen header/ayırıcı satır, atlıyoruz
                        continue;
                    }
                    // İlk karakter rakam değilse (ör: "No"), yine atla
                    char ch = no.trim().charAt(0);
                    if (!Character.isDigit(ch)) {
                        continue;
                    }

                    // Buraya geldiysek: bu satırı gerçek data kabul ediyoruz

                    String aciklama  = safeText(tds, 1);
                    String ozelFiyat = safeText(tds, 2);
                    String skFiyat   = safeText(tds, 3);
                    String pb        = safeText(tds, 4);
                    String stok      = safeText(tds, 5);

                    // Yeni satırı çıktı sayfasına yaz
                    Row row = sheet.createRow(outRowIndex++);
                    row.createCell(0).setCellValue(no);
                    row.createCell(1).setCellValue(aciklama);
                    row.createCell(2).setCellValue(ozelFiyat);
                    row.createCell(3).setCellValue(skFiyat);
                    row.createCell(4).setCellValue(pb);
                    row.createCell(5).setCellValue(stok);
                }

            } catch (Exception e) {
                System.err.println("❌ Dosya işlenirken hata: " + f.getFileName() + " -> " + e.getMessage());
            }
        }

        // 6) Kolonları auto-size yap (küçük-orta dosyalarda sıkıntı olmaz)
        for (int i = 0; i < HEADER.size(); i++) {
            try {
                sheet.autoSizeColumn(i);
            } catch (Exception ignore) { }
        }

        // 7) Son olarak workbook'u dosyaya yaz
        if (Files.exists(targetFile) && Files.isDirectory(targetFile)) {
            throw new IOException("targetFile bir klasör olamaz: " + targetFile);
        }

        try (OutputStream os = Files.newOutputStream(targetFile)) {
            wb.write(os);
        }
        wb.close();

        System.out.println("✅ Merge tamamlandı. Çıktı: " + targetFile.toAbsolutePath());
    }

    // --------------------------------------------------------------------
    //  Yardımcı metotlar
    // --------------------------------------------------------------------

    /**
     * BOM algılayarak dosyayı string olarak okur.
     * - UTF-8 BOM
     * - UTF-16LE BOM
     * - UTF-16BE BOM
     * - Aksi durumda UTF-8 fallback
     */
    private String readFileAsStringWithBomAuto(Path file) throws IOException {
        byte[] bytes = Files.readAllBytes(file);

        // UTF-8 BOM: EF BB BF
        if (bytes.length >= 3 &&
                (bytes[0] & 0xFF) == 0xEF &&
                (bytes[1] & 0xFF) == 0xBB &&
                (bytes[2] & 0xFF) == 0xBF) {
            return new String(bytes, StandardCharsets.UTF_8);
        }

        // UTF-16LE BOM: FF FE
        if (bytes.length >= 2 &&
                (bytes[0] & 0xFF) == 0xFF &&
                (bytes[1] & 0xFF) == 0xFE) {
            return new String(bytes, StandardCharsets.UTF_16LE);
        }

        // UTF-16BE BOM: FE FF
        if (bytes.length >= 2 &&
                (bytes[0] & 0xFF) == 0xFE &&
                (bytes[1] & 0xFF) == 0xFF) {
            return new String(bytes, StandardCharsets.UTF_16BE);
        }

        // Fallback: UTF-8
        return new String(bytes, StandardCharsets.UTF_8);
    }

    /**
     * Güvenli text alma:
     * - tds.size() yetmiyorsa "" döner
     * - varsa text().trim() döner
     */
    private String safeText(Elements tds, int index) {
        if (index < 0 || index >= tds.size()) return "";
        return tds.get(index).text().trim();
    }

    // --------------------------------------------------------------------
    //  Örnek kullanım (main)
    // --------------------------------------------------------------------
    public static void main(String[] args) throws Exception {
        Path src = Paths.get("C:", "Users", "Homex", "Desktop", "excelFile", "Denge1");
        Path out = Paths.get("C:", "Users", "Homex", "Desktop", "MergedDenge.xlsx");

        DengeHtmlExcelMerger merger = new DengeHtmlExcelMerger();
        merger.mergeDengeHtmlExcels(src, out);
    }
}

