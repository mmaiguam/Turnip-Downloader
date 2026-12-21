package io.github.turnipdownloader;

import android.app.Activity;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.Build;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

/** Programmatic View helpers with dynamic Emerald OLED / Light / Classic themes (no AndroidX). */
final class Ui {
    private Ui() {}

    static int BG            = 0xFF0A0F0C;
    static int SURFACE       = 0xFF121A15;
    static int SURFACE_ALT   = 0xFF18241D;
    static int CARD_FILL     = SURFACE;
    static int CARD_STROKE   = 0xFF233329;
    static int STROKE        = CARD_STROKE;
    static int NAV_BG        = 0xFF0E1511;
    static int TEXT          = 0xFFF2F6F3;
    static int SUB           = 0xFF96A89C;
    static int GOLD          = 0xFF4ADE80;
    static int ACCENT        = GOLD;
    static int ACCENT_SOFT   = 0xFF132C1D;
    static int ACCENT_STROKE = 0xFF1E3B2A;
    static int ACCENT_SUB    = 0xFFB7DEC4;
    static int BTN_TEXT_DARK = 0xFF052E16;
    static int WARN          = 0xFFFDBA74;
    static int WARN_BG       = 0xFF2B1C10;
    static int WARN_STROKE   = 0xFF59381E;
    static int MUTED_BG      = 0xFF1E2A22;
    static int RIPPLE        = 0x264ADE80;
    static boolean IS_LIGHT  = false;

    static void applyTheme(Activity a) {
        String t = Prefs.theme(a);
        if (Prefs.THEME_LIGHT.equals(t)) {
            IS_LIGHT      = true;
            BG            = 0xFFF5F7F5;
            SURFACE       = 0xFFFFFFFF;
            SURFACE_ALT   = 0xFFEEF2EF;
            CARD_FILL     = SURFACE;
            CARD_STROKE   = 0xFFE1E6E2;
            STROKE        = CARD_STROKE;
            NAV_BG        = 0xFFFFFFFF;
            TEXT          = 0xFF111713;
            SUB           = 0xFF5A675E;
            ACCENT        = 0xFF14532D;
            GOLD          = ACCENT;
            ACCENT_SOFT   = 0xFFE5F2EA;
            ACCENT_STROKE = 0xFFC2DEC9;
            ACCENT_SUB    = 0xFF1C4D30;
            BTN_TEXT_DARK = 0xFFFFFFFF;
            WARN          = 0xFFB45309;
            WARN_BG       = 0xFFFEF3E7;
            WARN_STROKE   = 0xFFF6D5B0;
            MUTED_BG      = 0xFFE4E9E5;
            RIPPLE        = 0x1F14532D;
        } else if (Prefs.THEME_CLASSIC.equals(t)) {
            IS_LIGHT      = false;
            BG            = 0xFF171008;
            SURFACE       = 0xFF271D11;
            SURFACE_ALT   = 0xFF312516;
            CARD_FILL     = SURFACE;
            CARD_STROKE   = 0xFF5A4630;
            STROKE        = CARD_STROKE;
            NAV_BG        = 0xFF1C140A;
            TEXT          = 0xFFFFEFC7;
            SUB           = 0xFFD8BE93;
            ACCENT        = 0xFFFFCF3F;
            GOLD          = ACCENT;
            ACCENT_SOFT   = 0xFF3A2E1A;
            ACCENT_STROKE = 0xFF6B543A;
            ACCENT_SUB    = 0xFFFFE6A1;
            BTN_TEXT_DARK = 0xFF2A1F08;
            WARN          = 0xFFFF9E7A;
            WARN_BG       = 0xFF352016;
            WARN_STROKE   = 0xFF6C3F28;
            MUTED_BG      = 0xFF3A2F1E;
            RIPPLE        = 0x26FFCF3F;
        } else {
            IS_LIGHT      = false;
            BG            = 0xFF0A0F0C;
            SURFACE       = 0xFF121A15;
            SURFACE_ALT   = 0xFF18241D;
            CARD_FILL     = SURFACE;
            CARD_STROKE   = 0xFF233329;
            STROKE        = CARD_STROKE;
            NAV_BG        = 0xFF0E1511;
            TEXT          = 0xFFF2F6F3;
            SUB           = 0xFF96A89C;
            ACCENT        = 0xFF4ADE80;
            GOLD          = ACCENT;
            ACCENT_SOFT   = 0xFF132C1D;
            ACCENT_STROKE = 0xFF1E3B2A;
            ACCENT_SUB    = 0xFFB7DEC4;
            BTN_TEXT_DARK = 0xFF052E16;
            WARN          = 0xFFFDBA74;
            WARN_BG       = 0xFF2B1C10;
            WARN_STROKE   = 0xFF59381E;
            MUTED_BG      = 0xFF1E2A22;
            RIPPLE        = 0x264ADE80;
        }

        Window w = a.getWindow();
        if (w != null) {
            w.setStatusBarColor(BG);
            w.setNavigationBarColor(NAV_BG);
            if (Build.VERSION.SDK_INT >= 23) {
                int flags = w.getDecorView().getSystemUiVisibility();
                if (IS_LIGHT) flags |= View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
                else flags &= ~View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
                if (Build.VERSION.SDK_INT >= 26) {
                    if (IS_LIGHT) flags |= View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
                    else flags &= ~View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
                }
                w.getDecorView().setSystemUiVisibility(flags);
            }
        }
    }

