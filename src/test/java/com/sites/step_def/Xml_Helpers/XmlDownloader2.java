package com.sites.step_def.Xml_Helpers;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.select.Elements;

import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.zip.GZIPInputStream;

public class XmlDownloader2 {
    private static final int MAX_REDIRECTS = 8;

    public String downloadXml2(String urlStr) throws Exception {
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

        InputStream in = null;
        try {
            in = conn.getInputStream();
        } catch (IOException e) {
            InputStream err = conn.getErrorStream();
            if (err == null) throw e;
            String debug = readStreamToString(err);
            throw new IOException("HTTP error: " + status + " url: " + urlStr + " snippet: " + (debug == null ? "" : debug.substring(0, Math.min(800, debug.length()))));
        }

        if ("gzip".equalsIgnoreCase(conn.getContentEncoding())) {
            in = new GZIPInputStream(in);
        }

        String body = readStreamToString(in);

        String contentType = conn.getContentType();
        String trimmed = body == null ? "" : body.stripLeading();
        // quickly detect if looks like XML
        if (contentType != null && contentType.toLowerCase().contains("xml")) {
            return body;
        }
        if (trimmed.startsWith("<?xml") || trimmed.startsWith("<Urun") || trimmed.startsWith("<Urunler") || trimmed.startsWith("<root") || trimmed.startsWith("<items") || trimmed.startsWith("<rss") || trimmed.startsWith("<channel")) {
            return body;
        }

        // HTML or redirect body: try to find an .xml link in anchors
        Document js = Jsoup.parse(body, urlStr);
        Elements aLinks = js.select("a[href]");
        for (org.jsoup.nodes.Element a : aLinks) {
            String href = a.attr("abs:href");
            if (href.toLowerCase().contains(".xml") || href.toLowerCase().contains("xml?")) {
                // follow that link
                return downloadXml(href, redirectCount + 1);
            }
        }

        // Check for embedded XML inside <pre> or <textarea>
        Elements pre = js.select("pre, textarea, code");
        for (org.jsoup.nodes.Element el : pre) {
            String txt = el.text();
            int idx = txt.indexOf("<?xml");
            if (idx >= 0) {
                return txt.substring(idx);
            }
        }

        // fallback: return body anyway — downstream we will try to clean/parse it
        return body;
    }

    private static String readStreamToString(InputStream in) throws IOException {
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
