// Adapted from Peanuts Native's DriverZip checks (GPL-3.0-or-later, see NOTICE.md), for the read-only ZipCheck.
package io.github.turnipdownloader;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;

import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

public final class ZipCheckTest {

    private static byte[] zip(String... nameThenBody) throws IOException {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        try (ZipOutputStream z = new ZipOutputStream(o)) {
            for (int i = 0; i < nameThenBody.length; i += 2) {
                z.putNextEntry(new ZipEntry(nameThenBody[i]));
                z.write(nameThenBody[i + 1].getBytes(StandardCharsets.UTF_8));
                z.closeEntry();
            }
        }
        return o.toByteArray();
    }

    private static String meta(String library) {
        return "{\"name\":\"Test Turnip\",\"driverVersion\":\"1.0\",\"libraryName\":\"" + library + "\"}";
    }

    @Test public void aDriverPackagePasses() throws IOException {
        byte[] z = zip("meta.json", meta("vulkan.ad0.so"), "vulkan.ad0.so", "ELF…", "libextra.so", "…");
        assertEquals("vulkan.ad0.so", ZipCheck.check(new java.io.ByteArrayInputStream(z)));
    }

    @Test public void noMetaJsonFails() {
        byte[] z = null;
        try { z = zip("readme.txt", "hello"); } catch (IOException e) { throw new AssertionError(e); }
        final byte[] zip = z;
        IOException e = assertThrows(IOException.class, () -> ZipCheck.check(new java.io.ByteArrayInputStream(zip)));
        assertEquals("no meta.json in the zip: not a driver package", e.getMessage());
    }

    @Test public void namedLibraryMustBeInTheZip() throws IOException {
        byte[] z = zip("meta.json", meta("vulkan.ad0.so"), "other.so", "ELF…");
        IOException e = assertThrows(IOException.class, () -> ZipCheck.check(new java.io.ByteArrayInputStream(z)));
        assertEquals("meta.json names vulkan.ad0.so, which is not in the zip", e.getMessage());
    }

    @Test public void notAZipFails() {
        byte[] z = "this is not a zip".getBytes(StandardCharsets.UTF_8);
        assertThrows(IOException.class, () -> ZipCheck.check(new java.io.ByteArrayInputStream(z)));
    }
}
