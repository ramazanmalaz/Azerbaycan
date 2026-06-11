//package com.sites.step_def;
//import java.io.File;
//import java.io.FilenameFilter;
//
//
//
//public class Exceloperations {
//
//    public static void prepareExcelDownloadFolder() {
//        String desktopPath = System.getProperty("user.home") + File.separator + "Desktop";
//        File excelFolder = new File(desktopPath + File.separator + "excelFile");
//
//        // Eğer klasör yoksa oluştur
//        if (!excelFolder.exists()) {
//            boolean created = excelFolder.mkdirs();
//            if (created) {
//                System.out.println("Klasör oluşturuldu: " + excelFolder.getAbsolutePath());
//            } else {
//                System.out.println("Klasör oluşturulamadı!");
//            }
//        }
//
//        // Var olan klasördeki Excel dosyalarını sil
//        File[] files = excelFolder.listFiles((dir, name) -> name.toLowerCase().endsWith(".xls") || name.toLowerCase().endsWith(".xlsx"));
//        if (files != null) {
//            for (File file : files) {
//                if (file.delete()) {
//                    System.out.println("Silindi: " + file.getName());
//                } else {
//                    System.out.println("Silinemedi: " + file.getName());
//                }
//            }
//        }
//    }
//}
