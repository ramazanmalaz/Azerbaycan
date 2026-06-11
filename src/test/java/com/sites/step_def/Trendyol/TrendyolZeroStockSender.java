package com.sites.step_def.Trendyol;

import com.sites.utilities.ConfigReader;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.InputStreamReader;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.Duration;
import java.util.*;
import java.util.stream.Collectors;

/**
 * TrendyolZeroStockSender
 *
 * - Tek amaçlı: bir txt dosyasından barkodları oku ve her bir ürün için stok=0 gönder.
 * - ConfigReader.get("supplierId"/"apiKey"/"apiSecret"/"apiBase") gereklidir.
 * - Java 11 HttpClient kullanır.
 *
 * Not: Dokümana göre batch asenkron işlendiği için POST 200 sonrası batchRequestId alırsın.
 *       Sonucu poll et; erken tamamlanmazsa pending-batches.txt'e kaydet.
 */
public final class TrendyolZeroStockSender {

    private static final ObjectMapper MAPPER = new ObjectMapper();
    private static final Path PENDING_BATCHES = Paths.get("pending-batches.txt");
    private static final int BATCH_SIZE = 1000; // istersen küçült

    public TrendyolZeroStockSender() {}

    /**
     * Read barcodes from a text file (one barcode per line) and send stock=0 updates to Trendyol.
     * Returns list of batchRequestIds for sent batches.
     */
    public static List<String> sendZeroStockFromTxt(String txtPath) throws Exception {
        // 0) Config read (null-safe defaults not allowed for auth values)
        String sellerId = ConfigReader.get("supplierId");
        String apiKey = ConfigReader.get("apiKey");
        String apiSecret = ConfigReader.get("apiSecret");
        String apiBase = ConfigReader.get("apiBase"); // ex: https://apigw.trendyol.com

        if (sellerId == null || apiKey == null || apiSecret == null || apiBase == null) {
            throw new IllegalStateException("Config eksik: supplierId/apiKey/apiSecret/apiBase girilmeli.");
        }

        // 1) Read txt file -> unique, trimmed barcodes
        List<String> barcodes = readBarcodesFromTxt(txtPath);
        if (barcodes.isEmpty()) {
            System.out.println("Txt dosyasından barkod okunamadı veya dosya boş: " + txtPath);
            return Collections.emptyList();
        }
        System.out.println("Toplam barkod: " + barcodes.size());

        // 2) Partition into batches
        List<List<String>> batches = partition(barcodes, BATCH_SIZE);

        // 3) Prepare HTTP client
        HttpClient client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();
        String endpoint = apiBase + "/integration/inventory/sellers/" + sellerId + "/products/price-and-inventory";
        String basicAuth = Base64.getEncoder().encodeToString((apiKey + ":" + apiSecret).getBytes(StandardCharsets.UTF_8));

        List<String> batchIds = new ArrayList<>();
        int idx = 0;
        for (List<String> batch : batches) {
            idx++;
            // Build JSON: items: [{ "barcode": "...", "quantity": 0 }, ...]
            ObjectNode root = MAPPER.createObjectNode();
            ArrayNode items = root.putArray("items");
            List<String> auditLines = new ArrayList<>();
            auditLines.add("barcode,quantity"); // header

            for (String bc : batch) {
                ObjectNode it = MAPPER.createObjectNode();
                it.put("barcode", bc);
                it.put("quantity", 0); // sıfır stok
                items.add(it);
                auditLines.add(bc + ",0");
            }

            String body = MAPPER.writeValueAsString(root);
            System.out.println("Batch " + idx + " JSON preview (items=" + batch.size() + "): " + (body.length() > 400 ? body.substring(0, 400) + "..." : body));

            // POST with basic auth
            HttpRequest req = HttpRequest.newBuilder()
                    .uri(URI.create(endpoint))
                    .timeout(Duration.ofSeconds(60))
                    .header("Content-Type", "application/json")
                    .header("Accept", "application/json")
                    .header("Authorization", "Basic " + basicAuth)
                    .POST(HttpRequest.BodyPublishers.ofString(body))
                    .build();

            HttpResponse<String> resp = sendWithRetry(client, req, 3);
            if (resp == null) {
                System.err.println("Batch POST failed after retries (batch " + idx + ").");
                continue;
            }

            System.out.println("POST Status: " + resp.statusCode());
            System.out.println("Response body: " + resp.body());

            if (resp.statusCode() >= 200 && resp.statusCode() < 300) {
                String batchRequestId = extractBatchRequestId(resp.body());
                if (batchRequestId != null) {
                    batchIds.add(batchRequestId);
                    // persist audit for traceability
                    persistAuditCsv("zero_stock_before_send_" + idx + ".csv", auditLines);

                    // Poll result briefly; if not ready -> append pending
                    // Use the documented batch-result path (config override allowed)
                    String batchResultUrl = buildBatchResultUrl(apiBase, sellerId, batchRequestId);
                    boolean finished = pollBatchResultOnce(client, batchResultUrl, basicAuth, 5);
                    if (!finished) {
                        appendPending(batchRequestId);
                    }
                } else {
                    System.err.println("batchRequestId dönmedi. Response: " + resp.body());
                }
            } else {
                System.err.println("POST non-2xx for batch " + idx + ". Body: " + resp.body());
            }

            // small throttle
            Thread.sleep(120);
        }

        return batchIds;
    }

    // ---------------- helper methods ----------------

    // Read barcodes: trim, skip empty lines, dedupe while preserving order
    private static List<String> readBarcodesFromTxt(String path) throws Exception {
        List<String> lines;
        try (BufferedReader br = new BufferedReader(new InputStreamReader(new FileInputStream(path), StandardCharsets.UTF_8))) {
            lines = br.lines()
                    .map(String::trim)
                    .filter(s -> !s.isEmpty())
                    .collect(Collectors.toList());
        }
        // preserve original order but dedupe
        LinkedHashSet<String> uniq = new LinkedHashSet<>(lines);
        return new ArrayList<>(uniq);
    }

