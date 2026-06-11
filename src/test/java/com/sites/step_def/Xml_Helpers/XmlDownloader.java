package com.sites.step_def.Xml_Helpers;
//import java.io.BufferedReader;
//import java.io.IOException;
//import java.io.InputStream;
//import java.io.InputStreamReader;
//import java.net.HttpURLConnection;
//import java.net.URL;
//import java.util.zip.GZIPInputStream;
//
//public class XmlDownloader {
//        public String downloadXml(String urlStr) throws Exception {
//            StringBuilder result = new StringBuilder();
//            URL url = new URL(urlStr);
//            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
//            conn.setConnectTimeout(1200000); // 30 saniye
//            conn.setReadTimeout(1000 * 120 * 100); // 60 saniye
//            conn.setRequestMethod("GET");
//
//            /*
//  URL url = new URL(urlStr);
//    HttpURLConnection conn = (HttpURLConnection) url.openConnection();
//    conn.setInstanceFollowRedirects(false); // Redirect'u manuel kontrol et
//
//    conn.setConnectTimeout(30000);
//    conn.setReadTimeout(60000);
//    conn.setRequestMethod("GET");
//    }
//             */
//
//            int status = conn.getResponseCode();
//            if (status == HttpURLConnection.HTTP_MOVED_TEMP
//                    || status == HttpURLConnection.HTTP_MOVED_PERM
//                    || status == HttpURLConnection.HTTP_SEE_OTHER) {
//
//                String newUrl = conn.getHeaderField("Location");
//                return downloadXml(newUrl);
//            }
//
//            if (status != HttpURLConnection.HTTP_OK) {
//                throw new IOException("Failed to fetch XML, HTTP status: " + status);
//            }
//
//            String contentType = conn.getContentType();
//            if (contentType == null || !contentType.contains("xml")) {
//                System.out.println("Warning: Content-Type is not XML but: " + contentType);
//            }
//
//            try (BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream(), "UTF-8"))) {
//                String line;
//                while ((line = reader.readLine()) != null) {
//                    result.append(line).append("\n");
//                }
//            }
//
//            return result.toString();
//        }
//    }
//






import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.select.Elements;

import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.zip.GZIPInputStream;

public class XmlDownloader {
    private static final int MAX_REDIRECTS = 8;

    public String downloadXml(String urlStr) throws Exception {
        return downloadXml(urlStr, 0);
    }

    private String downloadXml(String urlStr, int redirectCount) throws Exception {
        if (redirectCount > MAX_REDIRECTS) {
            throw new IOException("Too many redirects: " + urlStr);
        }

        URL url = new URL(urlStr);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();

        conn.setRequestProperty("Accept", "application/xml, text/xml, text/html, */*;q=0.1");
        conn.setRequestProperty("User-Agent", "Mozilla/5.0 (Java) XmlFetcher/1.0");
        conn.setRequestProperty("Accept-Encoding", "gzip");
        conn.setConnectTimeout(10 * 60 * 1000); // 10 dakika
        conn.setReadTimeout(10 * 60 * 1000);    // 10 dakika
        conn.setInstanceFollowRedirects(false);
        conn.setRequestMethod("GET");

        int status = conn.getResponseCode();

        if (status == HttpURLConnection.HTTP_MOVED_TEMP
                || status == HttpURLConnection.HTTP_MOVED_PERM
                || status == HttpURLConnection.HTTP_SEE_OTHER) {
            String newUrl = conn.getHeaderField("Location");
            if (newUrl == null) throw new IOException("Redirect without Location header");
            URL redirectUrl = new URL(url, newUrl);
            conn.disconnect();
            return downloadXml(redirectUrl.toString(), redirectCount + 1);
        }

        if (status != HttpURLConnection.HTTP_OK) {
            InputStream err = conn.getErrorStream();
            if (err == null) err = conn.getInputStream();
            String debug = readStreamToString(err, conn.getContentEncoding());
            throw new IOException("HTTP error: " + status + " url: " + urlStr + " snippet: " + (debug == null ? "" : debug.substring(0, Math.min(800, debug.length()))));
        }

        InputStream in = conn.getInputStream();
        if ("gzip".equalsIgnoreCase(conn.getContentEncoding())) {
            in = new GZIPInputStream(in);
        }

        String body = readStreamToString(in, conn.getContentEncoding());

        // Eğer body XML görünmüyorsa HTML olabilir: jsoup ile bak, içinde XML linki var mı?
        String contentType = conn.getContentType();
        if (contentType != null && contentType.toLowerCase().contains("xml")) {
            return body;
        }

        String trimmed = body.stripLeading();
        if (trimmed.startsWith("<?xml") || trimmed.startsWith("<Urun") || trimmed.startsWith("<root") || trimmed.startsWith("<items") ) {
            return body;
        }

        // HTML geldi: içinde doğrudan bir .xml linki var mı?
        Document js = Jsoup.parse(body, urlStr);
        Elements aLinks = js.select("a[href]");
        for (org.jsoup.nodes.Element a : aLinks) {
            String href = a.attr("abs:href");
            if (href.toLowerCase().contains(".xml") || href.toLowerCase().contains("xml?")) {
                return downloadXml(href, redirectCount + 1);
            }
        }

        // Eğer pre/textarea içinde gömülü XML varsa çıkar
        Elements pre = js.select("pre, textarea, code");
        for (org.jsoup.nodes.Element el : pre) {
            String txt = el.text();
            int idx = txt.indexOf("<?xml");
            if (idx >= 0) {
                return txt.substring(idx);
            }
        }

        // fallback: HTML döndü ama biz return ediyoruz; daha sonra XmlUtils.safeParseXml deneyecek.
        return body;
    }

    private static String readStreamToString(InputStream in, String encoding) throws IOException {
        if (in == null) return "";
        try (BufferedReader br = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = br.readLine()) != null) {
                sb.append(line).append('\n');
            }
            return sb.toString();
        }
    }
}
