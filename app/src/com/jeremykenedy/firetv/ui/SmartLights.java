package com.jeremykenedy.firetv.ui;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import javax.net.ssl.HttpsURLConnection;
import org.json.JSONArray;
import org.json.JSONObject;

final class SmartLights {
    static final class Problem extends Exception {
        Problem(String message) { super(message); }
    }

    static final int LIMIT = 8;
    final URI server;
    final List<String> favorites = new ArrayList<>();
    private final String token;

    SmartLights(URI server, String token) {
        if (server == null || !token.matches("[A-Za-z0-9._~-]{1,4096}")) throw new IllegalArgumentException();
        this.server = server;
        this.token = token;
    }

    static SmartLights load(EncryptedFile file) throws Exception {
        String saved = file.read();
        if (saved == null) return null;
        JSONObject config = new JSONObject(saved);
        SmartLights lights = new SmartLights(LightAddress.server(config.getString("server")), config.getString("token"));
        JSONArray ids = config.getJSONArray("lights");
        for (int i = 0; i < ids.length(); i++) {
            String entity = ids.getString(i);
            if (!LightAddress.valid(entity) || lights.favorites.size() >= LIMIT) throw new IllegalArgumentException();
            lights.favorites.add(entity);
        }
        return lights;
    }

    void save(EncryptedFile file) throws Exception {
        file.write(new JSONObject().put("server", server.toString()).put("token", token)
                .put("lights", new JSONArray(favorites)).toString());
    }

    boolean state(String entity) throws Exception {
        if (!LightAddress.valid(entity)) throw new IllegalArgumentException();
        JSONObject result = new JSONObject(request("states/" + entity, null));
        if (!entity.equals(result.getString("entity_id"))) throw new Problem("Unexpected light ID.");
        String value = result.getString("state");
        if (!"on".equals(value) && !"off".equals(value))
            throw new Problem("No on or off state available. Check the light in Home Assistant.");
        return "on".equals(value);
    }

    boolean set(String entity, boolean on) throws Exception {
        if (!favorites.contains(entity) || !LightAddress.valid(entity)) throw new IllegalArgumentException();
        request(on ? "services/light/turn_on" : "services/light/turn_off",
                new JSONObject().put("entity_id", entity).toString());
        return state(entity);
    }

    private String request(String path, String body) throws Exception {
        HttpsURLConnection connection = (HttpsURLConnection) server.resolve("api/" + path).toURL().openConnection();
        try {
            connection.setInstanceFollowRedirects(false);
            connection.setConnectTimeout(5000);
            connection.setReadTimeout(6000);
            connection.setUseCaches(false);
            connection.setRequestProperty("Authorization", "Bearer " + token);
            connection.setRequestProperty("Accept", "application/json");
            if (body != null) {
                connection.setRequestMethod("POST");
                connection.setDoOutput(true);
                connection.setRequestProperty("Content-Type", "application/json");
                byte[] data = body.getBytes(StandardCharsets.UTF_8);
                connection.setFixedLengthStreamingMode(data.length);
                try (OutputStream out = connection.getOutputStream()) { out.write(data); }
            }
            int code = connection.getResponseCode();
            if (code == 401 || code == 403) throw new Problem("Access denied. Check the account and token.");
            if (code == 404) throw new Problem("Light or API unavailable. Check the server and light ID.");
            if (code != 200) throw new Problem("Home Assistant returned HTTP " + code + ".");
            if (body != null) return "";
            try (InputStream in = connection.getInputStream()) {
                ByteArrayOutputStream response = new ByteArrayOutputStream();
                byte[] buffer = new byte[4096];
                for (int n; (n = in.read(buffer)) != -1;) {
                    if (response.size() + n > 65536) throw new Problem("Light response too large.");
                    response.write(buffer, 0, n);
                }
                return response.toString("UTF-8");
            }
        } finally {
            connection.disconnect();
        }
    }
}
