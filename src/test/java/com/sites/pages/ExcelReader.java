//package com.sites.pages;
//
//
//import com.sites.pages.StokItem;
//import org.apache.poi.ss.usermodel.*;
//import org.apache.poi.xssf.usermodel.XSSFWorkbook;
//
//import java.io.File;
//import java.io.FileInputStream;
//import java.util.*;
//
//
//public class ExcelReader {
//
//    public static Map<String, StokItem> okuVeFiltrele(File dosya) throws Exception {
//        Map<String, StokItem> sonuc = new LinkedHashMap<>();
//
//        try (FileInputStream fis = new FileInputStream(dosya);
//             Workbook wb = new XSSFWorkbook(fis)) {
//
//            Sheet sheet = wb.getSheetAt(0);
//            Iterator<Row> rows = sheet.iterator();
//            rows.next(); // başlık satırını atla
//
//            while (rows.hasNext()) {
//                Row row = rows.next();
//                String stokKodu = getString(row.getCell(0));
//                String stokAdi = getString(row.getCell(1));
//                String stokAdi2 = getString(row.getCell(2));
//                String marka = getString(row.getCell(3));
//                int miktar = parseMiktar(row.getCell(4));
//                double fiyat = getDouble(row.getCell(5));
//                double skFiyat = getDouble(row.getCell(6));
//                String kurKodu = getString(row.getCell(7));
//
//                if (miktar < 3 || stokKodu.isEmpty()) continue;
//                if (!sonuc.containsKey(stokKodu)) {
//                    sonuc.put(stokKodu, new StokItem(stokKodu, stokAdi, stokAdi2, marka, miktar, fiyat, skFiyat, kurKodu));
//                }
//            }
//        }
//
//        return sonuc;
//    }
//
//    private static String getString(Cell cell) {
//        return (cell == null) ? "" : cell.toString().trim();
//    }
//
//    private static double getDouble(Cell cell) {
//        try {
//            return Double.parseDouble(cell.toString());
//        } catch (Exception e) {
//            return 0;
//        }
//    }
//
//    private static int parseMiktar(Cell cell) {
//        if (cell == null) return 0;
//        String str = cell.toString().replace("+", "").trim();
//        try {
//            return (int) Double.parseDouble(str);
//        } catch (Exception e) {
//            return 0;
//        }
//    }
//}
