package com.sites.step_def;

import javax.xml.stream.XMLInputFactory;
import javax.xml.stream.XMLStreamConstants;
import javax.xml.stream.XMLStreamReader;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

/**
 * Daha akıllı ürün tag tespitçisi.
 * - Her element için: toplam tekrar sayısı, benzersiz child element isimleri, toplam child element sayısı toplanır.
 * - Daha sonra uygun olan (hem tekrar eden hem child çeşitliliği olan) element seçilir.
 */
public class ProductTagDetector {

    private static class Stat {
        int count = 0;
        Set<String> distinctChildren = new HashSet<>();
        int totalChildElements = 0;
    }

    public static String detectProductTag(Path xmlFile) throws Exception {
        Map<String, Stat> stats = new HashMap<>();
        Deque<String> stack = new ArrayDeque<>();

        XMLInputFactory factory = XMLInputFactory.newInstance();
        try (InputStream in = Files.newInputStream(xmlFile)) {
            XMLStreamReader r = factory.createXMLStreamReader(in, "UTF-8");

            while (r.hasNext()) {
                int ev = r.next();
                if (ev == XMLStreamConstants.START_ELEMENT) {
                    String local = r.getLocalName();
                    // ensure stat exists
                    stats.computeIfAbsent(local, k -> new Stat()).count++;
                    // push
                    stack.push(local);
                    // if there is a parent, register child for parent
                    if (stack.size() >= 2) {
                        Iterator<String> it = stack.iterator();
                        String child = it.next(); // current
                        String parent = it.next(); // parent
                        Stat parentStat = stats.computeIfAbsent(parent, k -> new Stat());
                        parentStat.distinctChildren.add(child);
                        parentStat.totalChildElements++;
                    }
                } else if (ev == XMLStreamConstants.END_ELEMENT) {
                    if (!stack.isEmpty()) stack.pop();
                }
            }
            r.close();
        }

        // Rank candidates
        String best = null;
        double bestScore = -1.0;

        for (Map.Entry<String, Stat> e : stats.entrySet()) {
            String name = e.getKey();
            Stat s = e.getValue();

            int count = s.count;
            int distinct = s.distinctChildren.size();
            int totalChildren = s.totalChildElements;

            // require some minimal structure: at least 2 distinct children and repeated some times
            if (distinct < 2 || count < 3) continue;

            // score calculation: favor many repeats and many distinct children and overall child count
            double score = count * (1.0 + Math.log(1 + distinct)) * (1.0 + (double) totalChildren / (1.0 + count));

            if (score > bestScore) {
                bestScore = score;
                best = name;
            }
        }

        // If nothing matched above, try weaker fallback: choose element with distinct>=1 and highest count
        if (best == null) {
            for (Map.Entry<String, Stat> e : stats.entrySet()) {
                String name = e.getKey();
                Stat s = e.getValue();
                if (s.distinctChildren.size() >= 1 && s.count >= 5) {
                    double score = s.count * (1.0 + s.distinctChildren.size());
                    if (score > bestScore) {
                        bestScore = score;
                        best = name;
                    }
                }
            }
        }

        return best;
    }
}
