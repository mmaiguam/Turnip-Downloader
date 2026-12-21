package io.github.turnipdownloader;

import android.content.ContentUris;
import android.content.Context;
import android.database.Cursor;
import android.net.Uri;
import android.os.Environment;
import android.provider.MediaStore;

import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

/** Lists, inspects (meta.json), and deletes downloaded driver zips in Download/TurnipDownloader/. */
final class SavedDrivers {
    private SavedDrivers() {}

    static final class Item {
        final Uri uri;
        final String name;
        final long size;
        final long dateModifiedSec;

        Item(Uri uri, String name, long size, long dateModifiedSec) {
            this.uri = uri;
            this.name = name;
            this.size = size;
            this.dateModifiedSec = dateModifiedSec;
        }
    }

    static final class MetaInfo {
        final boolean valid;
        final String libraryName;
        final String driverVersion;
        final String author;
        final String sha256;

        MetaInfo(boolean valid, String libraryName, String driverVersion, String author, String sha256) {
            this.valid = valid;
            this.libraryName = libraryName;
            this.driverVersion = driverVersion;
            this.author = author;
            this.sha256 = sha256;
        }
    }

    static List<Item> list(Context c) {
        List<Item> out = new ArrayList<>();
        String folder = Environment.DIRECTORY_DOWNLOADS + "/TurnipDownloader";
        String[] proj = {
            MediaStore.Downloads._ID,
            MediaStore.MediaColumns.DISPLAY_NAME,
            MediaStore.MediaColumns.SIZE,
            MediaStore.MediaColumns.DATE_MODIFIED
        };
        try (Cursor cur = c.getContentResolver().query(
                MediaStore.Downloads.EXTERNAL_CONTENT_URI,
                proj,
                MediaStore.MediaColumns.RELATIVE_PATH + " LIKE ?",
                new String[] {folder + "%"},
                MediaStore.MediaColumns.DATE_MODIFIED + " DESC")) {
            if (cur == null) return out;
            while (cur.moveToNext()) {
                long id = cur.getLong(0);
                String name = cur.getString(1);
                if (name == null || !name.toLowerCase(Locale.ROOT).endsWith(".zip")) continue;
                long size = cur.getLong(2);
                long mod = cur.getLong(3);
                Uri uri = ContentUris.withAppendedId(MediaStore.Downloads.EXTERNAL_CONTENT_URI, id);
                out.add(new Item(uri, name, size, mod));
            }
        } catch (RuntimeException ignored) {
            // Return whatever could be read safely.
        }
        return out;
    }

    static MetaInfo inspectMeta(Context c, Uri uri) {
        String sha = sha256Hex(c, uri);
        try (InputStream is = c.getContentResolver().openInputStream(uri)) {
            if (is == null) return new MetaInfo(false, "", "", "", sha);
            try (ZipInputStream z = new ZipInputStream(is)) {
                ZipEntry e;
                byte[] buf = new byte[8192];
                while ((e = z.getNextEntry()) != null) {
                    if (e.isDirectory()) continue;
                    String base = new File(e.getName().replace('\\', '/')).getName();
                    if ("meta.json".equals(base)) {
                        ByteArrayOutputStream o = new ByteArrayOutputStream();
                        int k;
                        while ((k = z.read(buf)) > 0) {
                            if (o.size() + k > ZipCheck.MAX_META) {
                                return new MetaInfo(false, "", "", "", sha);
                            }
                            o.write(buf, 0, k);
                        }
                        JSONObject j = new JSONObject(new String(o.toByteArray(), StandardCharsets.UTF_8));
                        String lib = j.optString("libraryName", "");
                        String ver = j.optString("driverVersion", "");
                        String author = j.optString("author", "");
                        return new MetaInfo(!lib.isEmpty(), lib, ver, author, sha);
                    }
                }
            }
        } catch (Exception ignored) {
            return new MetaInfo(false, "", "", "", sha);
        }
        return new MetaInfo(false, "", "", "", sha);
    }

    /** Lowercase hex SHA-256 of the whole zip file, or "" when it cannot be read. Runs off the UI thread. */
    static String sha256Hex(Context c, Uri uri) {
        try (InputStream is = c.getContentResolver().openInputStream(uri)) {
            if (is == null) return "";
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] buf = new byte[8192];
            int k;
            while ((k = is.read(buf)) > 0) md.update(buf, 0, k);
            StringBuilder sb = new StringBuilder(64);
            for (byte b : md.digest()) sb.append(String.format(Locale.US, "%02x", b));
            return sb.toString();
        } catch (Exception e) {
            return "";
        }
    }

    static boolean delete(Context c, Uri uri) {
        try {
            return c.getContentResolver().delete(uri, null, null) > 0;
        } catch (RuntimeException e) {
            return false;
        }
    }

    static String formatDate(long epochSeconds) {
        if (epochSeconds <= 0) return "";
        return new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
                .format(new Date(epochSeconds * 1000L));
    }
}