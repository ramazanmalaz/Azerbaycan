package com.sites.step_def.N11;

import com.sites.step_def.DesktopPathResolver;
import com.sites.utilities.ConfigReader;



import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.FileInputStream;
import java.io.InputStream;
import java.math.BigDecimal;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.*;
import java.util.stream.Collectors;

/**
 * N11PriceStockUpdater (REVİZE)
 *
 * - Orijinal sınıf ismi korunmuştur (isteğiniz üzere).
 * - Tekil gönderim metodu (runSingleUpdate) korunmuştur.
 * - Yeni eklenen metot: runBatchUpdateFromExcel(String excelPath)
 *   -> Excel (.xlsx) okur, satırları doğrular, 1000'lik partiler halinde
 *      N11 price-stock-update endpoint'ine gönderir.
 * - Apache POI (XSSFWorkbook) kullanır (Excel .xlsx).
 * - Java 11 HttpClient ile istek gönderir.
 * - Hatalı satırlar ayrıntılı toplanır; terminalde renkli (ANSI) çıktı verilir.
 *
 * Gereksinimler (pom.xml):
 *  - org.apache.poi:poi-ooxml
 *
 * Kullanım örneği:
 *  - N11PriceStockUpdater.runBatchUpdateFromExcel("C:/path/to/file.xlsx");
 *
 * Öğrenci seviyesinde yorumlar satır satır eklendi.
 */
public class N11PriceStockUpdater {

    // N11 endpoint (doküman)
    private static final String PRICE_STOCK_ENDPOINT = "https://api.n11.com/ms/product/tasks/price-stock-update";

