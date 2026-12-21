// Release dates as the driver page shows them: "10 Dec 2026" out of GitHub's ISO timestamps.
package io.github.turnipdownloader;

import java.util.Locale;

final class Dates {
    private Dates() {}

    private static final String[] MONTHS = {"Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"};

    /** "2026-12-10T…" -> "10 Dec 2026"; anything unrecognised comes back unchanged (or empty). */
    static String shortDay(String iso) {
        if (iso == null || iso.length() < 10) return iso == null ? "" : iso;
        try {
            int year = Integer.parseInt(iso.substring(0, 4));
            int month = Integer.parseInt(iso.substring(5, 7));
            int day = Integer.parseInt(iso.substring(8, 10));
            if (month < 1 || month > 12 || day < 1 || day > 31) return iso.substring(0, 10);
            return String.format(Locale.US, "%d %s %d", day, MONTHS[month - 1], year);
        } catch (NumberFormatException e) {
            return iso.substring(0, 10);
        }
    }
}
