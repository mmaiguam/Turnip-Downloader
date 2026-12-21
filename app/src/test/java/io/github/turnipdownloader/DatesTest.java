package io.github.turnipdownloader;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public final class DatesTest {

    @Test public void isoTimestampsReadAsDays() {
        assertEquals("10 Dec 2026", Dates.shortDay("2026-12-10T03:04:05Z"));
        assertEquals("7 Mar 2026", Dates.shortDay("2026-03-07T00:00:00Z"));
        assertEquals("8 Jan 2026", Dates.shortDay("2026-01-08"));
    }

    @Test public void anythingElseComesBackAlmostUnchanged() {
        assertEquals("", Dates.shortDay(null));
        assertEquals("", Dates.shortDay(""));
        assertEquals("soon", Dates.shortDay("soon"));
        assertEquals("2026-13-40", Dates.shortDay("2026-13-40T00:00:00Z"));
    }
}
