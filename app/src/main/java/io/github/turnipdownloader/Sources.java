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

    /** Short chip shown under the one-line description in Fuentes (docs/screenshots/01). */
    static final Map<String, String> TAG = new LinkedHashMap<>();
    static final Map<String, String> TAG_ES = new LinkedHashMap<>();

    /** GPU families each source mainly targets, in GpuProbe.family() terms ("6xx", "7xx", "8xx", "mali"). */
    static final Map<String, String[]> FAMILIES = new LinkedHashMap<>();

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

        TAG.put("MrPurple666/purple-turnip", "Unified · Stable");
        TAG.put("K11MCH1/AdrenoToolsDrivers", "Turnip + Qualcomm");
        TAG.put("whitebelyash/freedreno_turnip-CI", "Experimental · CI");
        TAG.put("Weab-chan/freedreno_turnip-CI", "Biweekly · Mesa");
        TAG.put("crueter/GameHub-8Elite-Drivers", "Qualcomm · 8 Elite");
        TAG.put("StevenMXZ/Adreno-Tools-Drivers", "Curated · 8xx");
        TAG.put("Balemuni/Balemunis-Aurora", "Aurora · 8 Gen 2");
        TAG.put("JimVulkan/mali-panvk", "PanVK · Mesa");
        TAG.put("faux123/panvk-faux123-driver-rp4pro", "PanVK · RP4 Pro");

        TAG_ES.put("MrPurple666/purple-turnip", "Unificado · Estable");
        TAG_ES.put("K11MCH1/AdrenoToolsDrivers", "Turnip + Qualcomm");
        TAG_ES.put("whitebelyash/freedreno_turnip-CI", "Experimental · CI");
        TAG_ES.put("Weab-chan/freedreno_turnip-CI", "Quincenal · Mesa");
        TAG_ES.put("crueter/GameHub-8Elite-Drivers", "Qualcomm · 8 Elite");
        TAG_ES.put("StevenMXZ/Adreno-Tools-Drivers", "Seleccionado · 8xx");
        TAG_ES.put("Balemuni/Balemunis-Aurora", "Aurora · 8 Gen 2");
        TAG_ES.put("JimVulkan/mali-panvk", "PanVK · Mesa");
        TAG_ES.put("faux123/panvk-faux123-driver-rp4pro", "PanVK · RP4 Pro");

        FAMILIES.put("MrPurple666/purple-turnip", new String[] {"6xx", "7xx", "8xx"});
        FAMILIES.put("K11MCH1/AdrenoToolsDrivers", new String[] {"6xx", "7xx", "8xx"});
        FAMILIES.put("whitebelyash/freedreno_turnip-CI", new String[] {"8xx"});
        FAMILIES.put("Weab-chan/freedreno_turnip-CI", new String[] {"6xx", "7xx", "8xx"});
        FAMILIES.put("crueter/GameHub-8Elite-Drivers", new String[] {"8xx"});
        FAMILIES.put("StevenMXZ/Adreno-Tools-Drivers", new String[] {"8xx"});
        FAMILIES.put("Balemuni/Balemunis-Aurora", new String[] {"6xx", "7xx", "8xx"});
        FAMILIES.put("JimVulkan/mali-panvk", new String[] {"mali"});
        FAMILIES.put("faux123/panvk-faux123-driver-rp4pro", new String[] {"mali"});
    }

    static boolean isEs(Context c) {
        String lang = Prefs.lang(c);
        return Prefs.LANG_ES.equals(lang)
                || (Prefs.LANG_SYSTEM.equals(lang) && "es".equalsIgnoreCase(Locale.getDefault().getLanguage()));
    }

    static String about(Context c, String repo) {
        boolean es = isEs(c);
        String localized = es ? ABOUT_ES.get(repo) : ABOUT.get(repo);
        return localized != null ? localized : ABOUT.get(repo);
    }

    /** Fuentes chip line, e.g. "Unificado · Estable · Adreno 6xx, 7xx y 8xx" (screenshots/01). */
    static String tagline(Context c, String repo) {
        boolean es = isEs(c);
        String tag = es ? TAG_ES.get(repo) : TAG.get(repo);
        if (tag == null) tag = TAG.get(repo);
        String[] fams = FAMILIES.get(repo);
        if (fams == null || fams.length == 0) return tag == null ? "" : tag;
        String famText;
        if (fams.length == 1 && "mali".equals(fams[0])) {
            famText = es ? "Mali e Immortalis" : "Mali and Immortalis";
        } else if (fams.length == 1) {
            famText = "Adreno " + fams[0];
        } else {
            StringBuilder b = new StringBuilder("Adreno ");
            for (int i = 0; i < fams.length - 1; i++) {
                if (i > 0) b.append(", ");
                b.append(fams[i]);
            }
            b.append(es ? " y " : " and ").append(fams[fams.length - 1]);
            famText = b.toString();
        }
        return tag == null || tag.isEmpty() ? famText : tag + " · " + famText;
    }

    /** Whether this phone's GPU family is one of the families the source mainly targets. */
    static boolean matchesGpu(String repo) {
        String fam = GpuProbe.family();
        if (fam == null) return false;
        String[] fams = FAMILIES.get(repo);
        if (fams == null) return false;
        for (String f : fams) if (f.equals(fam)) return true;
        return false;
    }
}