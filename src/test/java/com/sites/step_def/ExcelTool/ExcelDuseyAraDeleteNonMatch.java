package com.sites.step_def.ExcelTool;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FileWriter;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.SimpleDateFormat;
import java.util.*;

/**
 * Excel VLOOKUP benzeri eşleşme/güncelleme sınıfı.
 * Adı: ExcelDuseyAraDeleteNonMatch
 *
 * Davranış (özet):
 * - sourceFile (ana excel) içindeki key'lere göre match yapılır (baştaki sıfırlar eşleşme için normalize edilir).
 * - refFile (referans excel) içinde source'ta bulunmayan satırlar silinir.
 * - Silinen satırların key(=barkod) değerleri refFile ile aynı klasörde
 *   NonMatch_ddMMyyyy_HHmm.txt adıyla kaydedilir; dosya içinde sadece değerler alt alta yer alır.
 * - Terminal çıktısı: her bir bulunamayan barkod için
 *     Main excelde bulunamayan barkod: <deger>
 *   şeklinde yazdırır ve son olarak oluşturulan txt dosyasının tıklanabilir URI'sini yazdırır.
 *
 * Junior dev notları kod içinde /* NOTE: ... *\/ şeklinde bırakıldı.
 */
public class ExcelDuseyAraDeleteNonMatch {

    public enum ColumnType {
        STRING, DOUBLE, INT
    }