    // Http Client (timeout ayarlı)
    private static final HttpClient CLIENT = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(15))
            .build();

    // ANSI renk kodları (terminal çıktısını renklendirmek için)
    private static final String ANSI_RESET  = "\u001B[0m";
    private static final String ANSI_RED    = "\u001B[31m";
    private static final String ANSI_GREEN  = "\u001B[32m";
    private static final String ANSI_YELLOW = "\u001B[33m";

    // --------------------------
    // ORİJİNAL tekil metot korundu
    // --------------------------
    public static void runSingleUpdate(String stockCodeRaw,
                                       String listPrice,
                                       String salePrice,
                                       int quantity,
                                       String currencyTypeRaw) {
        String apiKey = ConfigReader.get("N11ApiKey");
        String apiSecret = ConfigReader.get("N11ApiPass");
        if (apiKey == null || apiKey.isEmpty() || apiSecret == null || apiSecret.isEmpty()) {
            System.err.println("HATA: N11ApiKey veya N11ApiPass eksik!");
            return;
        }

        String stockCode = normalizeStockCode(stockCodeRaw);
        String currency = mapCurrency(currencyTypeRaw);

        // Basit payload (tek SKU)
        String jsonPayload = "{\n" +
                "  \"payload\": {\n" +
                "    \"integrator\": \"MyIntegratorName\",\n" +
                "    \"skus\": [\n" +
                "      {\n" +
                "        \"stockCode\": \"" + escapeJson(stockCode) + "\",\n" +
                "        \"listPrice\": " + formatTwoDecimalsStr(listPrice) + ",\n" +
                "        \"salePrice\": " + formatTwoDecimalsStr(salePrice) + ",\n" +
                "        \"quantity\": " + quantity + ",\n" +
                "        \"currencyType\": \"" + escapeJson(currency) + "\"\n" +
                "      }\n" +
                "    ]\n" +
                "  }\n" +
                "}";

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(PRICE_STOCK_ENDPOINT))
                .timeout(Duration.ofSeconds(30))
                .header("Content-Type", "application/json")
                .header("appkey", apiKey)
                .header("appsecret", apiSecret)
                .POST(HttpRequest.BodyPublishers.ofString(jsonPayload))
                .build();

        System.out.println("---- Tekil N11 price-stock-update isteği gönderiliyor ----");
        System.out.println("Request body:\n" + jsonPayload);
        System.out.println("---------------------------------------------------------");

        try {
            HttpResponse<String> resp = CLIENT.send(request, HttpResponse.BodyHandlers.ofString());
            System.out.println("Response Code: " + resp.statusCode());
            System.out.println("Response Body:\n" + resp.body());
        } catch (Exception e) {
            System.err.println("İstek gönderilirken hata: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // -----------------------------------------------------
    // YENİ: Excel'den toplu okuma + batch gönderim metodu
    // -----------------------------------------------------
    /**
     * runBatchUpdateFromExcel
     *
     * - excelPath: .xlsx uzantılı dosya yolu (mutlaka .xlsx)
     * - Dosyadaki her satır için validasyon yapılır; hatalar toplanır.
     * - 1000 SKU limitine göre parti parti (chunk) gönderim yapılır.
     * - Her parti sonrası response kontrol edilir; hata olursa kırmızı ile yazdırılır.
     *
     * Excel sütun başlıkları beklenen (örnek):
     * Stok Kodu | Piyasa Satış Fiyatı (KDV Dahil) | N11 Satış Fiyatı (KDV Dahil) | Stok | Para Birimi
     */
    public static void runBatchUpdateFromExcel(String excelPath) {
        System.out.println("Excel'den okuma başlıyor: " + excelPath);

        List<RowItem> rows = new ArrayList<>();
        List<String> globalErrors = new ArrayList<>();

        // 1) Excel'i oku
        try (InputStream is = new FileInputStream(excelPath);
             Workbook wb = new XSSFWorkbook(is)) {

            Sheet sheet = wb.getSheetAt(0); // ilk sheet
            Iterator<Row> it = sheet.iterator();

            // 1. satır başlık olabilir => başlığı kontrol edip atla
            if (!it.hasNext()) {
                System.err.println(ANSI_RED + "HATA: Excel dosyasında satır yok." + ANSI_RESET);
                return;
            }
            Row header = it.next();
            Map<String, Integer> colIndex = detectHeaderIndexes(header);

            // required columns check
            List<String> required = Arrays.asList("stok kodu", "piyasa satış fiyatı (kdv dahil)", "n11 satış fiyatı (kdv dahil)", "stok", "para birimi");
            for (String r : required) {
                if (!colIndex.containsKey(r)) {
                    System.err.println(ANSI_RED + "HATA: Beklenen başlık bulunamadı: " + r + ANSI_RESET);
                    return;
                }
            }

            int rowNum = 1;
            while (it.hasNext()) {
                Row r = it.next();
                rowNum++;

                try {
                    String rawStockCode = getCellString(r.getCell(colIndex.get("stok kodu")));
                    String rawPiyasa = getCellString(r.getCell(colIndex.get("piyasa satış fiyatı (kdv dahil)")));
                    String rawN11Price = getCellString(r.getCell(colIndex.get("n11 satış fiyatı (kdv dahil)")));
                    String rawStock = getCellString(r.getCell(colIndex.get("stok")));
                    String rawCurrency = getCellString(r.getCell(colIndex.get("para birimi")));

                    // Basit satır boş kontrolü
                    if ((rawStockCode == null || rawStockCode.isEmpty())) {
                        globalErrors.add("Satır " + rowNum + ": Stok Kodu boş, atlandı.");
                        continue;
                    }

                    // normalize stok kodu
                    String stockCode = normalizeStockCode(rawStockCode);

                    // parse fiyatlar ve stok
                    String listPrice = rawPiyasa != null ? rawPiyasa.trim() : null;
                    String salePrice = rawN11Price != null ? rawN11Price.trim() : null;

                    // stok integer parse
                    int quantity = 0;
                    try {
                        if (rawStock != null && !rawStock.isEmpty()) {
                            // virgül ayracı olursa replace
                            String cleaned = rawStock.replace(",", ".").split("\\.")[0];
                            quantity = Integer.parseInt(cleaned.trim());
                        }
                    } catch (Exception ex) {
                        globalErrors.add("Satır " + rowNum + " stok parse hatası: " + ex.getMessage());
                        continue;
                    }

                    // Validasyon: eğer fiyat güncellemesi varsa (doküman) listPrice + salePrice birlikte gönderilmeli
                    boolean hasPrice = (listPrice != null && !listPrice.isEmpty()) || (salePrice != null && !salePrice.isEmpty());
                    if (hasPrice) {
                        if (listPrice == null || listPrice.isEmpty() || salePrice == null || salePrice.isEmpty()) {
                            globalErrors.add("Satır " + rowNum + " : Fiyat güncellemesi için hem Piyasa hem N11 fiyatı olmalı.");
                            continue;
                        }
                        // replace comma with dot for decimal
                        listPrice = listPrice.replace(",", ".").trim();
                        salePrice = salePrice.replace(",", ".").trim();
                        // check decimal places (2)
                        if (!twoDecimalPlaces(listPrice) || !twoDecimalPlaces(salePrice)) {
                            globalErrors.add("Satır " + rowNum + " : listPrice/salePrice 2 ondalık haneye sahip olmalı (nokta ayracı).");
                            continue;
                        }
                        // listPrice >= salePrice
                        try {
                            BigDecimal lp = new BigDecimal(listPrice);
                            BigDecimal sp = new BigDecimal(salePrice);
                            if (lp.compareTo(sp) < 0) {
                                globalErrors.add("Satır " + rowNum + " : listPrice salePrice'dan küçük olamaz.");
                                continue;
                            }
                        } catch (Exception ex) {
                            globalErrors.add("Satır " + rowNum + " fiyat parse hatası: " + ex.getMessage());
                            continue;
                        }
                    }

                    // currency map
                    String currency = mapCurrency(rawCurrency);

                    // accumulate
                    RowItem item = new RowItem(stockCode, listPrice, salePrice, quantity, currency, rowNum);
                    rows.add(item);

                } catch (Exception ex) {
                    globalErrors.add("Satır " + rowNum + " genel hata: " + ex.getMessage());
                }
            }

        } catch (Exception e) {
            System.err.println(ANSI_RED + "Excel okuma hatası: " + e.getMessage() + ANSI_RESET);
            e.printStackTrace();
            return;
        }

        // Eğer validasyon hataları varsa bunları göster (kırmızı)
        if (!globalErrors.isEmpty()) {
            System.out.println(ANSI_RED + "Excel validasyonunda hata(lar) bulundu:" + ANSI_RESET);
            globalErrors.forEach(s -> System.out.println(ANSI_RED + "  - " + s + ANSI_RESET));
            // buradan devam edebilirsiniz; isterseniz hataları düzelttikten sonra tekrar çalıştırın.
        }

        // 2) Parçala (max 1000) -> N11 dokümanına göre tek istek max 1000 sku
        int batchSize = 1000;
        List<List<RowItem>> batches = new ArrayList<>();
        for (int i = 0; i < rows.size(); i += batchSize) {
            batches.add(rows.subList(i, Math.min(i + batchSize, rows.size())));
        }

        System.out.println("Toplam satır (geçerli): " + rows.size() + ", Parti sayısı: " + batches.size());

        String apiKey = ConfigReader.get("N11ApiKey");
        String apiSecret = ConfigReader.get("N11ApiPass");
        if (apiKey == null || apiKey.isEmpty() || apiSecret == null || apiSecret.isEmpty()) {
            System.err.println(ANSI_RED + "HATA: N11ApiKey veya N11ApiPass eksik!" + ANSI_RESET);
            return;
        }

        // 3) Her parti için payload oluştur ve gönder
        int batchIndex = 0;
        List<String> failedBatches = new ArrayList<>();
        for (List<RowItem> batch : batches) {
            batchIndex++;
            String payload = buildPayload(batch);
            System.out.println(ANSI_YELLOW + "Gönderilen parti (" + batchIndex + "/" + batches.size() + "), SKU count: " + batch.size() + ANSI_RESET);
            // debug: payload print optional (çok büyük dosyalarda yorucu olabilir)
            // System.out.println(payload);

            try {
                HttpRequest request = HttpRequest.newBuilder()
                        .uri(URI.create(PRICE_STOCK_ENDPOINT))
                        .timeout(Duration.ofSeconds(60))
                        .header("Content-Type", "application/json")
                        .header("appkey", apiKey)
                        .header("appsecret", apiSecret)
                        .POST(HttpRequest.BodyPublishers.ofString(payload))
                        .build();

                HttpResponse<String> resp = CLIENT.send(request, HttpResponse.BodyHandlers.ofString());
                int code = resp.statusCode();
                String body = resp.body();


                // Başarılı aralığı 2xx
                boolean isError = isErrorResponse(code, body);
                if (isError) {
                    String failMessage = "Parti " + batchIndex + " başarısız. HTTP code: " + code
                            + " - body: " + summarize(body);
                    if (!failedBatches.contains(failMessage)) {
                        failedBatches.add(failMessage);
                    }
                    System.out.println(ANSI_RED + failMessage + ANSI_RESET);
                } else {
                    Long taskId = parseTaskId(body);
                    if (taskId != null) {
                        System.out.println(ANSI_GREEN + "Parti " + batchIndex + " başarılı. TaskId: "
                                + taskId + ANSI_RESET);
                    } else {
                        System.out.println(ANSI_GREEN + "Parti " + batchIndex + " başarılı (taskId dönmedi). Response code: "
                                + code + ANSI_RESET);
                    }
                }

            } catch (Exception e) {
                System.out.println(ANSI_RED + "Parti " + batchIndex + " gönderim hatası: " + e.getMessage() + ANSI_RESET);
                failedBatches.add("Parti " + batchIndex + " exception: " + e.getMessage());
            }
        }

        // 4) Sonuç raporu
        if (failedBatches.isEmpty()) {
            System.out.println(ANSI_GREEN + "Tüm partiler başarılı şekilde gönderildi." + ANSI_RESET);
        } else {
            System.out.println(ANSI_RED + "Bazı partiler başarısız oldu:" + ANSI_RESET);
            failedBatches.forEach(s -> System.out.println(ANSI_RED + "  - " + s + ANSI_RESET));
        }
    }

    // -------------------------
    // Yardımcı metotlar & sınıflar
    // -------------------------

    // RowItem: excel satırından gelen veriyi tutar
    private static class RowItem {
        String stockCode;
        String listPrice; // nokta decimal, 2 hane
        String salePrice; // nokta decimal, 2 hane
        int quantity;
        String currency;
        int sourceRow; // excel kaynak satır numarası (hata raporlama için)

        RowItem(String stockCode, String listPrice, String salePrice, int quantity, String currency, int sourceRow) {
            this.stockCode = stockCode;
            this.listPrice = listPrice;
            this.salePrice = salePrice;
            this.quantity = quantity;
            this.currency = currency;
            this.sourceRow = sourceRow;
        }
    }

    // Detect header indexes: büyük/küçük harf ignore, trim
    private static Map<String, Integer> detectHeaderIndexes(Row header) {
        Map<String, Integer> map = new HashMap<>();
        for (Cell c : header) {
            String text = c.getStringCellValue();
            if (text == null) continue;
            String key = text.trim().toLowerCase(Locale.ROOT);
            map.put(key, c.getColumnIndex());
        }
        return map;
    }

    // Hücreyi güvenli string olarak al
    private static String getCellString(Cell cell) {
        if (cell == null) return null;
        switch (cell.getCellType()) {
            case STRING:
                return cell.getStringCellValue();
            case NUMERIC:
                // sayısal gelirse nokta ile göster
                double d = cell.getNumericCellValue();
                // Eğer tam sayı ise .0 olmasını engelleme
                if (Math.floor(d) == d) return String.valueOf((long) d);
                else return String.valueOf(d);
            case FORMULA:
                try {
                    return cell.getStringCellValue();
                } catch (Exception e) {
                    try {
                        double dv = cell.getNumericCellValue();
                        return String.valueOf(dv);
                    } catch (Exception ex) {
                        return null;
                    }
                }
            case BLANK:
            case _NONE:
            default:
                return null;
        }
    }

    // Build JSON payload for a batch of RowItem
    private static String buildPayload(List<RowItem> batch) {
        StringBuilder sb = new StringBuilder();
        sb.append("{\"payload\":{\"integrator\":\"MyIntegratorName\",\"skus\":[");
        String joins = batch.stream().map(item -> {
            StringBuilder i = new StringBuilder();
            i.append("{");
            i.append("\"stockCode\":\"").append(escapeJson(item.stockCode)).append("\",");

            // If price present: include both listPrice and salePrice
            if (item.listPrice != null && !item.listPrice.isEmpty() && item.salePrice != null && !item.salePrice.isEmpty()) {
                i.append("\"listPrice\":").append(formatTwoDecimalsStr(item.listPrice)).append(",");
                i.append("\"salePrice\":").append(formatTwoDecimalsStr(item.salePrice)).append(",");
            }
            i.append("\"quantity\":").append(item.quantity).append(",");
            i.append("\"currencyType\":\"").append(escapeJson(item.currency)).append("\"");
            i.append("}");
            return i.toString();
        }).collect(Collectors.joining(","));
        sb.append(joins);
        sb.append("]}}");
        return sb.toString();
    }

    // Normalize stockCode (aynı mantık)
    private static String normalizeStockCode(String raw) {
        if (raw == null) return "";
        String s = raw.trim();
        if (s.matches("^\\d+$")) return s;
        if (s.toUpperCase(Locale.ROOT).contains("E")) {
            try {
                BigDecimal bd = new BigDecimal(s);
                String plain = bd.toPlainString();
                if (plain.contains(".")) {
                    if (plain.matches(".*\\.0+$")) {
                        plain = plain.substring(0, plain.indexOf('.'));
                    } else {
                        plain = plain.split("\\.")[0];
                    }
                }
                return plain;
            } catch (Exception ex) {
                return s.replaceAll("[^0-9]", "");
            }
        }
        if (s.contains(".") && s.matches("[0-9.]+")) {
            if (s.matches("^[0-9]+\\.0+$")) {
                return s.substring(0, s.indexOf('.'));
            } else {
                return s.split("\\.")[0];
            }
        }
        return s;
    }

    // Currency mapping
    private static String mapCurrency(String currencyRaw) {
        if (currencyRaw == null) return "TL";
        String c = currencyRaw.trim().toUpperCase(Locale.ROOT);
        if (c.equals("TRY")) return "TL";
        return c;
    }

    // Format two decimals string (girdi nokta veya virgül olabilir)
    private static String formatTwoDecimalsStr(String priceStr) {
        if (priceStr == null) return "0.00";
        try {
            BigDecimal bd = new BigDecimal(priceStr.replace(",", "."));
            bd = bd.setScale(2, BigDecimal.ROUND_HALF_UP);
            return bd.toPlainString();
        } catch (Exception e) {
            return "0.00";
        }
    }

    private static String escapeJson(String s) {
        if (s == null) return "";
        return s.replace("\"", "\\\"");
    }

    // parse taskId (basit)
    private static Long parseTaskId(String responseBody) {
        if (responseBody == null) return null;
        String body = responseBody.trim();
        int idx = body.indexOf("\"id\":");
        if (idx >= 0) {
            int start = idx + 5;
            StringBuilder sb = new StringBuilder();
            for (int i = start; i < body.length(); i++) {
                char ch = body.charAt(i);
                if (Character.isDigit(ch)) sb.append(ch);
                else break;
            }
            if (sb.length() > 0) {
                try {
                    return Long.parseLong(sb.toString());
                } catch (NumberFormatException ignore) {
                }
            }
        }
        return null;
    }

    private static boolean twoDecimalPlaces(String s) {
        try {
            if (s == null) return false;
            String[] parts = s.split("\\.");
            if (parts.length == 1) return true; // "100" kabul edilebilir; formatTwoDecimalsStr ile 100.00 olur
            return parts[1].length() <= 2; // en fazla 2 hane (doküman 2 hane gerektiriyor)
        } catch (Exception e) {
            return false;
        }
    }
    private static boolean isErrorResponse(int code, String body) {
        if (!(code >= 200 && code < 300)) return true;
        if (body == null) return false;
        String lower = body.toLowerCase(Locale.ROOT);

        List<String> errorIndicators = Arrays.asList("error", "exception", "failed", "failure", "\"status\":\"failed\"", "\"status\":\"error\"");
        for (String ind : errorIndicators) {
            if (lower.contains(ind)) return true;
        }
        return false;
    }
    private static String summarize(String body) {
        if (body == null) return "";
        String trimmed = body.trim();
        if (trimmed.length() <= 300) return trimmed;
        return trimmed.substring(0, 300) + "...(truncated)";
    }

    public static void main(String[] args) {
        String excelPath = "C:\\Users\\Homex\\Desktop\\LatestStockList\\N11\\N11_Referans_31102025_0106.xlsx";
        // Tek satır ile toplu gönderimi başlatır
        N11PriceStockUpdater.runBatchUpdateFromExcel(excelPath);
    }

}
