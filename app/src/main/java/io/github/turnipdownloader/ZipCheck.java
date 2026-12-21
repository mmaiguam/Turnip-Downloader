// Ported from Peanuts Native (GPL-3.0-or-later, see NOTICE.md): the checks DriverZip applies when
// unpacking a driver zip, used here read-only, before a download is published to Download/.
package io.github.turnipdownloader;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.Set;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

/** Is this file a driver package? A zip holding a flat meta.json whose "libraryName" names a file in the zip. */
final class ZipCheck {
    private ZipCheck() {}

    static final int MAX_FILES = 256, MAX_META = 64 * 1024;

    /** The library meta.json names, once the zip is known to hold it. Throws with the reason when it is not a driver package. */
    static String check(File zip) throws IOException {
        Set<String> names = new HashSet<>();
        byte[] meta = null;
        try (ZipInputStream z = new ZipInputStream(new FileInputStream(zip))) {
            ZipEntry e;
            byte[] b = new byte[1 << 16];
            int files = 0;
            while ((e = z.getNextEntry()) != null) {
                if (e.isDirectory()) continue;
                String n = new File(e.getName().replace('\\', '/')).getName();   // driver zips are flat; a folder in the zip is dropped
                if (n.isEmpty() || n.startsWith(".")) continue;
                if (++files > MAX_FILES) throw new IOException("more than " + MAX_FILES + " files: not a driver zip");
                names.add(n);
                if (n.equals("meta.json")) {
                    ByteArrayOutputStream o = new ByteArrayOutputStream();
                    int k;
                    while ((k = z.read(b)) > 0) {
                        if (o.size() + k > MAX_META) throw new IOException("meta.json is larger than 64 KB: not a driver package");
                        o.write(b, 0, k);
                    }
                    meta = o.toByteArray();
                } else {
                    // Drain the entry without keeping it: reading to the end of an entry is how ZipInputStream reaches the next one.
                    while (z.read(b) > 0) { /* sizes were already capped while downloading */ }
                }
            }
        } catch (RuntimeException e) {   // the zip reader's IllegalArgumentException ("MALFORMED" names), a damaged zip's other surprises
            throw new IOException("the zip cannot be read (damaged, or a file name in it is not UTF-8): " + (e.getMessage() != null ? e.getMessage() : e.getClass().getSimpleName()), e);
        }
        if (meta == null) throw new IOException("no meta.json in the zip: not a driver package");
        String lib;
        try {
            lib = new JSONObject(new String(meta, StandardCharsets.UTF_8)).optString("libraryName", "");
        } catch (JSONException e) {
            throw new IOException("meta.json cannot be read: not a driver package", e);
        }
        if (lib.isEmpty() || lib.contains("/") || lib.contains("\\"))
            throw new IOException("meta.json names " + (lib.isEmpty() ? "no library" : lib + ", which is not a file name"));
        if (!names.contains(lib)) throw new IOException("meta.json names " + lib + ", which is not in the zip");
        return lib;
    }

    /** Same check from a stream (tests). */
    static String check(InputStream in) throws IOException {
        File tmp = File.createTempFile("zipcheck-", ".zip");
        try {
            try (java.io.OutputStream out = new java.io.FileOutputStream(tmp)) {
                byte[] b = new byte[8192];
                int k;
                while ((k = in.read(b)) > 0) out.write(b, 0, k);
            }
            return check(tmp);
        } finally {
            tmp.delete();
        }
    }
}
