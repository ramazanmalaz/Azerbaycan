package com.sites.step_def;

import org.w3c.dom.Document;
import org.w3c.dom.Node;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.xpath.XPath;
import javax.xml.xpath.XPathConstants;
import javax.xml.xpath.XPathFactory;
import java.io.ByteArrayInputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;



public class TcmbIndicativeRates {

    // TCMB’nin resmî günlük kurlar akışı
//    private static final String TODAY_XML = "https://www.tcmb.gov.tr/kurlar/today.xml";

//    public static void main(String[] args) throws Exception {
//        // 1) XML’i indir
//        Document doc = fetchXml(TODAY_XML);
//
//        // 2) USD ve EUR için son sütun (BanknoteSelling) değerlerini çek
//        double usd = getLastColumnRate(doc, "USD"); // ör: 40.8659
//        double euro = getLastColumnRate(doc, "EUR"); // ör: 47.7436
//
//        // 3) Değişkenler artık hazır
//        System.out.println("double usd = " + usd + ";");
//        System.out.println("double euro = " + euro + ";");
//    }

    public static Document fetchXml() throws Exception {
        String url = "https://www.tcmb.gov.tr/kurlar/today.xml";

        HttpClient client = HttpClient.newBuilder()
                .followRedirects(HttpClient.Redirect.NORMAL)
                .build();

        HttpRequest request = HttpRequest.newBuilder(URI.create(url))
                .GET()
                .header("User-Agent", "Java HttpClient (TCMB Rates)")
                .build();

        HttpResponse<byte[]> response = client.send(request, HttpResponse.BodyHandlers.ofByteArray());
        if (response.statusCode() != 200) {
            throw new IllegalStateException("TCMB today.xml isteği başarısız. HTTP " + response.statusCode());
        }

        DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
        dbf.setNamespaceAware(false);
        // XML güvenlik sertleşmesi
        dbf.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
        dbf.setFeature("http://xml.org/sax/features/external-general-entities", false);
        dbf.setFeature("http://xml.org/sax/features/external-parameter-entities", false);

        DocumentBuilder db = dbf.newDocumentBuilder();
        return db.parse(new ByteArrayInputStream(response.body()));
    }

    /**
     * “Bugün” sayfasındaki son sütun = BanknoteSelling.
     * Boş ise güvenli geri dönüş: ForexSelling.
     */
    public static double getLastColumnRate(Document doc, String currencyCode) throws Exception {
        XPath xp = XPathFactory.newInstance().newXPath();

        // Önce BanknoteSelling (Efektif Satış) — sayfadaki son sütun.
        String banknoteSelling = ((Node) xp.evaluate(
                "/Tarih_Date/Currency[@Kod='" + currencyCode + "']/BanknoteSelling",
                doc, XPathConstants.NODE)) != null
                ? ((Node) xp.evaluate(
                "/Tarih_Date/Currency[@Kod='" + currencyCode + "']/BanknoteSelling",
                doc, XPathConstants.NODE)).getTextContent().trim()
                : "";

        String value = banknoteSelling;

        // BanknoteSelling boşsa ForexSelling’e düş (nadir durumlar için)
        if (value == null || value.isEmpty()) {
            value = (String) xp.evaluate(
                    "string(/Tarih_Date/Currency[@Kod='" + currencyCode + "']/ForexSelling)",
                    doc, XPathConstants.STRING);
        }

        if (value == null || value.isEmpty()) {
            throw new IllegalStateException("TCMB XML içinde " + currencyCode + " için değer bulunamadı.");
        }

        return parseDecimal(value);
    }

    private static double parseDecimal(String s) {
        // Nadiren virgül kullanımı olursa güvenle noktaya çevir
        String normalized = s.replace(',', '.').replaceAll("[^0-9.]", "");
        return Double.parseDouble(normalized);
    }
}



