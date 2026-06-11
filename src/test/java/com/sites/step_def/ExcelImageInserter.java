package com.sites.step_def;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.util.IOUtils;
import org.apache.poi.xssf.usermodel.*;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;
import java.awt.image.BufferedImage;
import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.file.*;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;

public class ExcelImageInserter{



    public static void insertImages(String excelPath, int urlColumnIndex, int imageColumnIndex, int startRow, int timeoutMs) throws Exception {
        Path original = Paths.get(excelPath);
        if (!Files.exists(original)) {
            System.out.println("Dosya bulunamadı: " + excelPath);
            return;
        }

        // XSSFWorkbook ile aç (xlsx beklenir)
        try (FileInputStream fis = new FileInputStream(original.toFile());
             XSSFWorkbook wb = new XSSFWorkbook(fis)) {

            XSSFSheet sheet = wb.getSheetAt(0);
            if (sheet == null) {
                System.out.println("İlk sayfa bulunamadı.");
                return;
            }

            XSSFDrawing drawing = sheet.createDrawingPatriarch();
            DataFormatter df = new DataFormatter();
            int lastRow = sheet.getLastRowNum();
            System.out.println("Toplam satır: " + lastRow);

            for (int r = startRow; r <= lastRow; r++) {
                XSSFRow row = sheet.getRow(r);
                if (row == null) continue;
                XSSFCell urlCell = row.getCell(urlColumnIndex);
                if (urlCell == null) continue;

                String urlStr = df.formatCellValue(urlCell).trim();
                if (urlStr.isEmpty()) continue;

                try {
                    byte[] imageBytes = downloadImageBytes(urlStr, timeoutMs);
                    if (imageBytes == null || imageBytes.length == 0) {
                        System.out.println("Satır " + (r + 1) + ": indirilemedi -> " + urlStr);
                        continue;
                    }

                    String format = detectImageFormat(imageBytes);
                    if (format == null) {
                        System.out.println("Satır " + (r + 1) + ": format tanınmadı -> " + urlStr);
                        continue;
                    }

                    int picType = mapFormatToPictureType(format);
                    int picIndex = wb.addPicture(imageBytes, picType);

                    // Geniş anchor: (imageCol, r) - (imageCol+3, r+6) -> görünür alan büyük tutulur
                    XSSFClientAnchor anchor = new XSSFClientAnchor();
                    anchor.setCol1(imageColumnIndex);
                    anchor.setRow1(r);
                    anchor.setCol2(imageColumnIndex + 3);
                    anchor.setRow2(r + 6);
                    anchor.setAnchorType(ClientAnchor.AnchorType.MOVE_AND_RESIZE);

                    XSSFPicture pict = drawing.createPicture(anchor, picIndex);

                    // Resize dene (bazı durumlarda işe yarar)
                    try { pict.resize(); } catch (Exception ignore) {}

                    // Optional: satır yüksekliğini artır (görüntü yüksekliğine göre)
                    try {
                        BufferedImage bimg = ImageIO.read(new ByteArrayInputStream(imageBytes));
                        if (bimg != null) {
                            float rowHeightPoints = bimg.getHeight() * 0.75f;
                            row.setHeightInPoints(Math.max(row.getHeightInPoints(), rowHeightPoints));
                        }
                    } catch (Exception ignore) {}

                    // Debug: workbook'ta toplam gömülü resim sayısını yaz
                    List<? extends PictureData> allPics = wb.getAllPictures();
                    System.out.println("Satır " + (r + 1) + ": resim eklendi -> " + urlStr + " (format=" + format + ", picIndex=" + picIndex + ", totalPics=" + allPics.size() + ")");
                } catch (Exception ex) {
                    System.out.println("Satır " + (r + 1) + " hata: " + ex.getMessage());
                    ex.printStackTrace(System.out);
                }
            }

            // Kaydet: önce temp dosyaya yaz, sonra yedekle ve orijinali değiştir
            Path tmp = Files.createTempFile("tmp_xlsx_", ".xlsx");
            try (FileOutputStream fos = new FileOutputStream(tmp.toFile())) {
                wb.write(fos);
                fos.flush();
            }

            long tmpSize = Files.size(tmp);
            System.out.println("Temp dosya yazıldı (bytes): " + tmpSize);

            // Yedekle orjinali
            String backupName = excelPath + ".backup_" + System.currentTimeMillis();
            Path backupPath = Paths.get(backupName);
            Files.copy(original, backupPath, StandardCopyOption.REPLACE_EXISTING);
            // Geçiciyi orijinal ile değiştir
            Files.move(tmp, original, StandardCopyOption.REPLACE_EXISTING);

            System.out.println("İşlem tamamlandı. Yedek: " + backupPath + ", kaydedildi: " + excelPath);
        }
    }

