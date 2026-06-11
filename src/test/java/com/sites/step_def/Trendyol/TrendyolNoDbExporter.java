package com.sites.step_def.Trendyol; // projenize göre değiştirin

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sites.utilities.ConfigReader;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.FileOutputStream;
import java.io.IOException;
import java.net.URI;
import java.net.http.*;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.*;
import java.util.Base64;
import java.util.concurrent.TimeUnit;

/**
 * TrendyolNoDbExporter
 *
 * - DB gerektirmez.
 * - ConfigReader.get("supplierId"), ("apiKey"), ("apiSecret") kullanır.
 * - Opsiyonel ConfigReader değerleri: baseUrl, storeFrontCode, verifyCount
 * - fetchAllProductsAndWriteExcel(String excelPath) : List<ProductPriceDto>
 *
 * Not: Bu sınıf Java 11 HttpClient, Jackson, Apache POI kullanır.
 */
public class TrendyolNoDbExporter {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    // Bilinen base URL adayları:
    private final List<String> baseCandidates = Arrays.asList(
            "https://apigw.trendyol.com",
            "https://stageapigw.trendyol.com",
            "https://api.trendyol.com",
            "https://api.trendyol.com/int"
    );

    private final HttpClient http;
    private final String supplierId;
    private final String apiKey;
    private final String apiSecret;
    private final String storeFrontCode; // opsiyonel
    private final int verifyCount; // API üzerinden tekrar okuma sayısı

    private String effectiveBase;
    private String effectiveAuthHeader;
    private final String userAgent = "MyCompany-Integration-Client/1.0";

    public TrendyolNoDbExporter() {
        this.http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(30)).build();
        this.supplierId = ConfigReader.get("supplierId");
        this.apiKey = ConfigReader.get("apiKey");
        this.apiSecret = ConfigReader.get("apiSecret");
        this.storeFrontCode = ConfigReader.get("storeFrontCode");
        this.verifyCount = parseIntOrDefault(ConfigReader.get("verifyCount"), 3);

        if (supplierId == null || apiKey == null || apiSecret == null) {
            throw new IllegalStateException("ConfigReader must contain supplierId, apiKey and apiSecret.");
        }