    static int dp(Context c, float v) {
        return (int) TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, v, c.getResources().getDisplayMetrics());
    }

    static Drawable cardBackground(Context c) {
        return cardBackground(c, false, SURFACE, STROKE);
    }

    static Drawable cardBackground(Context c, boolean interactive) {
        return cardBackground(c, interactive, SURFACE, STROKE);
    }

    static Drawable cardBackground(Context c, boolean interactive, int fill, int stroke) {
        GradientDrawable base = new GradientDrawable();
        base.setShape(GradientDrawable.RECTANGLE);
        base.setCornerRadius(dp(c, 16));
        base.setColor(fill);
        base.setStroke(Math.max(1, dp(c, 1)), stroke);
        if (!interactive) return base;
        return new RippleDrawable(ColorStateList.valueOf(RIPPLE), base, null);
    }

    static GradientDrawable pillBackground(Context c, int fill) {
        GradientDrawable g = new GradientDrawable();
        g.setShape(GradientDrawable.RECTANGLE);
        g.setCornerRadius(dp(c, 12));
        g.setColor(fill);
        return g;
    }

    static Drawable badgeBackground(Context c, int fill, int stroke) {
        GradientDrawable g = new GradientDrawable();
        g.setShape(GradientDrawable.RECTANGLE);
        g.setCornerRadius(dp(c, 10));
        g.setColor(fill);
        if (stroke != 0) g.setStroke(Math.max(1, dp(c, 1)), stroke);
        return g;
    }

    static Drawable buttonBackground(Context c, boolean primary) {
        GradientDrawable base = pillBackground(c, primary ? ACCENT : MUTED_BG);
        return new RippleDrawable(
                ColorStateList.valueOf(primary ? 0x33052E16 : 0x22FFFFFF), base, null);
    }

    static TextView text(Context c, String s, float sp, int color) {
        TextView t = new TextView(c);
        t.setText(s);
        t.setTextSize(sp);
        t.setTextColor(color);
        t.setLineSpacing(0, 1.25f);
        return t;
    }

    static TextView title(Context c, String s, float sp) {
        TextView t = text(c, s, sp, TEXT);
        t.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        return t;
    }

    static TextView sectionLabel(Context c, String s) {
        TextView t = title(c, s, 12);
        t.setTextColor(ACCENT);
        t.setLetterSpacing(0.04f);
        return t;
    }

    static LinearLayout row(Context c, String title, String line, View.OnClickListener l) {
        return sourceRow(c, title, line, null, l);
    }

    static LinearLayout sourceRow(Context c, String title, String subtitle, String meta, View.OnClickListener l) {
        return sourceRow(c, title, subtitle, meta, ACCENT, l);
    }

    static LinearLayout sourceRow(Context c, String title, String subtitle, String meta, int metaColor, View.OnClickListener l) {
        LinearLayout row = new LinearLayout(c);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(c, 16), dp(c, 14), dp(c, 14), dp(c, 14));
        row.setBackground(cardBackground(c, l != null));
        row.setLayoutParams(margins(c, 10));

        LinearLayout left = new LinearLayout(c);
        left.setOrientation(LinearLayout.VERTICAL);
        left.setLayoutParams(weighted());
        left.addView(title(c, title, 16));

        if (subtitle != null && !subtitle.isEmpty()) {
            TextView sub = text(c, subtitle, 13.5f, SUB);
            sub.setSingleLine(true);
            sub.setEllipsize(TextUtils.TruncateAt.END);
            sub.setLayoutParams(margins(c, 4));
            left.addView(sub);
        }
        if (meta != null && !meta.isEmpty()) {
            TextView m = text(c, meta, 12, metaColor);
            m.setLayoutParams(margins(c, 6));
            left.addView(m);
        }

        row.addView(left);
        TextView chevron = title(c, "›", 22);
        chevron.setTextColor(SUB);
        chevron.setPadding(dp(c, 12), 0, dp(c, 2), 0);
        row.addView(chevron);
        if (l != null) {
            row.setClickable(true);
            row.setFocusable(true);
            row.setOnClickListener(l);
        }
        return row;
    }

    static Button button(Context c, String label, View.OnClickListener l) {
        Button b = actionButton(c, label, true, l);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        p.gravity = Gravity.START;
        p.setMargins(0, dp(c, 12), 0, 0);
        b.setLayoutParams(p);
        return b;
    }

    static Button actionButton(Context c, String label, boolean primary, View.OnClickListener l) {
        Button b = new Button(c);
        b.setText(label);
        b.setAllCaps(false);
        b.setTextSize(13.5f);
        b.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        b.setTextColor(primary ? BTN_TEXT_DARK : TEXT);
        b.setBackground(buttonBackground(c, primary));
        b.setMinimumHeight(dp(c, 42));
        b.setPadding(dp(c, 15), dp(c, 8), dp(c, 15), dp(c, 8));
        b.setStateListAnimator(null);
        b.setOnClickListener(l);
        return b;
    }

    static LinearLayout.LayoutParams margins(Context c, int topDp) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        p.setMargins(0, dp(c, topDp), 0, 0);
        return p;
    }

    static LinearLayout.LayoutParams weighted() {
        return new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1);
    }
}