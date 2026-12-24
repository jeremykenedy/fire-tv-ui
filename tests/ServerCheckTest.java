package com.jeremykenedy.firetv.ui;

import com.sun.net.httpserver.HttpServer;
import java.net.InetSocketAddress;
import java.net.URI;
import java.util.Arrays;
import java.util.concurrent.atomic.AtomicInteger;

public final class ServerCheckTest {
    public static void main(String[] args) throws Exception {
        for (String address : Arrays.asList("https://example.org/ready", "http://192.168.0.9:8800",
                "http://172.16.0.1", "http://10.0.0.1/status"))
            if (ServerCheck.address(address) == null) throw new AssertionError(address);
        for (String address : Arrays.asList("http://example.org", "http://172.32.0.1", "http://010.0.0.1",
                "https://host:0", "https://host:65536", "https://name:password@example.org",
                "https://host?secret=abc", "https://host/#private", "file:///tmp/file"))
            if (ServerCheck.address(address) != null) throw new AssertionError(address);
        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        AtomicInteger requests = new AtomicInteger();
        server.createContext("/", exchange -> {
            requests.incrementAndGet();
            int code = Integer.parseInt(exchange.getRequestURI().getPath().substring(1));
            if (code == 302) exchange.getResponseHeaders().set("Location", "/200");
            exchange.sendResponseHeaders("HEAD".equals(exchange.getRequestMethod()) ? code : 400, -1);
            exchange.close();
        });
        server.start();
        try {
            int[] codes = {200, 204, 302, 401, 405, 503};
            String[] expected = {"Online", "Online", "Redirect", "Access restricted", "HEAD unsupported", "Server error"};
            for (int i = 0; i < codes.length; i++) {
                URI uri = URI.create("http://127.0.0.1:" + server.getAddress().getPort() + "/" + codes[i]);
                ServerCheck result = ServerCheck.run(uri);
                if (!expected[i].equals(result.status) || !result.detail.contains("HTTP " + codes[i]))
                    throw new AssertionError(result.status);
            }
            if (requests.get() != codes.length) throw new AssertionError("Followed a redirect");
        } finally {
            server.stop(0);
        }
    }
}