    // --- Redirect-takip eden indirme
    private static byte[] downloadImageBytes(String urlStr, int timeoutMs) throws IOException {
        final int MAX_REDIRECTS = 8;
        String current = urlStr;
        int redirects = 0;

        while (true) {
            URL url = new URL(current);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setInstanceFollowRedirects(false); // manuel takip
            conn.setConnectTimeout(timeoutMs);
            conn.setReadTimeout(timeoutMs);
            conn.setRequestMethod("GET");
            conn.setRequestProperty("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) Java-ExcelImageInserter/1.0");
            conn.setRequestProperty("Accept", "image/*, */*;q=0.1");
            // Eğer sunucu referer isterse aşağıdaki yorumu açıp uygun referer koy:
            // conn.setRequestProperty("Referer", "https://resim.bilgisayarim.com.tr/");

            int code = conn.getResponseCode();

            if (code >= 200 && code < 300) {
                String ct = conn.getContentType();
                if (ct == null || !ct.toLowerCase(Locale.ROOT).startsWith("image/")) {
                    // Bazı sunucuların yanlış content-type verebileceğini göz önünde tut; yine de izin vermek istersen burayı değiştirebilirsin.
                    throw new IOException("Beklenen image tipi gelmedi, content-type=" + ct + " (url=" + current + ")");
                }
                try (InputStream is = conn.getInputStream()) {
                    return IOUtils.toByteArray(is);
                }
            } else if (code == HttpURLConnection.HTTP_MOVED_PERM ||
                    code == HttpURLConnection.HTTP_MOVED_TEMP ||
                    code == HttpURLConnection.HTTP_SEE_OTHER ||
                    code == 307 || code == 308) {
                String location = conn.getHeaderField("Location");
                if (location == null || location.isEmpty()) {
                    throw new IOException("Redirect alındı fakat Location header yok (kod=" + code + ")");
                }
                URL next = new URL(url, location); // relative path handle eder
                current = next.toString();
                redirects++;
                conn.disconnect();
                System.out.println("Redirect -> " + current);
                if (redirects > MAX_REDIRECTS) throw new IOException("Çok fazla redirect (" + redirects + ")");
                continue;
            } else {
                throw new IOException("HTTP durum kodu: " + code + " (url=" + current + ")");
            }
        }
    }

    // --- ImageIO ile format tespiti
    private static String detectImageFormat(byte[] imageBytes) throws IOException {
        try (ImageInputStream iis = ImageIO.createImageInputStream(new ByteArrayInputStream(imageBytes))) {
            Iterator<ImageReader> readers = ImageIO.getImageReaders(iis);
            if (!readers.hasNext()) return null;
            ImageReader reader = readers.next();
            String format = reader.getFormatName();
            reader.dispose();
            return format == null ? null : format.toLowerCase(Locale.ROOT);
        }
    }

    // --- format -> POI picture type
    private static int mapFormatToPictureType(String format) {
        if (format == null) return Workbook.PICTURE_TYPE_PNG;
        switch (format.toLowerCase(Locale.ROOT)) {
            case "png": return Workbook.PICTURE_TYPE_PNG;
            case "jpeg":
            case "jpg": return Workbook.PICTURE_TYPE_JPEG;
//            case "gif": return Workbook.PICTURE_TYPE_GIF;
            case "bmp": return Workbook.PICTURE_TYPE_DIB;
            default: return Workbook.PICTURE_TYPE_PNG;
        }
    }
}