    // partition utility
    private static <T> List<List<T>> partition(List<T> list, int size) {
        List<List<T>> out = new ArrayList<>();
        for (int i = 0; i < list.size(); i += size) out.add(list.subList(i, Math.min(list.size(), i + size)));
        return out;
    }

    // send with simple retries (handles transient network / 5xx / 429 lightly)
    private static HttpResponse<String> sendWithRetry(HttpClient client, HttpRequest req, int maxRetries) {
        int attempt = 0;
        long backoff = 1000L;
        while (attempt < maxRetries) {
            attempt++;
            try {
                HttpResponse<String> resp = client.send(req, HttpResponse.BodyHandlers.ofString());
                int sc = resp.statusCode();
                if (sc == 429) {
                    // rate limited - wait and retry
                    try { Thread.sleep(backoff); } catch (InterruptedException ignored) {}
                    backoff = Math.min(backoff * 2, 10000L);
                    continue;
                }
                if (sc >= 500) {
                    // server error - retry
                    try { Thread.sleep(backoff); } catch (InterruptedException ignored) {}
                    backoff = Math.min(backoff * 2, 10000L);
                    continue;
                }
                return resp; // includes 2xx and 4xx (caller handles non-2xx)
            } catch (Exception e) {
                System.err.println("HTTP send error (attempt " + attempt + "): " + e.getMessage());
                try { Thread.sleep(backoff); } catch (InterruptedException ignored) {}
                backoff = Math.min(backoff * 2, 10000L);
            }
        }
        return null;
    }

    // Extract batchRequestId from POST response body (robust)
    private static String extractBatchRequestId(String respBody) {
        if (respBody == null || respBody.isBlank()) return null;
        try {
            JsonNode root = MAPPER.readTree(respBody);
            if (root.has("batchRequestId")) return root.get("batchRequestId").asText();
            if (root.has("batchRequest") && root.get("batchRequest").has("id")) return root.get("batchRequest").get("id").asText();
        } catch (Exception e) {
            System.err.println("batchRequestId parse error: " + e.getMessage());
        }
        return null;
    }

    // Build batch result URL according to Trendyol doc, with config override
    private static String buildBatchResultUrl(String apiBase, String sellerId, String batchRequestId) {
        String cfg = ConfigReader.get("batchResultBasePath"); // optional override
        if (cfg != null && !cfg.isBlank()) {
            // allow user to provide full base like https://apigw.trendyol.com/integration/product/sellers
            return cfg.endsWith("/") ? cfg + sellerId + "/products/batch-requests/" + batchRequestId
                    : cfg + "/" + sellerId + "/products/batch-requests/" + batchRequestId;
        }
        // default according to Trendyol docs:
        return apiBase + "/integration/product/sellers/" + sellerId + "/products/batch-requests/" + batchRequestId;
    }

    // Quick poll (limited attempts) and simple check of items[].status/failureReasons
    private static boolean pollBatchResultOnce(HttpClient client, String url, String basicAuth, int maxAttempts) {
        int attempt = 0;
        long waitMs = 2000L;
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
                    System.out.println("Batch body preview: " + (body.length() > 800 ? body.substring(0, 800) + "...(truncated)" : body));
                    JsonNode root = MAPPER.readTree(body);
                    if (root.has("items") && root.get("items").isArray()) {
                        boolean allTerminal = true;
                        for (JsonNode it : root.get("items")) {
                            String status = it.has("status") && !it.get("status").isNull() ? it.get("status").asText() : null;
                            if (status == null || status.isEmpty() || status.equalsIgnoreCase("IN_PROGRESS")) {
                                allTerminal = false;
                            }
                            if (it.has("failureReasons") && it.get("failureReasons").isArray() && it.get("failureReasons").size() > 0) {
                                System.err.println("Item failureReasons: " + it.get("failureReasons").toString());
                            }
                        }
                        if (allTerminal) {
                            System.out.println("Batch tamamlandı (items terminal).");
                            return true;
                        }
                    } else {
                        System.out.println("Batch response'da 'items' yok veya array değil.");
                    }
                } else if (resp.statusCode() == 404) {
                    System.out.println("404 alındı: polling path veya batch henüz hazır değil. URL'i kontrol et.");
                } else {
                    System.out.println("Batch check non-2xx: " + resp.statusCode() + " body: " + resp.body());
                }
            } catch (Exception e) {
                System.err.println("Batch poll error: " + e.getMessage());
            }
            try { Thread.sleep(waitMs); } catch (InterruptedException ignored) {}
            waitMs = Math.min(waitMs * 2, 60000L);
        }
        return false;
    }

    // Append pending batch id to a local file (demo persistence). Prod -> DB/queue.
    private static void appendPending(String batchId) {
        try {
            Files.write(PENDING_BATCHES, (batchId + System.lineSeparator()).getBytes(StandardCharsets.UTF_8),
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND);
            System.out.println("Pending batch kaydedildi: " + batchId);
        } catch (Exception e) {
            System.err.println("Pending append error: " + e.getMessage());
        }
    }

    // Simple CSV audit writer
    private static void persistAuditCsv(String filename, List<String> lines) {
        try {
            Files.write(Paths.get(filename), String.join(System.lineSeparator(), lines).getBytes(StandardCharsets.UTF_8),
                    StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
            System.out.println("Audit yazıldı: " + filename);
        } catch (Exception e) {
            System.err.println("Audit write err: " + e.getMessage());
        }
    }
}
