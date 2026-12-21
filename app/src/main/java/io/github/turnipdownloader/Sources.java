package io.github.turnipdownloader;

import java.util.LinkedHashMap;
import java.util.Map;

/** The public GitHub repositories this app reads driver releases from. */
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

    static final Map<String, String> ABOUT = new LinkedHashMap<>();
    static {
        ABOUT.put("MrPurple666/purple-turnip", "Unified Mesa Turnip build balanced for Adreno 6xx, 7xx, and 8xx.");
        ABOUT.put("K11MCH1/AdrenoToolsDrivers", "Broad archive of Turnip releases and extracted Qualcomm drivers.");
        ABOUT.put("whitebelyash/freedreno_turnip-CI", "Experimental CI Turnip builds targeting Adreno 8xx (testing).");
        ABOUT.put("Weab-chan/freedreno_turnip-CI", "Biweekly Mesa Turnip builds with device-specific quirk patches.");
        ABOUT.put("crueter/GameHub-8Elite-Drivers", "Qualcomm GameHub driver packages for Snapdragon 8 Elite (Adreno 8xx).");
        ABOUT.put("StevenMXZ/Adreno-Tools-Drivers", "Curated Turnip and Qualcomm driver zips focused on Adreno 8xx.");
        ABOUT.put("Balemuni/Balemunis-Aurora", "Turnip builds for Adreno, including a tuned Snapdragon 8 Gen 2 edition.");
        ABOUT.put("JimVulkan/mali-panvk", "Open Mesa PanVK builds for Mali and Immortalis GPUs (Arm kbase).");
        ABOUT.put("faux123/panvk-faux123-driver-rp4pro", "PanVK for Mali-G57/G77/G610/G710 with Immortalis-G925 fixes from v1.1.4+.");
    }
}