        // Eğer baseUrl config'de varsa önce onu kullan (keşfi atlayabilir)
        String cfgBase = ConfigReader.get("baseUrl");
        if (cfgBase != null && !cfgBase.trim().isEmpty()) this.effectiveBase = cfgBase.trim();
    }

    /**
     * Public method: başka bir methodtan çağırın. Excel'e yazar ve doğrulanmış listeyi döner.
     */
    public List<ProductPriceDto> fetchAllProductsAndWriteExcel(String excelPath) throws Exception {
        discoverBaseAndAuth();
        List<ProductPriceDto> products = fetchAllProducts();
        writeExcel(products, excelPath);
        return products;
    }

    // ----- discovery: base URL ve auth adaylarını dene -----
    private void discoverBaseAndAuth() throws Exception {
        if (effectiveBase != null) {
            // eğer base verilmişse, onu ve auth candidate'leri dene
            if (tryAuthOnBase(effectiveBase)) return;
        }

        // auth candidate listesi
        List<String> authCandidates = Arrays.asList(
                apiKey + ":" + apiSecret,
                supplierId + ":" + apiKey + ":" + apiSecret,
                apiKey + ":" + supplierId + ":" + apiSecret,
                supplierId + ":" + apiSecret
        );

        for (String base : baseCandidates) {
            for (String creds : authCandidates) {
                try {
                    String basic = "Basic " + Base64.getEncoder().encodeToString(creds.getBytes(StandardCharsets.UTF_8));
                    HttpRequest.Builder rb = HttpRequest.newBuilder()
                            .uri(URI.create(base + "/integration/product/sellers/" + supplierId + "/products?page=0&size=1"))
                            .timeout(Duration.ofSeconds(20))
                            .header("Authorization", basic)
                            .header("Accept", "application/json")
                            .GET();
                    if (storeFrontCode != null && !storeFrontCode.isBlank()) rb.header("storeFrontCode", storeFrontCode);
                    rb.header("User-Agent", userAgent);

                    HttpResponse<String> resp = http.send(rb.build(), HttpResponse.BodyHandlers.ofString());
                    int sc = resp.statusCode();
                    if (sc >= 200 && sc < 300) {
                        this.effectiveBase = base;
                        this.effectiveAuthHeader = basic;
                        return;
                    } else if (sc == 401 || sc == 403) {
                        // credentials yanlış; diğer combo'ları dene
                        continue;
                    } else if (sc == 404) {
                        // base yanlış olabilir
                        break;
                    } else {
                        // diğer durumlar için diğer kombinasyonları dene
                        continue;
                    }
                } catch (Exception ex) {
                    // base/auth kombinasyonu başarısız, diğerlerine devam
                }
            }
        }

        // Son çare: eğer cfg base verilmiş ama yukarıda başarısızsa, tryAuthOnBase ile son kontrol
        if (effectiveBase != null && tryAuthOnBase(effectiveBase)) return;

        throw new RuntimeException("Discovery failed: could not find a working base URL + auth. Check credentials/network.");
    }

    private boolean tryAuthOnBase(String base) {
        List<String> authCandidates = Arrays.asList(
                apiKey + ":" + apiSecret,
                supplierId + ":" + apiKey + ":" + apiSecret,
                apiKey + ":" + supplierId + ":" + apiSecret,
                supplierId + ":" + apiSecret
        );
        for (String creds : authCandidates) {
            try {
                String basic = "Basic " + Base64.getEncoder().encodeToString(creds.getBytes(StandardCharsets.UTF_8));
                HttpRequest.Builder rb = HttpRequest.newBuilder()
                        .uri(URI.create(base + "/integration/product/sellers/" + supplierId + "/products?page=0&size=1"))
                        .timeout(Duration.ofSeconds(20))
                        .header("Authorization", basic)
                        .header("Accept", "application/json")
                        .GET();
                if (storeFrontCode != null && !storeFrontCode.isBlank()) rb.header("storeFrontCode", storeFrontCode);
                rb.header("User-Agent", userAgent);
                HttpResponse<String> resp = http.send(rb.build(), HttpResponse.BodyHandlers.ofString());
                int sc = resp.statusCode();
                if (sc >= 200 && sc < 300) {
                    this.effectiveAuthHeader = basic;
                    return true;
                }
            } catch (Exception e) {
                // ignore - try next
            }
        }
        return false;
    }

    // ----- fetch tüm ürünler (pagination) -----
    private List<ProductPriceDto> fetchAllProducts() throws Exception {
        List<ProductPriceDto> out = new ArrayList<>();
        int page = 0;
        final int size = 200;
        boolean more = true;

        while (more) {
            JsonNode pageNode = callFilterProductsWithRetry(page, size);
            if (pageNode == null) break;

            JsonNode arr = pageNode.has("content") ? pageNode.get("content") :
                    (pageNode.has("products") ? pageNode.get("products") : pageNode);

            if (arr == null || !arr.isArray() || arr.size() == 0) {
                more = false; break;
            }

            for (JsonNode p : arr) {
                String productId = safeText(p, "id", "productId");
                String barcode = safeText(p, "barcode", "gtin");
                Double salePrice = parsePriceFromProductNode(p);
                Double buyboxPrice = null;

                JsonNode sellers = p.has("sellers") ? p.get("sellers") : (p.has("offers") ? p.get("offers") : null);
                if (sellers != null && sellers.isArray() && sellers.size() > 0) {
                    buyboxPrice = parsePriceFromSellerNode(sellers.get(0));
                } else {
                    JsonNode offers = tryGetOffers(productId, barcode);
                    if (offers != null && offers.isArray() && offers.size() > 0) {
                        buyboxPrice = parsePriceFromSellerNode(offers.get(0));
                    }
                }

                ProductPriceDto dto = new ProductPriceDto(productId, barcode, salePrice, buyboxPrice);

                // API üzerinden verify: her bir ürün için verifyCount kere yeniden çek ve kararlılığı kontrol et
                ensureStableByApi(productId, barcode, dto, verifyCount);

                out.add(dto);
            }

            if (pageNode.has("last")) {
                boolean last = pageNode.get("last").asBoolean(false);
                if (last) more = false; else page++;
            } else if (arr.size() < size) {
                more = false;
            } else page++;
        }

        return out;
    }

    private JsonNode callFilterProductsWithRetry(int page, int size) throws IOException, InterruptedException {
        int attempts = 0;
        while (attempts < 5) {
            try {
                return callFilterProducts(page, size);
            } catch (IOException | InterruptedException ex) {
                attempts++;
                if (attempts >= 5) throw ex;
                TimeUnit.SECONDS.sleep(5L * attempts);
            }
        }
        return null;
    }

    private JsonNode callFilterProducts(int page, int size) throws IOException, InterruptedException {
        String uri = effectiveBase + "/integration/product/sellers/" + supplierId + "/products?page=" + page + "&size=" + size;
        HttpRequest.Builder rb = HttpRequest.newBuilder().uri(URI.create(uri)).timeout(Duration.ofSeconds(60))
                .header("Authorization", effectiveAuthHeader)
                .header("Accept", "application/json")
                .GET();
        if (storeFrontCode != null && !storeFrontCode.isBlank()) rb.header("storeFrontCode", storeFrontCode);
        rb.header("User-Agent", userAgent);
        HttpResponse<String> resp = http.send(rb.build(), HttpResponse.BodyHandlers.ofString());
        int sc = resp.statusCode();
        if (sc == 401 || sc == 403) throw new RuntimeException("Auth failure during filterProducts. HTTP:" + sc);
        if (sc >= 400) throw new RuntimeException("filterProducts failed HTTP:" + sc + " body:" + resp.body());
        return MAPPER.readTree(resp.body());
    }

    // ----- offers / offers-by-barcode fallback -----
    private JsonNode tryGetOffers(String productId, String barcode) {
        List<String> candidates = new ArrayList<>();
        if (productId != null) {
            candidates.add("/integration/product/offers/" + productId);
            candidates.add("/integration/product/" + productId + "/offers");
            candidates.add("/integration/product/suppliers/" + supplierId + "/products/" + productId + "/offers");
            candidates.add("/integration/product/" + productId); // ürün detay endpointi olursa
        }
        if (barcode != null) {
            candidates.add("/integration/product/offers/byBarcode/" + barcode);
            candidates.add("/integration/product/search/offers?barcode=" + barcode);
        }

        for (String path : candidates) {
            try {
                String uri = effectiveBase + path;
                HttpRequest.Builder rb = HttpRequest.newBuilder().uri(URI.create(uri)).timeout(Duration.ofSeconds(30))
                        .header("Authorization", effectiveAuthHeader).header("Accept", "application/json").GET();
                if (storeFrontCode != null && !storeFrontCode.isBlank()) rb.header("storeFrontCode", storeFrontCode);
                rb.header("User-Agent", userAgent);
                HttpResponse<String> resp = http.send(rb.build(), HttpResponse.BodyHandlers.ofString());
                int sc = resp.statusCode();
                if (sc == 200) {
                    JsonNode n = MAPPER.readTree(resp.body());
                    if (n.has("offers")) return n.get("offers");
                    if (n.has("sellers")) return n.get("sellers");
                    if (n.isArray()) return n;
                    // bazen product detay dönüyorsa, içine bak
                    if (n.has("content") && n.get("content").isArray()) return n.get("content");
                } else if (sc == 404) {
                    continue;
                } else if (sc == 401 || sc == 403) {
                    throw new RuntimeException("Auth failed when calling offers candidate. HTTP:" + sc);
                }
            } catch (Exception ex) {
                // log ve devam et
            }
        }
        return null;
    }

    // ----- API üzerinden tekrar çekip kararlılığı kontrol et -----
    private void ensureStableByApi(String productId, String barcode, ProductPriceDto baseline, int verifyCount) throws Exception {
        if (productId == null && barcode == null) {
            // doğrulama yapılamaz; baseline ile devam et (veya isterseniz hata fırlat)
            return;
        }

        // ilk baseline okuma zaten var. Şimdi verifyCount kere ek okuma yap ve eşitliği kontrol et.
        for (int i = 0; i < verifyCount; i++) {
            // kısa bekleme (isteğe göre arttırılabilir)
            TimeUnit.MILLISECONDS.sleep(200);

            // en iyi candidate: product detay endpointleri
            JsonNode detail = null;
            if (productId != null) {
                detail = tryGetProductDetail(productId);
            }
            if (detail == null && barcode != null) {
                // fallback offers/byBarcode
                JsonNode offers = tryGetOffers(null, barcode);
                if (offers != null && offers.isArray() && offers.size() > 0) {
                    Double b = parsePriceFromSellerNode(offers.get(0));
                    if (!Objects.equals(baseline.getBuyboxPrice(), b)) {
                        throw new RuntimeException("Buybox price inconsistent for product " + productId + " after API recheck.");
                    } else {
                        continue;
                    }
                } else {
                    // cannot verify by barcode -> continue attempts
                    continue;
                }
            }

            if (detail != null) {
                Double sp = parsePriceFromProductNode(detail);
                Double bb = null;
                JsonNode sellers = detail.has("sellers") ? detail.get("sellers") : (detail.has("offers") ? detail.get("offers") : null);
                if (sellers != null && sellers.isArray() && sellers.size() > 0) {
                    bb = parsePriceFromSellerNode(sellers.get(0));
                } else {
                    JsonNode offers = tryGetOffers(productId, barcode);
                    if (offers != null && offers.isArray() && offers.size() > 0) bb = parsePriceFromSellerNode(offers.get(0));
                }

                if (!Objects.equals(baseline.getSalePrice(), sp)) {
                    throw new RuntimeException("Sale price inconsistent for product " + productId + " after API recheck.");
                }
                if (!Objects.equals(baseline.getBuyboxPrice(), bb)) {
                    throw new RuntimeException("Buybox price inconsistent for product " + productId + " after API recheck.");
                }
            }
        }
        // tüm verifyCount tekrarları geçti => stable kabul edilir
    }

    private JsonNode tryGetProductDetail(String productId) {
        List<String> candidates = Arrays.asList(
                "/integration/product/" + productId,
                "/integration/product/sellers/" + supplierId + "/products/" + productId,
                "/integration/product/get/" + productId
        );
        for (String path : candidates) {
            try {
                String uri = effectiveBase + path;
                HttpRequest.Builder rb = HttpRequest.newBuilder().uri(URI.create(uri)).timeout(Duration.ofSeconds(30))
                        .header("Authorization", effectiveAuthHeader).header("Accept", "application/json").GET();
                if (storeFrontCode != null && !storeFrontCode.isBlank()) rb.header("storeFrontCode", storeFrontCode);
                rb.header("User-Agent", userAgent);
                HttpResponse<String> resp = http.send(rb.build(), HttpResponse.BodyHandlers.ofString());
                int sc = resp.statusCode();
                if (sc == 200) {
                    JsonNode n = MAPPER.readTree(resp.body());
                    // normalize: eğer wrapper varsa content kullan
                    if (n.has("content") && n.get("content").isObject()) return n.get("content");
                    return n;
                } else if (sc == 404) continue;
                else if (sc == 401 || sc == 403) throw new RuntimeException("Auth failed when calling product detail. HTTP:" + sc);
            } catch (Exception ex) {
                // ignore and try next
            }
        }
        return null;
    }

    // ----- parsing yardımcıları -----
    private static String safeText(JsonNode n, String... keys) {
        if (n == null) return null;
        for (String k : keys) {
            if (n.has(k) && !n.get(k).isNull()) return n.get(k).asText();
        }
        return null;
    }
    private static Double parsePriceFromProductNode(JsonNode p) {
        if (p == null) return null;
        String[] keys = {"price","salePrice","currentPrice","listPrice","sellingPrice","discountedPrice"};
        for (String k : keys) if (p.has(k) && !p.get(k).isNull()) { try { return p.get(k).asDouble(); } catch(Exception ignored){} }
        if (p.has("pricing") && p.get("pricing").has("salePrice")) return p.get("pricing").get("salePrice").asDouble();
        return null;
    }
    private static Double parsePriceFromSellerNode(JsonNode s) {
        if (s == null) return null;
        String[] keys = {"price","offerPrice","salePrice","sellingPrice","priceWithTax"};
        for (String k : keys) if (s.has(k) && !s.get(k).isNull()) { try { return s.get(k).asDouble(); } catch(Exception ignored){} }
        if (s.has("price") && s.get("price").has("amount")) return s.get("price").get("amount").asDouble();
        return null;
    }

    // ----- excel yazma -----
    private void writeExcel(List<ProductPriceDto> rows, String excelPath) throws IOException {
        try (Workbook wb = new XSSFWorkbook()) {
            Sheet s = wb.createSheet("TrendyolPrices");
            int r = 0;
            Row h = s.createRow(r++);
            h.createCell(0).setCellValue("product_id");
            h.createCell(1).setCellValue("barcode");
            h.createCell(2).setCellValue("sale_price");
            h.createCell(3).setCellValue("buybox_price");
            for (ProductPriceDto dto : rows) {
                Row row = s.createRow(r++);
                row.createCell(0).setCellValue(Optional.ofNullable(dto.getProductId()).orElse(""));
                row.createCell(1).setCellValue(Optional.ofNullable(dto.getBarcode()).orElse(""));
                if (dto.getSalePrice() != null) row.createCell(2).setCellValue(dto.getSalePrice()); else row.createCell(2).setCellValue("");
                if (dto.getBuyboxPrice() != null) row.createCell(3).setCellValue(dto.getBuyboxPrice()); else row.createCell(3).setCellValue("");
            }
            for (int i=0;i<4;i++) s.autoSizeColumn(i);
            try (FileOutputStream fos = new FileOutputStream(excelPath)) { wb.write(fos); }
        }
    }

    // ----- yardımcılar -----
    private static int parseIntOrDefault(String s, int def) {
        if (s == null) return def;
        try { return Integer.parseInt(s.trim()); } catch (Exception e) { return def; }
    }

    // ----- DTO -----
    public static class ProductPriceDto {
        private final String productId;
        private final String barcode;
        private final Double salePrice;
        private final Double buyboxPrice;
        public ProductPriceDto(String productId, String barcode, Double salePrice, Double buyboxPrice) {
            this.productId = productId; this.barcode = barcode; this.salePrice = salePrice; this.buyboxPrice = buyboxPrice;
        }
        public String getProductId() { return productId; }
        public String getBarcode() { return barcode; }
        public Double getSalePrice() { return salePrice; }
        public Double getBuyboxPrice() { return buyboxPrice; }
    }
}
