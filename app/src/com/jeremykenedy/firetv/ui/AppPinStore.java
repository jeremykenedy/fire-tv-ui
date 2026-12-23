package com.jeremykenedy.firetv.ui;

import android.content.Context;
import android.util.AtomicFile;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Arrays;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

final class AppPinStore {
    private final AtomicFile file;

    AppPinStore(Context context, String app) {
        file = new AtomicFile(new File(context.getNoBackupFilesDir(), "app-pin-" + app + ".bin"));
    }

    boolean locked() {
        return file.getBaseFile().exists() || new File(file.getBaseFile() + ".bak").exists();
    }

    boolean accepts(char[] digits) throws Exception {
        byte[] record = file.readFully();
        if (record.length != 48) throw new IOException();
        return MessageDigest.isEqual(Arrays.copyOfRange(record, 16, 48),
                derive(digits, Arrays.copyOf(record, 16)));
    }

    void save(char[] digits) throws Exception {
        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);
        byte[] hash = derive(digits, salt);
        FileOutputStream output = file.startWrite();
        try {
            output.write(salt);
            output.write(hash);
            output.getFD().sync();
            file.finishWrite(output);
        } catch (IOException error) {
            file.failWrite(output);
            throw error;
        }
        if (!accepts(digits)) throw new IOException();
    }

    void remove() throws IOException {
        file.delete();
        if (locked()) throw new IOException();
    }

    private static byte[] derive(char[] digits, byte[] salt) throws Exception {
        PBEKeySpec spec = new PBEKeySpec(digits, salt, 600000, 256);
        try {
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
        } finally {
            spec.clearPassword();
        }
    }
}
