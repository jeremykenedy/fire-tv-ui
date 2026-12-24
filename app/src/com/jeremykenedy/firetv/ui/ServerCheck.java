package com.jeremykenedy.firetv.ui;

import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.SocketTimeoutException;
import java.net.UnknownHostException;
import javax.net.ssl.SSLException;

final class ServerCheck {
    final String status, detail;
    final long checked = System.currentTimeMillis();

    private ServerCheck(String status, String detail) {
        this.status = status;
        this.detail = detail;
    }

    static URI address(String value) {
        if (value == null || value.length() > 512) return null;
        try {
            URI uri = URI.create(value);
            String host = uri.getHost();
            if (host == null || uri.getRawUserInfo() != null || uri.getRawFragment() != null
                    || uri.getRawQuery() != null || uri.getPort() == 0 || uri.getPort() > 65535
                    || uri.getRawAuthority().endsWith(":")) return null;
            if ("https".equals(uri.getScheme())) return uri;
            if (!"http".equals(uri.getScheme()) || !host.matches("[0-9]+(\\.[0-9]+){3}")) return null;
            String[] parts = host.split("\\.");
            for (String part : parts) if (part.length() > 1 && part.startsWith("0")) return null;
            int first = Integer.parseInt(parts[0]), second = Integer.parseInt(parts[1]);
            if (first == 10 || first == 192 && second == 168 || first == 172 && second >= 16 && second <= 31)
                return uri;
        } catch (IllegalArgumentException invalid) {
            return null;
        }
        return null;
    }

    static ServerCheck run(URI uri) {
        HttpURLConnection connection = null;
        try {
            long start = System.nanoTime();
            connection = (HttpURLConnection) uri.toURL().openConnection();
            connection.setConnectTimeout(4000);
            connection.setReadTimeout(5000);
            connection.setRequestMethod("HEAD");
            connection.setInstanceFollowRedirects(false);
            connection.setUseCaches(false);
            int code = connection.getResponseCode();
            String result;
            if (code < 100) return new ServerCheck("No response", "Invalid HTTP response");
            if (code >= 500) result = "Server error";
            else if (code == 401 || code == 403) result = "Access restricted";
            else if (code == 405) result = "HEAD unsupported";
            else if (code >= 400) result = "Request failed";
            else if (code >= 300) result = "Redirect";
            else result = "Online";
            return new ServerCheck(result, "HTTP " + code + "   " + (System.nanoTime() - start) / 1000000L + " ms");
        } catch (SSLException invalid) {
            return new ServerCheck("HTTPS failed", "Check the server certificate and TV clock");
        } catch (UnknownHostException unknown) {
            return new ServerCheck("Host not found", "Check the address and network");
        } catch (SocketTimeoutException timeout) {
            return new ServerCheck("Timed out", "No reply in time");
        } catch (IOException | RuntimeException unavailable) {
            return new ServerCheck("Unreachable", "Check the connection and port");
        } finally {
            if (connection != null) connection.disconnect();
        }
    }
}
