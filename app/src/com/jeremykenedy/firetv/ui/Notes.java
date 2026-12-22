package com.jeremykenedy.firetv.ui;

import android.content.Context;
import android.util.AtomicFile;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

final class Notes {
    static final int LIMIT = 100;
    final JSONArray entries;
    private final AtomicFile file;

    Notes(Context context) throws IOException, JSONException {
        file = new AtomicFile(new File(context.getNoBackupFilesDir(), "notes.json"));
        entries = file.getBaseFile().exists()
                ? new JSONArray(new String(file.readFully(), StandardCharsets.UTF_8)) : new JSONArray();
    }

    int remaining() throws JSONException {
        int count = 0;
        for (int i = 0; i < entries.length(); i++) {
            JSONObject entry = entries.getJSONObject(i);
            if (entry.has("done") && !entry.getBoolean("done")) count++;
        }
        return count;
    }

    void save() throws IOException {
        FileOutputStream stream = file.startWrite();
        try {
            stream.write(entries.toString().getBytes(StandardCharsets.UTF_8));
            file.finishWrite(stream);
        } catch (IOException failure) {
            file.failWrite(stream);
            throw failure;
        }
    }
}
