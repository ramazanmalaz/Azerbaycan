package com.sites.step_def.Xml_Helpers;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.select.Elements;

import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.zip.GZIPInputStream;

public class XmlDownloader3 {
    private static final int MAX_REDIRECTS = 8;
    private static final int CONNECT_TIMEOUT_MS = 10 * 60 * 1000;
    private static final int READ_TIMEOUT_MS = 10 * 60 * 1000;

    /**
     * Public entry. Validates input and delegates to internal.
     */
    public String downloadXml2(String urlStr) throws Exception {
        if (urlStr == null) {
            throw new IllegalArgumentException("downloadXml2: urlStr is null. Check that XMLurl is set before calling.");
        }
        String trimmed = urlStr.trim();
        if (trimmed.isEmpty()) {
            throw new IllegalArgumentException("downloadXml2: urlStr is empty. Provide a valid URL.");
        }
        return downloadXml(trimmed, 0);
    }

    /**
     * Main downloader with redirect handling and HTML fallback.
     */
    private String downloadXml(String urlStr, int redirectCount) throws Exception {
        if (redirectCount > MAX_REDIRECTS) {
            throw new IOException("Too many redirects for URL: " + urlStr);
        }

        // normalize and attempt to create a URL safely
        URL url = toUrlSafely(urlStr);

        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestProperty("Accept", "application/xml, text/xml, text/html, */*;q=0.1");
        conn.setRequestProperty("User-Agent", "Mozilla/5.0 (Java) XmlFetcher/1.0");
        conn.setRequestProperty("Accept-Encoding", "gzip");
        conn.setConnectTimeout(CONNECT_TIMEOUT_MS);
        conn.setReadTimeout(READ_TIMEOUT_MS);
        conn.setInstanceFollowRedirects(false); // we handle redirects manually
        conn.setRequestMethod("GET");

        int status = conn.getResponseCode();
        // handle redirects (301,302,303,307,308)
        if (status == HttpURLConnection.HTTP_MOVED_TEMP
                || status == HttpURLConnection.HTTP_MOVED_PERM
                || status == HttpURLConnection.HTTP_SEE_OTHER
                || status == 307
                || status == 308) {
            String newLocation = conn.getHeaderField("Location");
            conn.disconnect();
            if (newLocation == null || newLocation.trim().isEmpty()) {
                throw new IOException("Redirect (HTTP " + status + ") returned without Location header for URL: " + url);
            }
            // Resolve relative Location against original URL
            URL next = new URL(url, newLocation);
            return downloadXml(next.toString(), redirectCount + 1);
        }

        InputStream in = null;
        try {
            in = conn.getInputStream();
        } catch (IOException e) {
            // try to read error stream for diagnostics
            InputStream err = conn.getErrorStream();
            if (err != null) {
                String debug = readStreamToString(err);
                throw new IOException("HTTP error: " + status + " url: " + url + " snippet: " +
                        safeSnippet(debug, 800), e);
            } else {
                throw e;
            }
        }

        try (InputStream maybeGzip = wrapGzipIfNeeded(in, conn.getContentEncoding())) {
            String body = readStreamToString(maybeGzip);
            String contentType = conn.getContentType();
            String trimmedBodyLeading = body == null ? "" : body.stripLeading();

            // quick checks for xml-like responses
            if (contentType != null && contentType.toLowerCase().contains("xml")) {
                return body;
            }
            if (trimmedBodyLeading.startsWith("<?xml")
                    || trimmedBodyLeading.startsWith("<Urun")
                    || trimmedBodyLeading.startsWith("<Urunler")
                    || trimmedBodyLeading.startsWith("<root")
                    || trimmedBodyLeading.startsWith("<items")
                    || trimmedBodyLeading.startsWith("<rss")
                    || trimmedBodyLeading.startsWith("<channel")
                    || trimmedBodyLeading.startsWith("<item")) {
                return body;
            }

            // If HTML returned, try to find .xml link in anchors or embedded xml in <pre>
            Document js = Jsoup.parse(body, url.toString());
            Elements aLinks = js.select("a[href]");
            for (org.jsoup.nodes.Element a : aLinks) {
                String href = a.attr("abs:href");
                if (href != null && (href.toLowerCase().contains(".xml") || href.toLowerCase().contains("xml?"))) {
                    return downloadXml(href, redirectCount + 1);
                }
            }
            Elements pre = js.select("pre, textarea, code");
            for (org.jsoup.nodes.Element el : pre) {
                String txt = el.text();
                int idx = txt.indexOf("<?xml");
                if (idx >= 0) {
                    return txt.substring(idx);
                }
            }

            // fallback: return body (downstream parser will attempt to clean)
            return body;
        } finally {
            conn.disconnect();
        }
    }

    // Helper: read InputStream fully to String (UTF-8)
    private static String readStreamToString(InputStream in) throws IOException {
        if (in == null) return "";
        try (BufferedReader br = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
            StringBuilder sb = new StringBuilder();
            char[] buf = new char[8192];
            int r;
            while ((r = br.read(buf)) != -1) {
                sb.append(buf, 0, r);
            }
            return sb.toString();
        }
    }

    // Helper: safe snippet substring
    private static String safeSnippet(String s, int max) {
        if (s == null) return "";
        return s.length() <= max ? s : s.substring(0, max);
    }

    // Wrap stream with GZIPInputStream if content-encoding is gzip
    private static InputStream wrapGzipIfNeeded(InputStream in, String contentEncoding) throws IOException {
        if (in == null) return null;
        if (contentEncoding != null && contentEncoding.toLowerCase().contains("gzip")) {
            return new GZIPInputStream(in);
        }
        return in;
    }

    /**
     * Try to create a URL safely. Accepts:
     *  - absolute http/https urls,
     *  - file:// paths,
     *  - plain local file paths (will be converted to file://),
     *  - fixes spaces (encodes).
     */
    private static URL toUrlSafely(String raw) throws MalformedURLException, URISyntaxException {
        if (raw == null) throw new MalformedURLException("URL is null");
        String trimmed = raw.trim();
        // if it's a plain Windows path or starts with / treat as file
        if (trimmed.matches("^[A-Za-z]:\\\\.*") || trimmed.startsWith("/")) {
            return new File(trimmed).toURI().toURL();
        }
        // If it already has a scheme, try to use URI to normalize/encode
        try {
            URI uri = new URI(trimmed);
            if (uri.getScheme() == null) {
                // no scheme: maybe missing http://
                uri = new URI("http://" + trimmed);
            }
            // normalize escapes
            uri = uri.normalize();
            return uri.toURL();
        } catch (URISyntaxException use) {
            // attempt to escape spaces and retry
            String escaped = trimmed.replace(" ", "%20");
            URI uri = new URI(escaped);
            if (uri.getScheme() == null) {
                uri = new URI("http://" + escaped);
            }
            return uri.toURL();
        }
    }
}
