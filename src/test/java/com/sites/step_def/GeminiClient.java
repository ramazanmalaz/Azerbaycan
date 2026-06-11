package com.sites.step_def;

import com.sites.utilities.ConfigReader;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class GeminiClient {





    private static final String ENDPOINT =
            "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent";

    /**
     * Tek method: prompt alır, Gemini'ye isteği atar ve modelin yanıtını String olarak döner.
     * Java 11 uyumlu, JSON gövdesi manuel oluşturulur ve prompt güvenli şekilde escape edilir.
     */
    public static String askGemini(String prompt, String API_KEY) {
        if (API_KEY == null || API_KEY.isBlank()) {
            throw new IllegalStateException("GEMINI_API_KEY ortam değişkeni ayarlı değil!");
        }

        try {
            String jsonBody =
                    "{"
                            + "\"contents\": [{"
                            +   "\"parts\": [{\"text\":\"" + escapeJson(prompt) + "\"}]"
                            + "}]"
                            + "}";

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(ENDPOINT))
                    .header("Content-Type", "application/json")
                    .header("x-goog-api-key", API_KEY)
                    .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                    .build();

            HttpClient client = HttpClient.newHttpClient();
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() / 100 != 2) {
                throw new RuntimeException("API error: HTTP " + response.statusCode() + " -> " + response.body());
            }

            // JSON içinden ilk "text" alanını güvenli şekilde çıkar
            String extracted = extractStringFromJsonAfterKey(response.body(), "text");
            return extracted != null ? extracted : response.body();

        } catch (Exception e) {
            throw new RuntimeException("Gemini isteği başarısız: " + e.getMessage(), e);
        }
    }

    // --- Yardımcı metod: JSON içine güvenli şekilde string koymak için escape ---
    private static String escapeJson(String s) {
        if (s == null) return "";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            switch (c) {
                case '"': sb.append("\\\""); break;
                case '\\': sb.append("\\\\"); break;
                case '\b': sb.append("\\b"); break;
                case '\f': sb.append("\\f"); break;
                case '\n': sb.append("\\n"); break;
                case '\r': sb.append("\\r"); break;
                case '\t': sb.append("\\t"); break;
                default:
                    if (c < 0x20 || c > 0x7E) {
                        String hex = Integer.toHexString(c);
                        sb.append("\\u");
                        for (int k = hex.length(); k < 4; k++) sb.append('0');
                        sb.append(hex);
                    } else {
                        sb.append(c);
                    }
            }
        }
        return sb.toString();
    }

    // --- Yardımcı metod: json içinde verilen anahtarın ilk string değerini güvenli şekilde ayrıştırır ---
    private static String extractStringFromJsonAfterKey(String json, String key) {
        int keyPos = json.indexOf("\"" + key + "\"");
        if (keyPos == -1) return null;
        int colon = json.indexOf(':', keyPos);
        if (colon == -1) return null;
        int i = colon + 1;
        while (i < json.length() && Character.isWhitespace(json.charAt(i))) i++;
        if (i >= json.length()) return null;
        // ilk çift tırnağı bul
        if (json.charAt(i) != '"') {
            i = json.indexOf('"', i);
            if (i == -1) return null;
        }
        i++; // string içeriğinin başlangıcına gel
        StringBuilder sb = new StringBuilder();
        while (i < json.length()) {
            char c = json.charAt(i);
            if (c == '"') {
                break; // kapanış tırnağı
            } else if (c == '\\') {
                i++;
                if (i >= json.length()) break;
                char esc = json.charAt(i);
                switch (esc) {
                    case '"': sb.append('"'); break;
                    case '\\': sb.append('\\'); break;
                    case '/': sb.append('/'); break;
                    case 'b': sb.append('\b'); break;
                    case 'f': sb.append('\f'); break;
                    case 'n': sb.append('\n'); break;
                    case 'r': sb.append('\r'); break;
                    case 't': sb.append('\t'); break;
                    case 'u':
                        if (i + 4 < json.length()) {
                            String hex = json.substring(i + 1, i + 5);
                            try {
                                int code = Integer.parseInt(hex, 16);
                                sb.append((char) code);
                                i += 4;
                            } catch (NumberFormatException ex) {
                                // geçersiz unicode, atla
                            }
                        }
                        break;
                    default:
                        sb.append(esc);
                }
            } else {
                sb.append(c);
            }
            i++;
        }
        return sb.toString();
    }

    // Basit test
    public static void main(String[] args) {
        // GEMINI_API_KEY ortam değişkeni ayarlı olmalı
        String SoruMetni1= "senin bir şitkerin satınalma sorumlusu gibi davranmanı istiyorum\n" +
                "\n" +
                "sana verilen ürünlerin benzer isimlerde iki farklı siteden alınmıs fiyat ve listeleri var?\n" +
                "\n" +
                "sunu ögrenmek istiyorum bu iki üründe de aynı ürün mü?\n" +
                "\n" +
                "biri (soldaki ürün isimleri)\n" +
                "\n" +
                "https://www.bilgisayarim.com.tr/default.aspx\n" +
                "\n" +
                "digeri (sağdaki ürün isimleri)\n" +
                "\n" +
                "TRENDYOL sitesinden alındı.\n" +
                "\n" +
                "ürünlerin\n" +
                "\n" +
                "* barkod numaralarını\n" +
                "\n" +
                "* ya da EAN numaralrını bu sitelerden ve google aracılıgı ile baska sitelerden de aratarak öğrenip\n" +
                "\n" +
                "bu aynı satırdaki iki ürünün aynı olup olmadıgını öğrenmek\n" +
                "\n" +
                "EAN numarası ve görsellerine bakarak birerbir aynı iste 'Ayni' diye kısa cevap ver bska bir cevap verme" +
                "\n" +
                "eger değilse once 'Farkli' de sonra da alt satırda neden aynı olmadıgını acıkla " +
                "\n" +
                "eger yeterli veri bulamadıysan 'yeterli veri bulunamadı' de ve alt satırda  o ana kadar bulabildiğin verileri Acıkla" +
                "\n" +
                "\n" +
                "\n" +
                "burda onemli olan kesin ve net bir liste olusturmak ?\n" +
                "\n" +
                "iki üründe aynı mı değil mi? sen bir son kontrol makamı denetci olmanı istedğim için hassas davranmam cok önemli";
        String SoruMetni2= "Toshiba 12TB MG09 MG09ACA12TE  3.5 \" (8,9 cm) 256MB 7200 Rpm 7-24 Güvenlik Diski\thttp://resim.bilgisayarim.com.tr/112523_th.jpg\t\tMG09 MG09ACA12TE 12TB 7200RPM 512MB 3.5\" SATA Harddisk\thttps://cdn.dsmcdn.com/ty1682/prod/QC/20250520/14/577dd69d-c9e8-3322-8325-5a14cea8c593/1_org_zoom.jpg\t\t10.5";
        String SoruMetni=SoruMetni1+" "+SoruMetni2;
//        String cevap = askGemini(SoruMetni);
//        System.out.println("Model yanıtı:\n" + cevap);
    }
}
