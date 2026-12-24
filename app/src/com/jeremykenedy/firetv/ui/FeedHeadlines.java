package com.jeremykenedy.firetv.ui;

import java.io.StringReader;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.UUID;
import java.util.ArrayList;
import java.util.List;
import javax.xml.parsers.SAXParserFactory;
import org.json.JSONArray;
import org.json.JSONObject;
import org.json.JSONTokener;
import org.xml.sax.Attributes;
import org.xml.sax.InputSource;
import org.xml.sax.SAXException;
import org.xml.sax.helpers.DefaultHandler;

final class FeedHeadlines {
    static final int LIMIT = 131072;
    static final int COUNT = 20;

    static String host(String address) {
        try {
            URI uri = URI.create(address);
            if (address.length() <= 1024 && "https".equalsIgnoreCase(uri.getScheme()) && uri.getHost() != null
                    && uri.getRawUserInfo() == null && uri.getRawFragment() == null
                    && uri.getPort() != 0 && uri.getPort() <= 65535) return uri.getHost();
        } catch (IllegalArgumentException invalid) {
            return null;
        }
        return null;
    }

    static final class Story {
        final String title, url, key;

        Story(String title, String link) {
            this.title = title;
            url = link != null && host(link.trim()) != null ? link.trim() : "";
            String identity = url.isEmpty() ? "title:" + title : "link:" + url;
            key = UUID.nameUUIDFromBytes(identity.getBytes(StandardCharsets.UTF_8)).toString();
        }
    }

    static List<Story> parse(String source) throws Exception {
        if (source.length() > LIMIT) throw new IllegalArgumentException();
        String data = source.replaceFirst("^\ufeff", "").trim();
        final List<Story> titles = new ArrayList<>();
        if (data.startsWith("{")) {
            checkDepth(data);
            JSONTokener reader = new JSONTokener(data);
            JSONObject feed = new JSONObject(reader);
            if (reader.nextClean() != 0) throw new IllegalArgumentException();
            JSONArray entries = feed.getJSONArray("items");
            for (int i = 0; i < entries.length() && titles.size() < COUNT; i++) {
                JSONObject entry = entries.optJSONObject(i);
                if (entry != null && entry.opt("title") instanceof String)
                    add(titles, entry.getString("title"), entry.optString("url", ""));
            }
        } else {
            if (!data.startsWith("<") || data.contains("<!DOCTYPE") || data.contains("<!ENTITY"))
                throw new IllegalArgumentException();
            SAXParserFactory factory = SAXParserFactory.newInstance();
            factory.setNamespaceAware(true);
            factory.newSAXParser().parse(new InputSource(new StringReader(data)), new XmlTitles(titles));
        }
        if (titles.isEmpty()) throw new IllegalArgumentException();
        return titles;
    }

    private static void add(List<Story> titles, String value, String link) {
        String title = value.replaceAll("[\\p{Cc}\\p{Cf}\\s]+", " ").trim();
        int length = title.codePointCount(0, title.length());
        if (length > 160) title = title.substring(0, title.offsetByCodePoints(0, 157)) + "...";
        if (!title.isEmpty() && titles.size() < COUNT) titles.add(new Story(title, link));
    }

    // Android's JSON reader also accepts comments and single quotes. Reject those
    // outside strings so they cannot hide nesting from this limit.
    private static void checkDepth(String data) {
        int depth = 0;
        boolean string = false;
        for (int i = 0; i < data.length(); i++) {
            char c = data.charAt(i);
            if (string && c == '\\') { i++; continue; }
            if (c == '"') string = !string;
            else if (!string) {
                if (c == '[' || c == '{') depth++;
                if (c == ']' || c == '}') depth--;
                if (depth > 16 || depth < 0 || c == '/' || c == '\'' || c == '#') throw new IllegalArgumentException();
            }
        }
        if (depth != 0 || string) throw new IllegalArgumentException();
    }

    private static final class XmlTitles extends DefaultHandler {
        private final List<Story> titles;
        private int depth, entry;
        private boolean atom, channel;
        private StringBuilder text;
        private String title, link;

        XmlTitles(List<Story> titles) { this.titles = titles; }

        @Override public InputSource resolveEntity(String publicId, String systemId) throws SAXException {
            throw new SAXException("External references are not supported");
        }

        @Override public void startElement(String uri, String local, String name, Attributes attrs) throws SAXException {
            if (++depth > 16) throw new SAXException("Too many levels");
            if (depth == 1) {
                atom = "feed".equals(local);
                if (!atom && !"rss".equals(local)) throw new SAXException("Expected RSS or Atom");
            }
            if (depth == 2 && !atom) channel = "channel".equals(local);
            if ((atom && depth == 2 && "entry".equals(local)) || (channel && depth == 3 && "item".equals(local)))
                entry = depth;
            if (entry == 0 || depth != entry + 1 || titles.size() >= COUNT) return;
            if ("title".equals(local)) text = new StringBuilder();
            if ("link".equals(local)) {
                if (!atom && uri.isEmpty()) text = new StringBuilder();
                if (atom && link == null) {
                    String rel = attrs.getValue("rel");
                    if (rel == null || "alternate".equals(rel)) link = attrs.getValue("href");
                }
            }
        }

        @Override public void characters(char[] chars, int start, int length) {
            if (text != null) text.append(chars, start, length);
        }

        @Override public void endElement(String uri, String local, String name) {
            if (text != null && depth == entry + 1) {
                if ("title".equals(local)) title = text.toString();
                else link = text.toString();
                text = null;
            }
            if (depth == entry) {
                if (title != null) add(titles, title, link);
                title = link = null;
                entry = 0;
            }
            if (depth == 2) channel = false;
            depth--;
        }
    }
}