    public static void mergeExcel(
            String sourceFile,
            String refFile,
            String sourceKeyCol,
            String refKeyCol,
            Map<String, String> columnMap,
            Map<String, ColumnType> columnTypes
    ) throws Exception {

        // === Güvenlik kontrolü: Anahtar sütunlar columnMap içinde olmamalı ===
        if (columnMap.containsKey(sourceKeyCol) || columnMap.containsValue(refKeyCol)) {
            throw new IllegalArgumentException("Eşleştirme yapılan sütunlar (sourceKeyCol/refKeyCol) columnMap içinde olmamalı!");
        }

        // === 1. Kaynak Excel verisini Map olarak oku (normalize edilmiş key -> değerler) ===
        Map<String, Map<String, String>> sourceData = new HashMap<>();
        try (FileInputStream fis = new FileInputStream(sourceFile);
             Workbook workbook = new XSSFWorkbook(fis)) {

            Sheet sheet = workbook.getSheetAt(0);
            Row headerRow = sheet.getRow(0);
            Map<String, Integer> colIndex = getColumnIndexMap(headerRow);

            Integer sourceKeyIdx = colIndex.get(sourceKeyCol);
            if (sourceKeyIdx == null) {
                throw new IllegalArgumentException("Source key column not found in source file header: " + sourceKeyCol);
            }

            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null) continue;

                Cell keyCell = row.getCell(sourceKeyIdx);
                if (keyCell == null) continue;

                // normalize: matching için baştaki sıfırları kaldır
                String rawKey = safeCellToString(keyCell);
                String normKey = rawKey.replaceFirst("^0+(?!$)", "");
                if (normKey.isEmpty()) continue;

                Map<String, String> values = new HashMap<>();
                for (String srcCol : columnMap.keySet()) {
                    // kaynak sütun isimlerinde " COPY" kullanımı varsa orijinal sütun ismi ile bul
                    String actualSrcCol = srcCol.endsWith(" COPY") ? srcCol.replace(" COPY", "") : srcCol;
                    Integer idx = colIndex.get(actualSrcCol);
                    if (idx != null) {
                        Cell c = row.getCell(idx);
                        values.put(srcCol, safeCellToString(c));
                    } else {
                        values.put(srcCol, "");
                    }
                }

                sourceData.put(normKey, values);
            }
        }

        // === 2. Referans Excel üzerinde güncelleme yap ve kaynağı olmayan satırları sil (aynı zamanda listele) ===
        List<String> nonMatches = new ArrayList<>(); // ref'de olup source'da olmayan raw değerler (orijinal form)
        try (FileInputStream fis = new FileInputStream(refFile);
             Workbook workbook = new XSSFWorkbook(fis)) {

            Sheet sheet = workbook.getSheetAt(0);
            Row headerRow = sheet.getRow(0);
            Map<String, Integer> colIndex = getColumnIndexMap(headerRow);
            Integer refKeyIdxObj = colIndex.get(refKeyCol);
            if (refKeyIdxObj == null) {
                throw new IllegalArgumentException("Referans sütun (refKeyCol) başlık satırında bulunamadı: " + refKeyCol);
            }
            int refKeyIdx = refKeyIdxObj;

            // Stilleri oluştur
            DataFormat dataFormat = workbook.createDataFormat();

            CellStyle styleDouble = workbook.createCellStyle();
            styleDouble.setDataFormat(dataFormat.getFormat("0.00"));

            CellStyle styleInt = workbook.createCellStyle();
            styleInt.setDataFormat(dataFormat.getFormat("0"));

            // 2.a) Eşleşen satırları güncelle
            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null) continue;

                Cell keyCell = row.getCell(refKeyIdx);
                if (keyCell == null) continue;

                String rawKey = safeCellToString(keyCell);
                String normKey = rawKey.replaceFirst("^0+(?!$)", "");
                if (normKey.isEmpty()) continue;

                Map<String, String> values = sourceData.get(normKey);
                if (values == null) continue; // eşleşme yok -> sonraki aşamada silinecek

                for (Map.Entry<String, String> entry : columnMap.entrySet()) {
                    String srcCol = entry.getKey();
                    String refCol = entry.getValue();
                    Integer idx = colIndex.get(refCol);
                    if (idx == null) continue;

                    String rawVal = values.getOrDefault(srcCol, "");
                    ColumnType type = columnTypes.getOrDefault(refCol, ColumnType.STRING);

                    writeCell(row, idx, rawVal, type, styleInt, styleDouble);
                }
            }

            // 2.b) Kaynağı (source) olmayan satırları sil (başlık satırı korunur)
            int lastRowNum = sheet.getLastRowNum();
            // sondan başa git: shiftRows sorunlarını önlemek için
            for (int rowIndex = lastRowNum; rowIndex >= 1; rowIndex--) {
                Row row = sheet.getRow(rowIndex);
                if (row == null) continue;

                Cell keyCell = row.getCell(refKeyIdx);
                String rawKey = (keyCell == null) ? "" : safeCellToString(keyCell);
                String normKey = rawKey.replaceFirst("^0+(?!$)", "");

                // Eğer sourceData'da yoksa => satırı sil ve listele
                if (normKey.isEmpty() || !sourceData.containsKey(normKey)) {
                    // Raw key'i nonMatches'e ekle (txt içinde sadece bu raw değerler alt alta yer alacak)
                    if (!rawKey.isEmpty()) {
                        nonMatches.add(rawKey);
                    }

                    // removeRow + shiftRows (eğer sondaki satır değilse)
                    sheet.removeRow(row);
                    if (rowIndex < sheet.getLastRowNum()) {
                        sheet.shiftRows(rowIndex + 1, sheet.getLastRowNum(), -1);
                    }
                }
            }

            // === 3. Yeni ref dosyaya kaydet ===
            Path refPath = Paths.get(refFile);
            String baseName = refPath.getFileName().toString().replaceFirst("[.][^.]+$", "");
            String ext = refPath.toString().substring(refPath.toString().lastIndexOf('.'));
            String timestamp = new SimpleDateFormat("ddMMyyyy_HHmm", new Locale("tr", "TR")).format(new Date());
            String newFileName = baseName + "_" + timestamp + ext;
            Path newPath = refPath.getParent().resolve(newFileName);

            try (FileOutputStream fos = new FileOutputStream(newPath.toFile())) {
                workbook.write(fos);
            }

            System.err.println("✅ Yeni referans dosya oluşturuldu: " + newPath);

            // === 4. Non-match'leri txt dosyaya yaz ve terminale yazdır ===
            if (!nonMatches.isEmpty()) {
                String nonMatchFileName = "NonMatch_" + timestamp + ".txt";
                Path nonMatchPath = refPath.getParent().resolve(nonMatchFileName);
                File nonMatchFile = nonMatchPath.toFile();

                // Dosyayı UTF-8 ile yaz; yalnızca değerler alt alta (başlık yok)
                try (BufferedWriter bw = new BufferedWriter(new FileWriter(nonMatchFile, false))) {
                    for (String nm : nonMatches) {
                        bw.write(nm);
                        bw.newLine();
                    }
                }

                // Terminal çıktısı: her bir non-match satırı ayrı satırda istenen formatta
                for (String nm : nonMatches) {
                    System.out.println("Main excelde bulunamayan barkod: " + nm);
                }

                // Tıklanabilir URI yazdır (file:// URI)
                System.out.println();
                System.out.println("Non-match listesi kaydedildi:");
                System.out.println(nonMatchPath.toUri()); // örn: file:///C:/path/NonMatch_ddMMyyyy_HHmm.txt
            } else {
                System.out.println("Tüm referans satırları source dosyada bulundu. Non-match yok.");
            }
        }
    }

    // Başlık satırından (0. satır) sütun isim -> index map'i oluşturur
    private static Map<String, Integer> getColumnIndexMap(Row headerRow) {
        Map<String, Integer> map = new HashMap<>();
        if (headerRow == null) return map;
        for (Cell cell : headerRow) {
            String key = cell.toString().trim();
            map.put(key, cell.getColumnIndex());
        }
        return map;
    }

    /**
     * Hücreyi güvenli şekilde string'e çevirir.
     * FORMULA desteği eklenmiştir (evaluator ile evaluate edilir).
     *
     * NOTE for juniors:
     * - Numeric hücrelerde ondalık sayının tam sayı olup olmadığı kontrol edilir ve uygun string döndürülür.
     * - Bu fonksiyon, veriyi kaynağından olduğu gibi almak için kullanılır (rawKey için kullanıldığında baştaki sıfırlar korunur).
     */
    private static String safeCellToString(Cell cell) {
        if (cell == null) return "";
        try {
            switch (cell.getCellType()) {
                case STRING:
                    return cell.getStringCellValue().trim();
                case NUMERIC:
                    double num = cell.getNumericCellValue();
                    if (num == (long) num) {
                        return String.valueOf((long) num);
                    } else {
                        // ondalık sayı -> nokta ayırıcı ile döner (ör: 12.5)
                        return String.valueOf(num);
                    }
                case BOOLEAN:
                    return String.valueOf(cell.getBooleanCellValue());
                case FORMULA:
                    try {
                        FormulaEvaluator evaluator = cell.getSheet().getWorkbook().getCreationHelper().createFormulaEvaluator();
                        CellValue cv = evaluator.evaluate(cell);
                        switch (cv.getCellType()) {
                            case STRING:
                                return cv.getStringValue().trim();
                            case NUMERIC:
                                double n = cv.getNumberValue();
                                if (n == (long) n) return String.valueOf((long) n);
                                else return String.valueOf(n);
                            case BOOLEAN:
                                return String.valueOf(cv.getBooleanValue());
                            default:
                                return "";
                        }
                    } catch (Exception fe) {
                        return "";
                    }
                default:
                    return "";
            }
        } catch (Exception e) {
            return "";
        }
    }

    // Hücreye uygun tip ve stil ile yazma
    private static void writeCell(Row row, int colIdx, String rawVal, ColumnType type, CellStyle styleInt, CellStyle styleDouble) {
        Cell cell = row.getCell(colIdx);
        if (cell == null) {
            cell = row.createCell(colIdx);
        }

        try {
            switch (type) {
                case STRING:
                    cell.setCellValue(rawVal == null ? "" : rawVal);
                    break;

                case DOUBLE:
                    if (rawVal == null || rawVal.isBlank()) {
                        cell.setBlank();
                    } else {
                        BigDecimal bd = new BigDecimal(rawVal.replace(",", "."));
                        bd = bd.setScale(2, RoundingMode.HALF_UP);
                        cell.setCellValue(bd.doubleValue());
                        cell.setCellStyle(styleDouble);
                    }
                    break;

                case INT:
                    if (rawVal == null || rawVal.isBlank()) {
                        cell.setBlank();
                    } else {
                        int intVal = (int) Double.parseDouble(rawVal.replace(",", "."));
                        cell.setCellValue(intVal);
                        cell.setCellStyle(styleInt);
                    }
                    break;
            }
        } catch (Exception e) {
            // dönüşüm hatası varsa raw string olarak yaz
            cell.setCellValue(rawVal == null ? "" : rawVal);
        }
    }

    // Örnek main - kendi path'lerini burada güncelle
    public static void main(String[] args) throws Exception {
        String sourceFile = "C:\\Users\\Homex\\Desktop\\LatestStockList\\EnDusukFiyatlar_TamListe.xlsx";
        String refFile = "C:\\Users\\Homex\\Desktop\\LatestStockList\\Trendyol\\Trendyol_Referans.xlsx";

        String sourceKeyCol = "Stock Code"; // source dosyadaki anahtar sütun başlığı
        String refKeyCol = "Barkod";        // ref dosyadaki anahtar sütun başlığı

        Map<String, String> columnMap = new HashMap<>();
        columnMap.put("Buying Price", "Trendyol'da Satılacak Fiyat (KDV Dahil)");
        columnMap.put("Buying Price COPY", "Piyasa Satış Fiyatı (KDV Dahil)");
        columnMap.put("Stock Amount", "Ürün Stok Adedi");

        Map<String, ColumnType> columnTypes = new HashMap<>();
        columnTypes.put("Trendyol'da Satılacak Fiyat (KDV Dahil)", ColumnType.DOUBLE);
        columnTypes.put("Piyasa Satış Fiyatı (KDV Dahil)", ColumnType.DOUBLE);
        columnTypes.put("Ürün Stok Adedi", ColumnType.INT);

        mergeExcel(sourceFile, refFile, sourceKeyCol, refKeyCol, columnMap, columnTypes);
    }
}
