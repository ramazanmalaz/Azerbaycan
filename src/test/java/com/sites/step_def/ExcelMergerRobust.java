//package com.sites.step_def;
//
//
//import org.apache.poi.ss.usermodel.*;
//
//import org.apache.poi.xssf.usermodel.XSSFWorkbook;
//
//import java.io.FileInputStream;
//import java.io.FileOutputStream;
//import java.io.IOException;
//import java.nio.file.Files;
//import java.nio.file.Path;
//import java.util.ArrayList;
//import java.util.Iterator;
//import java.util.List;
//
///**
// * ExcelMergerRobust
// * ------------------
// * Bu sınıf, başlık satırı ("No", "Açıklama") olan kısmı otomatik bulur,
// * üstteki gereksiz verileri atlar ve temizlenmiş veriyi yeni bir Excel'e yazar.
// *
// * Geliştirildi: Java 11 uyumlu
// */
//public class ExcelMergerRobust {
//
//    // Temel method — giriş dosyasını okuyup temizler
//    public static void temizleVeKaydet(String girisYolu, String ciktiYolu) {
//        try (FileInputStream fis = new FileInputStream(girisYolu);
//             Workbook workbook = new XSSFWorkbook(fis)) {
//
//            Sheet sheet = workbook.getSheetAt(0); // İlk sayfa alınır
//            int headerIndex = -1;
//
//            // 1️⃣ Başlık satırını bul ("No" ve "Açıklama" geçen satır)
//            for (Row row : sheet) {
//                StringBuilder text = new StringBuilder();
//                for (Cell cell : row) {
//                    text.append(cell.toString()).append(" ");
//                }
//                String content = text.toString().trim().toLowerCase();
//                if (content.contains("no") && content.contains("açıklama")) {
//                    headerIndex = row.getRowNum();
//                    break;
//                }
//            }
//
//            if (headerIndex == -1) {
//                System.out.println("Başlık satırı bulunamadı!");
//                return;
//            }
//
//            // 2️⃣ Verileri başlık satırından itibaren oku
//            List<List<String>> temizVeri = new ArrayList<>();
//            Iterator<Row> rowIterator = sheet.iterator();
//            while (rowIterator.hasNext()) {
//                Row row = rowIterator.next();
//                if (row.getRowNum() < headerIndex) continue; // Üstteki gereksiz satırları atla
//
//                List<String> hucreler = new ArrayList<>();
//                boolean bosSatir = true;
//
//                for (Cell cell : row) {
//                    String val = cell.toString().trim();
//                    hucreler.add(val);
//                    if (!val.isEmpty()) bosSatir = false;
//                }
//
//                if (!bosSatir) {
//                    temizVeri.add(hucreler);
//                }
//            }
//
//            // 3️⃣ Yeni Excel dosyasına temiz verileri yaz
//            Workbook yeni = new XSSFWorkbook();
//            Sheet yeniSayfa = yeni.createSheet("TemizVeri");
//
//            for (int i = 0; i < temizVeri.size(); i++) {
//                Row row = yeniSayfa.createRow(i);
//                List<String> hucreler = temizVeri.get(i);
//                for (int j = 0; j < hucreler.size(); j++) {
//                    row.createCell(j).setCellValue(hucreler.get(j));
//                }
//            }
//
//            // 4️⃣ Kaydet (try-with-resources ile güvenli yazma)
//            Path outPath = Path.of(ciktiYolu);
//            if (Files.exists(outPath)) Files.delete(outPath);
//            try (FileOutputStream fos = new FileOutputStream(outPath.toFile())) {
//                yeni.write(fos); // 🔧 Hata veren satır artık güvenli
//            }
//
//            yeni.close();
//            System.out.println("✅ Temizleme tamamlandı. Çıktı: " + ciktiYolu);
//
//        } catch (IOException e) {
//            e.printStackTrace();
//        }
//    }
//
////    // 5️⃣ Örnek kullanım metodu (main)
////    public static void main(String[] args) {
////        // Giriş Excel dosyasının yolu
////        String giris = "C:/Users/kullanici/Desktop/kod cıktısı olusan.xlsx";
////
////        // Çıkış dosyası (temizlenmiş)
////        String cikti = "C:/Users/kullanici/Desktop/TemizVeri.xlsx";
////
////        // Sınıfın metodunu çağır
////        temizleVeKaydet(giris, cikti);
////    }
//}
