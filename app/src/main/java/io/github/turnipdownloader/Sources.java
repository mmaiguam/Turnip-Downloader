// Ported from Peanuts Native (GPL-3.0-or-later, see NOTICE.md):
// DriverFetch.REPOS (the one list of driver repositories) and DriverActivity.ABOUT (one sentence per source).
package io.github.turnipdownloader;

import java.util.LinkedHashMap;
import java.util.Map;

/** The public GitHub repositories this app reads driver releases from. Nothing is fetched until a source is opened. */
final class Sources {
    private Sources() {}

    /** { GitHub owner/name, label } */
    static final String[][] REPOS = {
        {"MrPurple666/purple-turnip", "Mr. Purple Turnip"},
        {"K11MCH1/AdrenoToolsDrivers", "KIMCHI Turnip"},
        {"whitebelyash/freedreno_turnip-CI", "whitebelyash Turnip CI"},
        {"Weab-chan/freedreno_turnip-CI", "Weab-chan Freedreno CI"},
        {"crueter/GameHub-8Elite-Drivers", "GameHub Adreno 8xx"},
        {"StevenMXZ/Adreno-Tools-Drivers", "StevenMXZ Turnip and Qualcomm"},
        {"Balemuni/Balemunis-Aurora", "Balemuni Turnip"},
        {"JimVulkan/mali-panvk", "PanVK for Mali"},
        {"faux123/panvk-faux123-driver-rp4pro", "PanVK faux123"},
    };

    /** What a source is, in a sentence; a source without an entry shows its address only. */
    static final Map<String, String> ABOUT = new LinkedHashMap<>();
    static {
        ABOUT.put("MrPurple666/purple-turnip", "Turnip, the open Mesa driver, in one build for Adreno 6xx, 7xx and 8xx.");
        ABOUT.put("K11MCH1/AdrenoToolsDrivers", "Turnip builds, and Qualcomm's own drivers taken from other devices.");
        ABOUT.put("whitebelyash/freedreno_turnip-CI", "Turnip test builds aimed at Adreno 8xx. Its author calls them unstable.");
        ABOUT.put("Weab-chan/freedreno_turnip-CI", "Turnip built from Mesa every two weeks, with builds for some phones' quirks.");
        ABOUT.put("crueter/GameHub-8Elite-Drivers", "Qualcomm's drivers from GameHub, for Adreno 8xx (Snapdragon 8 Elite).");
        ABOUT.put("StevenMXZ/Adreno-Tools-Drivers", "Turnip builds and Qualcomm's own drivers, most of them for Adreno 8xx.");
        ABOUT.put("Balemuni/Balemunis-Aurora", "Turnip builds for Adreno, including an edition tuned for Snapdragon 8 Gen 2.");
        ABOUT.put("JimVulkan/mali-panvk", "Mesa PanVK builds for supported Mali and Immortalis GPUs with Arm's kbase kernel driver.");
        ABOUT.put("faux123/panvk-faux123-driver-rp4pro", "PanVK builds for Mali-G57, G77, G610 and G710; from v1.1.4 games also draw right on the Immortalis-G925 (older builds leave stray marks there). From v1.1.5 with placed memory maps on G57 and G77.");
    }
}
