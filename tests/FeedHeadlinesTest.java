package com.jeremykenedy.firetv.ui;

import java.util.Arrays;
import java.util.List;

public final class FeedHeadlinesTest {
    static void reject(String feed) {
        try {
            FeedHeadlines.parse(feed);
            throw new AssertionError("Unexpectedly accepted feed");
        } catch (Exception expected) {}
    }

    public static void main(String[] args) throws Exception {
        if (!"example.org".equals(FeedHeadlines.host("https://example.org/news?q=a")))
            throw new AssertionError("Public URL rejected");
        for (String url : Arrays.asList("http://example.org", "file:///tmp/a", "https://login@example.org",
                "https://example.org/#fragment", "https:///missing"))
            if (FeedHeadlines.host(url) != null) throw new AssertionError("Accepted " + url);
        String rss = "<rss><channel><title>Not an item</title><item><title>A &amp; B</title></item>"
                + "<item><title><![CDATA[Two\nlines]]></title></item></channel></rss>";
        if (!FeedHeadlines.parse(rss).equals(Arrays.asList("A & B", "Two lines"))) throw new AssertionError();
        String atom = "<feed xmlns=\"http://www.w3.org/2005/Atom\"><entry><title>New release</title></entry></feed>";
        if (!FeedHeadlines.parse(atom).equals(Arrays.asList("New release"))) throw new AssertionError();
        StringBuilder items = new StringBuilder("{\"items\":[{\"title\":\"<b>Text</b>\"}");
        for (int i = 0; i < 30; i++) items.append(",{\"title\":\"Next\"}");
        List<String> parsed = FeedHeadlines.parse(items.append("]}").toString());
        if (parsed.size() != 20 || !"<b>Text</b>".equals(parsed.get(0))) throw new AssertionError();
        reject("<!DOCTYPE rss>" + rss);
        reject("<rss><channel></channel></rss>");
        reject("{\"items\":[]}");
        reject("{\"items\":[{\"title\":\"ok\"}]} false");
        reject("{\"items\":[{\"title\":\"ok\"}],\"levels\":" + "[".repeat(20) + "]".repeat(20) + "}");
        reject(rss + " ".repeat(131072));
        System.out.println("RSS, Atom, JSON, URL validation and feed limits passed.");
    }
}
