// Ported from Peanuts Native (GPL-3.0-or-later, see NOTICE.md), loop only: this app targets
// API 29+, where InputStream.readAllBytes does not exist yet, so the loop is the only path.
package io.github.turnipdownloader;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;

final class Streams {
    private Streams() {}

    static byte[] readAll(InputStream in) throws IOException {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        byte[] b = new byte[8192];
        int k;
        while ((k = in.read(b)) >= 0) o.write(b, 0, k);
        return o.toByteArray();
    }
}
