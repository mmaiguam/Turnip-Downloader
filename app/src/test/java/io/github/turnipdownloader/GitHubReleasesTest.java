// The shape of one api.github.com releases answer, and what parse() makes of it.
package io.github.turnipdownloader;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.List;

public final class GitHubReleasesTest {

    private static final String BODY = """
            [
              {
                "tag_name": "v31",
                "name": "Turnip 31",
                "draft": false,
                "prerelease": true,
                "published_at": "2026-01-02T03:04:05Z",
                "body": "Turnip unified build. Unified: A6XX, A7XX, A8XX",
                "assets": [
                  {"name": "turnip_mrpurple_T31.zip", "browser_download_url": "https://github.com/MrPurple666/purple-turnip/releases/download/v31/turnip_mrpurple_T31.zip", "size": 1234567},
                  {"name": "notes.txt", "browser_download_url": "https://github.com/MrPurple666/purple-turnip/releases/download/v31/notes.txt", "size": 42},
                  {"name": "insecure.zip", "browser_download_url": "http://example.com/insecure.zip", "size": 1}
                ]
              },
              {
                "tag_name": "v30-draft",
                "name": "Draft",
                "draft": true,
                "prerelease": false,
                "published_at": "2025-12-01T00:00:00Z",
                "body": "",
                "assets": [
                  {"name": "turnip_draft.zip", "browser_download_url": "https://github.com/MrPurple666/purple-turnip/releases/download/v30/turnip_draft.zip", "size": 1}
                ]
              },
              {
                "tag_name": "v29",
                "name": "",
                "draft": false,
                "prerelease": false,
                "published_at": "2025-11-01T00:00:00Z",
                "body": null,
                "assets": [
                  {"name": "turnip_a8xx.zip", "browser_download_url": "https://github.com/MrPurple666/purple-turnip/releases/download/v29/turnip_a8xx.zip", "size": 99}
                ]
              }
            ]
            """;

    @Test public void draftsAndNonZipsAreSkipped() throws Exception {
        List<GitHubReleases.Release> rs = GitHubReleases.parse(BODY, "MrPurple666/purple-turnip");
        assertEquals(2, rs.size());

        GitHubReleases.Release first = rs.get(0);
        assertEquals("Turnip 31", first.title);
        assertEquals("2026-01-02T03:04:05Z", first.date);
        assertTrue(first.prerelease);
        assertEquals(1, first.assets.size());   // the .txt and the http asset are not drivers
        assertEquals("turnip_mrpurple_T31.zip", first.assets.get(0).name);
        assertEquals(1234567, first.assets.get(0).size);
        // the notes say unified 6xx/7xx/8xx, and no file of the release names a family
        assertEquals("[6xx, 7xx, 8xx]", first.assets.get(0).gpus.toString());

        GitHubReleases.Release second = rs.get(1);
        assertEquals("v29", second.title);   // no name: the tag stands in
        assertEquals("[8xx]", second.assets.get(0).gpus.toString());
    }
}
