package com.sites.step_def;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.List;
import java.io.IOException;
import java.nio.file.*;
import java.util.stream.Stream;

public class DesktopPathResolver {

    private DesktopPathResolver() {}

    public static Path getDesktopDirectory() {
        String os = System.getProperty("os.name", "").toLowerCase();
        try {
            if (os.contains("win")) {
                Path p = getWindowsDesktop();
                if (p != null) return p;
            } else if (os.contains("mac")) {
                return Paths.get(System.getProperty("user.home"), "Desktop");
            } else {
                Path p = getLinuxDesktop();
                if (p != null) return p;
            }
        } catch (Exception ignored) {
            // aşağıda yedeklere düşeceğiz
        }
        // Yedek (fallback): user.home/Desktop
        return Paths.get(System.getProperty("user.home"), "Desktop");
    }

    // --- Windows: JNA ile gerçek Desktop dizini (OneDrive yönlendirmesi dahil) ---
    private static Path getWindowsDesktop() {
        try {
            // JNA: CSIDL_DESKTOPDIRECTORY fiziksel masaüstü klasörü
            // (Gradle/Maven bağımlılıkları aşağıda)
            String desktop = com.sun.jna.platform.win32.Shell32Util
                    .getFolderPath(com.sun.jna.platform.win32.ShlObj.CSIDL_DESKTOPDIRECTORY);
            if (desktop != null && !desktop.isBlank()) {
                Path p = Paths.get(desktop);
                if (Files.exists(p)) return p;
            }
        } catch (Throwable t) {
            // JNA yoksa veya hata olursa aşağıdaki yedekleri dene
        }
        // Yedek: user.home/Desktop (yerelleştirme/OneDrive’da her zaman doğru olmayabilir)
        Path fallback = Paths.get(System.getProperty("user.home"), "Desktop");
        return Files.exists(fallback) ? fallback : fallback;
    }

    // --- Linux: XDG kullanıcı dizinleri ---
    private static Path getLinuxDesktop() throws IOException {
        Path config = Paths.get(System.getProperty("user.home"), ".config", "user-dirs.dirs");
        if (Files.isRegularFile(config)) {
            List<String> lines = Files.readAllLines(config, StandardCharsets.UTF_8);
            for (String line : lines) {
                line = line.trim();
                if (line.startsWith("XDG_DESKTOP_DIR")) {
                    int q1 = line.indexOf('"');
                    int q2 = line.lastIndexOf('"');
                    if (q1 >= 0 && q2 > q1) {
                        String val = line.substring(q1 + 1, q2);
                        val = val.replace("$HOME", System.getProperty("user.home"));
                        Path p = Paths.get(val);
                        if (Files.exists(p)) return p;
                        return p; // kullanıcı henüz klasörü oluşturmamış olabilir
                    }
                }
            }
        }
        // Yedek: user.home/Desktop
        return Paths.get(System.getProperty("user.home"), "Desktop");
    }

    public static void moveFolderContents(Path sourceDir, Path targetDir) throws IOException {
        // 1. Kaynak klasör var mı?
        if (!Files.exists(sourceDir) || !Files.isDirectory(sourceDir)) {
            System.out.println("Kaynak klasör yok veya geçerli değil: " + sourceDir);
            return;
        }

        // 2. Kaynak klasör boş mu?
        try (Stream<Path> sourceFiles = Files.list(sourceDir)) {
            if (sourceFiles.findAny().isEmpty()) {
                System.out.println("Kaynak klasör boş: " + sourceDir);
                return;
            }
        }

        // 3. Hedef klasör yoksa oluştur
        if (!Files.exists(targetDir)) {
            Files.createDirectories(targetDir);
            System.out.println("Hedef klasör oluşturuldu: " + targetDir);
        } else {
            // 4. Hedef klasör varsa içini temizle
            try (Stream<Path> targetFiles = Files.list(targetDir)) {
                targetFiles.forEach(path -> {
                    try {
                        Files.deleteIfExists(path);
                        System.out.println("Silindi: " + path);
                    } catch (IOException e) {
                        System.err.println("Silinemedi: " + path + " Hata: " + e.getMessage());
                    }
                });
            }
        }

        // 5. Kaynak klasördeki dosyaları hedefe taşı
        try (Stream<Path> sourceFiles = Files.list(sourceDir)) {
            sourceFiles.forEach(sourceFile -> {
                Path targetFile = targetDir.resolve(sourceFile.getFileName());
                try {
                    Files.move(sourceFile, targetFile, StandardCopyOption.REPLACE_EXISTING);
                    System.out.println("Taşındı: " + sourceFile + " -> " + targetFile);
                } catch (IOException e) {
                    System.err.println("Taşınamadı: " + sourceFile + " Hata: " + e.getMessage());
                }
            });
        }
    }
}


