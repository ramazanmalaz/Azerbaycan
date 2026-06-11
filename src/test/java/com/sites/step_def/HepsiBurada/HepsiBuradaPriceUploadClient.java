package com.sites.step_def.HepsiBurada;

import com.sites.utilities.ConfigReader;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.UUID;

public class HepsiBuradaPriceUploadClient {

    private static final String MERCHANT_ID_RAW = ConfigReader.get("HBMagazaId");
    private static final String SERVICE_KEY_RAW = ConfigReader.get("HBServisAnahtari");
    // Kullanıcının config’de varsa aşağıdaki de okunabilir ancak şimdilik kullanılmayacak:
    private static final String USER_NAME_RAW = ConfigReader.get("HBUserName");
    private static final String PASSWORD_RAW = ConfigReader.get("HBPassWord");

    private static final String ENDPOINT_TEMPLATE =
            "https://listing-external-sit.hepsiburada.com/listings/merchantid/%s/price-uploads";

    private static final String FORM_FIELD_NAME = "file";

    public static String uploadPrice(String barcode,
                                     String sku,
                                     String sellerStock,
                                     String priceString) throws Exception {

        String merchantId = (MERCHANT_ID_RAW == null ? "" : MERCHANT_ID_RAW.trim());
        String serviceKey = (SERVICE_KEY_RAW == null ? "" : SERVICE_KEY_RAW.trim());

        if (merchantId.isBlank()) {
            throw new IllegalStateException("Config value HBMagazaId boş veya bulunamadı.");
        }
        if (serviceKey.isBlank()) {
            throw new IllegalStateException("Config value HBServisAnahtari boş veya bulunamadı.");
        }

        // Normalize fiyat
        String normalizedPrice = priceString.replace(",", ".").trim();

        // CSV line
        String csvLine = String.format("%s,%s,%s,%s", barcode, sku, sellerStock, normalizedPrice);
        byte[] csvBytes = csvLine.getBytes(StandardCharsets.UTF_8);

        // Multipart body
        String boundary = "----HBBoundary" + UUID.randomUUID();
        byte[] multipartBody = buildMultipartBody(FORM_FIELD_NAME, "prices.csv",
                "text/csv; charset=UTF-8", csvBytes, boundary);

        // Basic auth: merchantId:serviceKey
        String credentials = merchantId + ":" + serviceKey;
        String basicAuth = Base64.getEncoder().encodeToString(credentials.getBytes(StandardCharsets.UTF_8));
        String authHeader = "Basic " + basicAuth;

        // Logging for debug
        System.out.println("merchantId (path & auth username): '" + merchantId + "'");
        System.out.println("serviceKey length: " + serviceKey.length() + " chars");
        System.out.println("Authorization header (first 20 chars): " + (authHeader.length() > 20 ? authHeader.substring(0,20) + "...[masked]" : authHeader));

        String url = String.format(ENDPOINT_TEMPLATE, merchantId);
        System.out.println("POST URL: " + url);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Authorization", authHeader)
                .header("Accept", "application/json")
                .header("User-Agent", "HepsiBurada-Integration-Client/1.0")
                .header("Content-Type", "multipart/form-data; boundary=" + boundary)
                .POST(HttpRequest.BodyPublishers.ofByteArray(multipartBody))
                .build();

        HttpClient client = HttpClient.newBuilder().version(HttpClient.Version.HTTP_1_1).build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        int status = response.statusCode();
        String body = response.body();

        if (status >= 200 && status < 300) {
            System.out.println("Başarılı HTTP " + status);
            return body;
        } else if (status == 401) {
            throw new RuntimeException("HTTP 401 – Yetkilendirme başarısız. " +
                    "Muhtemel nedenler: HBServisAnahtari yanlış/uyumsuz, merchantId/path uyuşmazlığı, ortam hatası. " +
                    "Alternatif olarak HBUserName/HBPassWord kullanımı gerekebilir. Sunucu response body: " + body);
        } else {
            throw new RuntimeException("HTTP " + status + " – Body: " + body);
        }
    }

    private static byte[] buildMultipartBody(String fieldName, String filename, String mimeType, byte[] fileBytes, String boundary) {
        String nl = "\r\n";
        StringBuilder sb = new StringBuilder();
        sb.append("--").append(boundary).append(nl);
        sb.append("Content-Disposition: form-data; name=\"").append(fieldName).append("\"; filename=\"").append(filename).append("\"").append(nl);
        sb.append("Content-Type: ").append(mimeType).append(nl);
        sb.append(nl);

        byte[] preamble = sb.toString().getBytes(StandardCharsets.UTF_8);
        byte[] ending = (nl + "--" + boundary + "--" + nl).getBytes(StandardCharsets.UTF_8);

        byte[] multipart = new byte[preamble.length + fileBytes.length + ending.length];
        System.arraycopy(preamble, 0, multipart, 0, preamble.length);
        System.arraycopy(fileBytes, 0, multipart, preamble.length, fileBytes.length);
        System.arraycopy(ending, 0, multipart, multipart.length - ending.length, ending.length);


        return multipart;
    }

    public static void main(String[] args) {
        try {
            String resp = uploadPrice("4719331809416", "HBCV00001HKGIX", "HBCV00001HKGIX", "8780,78");
            System.out.println("Response: " + resp);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
