package io.github.turnipdownloader;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Configuration;

import java.util.Locale;

/** Lightweight preferences for theme and language (framework only, no AndroidX). */
final class Prefs {
    private Prefs() {}

    private static final String FILE = "turnip_prefs";
    private static final String KEY_THEME = "theme";
    private static final String KEY_LANG = "lang";

    static final String THEME_EMERALD = "emerald";
    static final String THEME_LIGHT = "light";
    static final String THEME_CLASSIC = "classic";

    static final String LANG_SYSTEM = "system";
    static final String LANG_ES = "es";
    static final String LANG_EN = "en";

    private static SharedPreferences sp(Context c) {
        return c.getSharedPreferences(FILE, Context.MODE_PRIVATE);
    }

    static String theme(Context c) {
        String t = sp(c).getString(KEY_THEME, THEME_EMERALD);
        if (THEME_LIGHT.equals(t) || THEME_CLASSIC.equals(t)) return t;
        return THEME_EMERALD;
    }

    static void setTheme(Context c, String theme) {
        sp(c).edit().putString(KEY_THEME, theme).apply();
    }

    static String lang(Context c) {
        String l = sp(c).getString(KEY_LANG, LANG_SYSTEM);
        if (LANG_ES.equals(l) || LANG_EN.equals(l)) return l;
        return LANG_SYSTEM;
    }

    static void setLang(Context c, String lang) {
        sp(c).edit().putString(KEY_LANG, lang).apply();
    }

    /** Wraps base context with the user's selected locale (if not "system"). */
    static Context wrapLocale(Context base) {
        String lang = lang(base);
        if (LANG_SYSTEM.equals(lang)) return base;
        Locale locale = new Locale(lang);
        Locale.setDefault(locale);
        Configuration config = new Configuration(base.getResources().getConfiguration());
        config.setLocale(locale);
        return base.createConfigurationContext(config);
    }
}