package com.jeremykenedy.firetv.ui;

import com.jeremykenedy.firetv.ui.FeedHeadlines.Story;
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
        List<Story> stories = FeedHeadlines.parse(rss);
        if (stories.size() != 2 || !"A & B".equals(stories.get(0).title)
                || !"Two lines".equals(stories.get(1).title)) throw new AssertionError();
        String linked = rss.replace("</title></item>", "</title><link>https://example.org/story</link></item>");
        stories = FeedHeadlines.parse(linked.replaceFirst("<link>.*?</link>", ""));
        if (!stories.get(0).url.isEmpty() || !"https://example.org/story".equals(stories.get(1).url))
            throw new AssertionError("RSS link attached to the wrong item");
        String atom = "<feed xmlns=\"http://www.w3.org/2005/Atom\"><entry><title>New release</title></entry></feed>";
        Story release = FeedHeadlines.parse(atom.replace("<title>", "<link rel='self' href='https://example.org/feed'/>"
                + "<link href='https://example.org/release' rel='alternate'/><title>")).get(0);
        if (!"New release".equals(release.title) || !"https://example.org/release".equals(release.url))
            throw new AssertionError("Atom alternate link lost");
        for (String link : Arrays.asList("intent://example.org", "javascript:run()", "https://login@example.org",
                "file:///tmp/story", "http://example.org", "/relative")) {
            Story item = FeedHeadlines.parse(atom.replace("<title>", "<link href='" + link + "'/><title>")).get(0);
            if (!item.url.isEmpty()) throw new AssertionError("Unsafe link offered");
        }
        List<Story> news = FeedHeadlines.parse("{\"items\":[{\"title\":\"Same\",\"url\":\"https://example.org/a\"},"
                + "{\"title\":\"Same\",\"url\":\"https://example.org/b\"}]}");
        if (news.get(0).key.equals(news.get(1).key)
                || !news.get(0).key.equals(new Story("Updated", "https://example.org/a").key))
            throw new AssertionError("A hidden story must follow its link, independent of the title");
        StringBuilder items = new StringBuilder("{\"items\":[{\"title\":\"<b>Text</b>\"}");
        for (int i = 0; i < 30; i++) items.append(",{\"title\":\"Next\"}");
        List<Story> parsed = FeedHeadlines.parse(items.append("]}").toString());
        if (parsed.size() != 20 || !"<b>Text</b>".equals(parsed.get(0).title)) throw new AssertionError();
        reject("<!DOCTYPE rss>" + rss);
        reject("<rss><channel></channel></rss>");
        reject("{\"items\":[]}");
        reject("{\"items\":[{\"title\":\"ok\"}]} false");
        reject("{\"items\":[{\"title\":\"ok\"}],\"levels\":" + "[".repeat(20) + "]".repeat(20) + "}");
        reject(rss + " ".repeat(131072));
        System.out.println("RSS, Atom, JSON, URL validation and feed limits passed.");
    }
}
