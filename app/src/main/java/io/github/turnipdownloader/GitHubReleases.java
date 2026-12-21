// Ported from Peanuts Native (GPL-3.0-or-later, see NOTICE.md): DriverActivity.releases()/open()
// and DriverFetch's failure wording, without the launcher's UI and install steps.
package io.github.turnipdownloader;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.io.InputStream;
import java.net.ConnectException;
import java.net.SocketTimeoutException;
import java.net.URL;
import java.net.UnknownHostException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeSet;

import javax.net.ssl.HttpsURLConnection;

/** Lists a repository's public GitHub releases and their .zip assets. Network: call off the UI thread. */
final class GitHubReleases {
    private GitHubReleases() {}

    static final class Asset {
        final String name, url;
        final long size;
        TreeSet<String> gpus = new TreeSet<>();
        Asset(String name, String url, long size) { this.name = name; this.url = url; this.size = size; }
    }

    static final class Release {
        final String title, date, notes;
        final boolean prerelease;
        final List<Asset> assets = new ArrayList<>();
        Release(String title, String date, String notes, boolean prerelease) {
            this.title = title; this.date = date; this.notes = notes; this.prerelease = prerelease;
        }
    }

    // A source's releases as last read (this process): kept a few minutes, so going back and forth reads GitHub once.
    private static final long CACHE_MS = 10 * 60_000L;
    private static final Map<String, long[]> CACHE_AT = new HashMap<>();   // repo -> { at }
    private static final Map<String, List<Release>> CACHE = new HashMap<>();

    static synchronized List<Release> cached(String repo) {
        long[] at = CACHE_AT.get(repo);
        if (at == null || System.currentTimeMillis() - at[0] > CACHE_MS) return null;
        return CACHE.get(repo);
    }

    static synchronized void putCached(String repo, List<Release> releases) {
        CACHE_AT.put(repo, new long[] {System.currentTimeMillis()});
        CACHE.put(repo, releases);
    }

    static synchronized int cacheCount() {
        long now = System.currentTimeMillis();
        int count = 0;
        for (long[] at : CACHE_AT.values()) {
            if (at != null && now - at[0] <= CACHE_MS) count++;
        }
        return count;
    }

    static synchronized void clearCache() {
        CACHE_AT.clear();
        CACHE.clear();
    }

    /** A repository's releases with .zip files, newest first (GitHub's order). */
    static List<Release> list(String repo) throws IOException, JSONException {
        HttpsURLConnection c = open("https://api.github.com/repos/" + repo + "/releases?per_page=30", "application/vnd.github+json");
        String body;
        try (InputStream in = c.getInputStream()) { body = new String(Streams.readAll(in), StandardCharsets.UTF_8); }
        finally { c.disconnect(); }
        return parse(body, repo);
    }

    /** The releases of one api.github.com answer (the JVM tests feed it a recorded shape). */
    static List<Release> parse(String body, String repo) throws JSONException {
        List<Release> out = new ArrayList<>();
        JSONArray rel = new JSONArray(body);
        for (int k = 0; k < rel.length(); k++) {
            JSONObject o = rel.getJSONObject(k);
            if (o.optBoolean("draft")) continue;
            String tag = o.optString("tag_name", ""), name = o.optString("name", "").trim(), notes = o.isNull("body") ? "" : o.optString("body", "");
            String title = name.isEmpty() ? tag : name;
            if (!title.contains(" ")) title = title.replaceAll("(?i)(\\.adpkg)?(\\.zip)?$", "").replace('_', ' ');   // a file's name as the release's
            Release r = new Release(title, o.optString("published_at", ""), notes, o.optBoolean("prerelease"));
            JSONArray as = o.optJSONArray("assets");
            for (int j = 0; as != null && j < as.length(); j++) {
                JSONObject a = as.getJSONObject(j);
                String n = a.optString("name", ""), url = a.optString("browser_download_url", "");
                if (n.toLowerCase(Locale.ROOT).endsWith(".zip") && url.startsWith("https://")) r.assets.add(new Asset(n, url, a.optLong("size", 0)));
            }
            if (r.assets.isEmpty()) continue;
            List<String> names = new ArrayList<>();
            for (Asset a : r.assets) names.add(a.name);
            for (Asset a : r.assets) a.gpus = DriverMatch.forFile(a.name, names, r.title + " " + tag, notes, repo);
            out.add(r);
        }
        return out;
    }

    static HttpsURLConnection open(String url, String accept) throws IOException {
        URL u = new URL(url);
        if (!"https".equals(u.getProtocol())) throw new IOException("not an https address");
        HttpsURLConnection c = (HttpsURLConnection) u.openConnection();
        c.setRequestProperty("User-Agent", "TurnipDownloader-driver-fetch");
        c.setRequestProperty("Accept", accept);
        c.setConnectTimeout(15000);
        c.setReadTimeout(30000);
        c.setInstanceFollowRedirects(true);   // a release file redirects to GitHub's storage (https to https)
        int code = c.getResponseCode();
        if (code == 403 || code == 429) { c.disconnect(); throw new IOException("GitHub's limit for this hour is reached (try again later)"); }
        if (code != 200) { c.disconnect(); throw new IOException("GitHub answered " + code); }
        return c;
    }

    /** A failure for the user: what went wrong in a few words (details belong in a log). */
    static String why(Throwable e) {
        if (e instanceof UnknownHostException || e instanceof ConnectException) return "no connection to GitHub";
        if (e instanceof SocketTimeoutException) return "GitHub did not answer in time";
        if (e instanceof JSONException) return "GitHub's answer could not be read: " + e.getMessage();
        String m = e.getMessage();
        return m != null && !m.isEmpty() ? m : e.getClass().getSimpleName();
    }
}