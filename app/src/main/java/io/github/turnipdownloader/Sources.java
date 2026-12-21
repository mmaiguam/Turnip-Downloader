package io.github.turnipdownloader;

import android.content.Context;

import java.util.LinkedHashMap;
import java.util.Locale;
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
    static final Map<String, String> ABOUT_ES = new LinkedHashMap<>();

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

        ABOUT_ES.put("MrPurple666/purple-turnip", "Compilación unificada de Mesa Turnip con buen equilibrio para Adreno 6xx, 7xx y 8xx.");
        ABOUT_ES.put("K11MCH1/AdrenoToolsDrivers", "Archivo amplio de builds Turnip y drivers propietarios de Qualcomm.");
        ABOUT_ES.put("whitebelyash/freedreno_turnip-CI", "Compilaciones experimentales CI enfocadas en Adreno 8xx (pruebas).");
        ABOUT_ES.put("Weab-chan/freedreno_turnip-CI", "Builds quincenales de Mesa Turnip con parches para equipos concretos.");
        ABOUT_ES.put("crueter/GameHub-8Elite-Drivers", "Drivers de Qualcomm procedentes de GameHub para Snapdragon 8 Elite (Adreno 8xx).");
        ABOUT_ES.put("StevenMXZ/Adreno-Tools-Drivers", "Selección de paquetes Turnip y Qualcomm enfocada en Adreno 8xx.");
        ABOUT_ES.put("Balemuni/Balemunis-Aurora", "Builds Turnip para Adreno, con variante optimizada para Snapdragon 8 Gen 2.");
        ABOUT_ES.put("JimVulkan/mali-panvk", "Drivers abiertos Mesa PanVK para GPUs Mali e Immortalis (Arm kbase).");
        ABOUT_ES.put("faux123/panvk-faux123-driver-rp4pro", "PanVK para Mali-G57/G77/G610/G710 con corrección Immortalis-G925 desde v1.1.4.");
    }

    static String about(Context c, String repo) {
        String lang = Prefs.lang(c);
        boolean isEs = Prefs.LANG_ES.equals(lang)
                || (Prefs.LANG_SYSTEM.equals(lang) && "es".equalsIgnoreCase(Locale.getDefault().getLanguage()));
        String localized = isEs ? ABOUT_ES.get(repo) : ABOUT.get(repo);
        return localized != null ? localized : ABOUT.get(repo);
    }
}