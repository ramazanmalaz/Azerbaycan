package com.sites.step_def.Xml_Helpers;


import org.jsoup.Jsoup;
import org.jsoup.nodes.Document.OutputSettings;
import org.jsoup.nodes.Entities;

import javax.xml.stream.XMLInputFactory;
import javax.xml.stream.XMLStreamException;
import javax.xml.stream.XMLStreamReader;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Helper: verilen XML stringi temp dosyaya yaz, StAX ile test et,
 * gerekirse Jsoup ile temizle ve yeni temp dosyayı döndür.
 */
public class XmlFileHelper {

    public static Path writeStringToTempFile(String xmlBody) throws Exception {
        Path tmp = Files.createTempFile("xmlbody-", ".xml");
        tmp.toFile().deleteOnExit();
        Files.writeString(tmp, xmlBody, StandardCharsets.UTF_8);
        return tmp;
    }

    public static Path ensureStaxParsable(Path p) throws Exception {
        if (isStaxParsable(p)) return p;
        // fallback: Jsoup clean to XML/XHTML
        String text = Files.readString(p, StandardCharsets.UTF_8);
        org.jsoup.nodes.Document js = Jsoup.parse(text);
        OutputSettings out = js.outputSettings();
        out.syntax(OutputSettings.Syntax.xml);
        out.escapeMode(Entities.EscapeMode.xhtml);
        out.prettyPrint(false);
        String cleaned = js.outerHtml();

        Path clean = Files.createTempFile("xmlclean-", ".xml");
        clean.toFile().deleteOnExit();
        Files.writeString(clean, cleaned, StandardCharsets.UTF_8);

        if (!isStaxParsable(clean)) {
            // son çare: throw, çünkü temizlenmiş hali bile okunmuyor
            throw new IOException("XML not parseable even after Jsoup cleaning.");
        }
        return clean;
    }

    private static boolean isStaxParsable(Path p) {
        XMLInputFactory factory = XMLInputFactory.newInstance();
        try (InputStream in = Files.newInputStream(p)) {
            XMLStreamReader r = factory.createXMLStreamReader(in, "UTF-8");
            int count = 0;
            while (r.hasNext() && count++ < 10000) { r.next(); }
            r.close();
            return true;
        } catch (XMLStreamException | IOException ex) {
            return false;
        }
    }
}

