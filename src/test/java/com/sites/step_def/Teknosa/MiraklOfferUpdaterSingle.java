package com.sites.step_def.Teknosa;


import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sites.utilities.ConfigReader;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.*;
import java.lang.reflect.Method;
import java.net.URI;
import java.net.http.*;
import java.nio.file.*;
import java.time.Duration;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Tek sınıf Mirakl offer price & stock updater.
 *
 * - Excel (.xlsx) dosyasını okur (ilk sayfa, ilk satır header).
 * - Header'lara göre "sku","product-id","ean","price","quantity","update-delete" vb. alanları alır.
 * - Her 10000 satır için bir CSV parçası oluşturur ve Mirakl /api/offers/imports endpoint'ine multipart/form-data ile yükler.
 * - Import ID alır ve import status sorgular.
 * - Hata raporu varsa indirir.
 *
 * Konfigürasyon: önce statik ConfigReader.get(key) çağrısı denenir; yoksa config.properties okunur.
 *
 * Çalıştırma: java -cp ... com.teknosa.mirakl.MiraklOfferUpdaterSingle
 */
public class MiraklOfferUpdaterSingle {

    // ==== Ayarlar (config key'leri) ====
    private static final String KEY_API = "TeknosaApiKey";
    private static final String KEY_BASEURL = "TeknosaMiraklBaseUrl";
    private static final String KEY_SHOPID = "TeknosaShopId";
    private static final String KEY_EXCEL = "ExcelFile";
    private static final String KEY_IMPORT_MODE = "ImportMode";
    private static final int PART_LIMIT = 10000; // kullanıcının istediği limit

    private final String apiKey;
    private final String baseUrl;
    private final String shopId;
    private final String excelFile;
    private final String importMode;
    private final HttpClient http;
    private final ObjectMapper mapper = new ObjectMapper();

