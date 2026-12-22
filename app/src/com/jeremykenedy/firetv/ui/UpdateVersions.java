package com.jeremykenedy.firetv.ui;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.math.BigInteger;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Locale;

/** Compares plain published numeric versions without guessing mirror tag meanings. */
final class UpdateVersions {
    private UpdateVersions() {
    }

    static boolean matchesInstalledApk(File apk, long size, String checksum) throws InterruptedException {
        if (size <= 0 || apk.length() != size) return false;
        try (FileInputStream input = new FileInputStream(apk)) {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] buffer = new byte[65536];
            int count;
            while ((count = input.read(buffer)) != -1) {
                if (Thread.currentThread().isInterrupted()) throw new InterruptedException("Check cancelled.");
                digest.update(buffer, 0, count);
            }
            return String.format(Locale.ROOT, "%064x", new BigInteger(1, digest.digest())).equals(checksum);
        } catch (IOException | NoSuchAlgorithmException unavailable) {
            return false;
        }
    }

    static boolean cacheFresh(long checkedAt, long now) {
        return checkedAt > 0 && checkedAt <= now && now - checkedAt < 6 * 60 * 60 * 1000L;
    }

    static Integer compare(String repositoryTag, String installedName, Long verifiedApkCode,
            long installedCode) {
        if (verifiedApkCode == null) return compare(repositoryTag, installedName);
        if (verifiedApkCode <= 0 || installedCode < 0) return null;
        return Long.compare(verifiedApkCode, installedCode);
    }

    static Integer compare(String published, String installed) {
        String first = numeric(published);
        String second = numeric(installed);
        if (first == null || second == null) {
            return null;
        }
        String[] left = first.split("\\.");
        String[] right = second.split("\\.");
        for (int i = 0; i < Math.max(left.length, right.length); i++) {
            BigInteger a = new BigInteger(i < left.length ? left[i] : "0");
            BigInteger b = new BigInteger(i < right.length ? right[i] : "0");
            int order = a.compareTo(b);
            if (order != 0) {
                return order;
            }
        }
        return 0;
    }

    static boolean needsApkVersion(String tag) {
        return numeric(tag) == null;
    }

    private static String numeric(String value) {
        if (value == null || value.length() > 64 || !value.matches("v?[0-9]+(\\.[0-9]+){0,3}")) {
            return null;
        }
        return value.startsWith("v") ? value.substring(1) : value;
    }
}
