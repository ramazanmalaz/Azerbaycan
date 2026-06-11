package com.sites.step_def.Trendyol;

import com.sites.utilities.ConfigReader;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.*;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.URI;
import java.net.http.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.Duration;
import java.util.*;
import java.util.stream.Collectors;

/**
 * TrendyolStockPriceUpdater
 *
 * - Tek sınıf halinde: Excel oku -> normalize et -> batch'le gönder (veya preview).
 * - Java 11 HttpClient, Apache POI (xlsx), Jackson ObjectMapper kullanır.
 * - Kritik: fiyatlar BigDecimal ile parse edilir -> price * 100 -> long (kuruş) olarak gönderilir.
 * - PreviewMode config ile kontrol edilir; default false (yani gerçek gönderim).
 *
 * Usage: uploadExcelAndSend("C:\\path\\to\\file.xlsx")
 *
 * Not: ConfigReader.get("supplierId","apiKey","apiSecret","apiBase") gereklidir.
 */
public class TrendyolIntegrationUtils {

    private static final ObjectMapper MAPPER = new ObjectMapper();
    private static final Path PENDING_FILE = Paths.get("pending-batches.txt");
    private static final int BATCH_SIZE = 1000; // isteğe göre düşür
    private static final long INITIAL_POLL_MS = 2000L;

    public static void main(String[] args) throws Exception {
        // örnek: excel path'i buraya ver
        String excelPath = "C:\\Users\\Homex\\Desktop\\LatestStockList\\Trendyol\\Trendyol_Referans_29102025_0418.xlsx";
        List<String> batchIds = uploadExcelAndSend(excelPath);
        System.out.println("Bitti. Gönderilen/preview batch sayısı: " + batchIds.size());
        batchIds.forEach(id -> System.out.println(" -> " + id));
    }

