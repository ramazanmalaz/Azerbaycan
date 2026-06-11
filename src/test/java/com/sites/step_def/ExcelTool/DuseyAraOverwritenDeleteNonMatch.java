package com.sites.step_def.ExcelTool;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.*;
import java.nio.file.*;
import java.util.*;

/**
 * DuseyAraOverwritenDeleteNonMatch
 *
 * - updatePath içindeki satırları referencePath'e göre günceller.
 * - Eğer update satırının updateKey değerine reference'da karşılık gelmiyorsa => o satır silinir.
 * - Tip korunumu / hedef tip dönüşümleri targetColumnTypes ile kontrol edilir.
 * - Java 11 uyumlu, temp dosya -> yedek -> atomik replace yapılır.
 */
public class DuseyAraOverwritenDeleteNonMatch {

    private static final DataFormatter FORMATTER = new DataFormatter(Locale.getDefault());

    public enum MatchMode { EXACT, NORMALIZE_DIGITS }

    /**
     * Ana method — aynı mantığı tutar, fakat eşleşmeyen update satırlarını SİLER.
     *
     * @return güncellenmiş (veya aynı isimli) updatePath döner
     */
    public static String updateInPlaceDeleteNonMatch(String updatePath,
                                                     String referencePath,
                                                     String updateBarcodeCol,
                                                     String refBarcodeCol,
                                                     Map<String,String> mappings, // refCol -> updateCol
                                                     Map<String, CellType> targetColumnTypes, // updateCol -> desired CellType (nullable)
                                                     MatchMode matchMode) throws Exception {

        Objects.requireNonNull(updatePath);
        Objects.requireNonNull(referencePath);
        Objects.requireNonNull(updateBarcodeCol);
        Objects.requireNonNull(refBarcodeCol);
        Objects.requireNonNull(mappings);
        if (targetColumnTypes == null) targetColumnTypes = Collections.emptyMap();
        if (matchMode == null) matchMode = MatchMode.EXACT;

        // 1) Read reference workbook into memory (map by key)
        Map<String, Map<String, CellValue>> refMap = new HashMap<>();
        try (FileInputStream refFis = new FileInputStream(referencePath);
             XSSFWorkbook refWb = new XSSFWorkbook(refFis)) {

            Sheet refSheet = refWb.getSheetAt(0);
            Row refHeader = refSheet.getRow(0);
            if (refHeader == null) throw new IOException("Referans dosyada başlık satırı yok: " + referencePath);

            Map<Integer, String> idxToHeader = new LinkedHashMap<>();
            Integer refKeyIdx = null;
            for (Cell c : refHeader) {
                String name = FORMATTER.formatCellValue(c).trim();
                String norm = name.toLowerCase(Locale.ROOT);
                idxToHeader.put(c.getColumnIndex(), norm);
                if (norm.equals(refColLower(refBarcodeCol))) refKeyIdx = c.getColumnIndex();
            }
            if (refKeyIdx == null) throw new IOException("Referans dosyada eşleşme sütunu bulunamadı: " + refBarcodeCol);

            int last = refSheet.getLastRowNum();
            for (int r = 1; r <= last; r++) {
                Row row = refSheet.getRow(r);
                if (row == null) continue;
                Cell keyCell = row.getCell(refKeyIdx);
                String rawKey = FORMATTER.formatCellValue(keyCell).trim();
                String key = (matchMode == MatchMode.EXACT) ? rawKey : normalizeDigits(rawKey);
                if (key == null || key.isEmpty()) continue;

                Map<String, CellValue> rowMap = new HashMap<>();
                for (Map.Entry<Integer, String> e : idxToHeader.entrySet()) {
                    Cell c = row.getCell(e.getKey());
                    CellValue cv = CellValue.of(c, FORMATTER);
                    rowMap.put(e.getValue(), cv);
                }
                // Last wins
                refMap.put(key, rowMap);
            }
        }

        // 2) Open update workbook, process rows; delete rows with no match
        Path updateP = Paths.get(updatePath);
        Path temp = updateP.resolveSibling(updateP.getFileName().toString() + ".tmp.xlsx");

        List<String> warnings = new ArrayList<>();
        int matchedRows = 0, deletedRows = 0, updatedCells = 0, notFoundCount = 0;

        try (FileInputStream updFis = new FileInputStream(updatePath);
             XSSFWorkbook updWb = new XSSFWorkbook(updFis)) {

            Sheet updSheet = updWb.getSheetAt(0);
            Row updHeader = updSheet.getRow(0);
            if (updHeader == null) throw new IOException("Güncellenecek dosyada başlık yok: " + updatePath);

            Map<String,Integer> updHeaderIdx = new HashMap<>();
            for (Cell c : updHeader) {
                String name = FORMATTER.formatCellValue(c).trim().toLowerCase(Locale.ROOT);
                updHeaderIdx.put(name, c.getColumnIndex());
            }
            Integer updKeyIdx = updHeaderIdx.get(updateBarcodeCol.trim().toLowerCase(Locale.ROOT));
            if (updKeyIdx == null) throw new IOException("Güncellenecek dosyada barkod sütunu bulunamadı: " + updateBarcodeCol);

            int last = updSheet.getLastRowNum();
            // iterate with while because we may shiftRows (delete) and need to adjust indices
            int r = 1;
            while (r <= last) {
                Row row = updSheet.getRow(r);
                if (row == null) {
                    r++;
                    continue;
                }
                Cell keyCell = row.getCell(updKeyIdx);
                String rawKey = FORMATTER.formatCellValue(keyCell).trim();
                String key = (matchMode == MatchMode.EXACT) ? rawKey : normalizeDigits(rawKey);

                // If key is empty -> treat as no match -> delete row
                if (key == null || key.isEmpty()) {
                    // delete row and shift up
                    deleteRowAndShift(updSheet, r, last);
                    deletedRows++;
                    last--; // one less row to process
                    // do NOT increment r (because rows shifted; new content at this index should be processed)
                    continue;
                }

                Map<String, CellValue> refRow = refMap.get(key);
                if (refRow == null) {
                    // No matching reference -> delete this row from update sheet
                    deleteRowAndShift(updSheet, r, last);
                    deletedRows++;
                    notFoundCount++;
                    last--;
                    continue;
                }

                // have a match -> update columns as specified
                matchedRows++;

                for (Map.Entry<String,String> mapEntry : mappings.entrySet()) {
                    String refColRaw = mapEntry.getKey();
                    String updColRaw = mapEntry.getValue();
                    String refCol = refColRaw.trim().toLowerCase(Locale.ROOT);
                    String updCol = updColRaw.trim().toLowerCase(Locale.ROOT);

                    Integer updIdx = updHeaderIdx.get(updCol);
                    if (updIdx == null) {
                        // create new column at end if missing
                        updIdx = createColumnAtEnd(updHeader, updHeaderIdx, updColRaw);
                    }

                    Cell dst = row.getCell(updIdx);
                    if (dst == null) dst = row.createCell(updIdx);

                    CellValue refVal = refRow.get(refCol);

                    // If reference value is blank -> leave target unchanged
                    if (refVal == null || refVal.isBlank()) {
                        continue;
                    }

                    // desired target type, if any
                    CellType desired = null;
                    if (targetColumnTypes.containsKey(updColRaw)) desired = targetColumnTypes.get(updColRaw);
                    else if (targetColumnTypes.containsKey(updCol)) desired = targetColumnTypes.get(updCol);

                    if (desired == null) {
                        // preserve ref type
                        switch (refVal.type) {
                            case NUMERIC:
                                dst.setCellType(CellType.NUMERIC);
                                dst.setCellValue(refVal.numericValue);
                                updatedCells++;
                                break;
                            case BOOLEAN:
                                dst.setCellType(CellType.BOOLEAN);
                                dst.setCellValue(refVal.booleanValue);
                                updatedCells++;
                                break;
                            case FORMULA:
                                dst.setCellType(CellType.FORMULA);
                                dst.setCellFormula(refVal.formula);
                                updatedCells++;
                                break;
                            default:
                                dst.setCellType(CellType.STRING);
                                dst.setCellValue(refVal.stringValue);
                                updatedCells++;
                                break;
                        }
                        continue;
                    }

                    // desired type specified -> try conversion
                    boolean success = false;
                    try {
                        switch (desired) {
                            case NUMERIC:
                                if (refVal.type == CellType.NUMERIC && refVal.numericValue != null) {
                                    dst.setCellType(CellType.NUMERIC);
                                    dst.setCellValue(refVal.numericValue);
                                    success = true;
                                } else {
                                    Double p = robustParseDouble(refVal.stringValue);
                                    if (p != null) {
                                        dst.setCellType(CellType.NUMERIC);
                                        dst.setCellValue(p);
                                        success = true;
                                    }
                                }
                                break;
                            case STRING:
                                dst.setCellType(CellType.STRING);
                                String s = (refVal.type == CellType.NUMERIC && refVal.numericValue != null) ? String.valueOf(refVal.numericValue) : refVal.stringValue;
                                dst.setCellValue(s);
                                success = true;
                                break;
                            case BOOLEAN:
                                if (refVal.type == CellType.BOOLEAN && refVal.booleanValue != null) {
                                    dst.setCellType(CellType.BOOLEAN);
                                    dst.setCellValue(refVal.booleanValue);
                                    success = true;
                                } else {
                                    String bs = refVal.stringValue == null ? "" : refVal.stringValue.trim().toLowerCase(Locale.ROOT);
                                    if ("true".equals(bs) || "false".equals(bs)) {
                                        dst.setCellType(CellType.BOOLEAN);
                                        dst.setCellValue(Boolean.parseBoolean(bs));
                                        success = true;
                                    } else if ("1".equals(bs) || "0".equals(bs)) {
                                        dst.setCellType(CellType.BOOLEAN);
                                        dst.setCellValue("1".equals(bs));
                                        success = true;
                                    }
                                }
                                break;
                            case FORMULA:
                                if (refVal.type == CellType.FORMULA && refVal.formula != null) {
                                    dst.setCellType(CellType.FORMULA);
                                    dst.setCellFormula(refVal.formula);
                                    success = true;
                                } else {
                                    dst.setCellType(CellType.STRING);
                                    dst.setCellValue(refVal.stringValue);
                                    success = true;
                                }
                                break;
                            default:
                                dst.setCellType(CellType.STRING);
                                dst.setCellValue(refVal.stringValue);
                                success = true;
                        }
                    } catch (Exception ex) {
                        warnings.add(String.format("Satır %d - sütun '%s' dönüşüm hatası: %s", r+1, updColRaw, ex.getMessage()));
                        success = false;
                    }

                    if (!success) {
                        warnings.add(String.format("Satır %d - sütun '%s' dönüşüm başarısız; hedef hücre korunacak.", r+1, updColRaw));
                    } else {
                        updatedCells++;
                    }
                } // end mappings

                // row processed; move to next (increment r)
                r++;
            } // end while rows

            // write workbook to temp file
            try (FileOutputStream fos = new FileOutputStream(temp.toFile())) {
                updWb.write(fos);
            }

            // replace original: create backup then atomic move (fallback)
            Path backup = updateP.resolveSibling(updateP.getFileName().toString() + ".bak.xlsx");
            Files.copy(updateP, backup, StandardCopyOption.REPLACE_EXISTING);
            try {
                Files.move(temp, updateP, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException amnse) {
                Files.move(temp, updateP, StandardCopyOption.REPLACE_EXISTING);
            }

            // summary
            System.out.println("Güncelleme tamamlandı (silme dahil). Dosya güncellendi: " + updateP.toAbsolutePath());
            System.out.println("Matched satır: " + matchedRows + ", Silinen satır: " + deletedRows + ", NotFound: " + notFoundCount + ", Updated hücre sayısı (yaklaşık): " + updatedCells);
            if (!warnings.isEmpty()) {
                System.out.println("Uyarılar (ilk 200):");
                warnings.stream().limit(200).forEach(w -> System.out.println(" - " + w));
            } else {
                System.out.println("Uyarı yok.");
            }
            System.out.println("Yedek dosya: " + backup.toAbsolutePath());

            // attempt to delete temp and backup cleanup (backup kept for safety; caller may delete if ister)
            try { Files.deleteIfExists(temp); } catch (IOException ignored) {}
            // (NOT deleting backup here; keep backup for safety; if you want to auto-delete, call safeDelete(backup) )
            return updateP.toString();

        } catch (Exception ex) {
            // cleanup temp if exists
            try { Files.deleteIfExists(temp); } catch (Exception ignored) {}
            throw ex;
        }
    }

    // Delete row r and shift rows below up by 1; last is the lastRowIndex prior to deletion
    private static void deleteRowAndShift(Sheet sheet, int rowIndex, int lastRowIndex) {
        Row rowToRemove = sheet.getRow(rowIndex);
        if (rowToRemove != null) {
            sheet.removeRow(rowToRemove);
        }
        // shift rows up: from rowIndex+1 .. lastRowIndex move to -1
        if (rowIndex + 1 <= lastRowIndex) {
            sheet.shiftRows(rowIndex + 1, lastRowIndex, -1);
        }
    }

    // helper: normalize ref column lower-case name
    private static String refColLower(String s) {
        return s == null ? "" : s.trim().toLowerCase(Locale.ROOT);
    }

    public static String normalizeDigits(String s) {
        if (s == null) return "";
        String trimmed = s.trim();
        if (trimmed.isEmpty()) return "";
        String digits = trimmed.replaceAll("\\D+", "");
        if (!digits.isEmpty()) return digits;
        return trimmed;
    }

    // robust parser (currency, thousand separators, comma/dot decimals) -- same as önceki versiyon
    private static Double robustParseDouble(String raw) {
        if (raw == null) return null;
        String s = raw.trim();
        if (s.isEmpty()) return null;
        s = s.replace("\u00A0","").replace(" ", "");
        s = s.replaceAll("[€£¥₺$%]", "");
        int lastDot = s.lastIndexOf('.');
        int lastComma = s.lastIndexOf(',');
        try {
            if (lastDot >= 0 && lastComma >= 0) {
                if (lastComma > lastDot) {
                    s = s.replace(".", "").replace(",", ".");
                } else {
                    s = s.replace(",", "");
                }
            } else if (lastComma >= 0) {
                s = s.replace(",", ".");
            }
            s = s.replaceAll("[^0-9.\\-]", "");
            if (s.isEmpty() || s.equals(".") || s.equals("-")) return null;
            return Double.parseDouble(s);
        } catch (NumberFormatException nfe) {
            return null;
        }
    }

    // create column at end of header if missing
    private static int createColumnAtEnd(Row headerRow, Map<String,Integer> headerIdxMap, String columnName) {
        int newIdx = headerRow.getLastCellNum();
        if (newIdx < 0) newIdx = 0;
        Cell nc = headerRow.createCell(newIdx, CellType.STRING);
        nc.setCellValue(columnName);
        headerIdxMap.put(columnName.trim().toLowerCase(Locale.ROOT), newIdx);
        return newIdx;
    }

    // holder for reference cell value and type (aynı yapıyı kullandık)
    private static class CellValue {
        final CellType type;
        final String stringValue; // formatted string
        final Double numericValue;
        final Boolean booleanValue;
        final String formula;
        private CellValue(CellType t, String s, Double n, Boolean b, String f) {
            this.type = t; this.stringValue = s; this.numericValue = n; this.booleanValue = b; this.formula = f;
        }
        static CellValue of(Cell c, DataFormatter fmt) {
            if (c == null) return null;
            CellType t = c.getCellType();
            String form = fmt.formatCellValue(c);
            switch (t) {
                case NUMERIC: return new CellValue(CellType.NUMERIC, form, c.getNumericCellValue(), null, null);
                case BOOLEAN: return new CellValue(CellType.BOOLEAN, form, null, c.getBooleanCellValue(), null);
                case FORMULA:
                    try { return new CellValue(CellType.FORMULA, form, null, null, c.getCellFormula()); }
                    catch (Exception ex) { return new CellValue(CellType.STRING, form, null, null, null); }
                case STRING:
                default: return new CellValue(CellType.STRING, form, null, null, null);
            }
        }
        boolean isBlank() {
            if (type == null) return true;
            if (type == CellType.STRING) return stringValue == null || stringValue.trim().isEmpty();
            return false;
        }
    }

    private static void safeDelete(Path path) {
        try {
            boolean deleted = Files.deleteIfExists(path);
            if (deleted) {
                System.out.println("Silindi: " + path.toAbsolutePath());
            } else {
                System.out.println("Silinemedi (mevcut değil veya kullanımda olabilir): " + path.toAbsolutePath());
            }
        } catch (IOException e) {
            System.err.println("Dosya silinirken hata oluştu: " + path.toAbsolutePath());
            e.printStackTrace();
        }
    }
}