    public MiraklOfferUpdaterSingle(String apiKey, String baseUrl, String shopId, String excelFile, String importMode) {
        this.apiKey = apiKey;
        this.baseUrl = baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length()-1) : baseUrl;
        this.shopId = shopId;
        this.excelFile = excelFile;
        this.importMode = importMode == null || importMode.isBlank() ? "PARTIAL_UPDATE" : importMode;
        this.http = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(20))
                .version(HttpClient.Version.HTTP_1_1)
                .build();
    }

    public static void main(String[] args) {
        try {
            // Config çek (önce mevcut ConfigReader.get(...) varsa onu dener)
            Properties cfg = loadConfigWithFallback();

            String apiKey = ConfigReader.get("TeknosaApiKey");
            String baseUrl = ConfigReader.get("TeknosaMiraklBaseUrl");
            String shopId = ConfigReader.get("TeknosaShopId");
            String excelFile = "C:\\Users\\Yns\\Downloads\\Teknosa_Referans_17102025_0413.xlsx";
            String importMode = ("PARTIAL_UPDATE");

            if (apiKey == null || baseUrl == null || shopId == null) {
                System.err.println("HATA: config içinde TeknosApiKey / TeknosMiraklBaseUrl / TeknosaShopId eksik. config.properties veya ConfigReader.get(...) kullanın.");
                return;
            }

            MiraklOfferUpdaterSingle app = new MiraklOfferUpdaterSingle(apiKey, baseUrl, shopId, excelFile, importMode);
            app.run();
        } catch (Exception e) {
            System.err.println("Beklenmeyen hata:");
            e.printStackTrace();
        }
    }

    private static Properties loadConfigWithFallback() {
        Properties p = new Properties();

        // 1) Deneyeceğiz: varsa statik ConfigReader.get(key) kullan
        try {
            Class<?> cfgClass = Class.forName("ConfigReader");
            Method m = cfgClass.getMethod("get", String.class);
            // keys to try
            String[] keys = {KEY_API, KEY_BASEURL, KEY_SHOPID, KEY_EXCEL, KEY_IMPORT_MODE};
            for (String k : keys) {
                try {
                    Object val = m.invoke(null, k);
                    if (val != null) p.setProperty(k, val.toString());
                } catch (Exception ignored) {}
            }
        } catch (ClassNotFoundException e) {
            // yoksa properties dosyasına bakacağız
        } catch (Exception ex) {
            System.err.println("ConfigReader.get(...) invocation error (ihmal ediliyor): " + ex.getMessage());
        }

        // 2) Eğer bazı değerler eksikse config.properties dosyasını oku
        if (!p.containsKey(KEY_API) || !p.containsKey(KEY_BASEURL) || !p.containsKey(KEY_SHOPID)) {
            Path cfgPath = Paths.get("config.properties");
            if (Files.exists(cfgPath)) {
                try (InputStream in = Files.newInputStream(cfgPath)) {
                    Properties fileProps = new Properties();
                    fileProps.load(in);
                    for (String name : fileProps.stringPropertyNames()) {
                        if (!p.containsKey(name)) p.setProperty(name, fileProps.getProperty(name));
                    }
                } catch (IOException e) {
                    System.err.println("config.properties okunamadı: " + e.getMessage());
                }
            }
        }

        return p;
    }

    public void run() throws Exception {
        System.out.println("=== Mirakl Offer Updater Single (Excel -> Mirakl OF01) ===");
        System.out.println("Base URL: " + baseUrl);
        System.out.println("Shop ID : " + shopId);
        System.out.println("Excel   : " + excelFile);
        System.out.println("ImportMode: " + importMode);
        System.out.println("PartLimit: " + PART_LIMIT);
        System.out.println("=========================================================");

        // 1) Excel oku
        List<Map<String,String>> rows = readExcel(excelFile);
        if (rows.isEmpty()) {
            System.out.println("Excel'de satır yok veya dosya okunamadı.");
            return;
        }

        // 2) Filtre & maple: sadece price & quantity + zorunlu kimlik alanları (product-id veya EAN veya sku)
        List<String> csvLines = new ArrayList<>();
        // Header Mirakl beklentisine göre (sadeleştirilmiş): sku;product-id;product-id-type;price;quantity;update-delete;EAN
        String csvHeader = "\"sku\";\"product-id\";\"product-id-type\";\"price\";\"quantity\";\"update-delete\";\"EAN\"";
        csvLines.add(csvHeader);

        for (Map<String,String> r : rows) {
            // normalize keys: kullanıcının verdiği başlıklar zaten küçük harflenmiş geliyor
            String sku = firstNonEmpty(r.get("sku"), r.get("stockcode"), r.get("stock_code"));
            String productId = r.getOrDefault("product-id", r.getOrDefault("product_id", ""));
            String ean = firstNonEmpty(r.get("ean"), r.get("barcode"), r.get("upc"));
            String priceRaw = r.getOrDefault("price", "").replace(",",".").trim();
            String quantityRaw = r.getOrDefault("quantity", r.getOrDefault("stockamount", r.getOrDefault("stock_amount",""))).trim();
            String updateDelete = r.getOrDefault("update-delete", r.getOrDefault("update_delete", "update")).trim();
            String productIdType = "";

            // Eğer productId boşsa EAN'a göre maple
            if (productId == null || productId.isBlank()) {
                if (ean != null && !ean.isBlank()) {
                    productId = ean;
                    productIdType = "EAN";
                }
            } else {
                // kullanıcının excel'inde product-id-type varsa kullan; yoksa SKU/DEFAULT
                productIdType = r.getOrDefault("product-id-type", r.getOrDefault("product_id_type", "")).trim();
                if (productIdType.isBlank()) productIdType = "DEFAULT";
            }

            // Minimal validation: price ve quantity zorunlu mu? Sadece fiyat veya sadece stok güncellemesi kabul edilebilir.
            // Mirakl tarafına PARTIAL_UPDATE ile gönderiyoruz; boş alanlar Mirakl tarafından ihmal edilebilir.
            if ((priceRaw == null || priceRaw.isBlank()) && (quantityRaw == null || quantityRaw.isBlank())) {
                // hiçbirşey yok -> atla
                continue;
            }

            // default sku kullan
            if (sku == null || sku.isBlank()) sku = productId != null ? productId : "";

            // normalize price, quantity
            String price = priceRaw.isBlank() ? "" : priceRaw;
            String quantity = quantityRaw.isBlank() ? "" : quantityRaw;

            // Escape ; ve " için CSV (basit)
            sku = escapeForCsv(sku);
            productId = escapeForCsv(productId);
            productIdType = escapeForCsv(productIdType);
            price = escapeForCsv(price);
            quantity = escapeForCsv(quantity);
            updateDelete = escapeForCsv(updateDelete);
            ean = escapeForCsv(ean);

            String line = String.format("\"%s\";\"%s\";\"%s\";\"%s\";\"%s\";\"%s\";\"%s\"",
                    sku, productId, productIdType, price, quantity, updateDelete, ean);
            csvLines.add(line);
        }

        if (csvLines.size() <= 1) {
            System.out.println("Gönderilecek (price/quantity içeren) satır bulunamadı.");
            return;
        }

        // 3) Parçala (header dahil)
        List<List<String>> parts = splitLines(csvLines, PART_LIMIT);
        System.out.printf("Toplam satır (header dahil): %d, parça sayısı: %d%n", csvLines.size(), parts.size());

        // 4) Her parçayı dosya yap ve yükle
        int partNo = 1;
        for (List<String> part : parts) {
            String partFile = "offers_part_" + partNo + ".csv";
            Files.write(Paths.get(partFile), part, java.nio.charset.StandardCharsets.UTF_8);
            System.out.println("Oluşturuldu: " + partFile + " (satır: " + part.size() + ")");

            // upload
            try {
                String importId = importPart(partFile);
                System.out.println("Import başlatıldı (parça " + partNo + "), import_id=" + importId);

                // poll
                JsonNode status = pollImportStatus(importId);
                System.out.println("Import sonucu (parça " + partNo + "): " + status.toString());

                // eğer hata raporu varsa indir
                boolean hasError = status.path("has_error_report").asBoolean(false);
                if (hasError) {
                    // ---------- Başla: Error handling & write to TeknosaError.txt in same folder as Excel ----------

// hasErrors true ise bu bloğu çağır

                    try {
                        // 1) error report CSV içeriğini alın (string).
                        //    Burada errorReportCsv değişkeninin mevcut olduğunu varsayıyoruz.
                        //    Eğer mevcut kodunuz downloadErrorReport(importId) dosya yazıyorsa,
                        //    onun yerine String döndüren bir metod (downloadErrorReportAsString) yapın.
                        String errorReportCsv = downloadErrorReportAsString(importId); // <-- implementasyonu parellel ekleyin

                        // 2) Excel dosyasının parent klasörünü bulun
                        Path excelPath = Paths.get(excelFile);
                        Path parent = excelPath.getParent();
                        if (parent == null) {
                            parent = Paths.get(".").toAbsolutePath().normalize(); // çalışma dizini
                        }

                        // 3) Hata EAN'larını ayıklayın (esnek parser)
                        List<String> errorEans = new ArrayList<>();
                        String[] lines = errorReportCsv.split("\\r?\\n");
                        if (lines.length > 0) {
                            // detect delimiter from header (comma or semicolon or tab)
                            String header = lines[0];
                            String delimiter = ",";
                            if (header.contains(";")) delimiter = ";";
                            else if (header.contains("\t")) delimiter = "\t";

                            String[] headers = header.split(delimiter, -1);
                            // normalize header names
                            Map<String,Integer> headerIndex = new HashMap<>();
                            for (int i=0;i<headers.length;i++) {
                                String h = headers[i].trim().toLowerCase().replaceAll("[^a-z0-9\\-_]","");
                                headerIndex.put(h, i);
                            }

                            // helper indices to search
                            Integer eanIdx = headerIndex.getOrDefault("ean", headerIndex.get("barcode"));
                            Integer skuIdx = headerIndex.getOrDefault("sku", headerIndex.get("identifier"));
                            Integer productIdIdx = headerIndex.getOrDefault("productid", headerIndex.get("product-id"));

                            for (int i=1;i<lines.length;i++) {
                                String ln = lines[i].trim();
                                if (ln.isEmpty()) continue;
                                String[] cols = ln.split(delimiter, -1);
                                String candidate = "";

                                if (eanIdx != null && eanIdx < cols.length) candidate = cols[eanIdx].trim();
                                if ((candidate==null || candidate.isBlank()) && skuIdx != null && skuIdx < cols.length) candidate = cols[skuIdx].trim();
                                if ((candidate==null || candidate.isBlank()) && productIdIdx != null && productIdIdx < cols.length) candidate = cols[productIdIdx].trim();

                                // temizle: tırnakları kaldır, boşlukları trim
                                candidate = candidate.replace("\"","").replace("'", "").trim();

                                // Eğer candidate bir EAN regex'ine uyuyorsa al, değilse satır içinden 8-14 haneli sayı ara
                                if (candidate.matches("\\d{8,14}")) {
                                    errorEans.add(candidate);
                                } else {
                                    // fallback: satır içinde 8-14 rakamlı parçalar arayın
                                    java.util.regex.Matcher m = java.util.regex.Pattern.compile("(\\d{8,14})").matcher(ln);
                                    if (m.find()) {
                                        errorEans.add(m.group(1));
                                    } else {
                                        // eğer hiç EAN yoksa, kaydetilecek bilgi olarak candidate'ı (identifier) ekle
                                        if (!candidate.isBlank()) errorEans.add(candidate);
                                    }
                                }
                            }
                        }

                        // Eğer errorEans boşsa, en azından bir satır ekle: "unknown" + importId
                        if (errorEans.isEmpty()) {
                            errorEans.add("NO-EAN-FOUND-importId-" + importId);
                        }

                        // 4) Dosyaya append ile yaz (UTF-8), dosya excel ile aynı klasörde olacak
                        Path errorFilePath = parent.resolve("TeknosaError.txt");
                        // Zaman başlığı: lokal HH:mm:ss - UTC HH:mm
                        String localTime = java.time.LocalTime.now().format(java.time.format.DateTimeFormatter.ofPattern("HH:mm:ss"));
                        String utcTime = java.time.Instant.now().atZone(java.time.ZoneOffset.UTC).format(java.time.format.DateTimeFormatter.ofPattern("HH:mm"));
                        String headerLine = localTime + "-" + utcTime;

                        try (BufferedWriter writer = Files.newBufferedWriter(errorFilePath, java.nio.charset.StandardCharsets.UTF_8,
                                StandardOpenOption.CREATE, StandardOpenOption.APPEND)) {
                            writer.write(headerLine);
                            writer.newLine();
                            for (String e : errorEans) {
                                writer.write(e);
                                writer.newLine();
                            }
                            writer.newLine(); // boş satır ayırmak için
                            writer.flush();
                        }

                        // 5) Konsolda kırmızı yazdırma (IntelliJ/most consoles destekler)
                        final String RED = "\u001B[31m";
                        final String RESET = "\u001B[0m";
                        System.out.println(RED + "⚠️  Hatalı EAN numaraları kaydedildi: " + errorFilePath.toAbsolutePath().toString() + RESET);
                        for (String e : errorEans) {
                            System.out.println(RED + e + RESET);
                        }

                    } catch (Exception ex) {
                        System.err.println("❌ Hata raporu işlenirken sorun oluştu: " + ex.getMessage());
                        ex.printStackTrace();
                    }

// ---------- Bitiş ----------

                }
            } catch (Exception ex) {
                System.err.println("Parça yükleme hatası (parça " + partNo + "): " + ex.getMessage());
                ex.printStackTrace();
            }

            partNo++;
        }

        System.out.println("Tüm parçalar işlendi.");
    }

    // ------------------ Yardımcı metodlar ------------------

    private List<Map<String,String>> readExcel(String filePath) throws Exception {
        List<Map<String,String>> result = new ArrayList<>();
        Path p = Paths.get(filePath);
        if (!Files.exists(p)) throw new FileNotFoundException(filePath + " bulunamadı.");

        try (InputStream in = Files.newInputStream(p);
             Workbook wb = new XSSFWorkbook(in)) {

            Sheet sheet = wb.getSheetAt(0);
            if (sheet == null) return result;

            // header
            Row header = sheet.getRow(0);
            if (header == null) return result;

            List<String> headers = new ArrayList<>();
            for (Cell c : header) {
                String h = c.getStringCellValue().trim().toLowerCase();
                // normalize: replace spaces with -, remove özel chars
                h = h.replaceAll("[\\s]+", "-").replaceAll("[^a-z0-9\\-\\_]", "");
                headers.add(h);
            }

            for (int r = 1; r <= sheet.getLastRowNum(); r++) {
                Row row = sheet.getRow(r);
                if (row == null) continue;
                Map<String,String> map = new LinkedHashMap<>();
                for (int c = 0; c < headers.size(); c++) {
                    Cell cell = row.getCell(c);
                    String val = "";
                    if (cell != null) {
                        if (cell.getCellType() == CellType.STRING) {
                            val = cell.getStringCellValue();
                        } else if (cell.getCellType() == CellType.NUMERIC) {
                            if (DateUtil.isCellDateFormatted(cell)) {
                                val = cell.getLocalDateTimeCellValue().toString();
                            } else {
                                // avoid scientific notation
                                double d = cell.getNumericCellValue();
                                if (d == Math.floor(d)) {
                                    val = Long.toString((long) d);
                                } else {
                                    val = Double.toString(d);
                                }
                            }
                        } else if (cell.getCellType() == CellType.BOOLEAN) {
                            val = Boolean.toString(cell.getBooleanCellValue());
                        } else if (cell.getCellType() == CellType.FORMULA) {
                            try {
                                val = cell.getStringCellValue();
                            } catch (Exception ex) {
                                val = Double.toString(cell.getNumericCellValue());
                            }
                        } else {
                            val = cell.toString();
                        }
                        val = val.trim();
                    }
                    map.put(headers.get(c), val);
                }
                result.add(map);
            }
        }
        return result;
    }

    private static String firstNonEmpty(String... candidates) {
        for (String s : candidates) if (s != null && !s.isBlank()) return s;
        return "";
    }

    private static String escapeForCsv(String s) {
        if (s == null) return "";
        String out = s.replace("\"", "\"\""); // double quotes per CSV
        return out;
    }

    private static List<List<String>> splitLines(List<String> allLines, int limit) {
        // allLines includes header at index 0; each part must include header
        if (allLines.size() <= limit) {
            return Collections.singletonList(allLines);
        }
        List<String> header = Collections.singletonList(allLines.get(0));
        List<String> data = allLines.subList(1, allLines.size());
        List<List<String>> parts = new ArrayList<>();
        for (int i = 0; i < data.size(); i += (limit - 1)) {
            int end = Math.min(data.size(), i + (limit - 1));
            List<String> chunk = new ArrayList<>();
            chunk.addAll(header);
            chunk.addAll(data.subList(i, end));
            parts.add(chunk);
        }
        return parts;
    }

    private String importPart(String csvFilePath) throws Exception {
        String url = baseUrl + "/api/offers/imports?shop_id=" + shopId;
        String boundary = "----MiraklBoundary" + System.currentTimeMillis();

        byte[] fileBytes = Files.readAllBytes(Paths.get(csvFilePath));

        // build multipart body
        ByteArrayOutputStream bout = new ByteArrayOutputStream();
        PrintWriter pw = new PrintWriter(new OutputStreamWriter(bout, java.nio.charset.StandardCharsets.UTF_8), true);

        // import_mode part
        pw.append("--").append(boundary).append("\r\n");
        pw.append("Content-Disposition: form-data; name=\"import_mode\"").append("\r\n\r\n");
        pw.append(importMode).append("\r\n");
        pw.flush();

        // file part
        pw.append("--").append(boundary).append("\r\n");
        pw.append("Content-Disposition: form-data; name=\"file\"; filename=\"").append(Paths.get(csvFilePath).getFileName().toString()).append("\"\r\n");
        pw.append("Content-Type: text/csv").append("\r\n\r\n");
        pw.flush();

        bout.write(fileBytes);
        bout.write("\r\n".getBytes(java.nio.charset.StandardCharsets.UTF_8));
        pw.append("--").append(boundary).append("--").append("\r\n");
        pw.flush();

        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .timeout(Duration.ofMinutes(2))
                .header("Authorization", apiKey)
                .header("Accept", "application/json")
                .header("Content-Type", "multipart/form-data; boundary=" + boundary)
                .POST(HttpRequest.BodyPublishers.ofByteArray(bout.toByteArray()))
                .build();

        HttpResponse<String> resp = http.send(req, HttpResponse.BodyHandlers.ofString());
        int sc = resp.statusCode();
        if (sc != 201 && sc != 200 && sc != 202) {
            throw new RuntimeException("Import API hatası HTTP " + sc + " body: " + resp.body());
        }

        JsonNode json = mapper.readTree(resp.body());
        JsonNode idNode = json.has("import_id") ? json.get("import_id")
                : (json.has("id") ? json.get("id") : (json.has("importId") ? json.get("importId") : null));
        if (idNode == null) {
            throw new RuntimeException("Import ID alınamadı. Cevap: " + resp.body());
        }
        return idNode.asText();
    }

    private JsonNode pollImportStatus(String importId) throws Exception {
        String url = baseUrl + "/api/offers/imports/" + importId + "?shop_id=" + shopId;
        while (true) {
            HttpRequest req = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .timeout(Duration.ofSeconds(30))
                    .header("Authorization", apiKey)
                    .header("Accept", "application/json")
                    .GET()
                    .build();

            HttpResponse<String> resp = http.send(req, HttpResponse.BodyHandlers.ofString());
            if (resp.statusCode() != 200) {
                throw new RuntimeException("Import status sorgulama hatası: HTTP " + resp.statusCode() + " body: " + resp.body());
            }

            JsonNode json = mapper.readTree(resp.body());
            String status = json.path("status").asText("");
            System.out.println("ImportId=" + importId + " status=" + status + " (lines_read=" + json.path("lines_read").asInt(0) + ")");

            if ("COMPLETE".equalsIgnoreCase(status) || "DONE".equalsIgnoreCase(status) || "FAILED".equalsIgnoreCase(status)) {
                return json;
            }

            Thread.sleep(3000);
        }
    }

    private void downloadErrorReport(String importId) {
        try {
            String url = baseUrl + "/api/offers/imports/" + importId + "/error_report?shop_id=" + shopId;
            HttpRequest req = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .timeout(Duration.ofSeconds(30))
                    .header("Authorization", apiKey)
                    .header("Accept", "text/csv")
                    .GET()
                    .build();

            HttpResponse<String> resp = http.send(req, HttpResponse.BodyHandlers.ofString());
            if (resp.statusCode() == 200) {
                String fname = "error_report_" + importId + ".csv";
                Files.writeString(Paths.get(fname), resp.body(), java.nio.charset.StandardCharsets.UTF_8);
                System.out.println("Hata raporu kaydedildi: " + fname);
            } else {
                System.err.println("Hata raporu indirilemedi. HTTP " + resp.statusCode());
            }
        } catch (Exception ex) {
            System.err.println("Hata raporu indirme hatası: " + ex.getMessage());
        }


    }

    private String downloadErrorReportAsString(String importId) throws Exception {
        String url = baseUrl + "/api/offers/imports/" + importId + "/error_report?shop_id=" + shopId;
        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .timeout(Duration.ofSeconds(30))
                .header("Authorization", apiKey)
                .header("Accept", "text/csv")
                .GET()
                .build();
        HttpResponse<String> resp = http.send(req, HttpResponse.BodyHandlers.ofString());
        if (resp.statusCode() != 200) {
            throw new RuntimeException("Error report indirilemedi: HTTP " + resp.statusCode());
        }
        return resp.body();
    }

}

