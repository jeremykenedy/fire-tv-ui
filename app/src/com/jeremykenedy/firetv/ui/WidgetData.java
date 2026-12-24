package com.jeremykenedy.firetv.ui;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

final class WidgetData {
    static String get(String url) throws Exception {
        return get(url, 262144);
    }

    static String get(String url, int maxBytes) throws Exception {
        return get(url, maxBytes, 0);
    }

    static String get(String url, int maxBytes, int maxMillis) throws Exception {
        return get(url, maxBytes, maxMillis, "Fire-TV-UI (github.com/jeremykenedy/fire-tv-ui)");
    }

    static String get(String url, int maxBytes, int maxMillis, String userAgent) throws Exception {
        long start = System.nanoTime();
        HttpURLConnection connection = (HttpURLConnection) new URL(url).openConnection();
        connection.setConnectTimeout(7000);
        connection.setReadTimeout(10000);
        connection.setInstanceFollowRedirects(false);
        connection.setUseCaches(false);
        connection.setRequestProperty("User-Agent", userAgent);
        try {
            if (connection.getResponseCode() != 200) throw new IOException("Data service unavailable");
            try (InputStream input = connection.getInputStream()) {
                ByteArrayOutputStream output = new ByteArrayOutputStream();
                byte[] buffer = new byte[4096];
                int count;
                while ((count = input.read(buffer)) != -1) {
                    if (maxMillis > 0 && System.nanoTime() - start > maxMillis * 1000000L)
                        throw new IOException("Download timed out");
                    if (output.size() + count > maxBytes) throw new IOException("Response too large");
                    output.write(buffer, 0, count);
                }
                return new String(output.toByteArray(), StandardCharsets.UTF_8);
            }
        } finally {
            connection.disconnect();
        }
    }
}
