package com.sites.step_def;

import com.sites.utilities.ConfigReader;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.fasterxml.jackson.databind.node.DecimalNode;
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

/**
 * TrendyolStockPriceUpdater - FINAL REVISED
 *
 * - Excel'den okur (başlık bazlı: Barkod | Trendyol'da Satılacak Fiyat (KDV Dahil) | Ürün Stok Adedi)
 * - Fiyatları BigDecimal (TL, 2 dec) tutar ve JSON'a ondalıklı numeric olarak koyar (ör. 4610.85)
 * - Endpoint: POST {apiBase}/integration/inventory/sellers/{sellerId}/products/price-and-inventory
 * - POST sonrası batchRequestId al -> kısa poll yapar -> tamamlanmazsa pending'e yazar
 * - Batch size ve retry/poll mekanizmaları dokümana göre hazırlanmıştır.
 *
 * Doküman referans: Trendyol - Stock and Price Update (price-and-inventory). :contentReference[oaicite:9]{index=9}
 */
public class TrendyolStockPriceUpdater {

    private static final ObjectMapper MAPPER = new ObjectMapper();
    private static final Path PENDING_FILE = Paths.get("pending-batches.txt");
    private static final int BATCH_SIZE = 1000; // Trendyol dokümanı <=1000
    private static final long INITIAL_POLL_MS = 2000L;

    public static void main(String[] args) throws Exception {
        // EXAMPLE: kendi dosya yolunu buraya koy
        String excelPath = "C:\\Users\\Homex\\Desktop\\LatestStockList\\Trendyol\\Trendyol_Referans_29102025_0418.xlsx";
        List<String> batchIds = uploadExcelAndSend(excelPath);
        System.out.println("Tamamlandı. Batch count: " + batchIds.size());
        batchIds.forEach(System.out::println);
    }

