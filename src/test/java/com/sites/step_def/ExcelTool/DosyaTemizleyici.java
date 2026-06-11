package com.sites.step_def.ExcelTool;

import java.io.IOException;
import java.nio.file.*;
import java.nio.file.attribute.FileTime;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class DosyaTemizleyici {

    /**
     * Klasörde verilen uzantıdaki dosyaları bulur.
     * En eskiden başlayarak siler; EN YENİ dosyayı kesinlikle silmez.
     *
     * @param klasorYolu  Örn: "C:\\HepsiBurada" veya "/home/user/HepsiBurada"
     * @param dosyaTipi   Örn: ".txt" veya "txt" (ikisini de kabul eder)
     * @param dosyaSayisi Senin verdiğin sayının yarısı kadar dosya kalacak şekilde ayarlanır (dosyaSayisi/2 kadar kalır)
     * @return silinen dosya adedi
     */
    public static int dosyasil(String klasorYolu, String dosyaTipi, int dosyaSayisi) {
        int silinen = 0;

        // Basit validasyonlar
        if (klasorYolu == null || klasorYolu.isBlank()) {
            System.err.println("Klasör yolu boş olamaz.");
            return 0;
        }
        if (dosyaTipi == null || dosyaTipi.isBlank()) {
            System.err.println("Dosya tipi boş olamaz. Örn: .txt");
            return 0;
        }
        if (dosyaSayisi < 0) {
            System.err.println("DosyaSayısı negatif olamaz.");
            return 0;
        }

        // "txt" gelirse ".txt" yap
        String ext = dosyaTipi.startsWith(".") ? dosyaTipi : "." + dosyaTipi;

        Path klasor = Paths.get(klasorYolu);

        try {
            if (!Files.exists(klasor)) {
                System.err.println("Klasör bulunamadı: " + klasor.toAbsolutePath());
                return 0;
            }
            if (!Files.isDirectory(klasor)) {
                System.err.println("Verilen yol klasör değil: " + klasor.toAbsolutePath());
                return 0;
            }

            // 1) Dosyaları bul
            List<Path> hedefDosyalar;
            try (Stream<Path> stream = Files.list(klasor)) {
                hedefDosyalar = stream
                        .filter(Files::isRegularFile)
                        .filter(p -> p.getFileName().toString().toLowerCase(Locale.ROOT)
                                .endsWith(ext.toLowerCase(Locale.ROOT)))
                        .collect(Collectors.toList());
            }

            int toplam = hedefDosyalar.size();
            if (toplam == 0) {
                System.out.println("Uygun dosya bulunamadı. Uzantı: " + ext);
                return 0;
            }

            // 2) En eskiden en yeniye sırala (lastModifiedTime)
            hedefDosyalar.sort(Comparator.comparing(DosyaTemizleyici::safeLastModified));

            // 3) Kaç dosya kalsın?
            int kalsin = dosyaSayisi / 2;      // 30 => 15
            kalsin = Math.max(1, kalsin);      // en az 1 kalsın (en yeni kesin kalacak şartını garanti)
            kalsin = Math.min(toplam, kalsin); // toplamdan fazla kalamaz

            // 4) Silinecek sayı
            int silinecek = toplam - kalsin;

            // ekstra güvenlik: en yeni dosya asla silinmesin
            // (zaten kalsin >= 1 yaptık, ama yine de defansif)
            silinecek = Math.min(silinecek, toplam - 1);

            if (silinecek <= 0) {
                System.out.println("Silinecek dosya yok. Toplam: " + toplam + ", Kalsın: " + kalsin);
                return 0;
            }

            // 5) En eskilerden başlayarak sil
            for (int i = 0; i < silinecek; i++) {
                Path silinecekDosya = hedefDosyalar.get(i);

                try {
                    Files.deleteIfExists(silinecekDosya);
                    silinen++;
                } catch (IOException ex) {
                    // Tek bir dosya silinemezse tüm işlem patlamasın diye burada yakalıyoruz
                    System.err.println("Silinemedi: " + silinecekDosya + " | Hata: " + ex.getMessage());
                }
            }

            // Bilgi amaçlı log
            Path enYeni = hedefDosyalar.get(toplam - 1);
            System.out.println("Toplam: " + toplam
                    + ", Silinen: " + silinen
                    + ", Kalan hedef: " + kalsin
                    + ", En yeni dosya korundu: " + enYeni.getFileName());

        } catch (IOException ex) {
            // Listeleme/okuma gibi genel IO hataları burada yakalanır
            System.err.println("İşlem sırasında IO hatası: " + ex.getMessage());
        } catch (Exception ex) {
            // Beklenmeyen hatalar için (defansif)
            System.err.println("Beklenmeyen hata: " + ex.getMessage());
        }

        return silinen;
    }

    // lastModified okumada hata olursa en eski gibi davran (başta silinmeye daha yakın olsun diye)
    private static FileTime safeLastModified(Path p) {
        try {
            return Files.getLastModifiedTime(p);
        } catch (IOException e) {
            return FileTime.fromMillis(0L);
        }
    }
}

