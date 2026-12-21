// Ported from Peanuts Native (GPL-3.0-or-later, see NOTICE.md): the download half of
// DriverActivity.download()/DriverFetch.fetch(), ending at Download/ instead of an install.
package io.github.turnipdownloader;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.net.Uri;
import android.os.Environment;
import android.provider.MediaStore;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

import javax.net.ssl.HttpsURLConnection;

/** Downloads one driver zip, checks it is a driver package and publishes it to Download/TurnipDownloader/. */
final class Downloader {
    private Downloader() {}

    static final long MAX_ZIP = 512L << 20;   // as upstream's DriverFetch: no driver package is larger
    static final String FOLDER = Environment.DIRECTORY_DOWNLOADS + "/TurnipDownloader";

    interface Progress { void onProgress(long done, long total); }

    /** The download, the check and the publishing, on this thread. Returns the name it was saved as in Download/TurnipDownloader/. */
    static String download(Context c, GitHubReleases.Asset asset, Progress progress) throws IOException {
        if (asset.size > MAX_ZIP) throw new IOException("the file is larger than 512 MB, so it is no driver package");
        File tmp = File.createTempFile("driver-", ".zip", c.getCacheDir());
        try {
            HttpsURLConnection conn = GitHubReleases.open(asset.url, "application/octet-stream");
            long total = asset.size > 0 ? asset.size : conn.getContentLengthLong();
            try (InputStream in = conn.getInputStream(); OutputStream out = new FileOutputStream(tmp)) {
                byte[] b = new byte[1 << 16];
                long done = 0;
                int k;
                while ((k = in.read(b)) > 0) {
                    if ((done += k) > MAX_ZIP) throw new IOException("the download is larger than 512 MB, so it is no driver package");
                    out.write(b, 0, k);
                    if (progress != null) progress.onProgress(done, total);
                }
            } finally { conn.disconnect(); }
            ZipCheck.check(tmp);   // a driver package (meta.json naming a library in the zip), or the reason it is not
            return publish(c, tmp, displayName(asset.name));
        } finally {
            tmp.delete();
        }
    }

    /** A file name for Download/: the asset's own name, one file, no folders. */
    static String displayName(String assetName) {
        String n = new File(assetName.replace('\\', '/')).getName();
        n = n.replaceAll("[\\p{Cntrl}:*?\"<>|]", "_").trim();
        return n.isEmpty() || n.equals(".") || n.equals("..") ? "driver.zip" : n;
    }

    /** Copies the checked zip into Download/TurnipDownloader/ under a name not already taken there. */
    private static String publish(Context c, File zip, String name) throws IOException {
        String unique = uniqueName(c, name);
        ContentValues v = new ContentValues();
        v.put(MediaStore.MediaColumns.DISPLAY_NAME, unique);
        v.put(MediaStore.MediaColumns.MIME_TYPE, "application/zip");
        v.put(MediaStore.MediaColumns.RELATIVE_PATH, FOLDER);
        v.put(MediaStore.MediaColumns.IS_PENDING, 1);
        Uri uri = c.getContentResolver().insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, v);
        if (uri == null) throw new IOException("cannot create the file in Download/TurnipDownloader/");
        try {
            try (OutputStream out = c.getContentResolver().openOutputStream(uri);
                 InputStream in = new FileInputStream(zip)) {
                if (out == null) throw new IOException("cannot open the file in Download/TurnipDownloader/");
                byte[] b = new byte[1 << 16];
                int k;
                while ((k = in.read(b)) > 0) out.write(b, 0, k);
            }
            ContentValues done = new ContentValues();
            done.put(MediaStore.MediaColumns.IS_PENDING, 0);
            c.getContentResolver().update(uri, done, null, null);
            return unique;
        } catch (IOException | RuntimeException e) {
            try { c.getContentResolver().delete(uri, null, null); } catch (RuntimeException ignored) { /* best effort */ }
            throw e instanceof IOException ? (IOException) e : new IOException(e.getMessage(), e);
        }
    }

    /** The first free name in Download/TurnipDownloader/: "x.zip", then "x (1).zip", "x (2).zip", … */
    private static String uniqueName(Context c, String name) {
        Set<String> taken = new HashSet<>();
        try (Cursor cur = c.getContentResolver().query(MediaStore.Downloads.EXTERNAL_CONTENT_URI,
                new String[] {MediaStore.MediaColumns.DISPLAY_NAME},
                MediaStore.MediaColumns.RELATIVE_PATH + "=?", new String[] {FOLDER}, null)) {
            if (cur != null) while (cur.moveToNext()) taken.add(cur.getString(0).toLowerCase(Locale.ROOT));
        } catch (RuntimeException e) {
            return name;   // the listing failed; MediaStore will still keep the file apart
        }
        if (!taken.contains(name.toLowerCase(Locale.ROOT))) return name;
        String base = name, ext = "";
        int dot = name.lastIndexOf('.');
        if (dot > 0) { base = name.substring(0, dot); ext = name.substring(dot); }
        for (int i = 1; ; i++) {
            String candidate = base + " (" + i + ")" + ext;
            if (!taken.contains(candidate.toLowerCase(Locale.ROOT))) return candidate;
        }
    }
}