    /**
     * Ana method:
     * - Excel'i okur, validasyon yapar, batch'lere böler.
     * - Preview mode ise sadece dosya yazar; değilse POST + kısa poll yapar.
     * - Döner: oluşturulan batch id'lerin listesi (preview key'ler veya gerçek batchRequestId'ler).
     */
    public static List<String> uploadExcelAndSend(String excelPath) throws Exception {
        // Config
        String sellerId = ConfigReader.get("supplierId");
        String apiKey = ConfigReader.get("apiKey");
        String apiSecret = ConfigReader.get("apiSecret");
        String apiBase = ConfigReader.get("apiBase"); // ex: https://apigw.trendyol.com

        if (sellerId == null || apiKey == null || apiSecret == null || apiBase == null) {
            throw new IllegalStateException("Config eksik. supplierId/apiKey/apiSecret/apiBase girilmeli.");
        }

        String previewCfg = ConfigReader.get("previewMode");
        boolean previewMode = previewCfg == null ? false : Boolean.parseBoolean(previewCfg);
        // KDV configs (opsiyonel)
        boolean excelContainsVat = Optional.ofNullable(ConfigReader.get("excelContainsVat")).map(Boolean::parseBoolean).orElse(true);
        boolean trendyolExpectsNet = Optional.ofNullable(ConfigReader.get("trendyolExpectsNetPrice")).map(Boolean::parseBoolean).orElse(false);
        BigDecimal vatRate = Optional.ofNullable(ConfigReader.get("vatRate")).map(BigDecimal::new).orElse(new BigDecimal("0.18"));

        // 1) Excel oku
        List<RowDto> rows = readExcel(excelPath);
        System.out.println("Excel'den okunan satır sayısı: " + rows.size());
        if (rows.isEmpty()) return Collections.emptyList();

        // 2) validate & normalize
        List<RowDto> valid = new ArrayList<>();
        List<InvalidRow> invalids = new ArrayList<>();
        int i = 1;
        for (RowDto r : rows) {
            i++;
            List<String> errs = new ArrayList<>();
            if (r.barcode == null || r.barcode.isBlank()) errs.add("Barcode boş");
            BigDecimal parsedPrice = parsePriceToBigDecimal(r.priceRaw); // TL
            if (parsedPrice == null) errs.add("Fiyat parse edilemedi: '" + r.priceRaw + "'");
            Integer qty = parseQty(r.qtyRaw);
            if (qty == null) errs.add("Adet parse edilemedi: '" + r.qtyRaw + "'");

            if (!errs.isEmpty()) {
                invalids.add(new InvalidRow(i, r, errs));
                continue;
            }

            // KDV dönüşümü gerekiyorsa uygula
            BigDecimal priceToUse = parsedPrice.setScale(2, RoundingMode.HALF_UP);
            if (excelContainsVat && trendyolExpectsNet) {
                priceToUse = priceToUse.divide(BigDecimal.ONE.add(vatRate), 2, RoundingMode.HALF_UP);
            }

            // priceKurus = priceToUse * 100 (kuruş). Kesin long.
            BigDecimal kurusBd = priceToUse.multiply(new BigDecimal(100)).setScale(0, RoundingMode.HALF_UP);
            long priceKurus;
            try {
                priceKurus = kurusBd.longValueExact();
            } catch (ArithmeticException ae) {
                invalids.add(new InvalidRow(i, r, Collections.singletonList("Kuruş dönüşüm hatası: " + ae.getMessage())));
                continue;
            }

            r.parsedPrice = priceToUse;
            r.priceKurus = priceKurus;
            r.parsedQty = qty;
            valid.add(r);
        }

        if (!invalids.isEmpty()) {
            System.out.println("Invalid satırlar (atılacak):");
            for (InvalidRow ir : invalids) System.out.println(ir);
        }
        if (valid.isEmpty()) {
            System.out.println("Gönderilecek geçerli satır yok.");
            return Collections.emptyList();
        }

        // 3) partition batch
        List<List<RowDto>> batches = partition(valid, BATCH_SIZE);
        HttpClient client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();
        String endpoint = apiBase + "/integration/inventory/sellers/" + sellerId + "/products/price-and-inventory";
        String basicAuth = Base64.getEncoder().encodeToString((apiKey + ":" + apiSecret).getBytes(StandardCharsets.UTF_8));

        List<String> batchIds = new ArrayList<>();
        int bIndex = 0;
        for (List<RowDto> batch : batches) {
            bIndex++;

            // Build JSON with strict validation (recompute kuruş and force)
            ObjectNode root = MAPPER.createObjectNode();
            ArrayNode itemsNode = root.putArray("items");
            List<String> auditLines = new ArrayList<>();
            auditLines.add("barcode,excelRawPrice,normalizedPriceToSend_kurus,quantity");

            for (RowDto r : batch) {
                // recompute expected kuruş from parsedPrice - this is critical to avoid prior mistakes
                BigDecimal expectedKurusBd = r.parsedPrice.multiply(new BigDecimal(100)).setScale(0, RoundingMode.HALF_UP);
                long expectedKurus;
                try {
                    expectedKurus = expectedKurusBd.longValueExact();
                } catch (ArithmeticException ae) {
                    System.err.println("SKIP: expectedKurus conversion error for " + r.barcode + " parsedPrice=" + r.parsedPrice);
                    continue; // skip this item
                }

                if (expectedKurus <= 0) {
                    System.err.println("SKIP: expectedKurus <=0 for " + r.barcode + " value=" + expectedKurus);
                    continue;
                }

                // If previous value differs, fix it and log
                if (r.priceKurus != expectedKurus) {
                    System.err.println("FIX: priceKurus mismatch for " + r.barcode +
                            " | previous=" + r.priceKurus + " recomputed=" + expectedKurus);
                    r.priceKurus = expectedKurus;
                }

                // sanity qty
                if (r.parsedQty < 0) {
                    System.err.println("SKIP: invalid qty for " + r.barcode + " qty=" + r.parsedQty);
                    continue;
                }

                // add numeric fields -> numeric JSON ensured by put(String,long)
                ObjectNode it = MAPPER.createObjectNode();
                it.put("barcode", r.barcode.trim());
                it.put("quantity", r.parsedQty);
                it.put("salePrice", r.priceKurus); // long numeric
                it.put("listPrice", r.priceKurus); // same as salePrice unless you change
                itemsNode.add(it);

                // audit - use plain string (NO locale formatting)
                auditLines.add(String.join(",",
                        r.barcode,
                        r.priceRaw.replace(",", "."),
                        String.valueOf(r.priceKurus),
                        String.valueOf(r.parsedQty)
                ));
            }

            String body = MAPPER.writeValueAsString(root);
            System.out.println("[PREVIEW] Batch " + bIndex + " JSON preview length=" + body.length());
            String auditFile = "before_send_batch_" + bIndex + "_" + System.currentTimeMillis() + ".csv";
            Files.write(Paths.get(auditFile), String.join(System.lineSeparator(), auditLines).getBytes(StandardCharsets.UTF_8),
                    StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
            System.out.println("Audit yazıldı: " + auditFile);

            if (previewMode) {
                String previewKey = "PREVIEW_BATCH_" + bIndex + "_" + System.currentTimeMillis();
                String previewFile = "to_send_preview_batch_" + bIndex + "_" + System.currentTimeMillis() + ".txt";
                Files.write(Paths.get(previewFile), body.getBytes(StandardCharsets.UTF_8), StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
                System.out.println("[PREVIEW MODE] batch created: " + previewKey);
                System.out.println("[PREVIEW MODE] Preview TXT yazıldı: " + previewFile);
                batchIds.add(previewKey);
                continue;
            }

            // DEBUG: show small snippet (no locale)
            System.out.println("DEBUG sample parsedPrice/priceKurus for first items:");
            for (int k = 0; k < Math.min(3, batch.size()); k++) {
                RowDto rr = batch.get(k);
                System.out.println("  " + rr.barcode + " parsedPrice=" + rr.parsedPrice + " priceKurus=" + rr.priceKurus);
            }
            System.out.println("DEBUG JSON snippet: " + body.substring(0, Math.min(body.length(), 800)).replace("\n", " "));

            // POST with retry
            HttpRequest req = HttpRequest.newBuilder()
                    .uri(URI.create(endpoint))
                    .header("Content-Type", "application/json")
                    .header("Accept", "application/json")
                    .header("Authorization", "Basic " + basicAuth)
                    .timeout(Duration.ofSeconds(120))
                    .POST(HttpRequest.BodyPublishers.ofString(body))
                    .build();

            HttpResponse<String> resp = sendWithRetry(client, req, 3);
            if (resp == null) {
                System.err.println("POST failed after retries for batch " + bIndex);
                continue;
            }

            System.out.println("POST Status: " + resp.statusCode());
            System.out.println("Response body: " + resp.body());

            if (resp.statusCode() >= 200 && resp.statusCode() < 300) {
                String batchRequestId = extractBatchRequestId(resp.body());
                if (batchRequestId != null && !batchRequestId.isBlank()) {
                    batchIds.add(batchRequestId);
                    System.out.println("POST başarılı. batchRequestId: " + batchRequestId);

                    // Poll kısa süreli; doküman ayrı worker ile uzun takip öneriyor
                    String batchResultUrl = buildBatchResultUrl(apiBase, sellerId, batchRequestId);
                    boolean finished = pollBatchResultOnce(client, batchResultUrl, basicAuth, 6);
                    if (!finished) {
                        System.out.println("Batch tamamlanmadı -> pending'e kaydediliyor: " + batchRequestId);
                        appendPendingBatch(batchRequestId);
                    }
                } else {
                    System.err.println("batchRequestId dönmedi. cevap: " + resp.body());
                }
            } else {
                System.err.println("POST non-2xx. body: " + resp.body());
            }

            // small throttle
            Thread.sleep(120);
        }

        return batchIds;
    }

    // -------------------- Yardımcı metodlar --------------------

    // Excel okuma; başlık tolerant matching
    private static List<RowDto> readExcel(String path) {
        List<RowDto> out = new ArrayList<>();
        try (InputStream fis = new FileInputStream(path); Workbook wb = new XSSFWorkbook(fis)) {
            Sheet sheet = wb.getSheetAt(0);
            Iterator<Row> it = sheet.iterator();
            if (!it.hasNext()) return out;
            Row header = it.next();
            DataFormatter df = new DataFormatter();
            Map<String, Integer> map = new HashMap<>();
            for (Cell c : header) {
                String key = df.formatCellValue(c).trim().toLowerCase();
                map.put(key, c.getColumnIndex());
            }

            String[] priceCandidates = new String[]{
                    "trendyol'da satılacak fiyat (kdv dahil)",
                    "trendyolda satılacak fiyat (kdv dahil)",
                    "trendyol'da satılacak fiyat",
                    "trendyolda satılacak fiyat",
                    "piyasa satış fiyatı (kdv dahil)",
                    "trendyol'da satılacak fiyat (kdv dahil)",
                    "fiyat"
            };
            String[] barcodeCandidates = new String[] {"barkod", "barcode"};
            String[] qtyCandidates = new String[] {"ürün stok adedi", "urun stok adedi", "stok", "quantity", "adet"};

            Integer idxPrice = findCol(map, priceCandidates);
            Integer idxBarcode = findCol(map, barcodeCandidates);
            Integer idxQty = findCol(map, qtyCandidates);

            if (idxPrice == null || idxBarcode == null || idxQty == null) {
                System.err.println("Excel başlıkları bulunamadı. Bulunan başlıklar: " + map.keySet());
                return out;
            }

            while (it.hasNext()) {
                Row r = it.next();
                String rawPrice = df.formatCellValue(r.getCell(idxPrice)).trim();
                String rawBarcode = df.formatCellValue(r.getCell(idxBarcode)).trim();
                String rawQty = df.formatCellValue(r.getCell(idxQty)).trim();
                if (rawBarcode == null || rawBarcode.isEmpty()) continue;
                out.add(new RowDto(rawBarcode, rawPrice, rawQty));
            }
        } catch (Exception e) {
            System.err.println("Excel okuma hatası: " + e.getMessage());
        }
        return out;
    }

    private static Integer findCol(Map<String,Integer> map, String[] candidates) {
        for (String cand : candidates) {
            if (map.containsKey(cand.toLowerCase())) return map.get(cand.toLowerCase());
        }
        // fuzzy contains
        for (Map.Entry<String,Integer> e : map.entrySet()) {
            for (String cand : candidates) {
                if (e.getKey().contains(cand.toLowerCase())) return e.getValue();
            }
        }
        return null;
    }

    // Robust price parse: normalizes "1.234,56", "1234,56", "1234.56", also trims spaces & NBSP
    private static BigDecimal parsePriceToBigDecimal(String raw) {
        if (raw == null) return null;
        String s = raw.trim();
        if (s.isEmpty()) return null;
        s = s.replace("\u00A0", "").replace(" ", "");

        // if contains both '.' and ',' then assume '.' thousands and ',' decimal
        if (s.contains(".") && s.contains(",")) {
            s = s.replace(".", "").replace(",", ".");
        } else if (s.contains(",")) {
            // only comma -> decimal separator
            s = s.replace(",", ".");
        } else {
            // only dots or none: assume dot decimal OR integer - leave as is
        }

        try {
            return new BigDecimal(s);
        } catch (Exception e) {
            // fallback: strip non-digit except dot
            String alt = s.replaceAll("[^0-9.\\-]", "");
            try {
                return new BigDecimal(alt);
            } catch (Exception ex) {
                System.err.println("Fiyat parse edilemedi: raw='" + raw + "' normalized='" + s + "'");
                return null;
            }
        }
    }

    private static Integer parseQty(String raw) {
        if (raw == null) return null;
        String s = raw.trim();
        if (s.isEmpty()) return null;
        s = s.replace("\u00A0", "").replace(" ", "").replace(".", "");
        if (s.contains(",")) s = s.split(",")[0];
        if (s.contains(".")) s = s.split("\\.")[0];
        try {
            return Integer.parseInt(s);
        } catch (Exception e) {
            try {
                double d = Double.parseDouble(s);
                return (int)Math.floor(d);
            } catch (Exception ex) { return null; }
        }
    }

    // simple send with retry for transient errors
    private static HttpResponse<String> sendWithRetry(HttpClient client, HttpRequest req, int maxRetries) {
        int attempt = 0;
        long backoff = 1000L;
        while (attempt < maxRetries) {
            attempt++;
            try {
                HttpResponse<String> resp = client.send(req, HttpResponse.BodyHandlers.ofString());
                int sc = resp.statusCode();
                if (sc == 429) {
                    System.out.println("429 alındı, retry ediliyor after " + backoff + "ms");
                    Thread.sleep(backoff);
                    backoff = Math.min(backoff * 2, 10000L);
                    continue;
                }
                if (sc >= 500) {
                    System.out.println("Server error " + sc + ", retry after " + backoff + "ms");
                    Thread.sleep(backoff);
                    backoff = Math.min(backoff * 2, 10000L);
                    continue;
                }
                return resp;
            } catch (Exception e) {
                System.err.println("HTTP send hata attempt " + attempt + ": " + e.getMessage());
                try { Thread.sleep(backoff); } catch (InterruptedException ignored) {}
                backoff = Math.min(backoff * 2, 10000L);
            }
        }
        return null;
    }

    private static String extractBatchRequestId(String respBody) {
        if (respBody == null || respBody.isBlank()) return null;
        try {
            JsonNode root = MAPPER.readTree(respBody);
            if (root.has("batchRequestId")) return root.get("batchRequestId").asText();
            if (root.has("batchRequest") && root.get("batchRequest").has("id")) return root.get("batchRequest").get("id").asText();
        } catch (Exception e) {
            System.err.println("batchRequestId parse hatası: " + e.getMessage());
        }
        return null;
    }

    private static String buildBatchResultUrl(String apiBase, String sellerId, String batchRequestId) {
        String cfg = ConfigReader.get("batchResultBasePath");
        if (cfg != null && !cfg.isBlank()) {
            return cfg.endsWith("/") ? cfg + sellerId + "/products/batch-requests/" + batchRequestId
                    : cfg + "/" + sellerId + "/products/batch-requests/" + batchRequestId;
        }
        // dokümanda belirtildiği gibi:
        return apiBase + "/integration/product/sellers/" + sellerId + "/products/batch-requests/" + batchRequestId;
    }

    private static boolean pollBatchResultOnce(HttpClient client, String url, String basicAuth, int maxAttempts) {
        int attempt = 0;
        long waitMs = INITIAL_POLL_MS;
        while (attempt < maxAttempts) {
            attempt++;
            try {
                HttpRequest req = HttpRequest.newBuilder()
                        .uri(URI.create(url))
                        .timeout(Duration.ofSeconds(20))
                        .header("Accept", "application/json")
                        .header("Authorization", "Basic " + basicAuth)
                        .GET()
                        .build();

                HttpResponse<String> resp = client.send(req, HttpResponse.BodyHandlers.ofString());
                System.out.println("Batch check attempt " + attempt + " => status: " + resp.statusCode());
                if (resp.statusCode() >= 200 && resp.statusCode() < 300) {
                    String body = resp.body();
                    System.out.println("Batch body preview: " + (body.length() > 800 ? body.substring(0,800) + "...(truncated)" : body));
                    JsonNode root = MAPPER.readTree(body);
                    if (root.has("items") && root.get("items").isArray()) {
                        boolean allTerminal = true;
                        for (JsonNode it : root.get("items")) {
                            String status = it.has("status") && !it.get("status").isNull() ? it.get("status").asText() : null;
                            if (status == null || status.isEmpty() || status.equalsIgnoreCase("IN_PROGRESS")) allTerminal = false;
                            if (it.has("failureReasons") && it.get("failureReasons").isArray() && it.get("failureReasons").size() > 0) {
                                System.err.println("Item failureReasons: " + it.get("failureReasons").toString());
                            }
                            // check requestItem.salePrice if present
                            if (it.has("requestItem") && it.get("requestItem").has("salePrice")) {
                                try {
                                    BigDecimal respPrice = it.get("requestItem").get("salePrice").decimalValue();
                                    if (BigDecimal.ZERO.compareTo(respPrice) == 0) {
                                        String bc = it.get("requestItem").has("barcode") ? it.get("requestItem").get("barcode").asText() : "(unknown)";
                                        System.err.println("Uyarı: requestItem.salePrice == 0.00 for barcode " + bc);
                                    }
                                } catch (Exception ignored) {}
                            }
                        }
                        if (allTerminal) {
                            System.out.println("Batch tamamlandı (terminal items).");
                            return true;
                        } else {
                            System.out.println("Batch henüz tamamlanmadı, bekleniyor...");
                        }
                    } else {
                        System.out.println("Batch response'da 'items' yok veya array değil.");
                    }
                } else if (resp.statusCode() == 404) {
                    System.out.println("404: polling path veya batch henüz mevcut değil.");
                } else {
                    System.out.println("Batch check non-2xx: " + resp.statusCode() + " body: " + resp.body());
                }
            } catch (Exception e) {
                System.err.println("Batch poll hata: " + e.getMessage());
            }
            try { Thread.sleep(waitMs); } catch (InterruptedException ignored) {}
            waitMs = Math.min(waitMs * 2, 60000L);
        }
        return false;
    }

    private static void appendPendingBatch(String batchId) {
        try {
            Files.write(PENDING_FILE, (batchId + System.lineSeparator()).getBytes(StandardCharsets.UTF_8),
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND);
            System.out.println("Pending batch kaydedildi: " + batchId);
        } catch (Exception e) {
            System.err.println("Pending yazma hatası: " + e.getMessage());
        }
    }

    private static <T> List<List<T>> partition(List<T> list, int size) {
        List<List<T>> out = new ArrayList<>();
        for (int i = 0; i < list.size(); i += size) out.add(list.subList(i, Math.min(list.size(), i + size)));
        return out;
    }

    // DTO'lar
    private static class RowDto {
        final String barcode;
        final String priceRaw;
        final String qtyRaw;
        BigDecimal parsedPrice; // TL with 2 decimals
        long priceKurus; // price * 100
        int parsedQty;
        RowDto(String barcode, String priceRaw, String qtyRaw) {
            this.barcode = barcode;
            this.priceRaw = priceRaw;
            this.qtyRaw = qtyRaw;
        }
        @Override public String toString() { return "RowDto{" + barcode + "," + priceRaw + "," + qtyRaw + "}"; }
    }

    private static class InvalidRow {
        final int rowNumber;
        final RowDto row;
        final List<String> errors;
        InvalidRow(int rowNumber, RowDto row, List<String> errors) { this.rowNumber = rowNumber; this.row = row; this.errors = errors; }
        @Override public String toString() { return "InvalidRow{" + rowNumber + "," + row + ", errors=" + errors + "}"; }
    }
}
