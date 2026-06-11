package com.sites.step_def.Trendyol;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sites.utilities.ConfigReader;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.FileOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Duration;
import java.util.*;
import java.util.Base64;
import java.util.stream.Collectors;

/**
 * Satıştaki tüm ürünleri Trendyol filterProducts servisi ile çeken,
 * Buybox bilgilerini Product Buybox Check Service ile alan
 * ve bunları verilen excel dosyasına yazan servis.
 *
 * HTTP 556 / Service Unavailable gibi durumlarda Trendyol tarafındaki
 * geçici hatalar için otomatik retry uygular.
 */
public class TrendyolProductListPull1 {

    private static final int PRODUCT_PAGE_SIZE = 200;
    private static final int BUYBOX_MAX_BARCODES_PER_REQUEST = 10;

    // Trendyol dokümantasyonunda belirtilen rate-limitler:
    // Product Filter + Product Buybox toplamda yüksek limitte,
    // ama yine de agresif çağrıdan kaçınmak için ufak delay kullanabiliriz.
    private static final int MAX_RETRY = 5;
    private static final long BASE_RETRY_DELAY_MS = 1000L; // 1s, üzerine attempt ile çarpıyoruz

    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;

    public TrendyolProductListPull1() {
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(20))
                .version(HttpClient.Version.HTTP_2)
                .build();
        this.objectMapper = new ObjectMapper();
    }

    /**
     * Dışarıdan verdiğin klasör + excel adı ile export yapan ana metod.
     *
     * Örnek kullanım:
     *
     * TrendyolProductListPull service = new TrendyolProductListPull();
     * service.exportProductsWithBuyboxToExcel("C:\\Users\\Yns\\Downloads", "urunler.xlsx");
     */
    public void exportProductsWithBuyboxToExcel(String outDir, String excelName) throws Exception {
        String sellerId = ConfigReader.get("supplierId");
        String apiKey = ConfigReader.get("apiKey");
        String apiSecret = ConfigReader.get("apiSecret");
        String apiBase = ConfigReader.get("apiBase"); // Örn: https://apigw.trendyol.com/integration

        String normalizedBase = normalizeBaseUrl(apiBase);

        // 1) Satıştaki ürünleri çek (filterProducts)
        List<ProductInfo> products = fetchAllOnSaleProducts(normalizedBase, sellerId, apiKey, apiSecret);

        if (products.isEmpty()) {
            System.out.println("Satışta ürün bulunamadı, Excel oluşturulmadı.");
            return;
        }

        // 2) Buybox bilgilerini çek
        Map<String, BuyboxInfo> buyboxByBarcode =
                fetchBuyboxInfos(normalizedBase, sellerId, apiKey, apiSecret, products);

        // 3) Excel'e yaz
        writeExcel(outDir, excelName, products, buyboxByBarcode);

        System.out.println("Excel başarıyla oluşturuldu: " + Paths.get(outDir, excelName));
    }

    // -------------------------------------------------------------------------
    // 1. ÜRÜNLERİ LİSTELEME (filterProducts)
    // -------------------------------------------------------------------------

    private List<ProductInfo> fetchAllOnSaleProducts(String apiBase,
                                                     String sellerId,
                                                     String apiKey,
                                                     String apiSecret) throws Exception {

        List<ProductInfo> all = new ArrayList<>();

        int page = 0;
        boolean hasMore = true;

        while (hasMore) {
            String url = apiBase
                    + "/product/sellers/" + sellerId
                    + "/products?page=" + page
                    + "&size=" + PRODUCT_PAGE_SIZE;

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .timeout(Duration.ofSeconds(30))
                    .header("Authorization", createBasicAuthHeader(apiKey, apiSecret))
                    .header("User-Agent", sellerId + " - SelfIntegration")
                    .header("Content-Type", "application/json")
                    .GET()
                    .build();

            String body = sendWithRetry(request, "filterProducts");

            JsonNode root = objectMapper.readTree(body);

            JsonNode content = root.path("content");
            if (!content.isArray()) {
                throw new IllegalStateException("filterProducts response content alanı array değil: " + body);
            }

            int totalPages = root.path("totalPages").asInt(page);
            int currentPage = root.path("page").asInt(page);

            for (JsonNode item : content) {
                boolean approved = item.path("approved").asBoolean(false);
                boolean archived = item.path("archived").asBoolean(false);
                boolean onSale = item.path("onSale").asBoolean(true);

                // Sadece satışta, onaylı ve arşivde olmayan ürünler
                if (!approved || archived || !onSale) {
                    continue;
                }

                ProductInfo p = mapProduct(item);
                all.add(p);
            }

            page = currentPage + 1;
            hasMore = page < totalPages;
        }

        return all;
    }

    private ProductInfo mapProduct(JsonNode item) {
        ProductInfo p = new ProductInfo();
        p.setProductId(item.path("id").asLong());
        p.setBarcode(item.path("barcode").asText(null));
        p.setStockCode(item.path("stockCode").asText(null));
        p.setTitle(item.path("title").asText(item.path("name").asText(null)));
        p.setApproved(item.path("approved").asBoolean(false));
        p.setOnSale(item.path("onSale").asBoolean(true));
        p.setArchived(item.path("archived").asBoolean(false));

        // Fiyat alanları dokümana göre: salePrice / listPrice vs.
        p.setSalePrice(readBigDecimal(item, "salePrice", "salePriceInclVat", "price"));
        p.setListPrice(readBigDecimal(item, "listPrice", "listPriceInclVat"));
        p.setCurrency(item.path("currencyType").asText(item.path("currency").asText("TRY")));

        return p;
    }

    // -------------------------------------------------------------------------
    // 2. BUYBOX BİLGİLERİNİ ÇEKME (Product Buybox Check Service)
    // -------------------------------------------------------------------------

    private Map<String, BuyboxInfo> fetchBuyboxInfos(String apiBase,
                                                     String sellerId,
                                                     String apiKey,
                                                     String apiSecret,
                                                     List<ProductInfo> products) throws Exception {

        Map<String, BuyboxInfo> result = new HashMap<>();

        List<String> allBarcodes = products.stream()
                .map(ProductInfo::getBarcode)
                .filter(Objects::nonNull)
                .filter(b -> !b.isBlank())
                .distinct()
                .collect(Collectors.toList());

        if (allBarcodes.isEmpty()) {
            return result;
        }

        String buyboxUrl = apiBase
                + "/product/sellers/" + sellerId
                + "/products/buybox-information";

        for (int i = 0; i < allBarcodes.size(); i += BUYBOX_MAX_BARCODES_PER_REQUEST) {
            List<String> chunk = allBarcodes.subList(
                    i,
                    Math.min(i + BUYBOX_MAX_BARCODES_PER_REQUEST, allBarcodes.size())
            );

            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("barcodes", chunk);

            String bodyJson = objectMapper.writeValueAsString(requestBody);

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(buyboxUrl))
                    .timeout(Duration.ofSeconds(30))
                    .header("Authorization", createBasicAuthHeader(apiKey, apiSecret))
                    .header("User-Agent", sellerId + " - SelfIntegration")
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(bodyJson, StandardCharsets.UTF_8))
                    .build();

            String body = sendWithRetry(request, "productBuybox");

            JsonNode root = objectMapper.readTree(body);

            extractBuyboxInfoFromResponse(root, result);
        }

        return result;
    }

    /**
     * Buybox servisinin response'unu map eden kısım.
     *
     * Doküman: "The rank in the buybox; The product's buybox price;
     * Whether the product has more than one seller. You can query a maximum of 10 barcodes
     * through this service." :contentReference[oaicite:2]{index=2}
     *
     * Gerçek JSON alan isimleri:
     *  - barcode
     *  - buyboxPrice / price
     *  - rank / buyboxRank
     *  - hasMultipleSellers / moreThanOneSeller
     *
     * Bunlar farklıysa, ilk canlı response'u loglayıp burada sadece alan adlarını değiştirmen yeterli.
     */
    private void extractBuyboxInfoFromResponse(JsonNode root,
                                               Map<String, BuyboxInfo> target) {

        JsonNode content = root.path("content");
        if (!content.isArray()) {
            if (root.isArray()) {
                content = root;
            } else {
                System.err.println("Beklenmeyen buybox response yapısı: " + root.toPrettyString());
                return;
            }
        }

        for (JsonNode item : content) {
            String barcode = item.path("barcode").asText(null);
            if (barcode == null || barcode.isBlank()) {
                continue;
            }

            BuyboxInfo info = new BuyboxInfo();
            info.setBarcode(barcode);

            info.setBuyboxPrice(readBigDecimal(item, "buyboxPrice", "price", "buyBoxPrice"));

            int rank = item.path("rank").isNumber()
                    ? item.path("rank").asInt()
                    : item.path("buyboxRank").asInt(0);
            info.setBuyboxRank(rank);

            boolean multipleSellers = item.path("hasMultipleSellers").asBoolean(
                    item.path("moreThanOneSeller").asBoolean(false)
            );
            info.setHasMultipleSellers(multipleSellers);

            target.put(barcode, info);
        }
    }

    // -------------------------------------------------------------------------
    // 3. EXCEL YAZMA
    // -------------------------------------------------------------------------

    private void writeExcel(String outDir,
                            String excelName,
                            List<ProductInfo> products,
                            Map<String, BuyboxInfo> buyboxByBarcode) throws IOException {

        Path dir = Paths.get(outDir);
        if (!Files.exists(dir)) {
            Files.createDirectories(dir);
        }

        Path filePath = dir.resolve(excelName);

        try (XSSFWorkbook workbook = new XSSFWorkbook();
             FileOutputStream fos = new FileOutputStream(filePath.toFile())) {

            Sheet sheet = workbook.createSheet("Urunler");

            int rowIndex = 0;
            Row header = sheet.createRow(rowIndex++);

            int c = 0;
            header.createCell(c++).setCellValue("ProductId");
            header.createCell(c++).setCellValue("Barcode");
            header.createCell(c++).setCellValue("StockCode");
            header.createCell(c++).setCellValue("Title");
            header.createCell(c++).setCellValue("Approved");
            header.createCell(c++).setCellValue("OnSale");
            header.createCell(c++).setCellValue("Archived");
            header.createCell(c++).setCellValue("SalePrice");
            header.createCell(c++).setCellValue("ListPrice");
            header.createCell(c++).setCellValue("Currency");
            header.createCell(c++).setCellValue("BuyboxPrice");
            header.createCell(c++).setCellValue("MyBuyboxRank");
            header.createCell(c++).setCellValue("HasMultipleSellers");

            for (ProductInfo p : products) {
                Row row = sheet.createRow(rowIndex++);

                BuyboxInfo b = buyboxByBarcode.getOrDefault(p.getBarcode(), new BuyboxInfo());

                int col = 0;
                createCell(row, col++, p.getProductId());
                createCell(row, col++, p.getBarcode());
                createCell(row, col++, p.getStockCode());
                createCell(row, col++, p.getTitle());
                createCell(row, col++, p.isApproved());
                createCell(row, col++, p.isOnSale());
                createCell(row, col++, p.isArchived());
                createCell(row, col++, p.getSalePrice());
                createCell(row, col++, p.getListPrice());
                createCell(row, col++, p.getCurrency());
                createCell(row, col++, b.getBuyboxPrice());
                createCell(row, col++, b.getBuyboxRank());
                createCell(row, col++, b.isHasMultipleSellers());
            }

            for (int i = 0; i < header.getLastCellNum(); i++) {
                sheet.autoSizeColumn(i);
            }

            workbook.write(fos);
        }
    }

    private void createCell(Row row, int colIndex, Object value) {
        Cell cell = row.createCell(colIndex);
        if (value == null) {
            cell.setBlank();
        } else if (value instanceof Number) {
            cell.setCellValue(((Number) value).doubleValue());
        } else if (value instanceof Boolean) {
            cell.setCellValue((Boolean) value);
        } else {
            cell.setCellValue(String.valueOf(value));
        }
    }

    // -------------------------------------------------------------------------
    // HTTP YARDIMCI METODLAR & MODELLER
    // -------------------------------------------------------------------------

    /**
     * Trendyol tarafında 556 / 504 / 5xx dönerse otomatik retry yapan metod.
     *
     *  - 200 ise body return edilir.
     *  - 4xx veya retry sonrası hala 5xx ise IllegalStateException fırlatır.
     */
    private String sendWithRetry(HttpRequest request, String serviceName) throws Exception {
        int attempt = 0;

        while (true) {
            attempt++;

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            int status = response.statusCode();

            if (status == 200) {
                return response.body();
            }

            // Trendyol service response dokümanında "Service Unavailable" senaryosu
            // sistem taraflı hata, bu yüzden retry etmek mantıklı. :contentReference[oaicite:3]{index=3}
            boolean retryable =
                    status == 500 ||
                            status == 502 ||
                            status == 503 ||
                            status == 504 ||
                            status == 556;

            if (retryable && attempt < MAX_RETRY) {
                long delay = BASE_RETRY_DELAY_MS * attempt;
                System.err.println("[" + serviceName + "] HTTP " + status
                        + " (attempt " + attempt + "/" + MAX_RETRY + "), "
                        + delay + " ms sonra tekrar denenecek...");
                Thread.sleep(delay);
                continue;
            }

            // Buraya düşüyorsa ya retry hakkı bitti ya da 4xx geldi.
            String msg = "[" + serviceName + "] isteği başarısız. HTTP " + status
                    + " body: " + response.body();
            throw new IllegalStateException(msg);
        }
    }

    private String normalizeBaseUrl(String base) {
        if (base == null) {
            throw new IllegalArgumentException("apiBase (ConfigReader.get(\"apiBase\")) boş olamaz.");
        }
        String trimmed = base.trim();
        if (trimmed.endsWith("/")) {
            return trimmed.substring(0, trimmed.length() - 1);
        }
        return trimmed;
    }

    private String createBasicAuthHeader(String apiKey, String apiSecret) {
        String raw = apiKey + ":" + apiSecret;
        String encoded = Base64.getEncoder().encodeToString(raw.getBytes(StandardCharsets.UTF_8));
        return "Basic " + encoded;
    }

    private BigDecimal readBigDecimal(JsonNode node, String... fieldNames) {
        for (String f : fieldNames) {
            JsonNode val = node.path(f);
            if (val.isNumber()) {
                return val.decimalValue();
            }
            if (val.isTextual()) {
                String text = val.asText().replace(",", ".").trim();
                if (!text.isEmpty()) {
                    try {
                        return new BigDecimal(text);
                    } catch (NumberFormatException ignored) {
                    }
                }
            }
        }
        return null;
    }

    // ---- İç modeller ----

    public static class ProductInfo {
        private long productId;
        private String barcode;
        private String stockCode;
        private String title;
        private boolean approved;
        private boolean onSale;
        private boolean archived;
        private BigDecimal salePrice;
        private BigDecimal listPrice;
        private String currency;

        public long getProductId() {
            return productId;
        }

        public void setProductId(long productId) {
            this.productId = productId;
        }

        public String getBarcode() {
            return barcode;
        }

        public void setBarcode(String barcode) {
            this.barcode = barcode;
        }

        public String getStockCode() {
            return stockCode;
        }

        public void setStockCode(String stockCode) {
            this.stockCode = stockCode;
        }

        public String getTitle() {
            return title;
        }

        public void setTitle(String title) {
            this.title = title;
        }

        public boolean isApproved() {
            return approved;
        }

        public void setApproved(boolean approved) {
            this.approved = approved;
        }

        public boolean isOnSale() {
            return onSale;
        }

        public void setOnSale(boolean onSale) {
            this.onSale = onSale;
        }

        public boolean isArchived() {
            return archived;
        }

        public void setArchived(boolean archived) {
            this.archived = archived;
        }

        public BigDecimal getSalePrice() {
            return salePrice;
        }

        public void setSalePrice(BigDecimal salePrice) {
            this.salePrice = salePrice;
        }

        public BigDecimal getListPrice() {
            return listPrice;
        }

        public void setListPrice(BigDecimal listPrice) {
            this.listPrice = listPrice;
        }

        public String getCurrency() {
            return currency;
        }

        public void setCurrency(String currency) {
            this.currency = currency;
        }
    }

    public static class BuyboxInfo {
        private String barcode;
        private BigDecimal buyboxPrice;
        private int buyboxRank;
        private boolean hasMultipleSellers;

        public String getBarcode() {
            return barcode;
        }

        public void setBarcode(String barcode) {
            this.barcode = barcode;
        }

        public BigDecimal getBuyboxPrice() {
            return buyboxPrice;
        }

        public void setBuyboxPrice(BigDecimal buyboxPrice) {
            this.buyboxPrice = buyboxPrice;
        }

        public int getBuyboxRank() {
            return buyboxRank;
        }

        public void setBuyboxRank(int buyboxRank) {
            this.buyboxRank = buyboxRank;
        }

        public boolean isHasMultipleSellers() {
            return hasMultipleSellers;
        }

        public void setHasMultipleSellers(boolean hasMultipleSellers) {
            this.hasMultipleSellers = hasMultipleSellers;
        }
    }
}
