package com.sites.step_def.ExcelTool;

import java.io.IOException;
import java.nio.file.*;
import java.nio.file.attribute.FileTime;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class DosyaIsimleTemizleyici {

    /**
     * Sadece (prefix + uzantı) uyan dosyalarda çalışır.
     * En yeni (dosyaSayisi/2) dosyayı ASLA silmez.
     * Geri kalan (daha eski) dosyaları en eskiden başlayarak siler.
     *
     * Örnek:
     *  dosyaSayisi=30 => korunacak=15
     *  "DENEMEVERİLERİ" + ".xlsx" eşleşenlerden en yeni 15 kalır, diğerleri silinir.
     *
     * @return silinen dosya adedi
     */
    public static int dosyaSilPrefixVeUzantiIle(
            String klasorYolu,
            String baslikPrefix,
            String uzanti,
            int dosyaSayisi
    ) {
        int silinen = 0;

        // Validasyon
        if (klasorYolu == null || klasorYolu.isBlank()) {
            System.err.println("Klasör yolu boş olamaz.");
            return 0;
        }
        if (baslikPrefix == null || baslikPrefix.isBlank()) {
            System.err.println("Başlık(prefix) boş olamaz. Örn: DENEMEVERİLERİ");
            return 0;
        }
        if (uzanti == null || uzanti.isBlank()) {
            System.err.println("Uzantı boş olamaz. Örn: xlsx");
            return 0;
        }
        if (dosyaSayisi < 0) {
            System.err.println("DosyaSayısı negatif olamaz.");
            return 0;
        }

        // "xlsx" gelirse ".xlsx" yap
        String ext = uzanti.startsWith(".") ? uzanti : "." + uzanti;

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



            // 1) Hedef dosyaları filtrele: prefix ile başlasın + uzantı uysun
            List<Path> hedef;
            try (Stream<Path> s = Files.list(klasor)) {
                hedef = s.filter(Files::isRegularFile)
                        .filter(p -> {
                            String name = p.getFileName().toString();
                            String lower = name.toLowerCase(Locale.ROOT);
                            return name.startsWith(baslikPrefix)
                                    && lower.endsWith(ext.toLowerCase(Locale.ROOT));
                        })
                        .collect(Collectors.toList());
            }

            int toplam = hedef.size();
            if (toplam == 0) {
                System.out.println("Eşleşen dosya yok. Prefix=" + baslikPrefix + ", Uzantı=" + ext);
                return 0;
            }

            // 2) En yeni -> en eski sırala (lastModifiedTime)
            hedef.sort((a, b) -> safeLastModified(b).compareTo(safeLastModified(a)));

            // 3) Korunacak en yeni sayısı: dosyaSayisi / 2
            int korunacak = dosyaSayisi / 2;          // 30 -> 15
            korunacak = Math.max(1, korunacak);       // en az 1 koru
            korunacak = Math.min(toplam, korunacak);  // toplamdan fazla olamaz

            // 4) Silinecekler: kalan eski dosyalar
            int silinecek = toplam - korunacak;
            if (silinecek <= 0) {
                System.out.println("Silinecek yok. Eşleşen toplam=" + toplam + ", Korunacak(en yeni)=" + korunacak);
                return 0;
            }

            // 5) En eskiden başlayarak silmek için:
            // Şu an liste en yeni->en eski. Silinecekler en sonda (en eski taraf).
            // Yani index: korunacak .. toplam-1 arası (bunlar daha eski)
            List<Path> silListesi = hedef.subList(korunacak, toplam);

            // Log: korunan en yeniler garanti kalsın
            Path enYeni = hedef.get(0);

            // En eskiden silmek istiyorsan: silListesi şu an "daha yeni -> daha eski" değil,
            // çünkü hedefin o kısmı da en yeni->en eski devam eder.
            // En eskiden silmek için ters çevirelim:
            List<Path> enEskidenSil = new ArrayList<>(silListesi);
            Collections.reverse(enEskidenSil);

            for (Path p : enEskidenSil) {
                try {
                    Files.deleteIfExists(p);
                    silinen++;
                } catch (IOException ex) {
                    System.err.println("Silinemedi: " + p.getFileName() + " | Hata: " + ex.getMessage());
                }
            }

            System.out.println("Prefix=" + baslikPrefix + ", Uzantı=" + ext
                    + " | Eşleşen toplam=" + toplam
                    + " | Korunan en yeni=" + korunacak
                    + " | Silinen=" + silinen
                    + " | En yeni dosya (garanti kaldı)=" + enYeni.getFileName());

        } catch (IOException ex) {
            System.err.println("IO hatası: " + ex.getMessage());
        } catch (Exception ex) {
            System.err.println("Beklenmeyen hata: " + ex.getMessage());
        }

        return silinen;
    }

    private static FileTime safeLastModified(Path p) {
        try {
            return Files.getLastModifiedTime(p);
        } catch (IOException e) {
            // Tarihi okunamayanı "çok eski" sayalım (silme tarafına daha yakın)
            return FileTime.fromMillis(0L);
        }
    }
}
