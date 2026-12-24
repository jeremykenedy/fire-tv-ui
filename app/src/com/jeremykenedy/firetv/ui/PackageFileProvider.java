package com.jeremykenedy.firetv.ui;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.content.Context;
import android.content.pm.PackageManager;
import android.util.Log;
import android.database.Cursor;
import android.database.MatrixCursor;
import android.net.Uri;
import android.os.ParcelFileDescriptor;
import android.provider.OpenableColumns;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;

/** Read-only grants for verified APKs in this app's private cache. */
public final class PackageFileProvider extends ContentProvider {
    @Override
    public boolean onCreate() {
        return true;
    }

    static void afterUpdate(Context context) {
        // Replacing the launcher ends its process before it can receive the installer result.
        try {
            long installed = context.getPackageManager().getPackageInfo(context.getPackageName(), 0).lastUpdateTime;
            long bytes = removeOldInstallers(context.getCacheDir(), installed);
            if (bytes > 0) Log.i("FireTvUpdates", "Released " + bytes + " bytes from old installers");
        } catch (PackageManager.NameNotFoundException | SecurityException unavailable) {
            Log.w("FireTvUpdates", "Could not check old installers");
        }
    }

    static long removeOldInstallers(File cache, long installed) {
        File[] files = cache.listFiles();
        if (files == null) return 0;
        long removed = 0;
        for (File file : files) {
            if (!installerName(file.getName()) || !file.isFile()) continue;
            long modified = file.lastModified();
            if (modified <= 0 || modified >= installed) continue;
            long bytes = file.length();
            if (file.delete()) removed += bytes;
        }
        return removed;
    }

    private static boolean installerName(String name) {
        return name != null && name.matches("screensaver-[0-9A-Za-z_-]+\\.apk");
    }

    private File file(Uri uri) throws FileNotFoundException {
        String name = uri.getLastPathSegment();
        if (uri.getPathSegments().size() != 1 || !installerName(name)) {
            throw new FileNotFoundException("Unknown installer file.");
        }
        try {
            File file = new File(getContext().getCacheDir(), name).getCanonicalFile();
            if (!file.getParentFile().equals(getContext().getCacheDir().getCanonicalFile()) || !file.isFile()) {
                throw new FileNotFoundException("Installer file is unavailable.");
            }
            return file;
        } catch (IOException failed) {
            throw new FileNotFoundException(failed.getMessage());
        }
    }

    @Override
    public ParcelFileDescriptor openFile(Uri uri, String mode) throws FileNotFoundException {
        if (!"r".equals(mode)) {
            throw new FileNotFoundException("Installer files are read-only.");
        }
        return ParcelFileDescriptor.open(file(uri), ParcelFileDescriptor.MODE_READ_ONLY);
    }

    @Override
    public String getType(Uri uri) {
        return "application/vnd.android.package-archive";
    }

    @Override
    public Cursor query(Uri uri, String[] projection, String selection, String[] args, String sort) {
        try {
            File file = file(uri);
            MatrixCursor cursor = new MatrixCursor(new String[] {OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE});
            cursor.addRow(new Object[] {file.getName(), file.length()});
            return cursor;
        } catch (FileNotFoundException failed) {
            return null;
        }
    }

    @Override
    public Uri insert(Uri uri, ContentValues values) {
        throw new UnsupportedOperationException("Read-only installer files.");
    }

    @Override
    public int delete(Uri uri, String selection, String[] args) {
        throw new UnsupportedOperationException("Read-only installer files.");
    }

    @Override
    public int update(Uri uri, ContentValues values, String selection, String[] args) {
        throw new UnsupportedOperationException("Read-only installer files.");
    }
}