    public static List<String> uploadExcelAndSend(String excelPath) throws Exception {
        String sellerId = ConfigReader.get("supplierId");
        String apiKey = ConfigReader.get("apiKey");
        String apiSecret = ConfigReader.get("apiSecret");
        String apiBase = ConfigReader.get("apiBase");
        if (sellerId == null || apiKey == null || apiSecret == null || apiBase == null) {
            throw new IllegalStateException("Config eksik: supplierId/apiKey/apiSecret/apiBase girilmeli.");
        }

        boolean previewMode = Optional.ofNullable(ConfigReader.get("previewMode")).map(Boolean::parseBoolean).orElse(false);
        boolean excelContainsVat = Optional.ofNullable(ConfigReader.get("excelContainsVat")).map(Boolean::parseBoolean).orElse(true);
        boolean trendyolExpectsNet = Optional.ofNullable(ConfigReader.get("trendyolExpectsNetPrice")).map(Boolean::parseBoolean).orElse(false);
        BigDecimal vatRate = Optional.ofNullable(ConfigReader.get("vatRate")).map(BigDecimal::new).orElse(new BigDecimal("0.18"));

        List<RowDto> rows = readExcel(excelPath);
        System.out.println("Excel'den okunan satır sayısı: " + rows.size());
        if (rows.isEmpty()) return Collections.emptyList();

        // validate & normalize
        List<RowDto> valid = new ArrayList<>();
        List<InvalidRow> invalids = new ArrayList<>();
        int rowNo = 1;
        for (RowDto r : rows) {
            rowNo++;
            List<String> errs = new ArrayList<>();
            if (r.barcode == null || r.barcode.isBlank()) errs.add("Barcode boş");
            BigDecimal parsedPrice = parsePriceToBigDecimal(r.priceRaw); // TL, decimal
            if (parsedPrice == null) errs.add("Fiyat parse edilemedi: '" + r.priceRaw + "'");
            Integer qty = parseQty(r.qtyRaw);
            if (qty == null) errs.add("Qty parse edilemedi: '" + r.qtyRaw + "'");

            if (!errs.isEmpty()) {
                invalids.add(new InvalidRow(rowNo, r, errs));
                continue;
            }

            BigDecimal priceToUse = parsedPrice.setScale(2, RoundingMode.HALF_UP);
            if (excelContainsVat && trendyolExpectsNet) {
                priceToUse = priceToUse.divide(BigDecimal.ONE.add(vatRate), 2, RoundingMode.HALF_UP);
            }
            r.parsedPrice = priceToUse;
            r.parsedQty = qty;
            valid.add(r);
        }

        if (!invalids.isEmpty()) {
            System.out.println("Invalid satırlar (atıldı): " + invalids.size());
            for (InvalidRow ir : invalids) System.out.println(ir);
        }
        if (valid.isEmpty()) {
            System.out.println("Herhangi geçerli satır yok. Çıkılıyor.");
            return Collections.emptyList();
        }

        List<List<RowDto>> batches = partition(valid, BATCH_SIZE);
        HttpClient client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();
        String endpoint = apiBase + "/integration/inventory/sellers/" + sellerId + "/products/price-and-inventory";
        String basicAuth = Base64.getEncoder().encodeToString((apiKey + ":" + apiSecret).getBytes(StandardCharsets.UTF_8));
        List<String> batchIds = new ArrayList<>();
        int bIndex = 0;

        for (List<RowDto> batch : batches) {
            bIndex++;

            ObjectNode root = MAPPER.createObjectNode();
            ArrayNode itemsNode = root.putArray("items");
            List<String> auditLines = new ArrayList<>();
            auditLines.add("barcode,excelRawPrice,normalizedPriceToSend,quantity");

            for (RowDto r : batch) {
                // recompute price just before send (safety)
                BigDecimal expectedPrice = r.parsedPrice.setScale(2, RoundingMode.HALF_UP);
                if (expectedPrice.compareTo(BigDecimal.ZERO) <= 0) {
                    System.err.println("SKIP: price <= 0 for " + r.barcode + " price=" + expectedPrice);
                    continue;
                }
                if (r.parsedQty < 0) {
                    System.err.println("SKIP: qty <0 for " + r.barcode);
                    continue;
                }

                // Construct JSON numeric decimal node (Jackson DecimalNode)
                ObjectNode it = MAPPER.createObjectNode();
                it.put("barcode", r.barcode.trim());
                it.put("quantity", r.parsedQty);
                // use DecimalNode to ensure JSON numeric with decimals (not string)
                it.set("salePrice", DecimalNode.valueOf(expectedPrice));
                it.set("listPrice", DecimalNode.valueOf(expectedPrice));
                itemsNode.add(it);

                auditLines.add(String.join(",",
                        r.barcode,
                        r.priceRaw.replace(",", "."),
                        expectedPrice.toPlainString(),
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
                String previewFile = "to_send_preview_batch_" + bIndex + "_" + System.currentTimeMillis() + ".json";
                Files.write(Paths.get(previewFile), body.getBytes(StandardCharsets.UTF_8), StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
                System.out.println("[PREVIEW] " + previewFile);
                batchIds.add(previewKey);
                continue;
            }

            // debug snippet - locale free
            System.out.println("DEBUG: first items preview: " + body.substring(0, Math.min(body.length(), 800)).replace("\n", " "));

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
                System.err.println("POST sonrası response null (batch " + bIndex + ")");
                continue;
            }

            System.out.println("POST Status: " + resp.statusCode());
            System.out.println("Response body: " + resp.body());

            if (resp.statusCode() >= 200 && resp.statusCode() < 300) {
                String batchRequestId = extractBatchRequestId(resp.body());
                if (batchRequestId != null && !batchRequestId.isBlank()) {
                    batchIds.add(batchRequestId);
                    System.out.println("POST başarılı. batchRequestId: " + batchRequestId);
                    String batchResultUrl = buildBatchResultUrl(apiBase, sellerId, batchRequestId);
                    boolean finished = pollBatchResultOnce(client, batchResultUrl, basicAuth, 6);
                    if (!finished) {
                        appendPendingBatch(batchRequestId);
                        System.out.println("Batch tamamlanmadı -> pending kaydedildi.");
                    }
                } else {
                    System.err.println("batchRequestId dönmedi. body: " + resp.body());
                }
            } else {
                System.err.println("POST non-2xx: " + resp.statusCode() + " body: " + resp.body());
            }

            Thread.sleep(120);
        }

        return batchIds;
    }

    // ---------- yardımcı metodlar (aynı mantık, parse & read) ----------

    private static List<RowDto> readExcel(String path) {
        List<RowDto> out = new ArrayList<>();
        try (InputStream fis = new FileInputStream(path); Workbook wb = new XSSFWorkbook(fis)) {
            Sheet s = wb.getSheetAt(0);
            Iterator<Row> it = s.iterator();
            if (!it.hasNext()) return out;
            Row header = it.next();
            DataFormatter df = new DataFormatter();
            Map<String,Integer> map = new HashMap<>();
            for (Cell c : header) map.put(df.formatCellValue(c).trim().toLowerCase(), c.getColumnIndex());

            String[] priceCandidates = new String[] {
                    "trendyol'da satılacak fiyat (kdv dahil)",
                    "trendyolda satılacak fiyat (kdv dahil)",
                    "trendyol'da satılacak fiyat",
                    "trendyolda satılacak fiyat",
                    "piyasa satış fiyatı (kdv dahil)",
                    "fiyat"
            };
            String[] barcodeCandidates = new String[]{"barkod", "barcode"};
            String[] qtyCandidates = new String[]{"ürün stok adedi", "urun stok adedi", "stok", "quantity", "adet"};

            Integer idxPrice = findCol(map, priceCandidates);
            Integer idxBarcode = findCol(map, barcodeCandidates);
            Integer idxQty = findCol(map, qtyCandidates);
            if (idxPrice == null || idxBarcode == null || idxQty == null) {
                System.err.println("Excel başlıkları bulunamadı. Başlıklar: " + map.keySet());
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
        for (String cand : candidates) if (map.containsKey(cand.toLowerCase())) return map.get(cand.toLowerCase());
        for (Map.Entry<String,Integer> e : map.entrySet()) {
            for (String cand : candidates) if (e.getKey().contains(cand.toLowerCase())) return e.getValue();
        }
        return null;
    }

    private static BigDecimal parsePriceToBigDecimal(String raw) {
        if (raw == null) return null;
        String s = raw.trim();
        if (s.isEmpty()) return null;
        s = s.replace("\u00A0", "").replace(" ", "");
        if (s.contains(".") && s.contains(",")) {
            s = s.replace(".", "").replace(",", ".");
        } else if (s.contains(",")) {
            s = s.replace(",", ".");
        } // else dot decimal or integer - keep
        try {
            return new BigDecimal(s);
        } catch (Exception e) {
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
        try { return Integer.parseInt(s); } catch (Exception e) { try { double d = Double.parseDouble(s); return (int)Math.floor(d); } catch (Exception ex) { return null; } }
    }

    private static HttpResponse<String> sendWithRetry(HttpClient client, HttpRequest req, int maxRetries) {
        int attempt = 0; long backoff = 1000L;
        while (attempt < maxRetries) {
            attempt++;
            try {
                HttpResponse<String> resp = client.send(req, HttpResponse.BodyHandlers.ofString());
                int sc = resp.statusCode();
                if (sc == 429) { Thread.sleep(backoff); backoff = Math.min(backoff * 2, 10000L); continue; }
                if (sc >= 500) { Thread.sleep(backoff); backoff = Math.min(backoff * 2, 10000L); continue; }
                return resp;
            } catch (Exception e) {
                System.err.println("HTTP send hata attempt " + attempt + ": " + e.getMessage());
                try { Thread.sleep(backoff); } catch (InterruptedException ignored) {}
                backoff = Math.min(backoff * 2, 10000L);
            }
        }
        return null;
    }

    private static String extractBatchRequestId(String body) {
        if (body == null || body.isBlank()) return null;
        try {
            JsonNode root = MAPPER.readTree(body);
            if (root.has("batchRequestId")) return root.get("batchRequestId").asText();
        } catch (Exception e) { System.err.println("batchRequestId parse hatası: " + e.getMessage()); }
        return null;
    }

    private static String buildBatchResultUrl(String apiBase, String sellerId, String batchRequestId) {
        String cfg = ConfigReader.get("batchResultBasePath");
        if (cfg != null && !cfg.isBlank()) {
            return cfg.endsWith("/") ? cfg + sellerId + "/products/batch-requests/" + batchRequestId
                    : cfg + "/" + sellerId + "/products/batch-requests/" + batchRequestId;
        }
        return apiBase + "/integration/product/sellers/" + sellerId + "/products/batch-requests/" + batchRequestId;
    }

    private static boolean pollBatchResultOnce(HttpClient client, String url, String basicAuth, int maxAttempts) {
        int attempt = 0; long waitMs = INITIAL_POLL_MS;
        while (attempt < maxAttempts) {
            attempt++;
            try {
                HttpRequest req = HttpRequest.newBuilder()
                        .uri(URI.create(url))
                        .header("Accept", "application/json")
                        .header("Authorization", "Basic " + basicAuth)
                        .timeout(Duration.ofSeconds(20))
                        .GET().build();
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
                        }
                        if (allTerminal) { System.out.println("Batch tamamlandı."); return true; }
                        else System.out.println("Batch henüz tamamlanmadı.");
                    } else System.out.println("'items' yok veya array değil.");
                } else if (resp.statusCode() == 404) {
                    System.out.println("404 polling - batch henüz bulunamadı veya path yanlış.");
                } else {
                    System.out.println("Batch check non-2xx: " + resp.statusCode() + " body: " + resp.body());
                }
            } catch (Exception e) { System.err.println("poll hata: " + e.getMessage()); }
            try { Thread.sleep(waitMs); } catch (InterruptedException ignored) {}
            waitMs = Math.min(waitMs * 2, 60000L);
        }
        return false;
    }

    private static void appendPendingBatch(String batchId) {
        try {
            Files.write(PENDING_FILE, (batchId + System.lineSeparator()).getBytes(StandardCharsets.UTF_8),
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (Exception e) { System.err.println("Pending yazma hatası: " + e.getMessage()); }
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
        BigDecimal parsedPrice;
        int parsedQty;
        RowDto(String barcode, String priceRaw, String qtyRaw) { this.barcode = barcode; this.priceRaw = priceRaw; this.qtyRaw = qtyRaw; }
        @Override public String toString() { return "RowDto{" + barcode + "," + priceRaw + "," + qtyRaw + "}"; }
    }
    private static class InvalidRow { final int rowNumber; final RowDto row; final List<String> errors; InvalidRow(int rowNumber, RowDto row, List<String> errors) { this.rowNumber = rowNumber; this.row = row; this.errors = errors; } @Override public String toString() { return "InvalidRow{" + rowNumber + "," + row + ", errors=" + errors + "}"; } }
}
