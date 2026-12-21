package io.github.turnipdownloader;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

/** Programmatic View helpers with zero external dependencies (framework only). */
final class Ui {
    private Ui() {}

    // Obsidian Emerald palette (matches launcher icon #14532D)
    static final int BG            = 0xFF0A0F0C;
    static final int SURFACE       = 0xFF121A15;
    static final int SURFACE_ALT   = 0xFF18241D;
    static final int CARD_FILL     = SURFACE;
    static final int CARD_STROKE   = 0xFF233329;
    static final int STROKE        = CARD_STROKE;
    static final int TEXT          = 0xFFF2F6F3;
    static final int SUB           = 0xFF96A89C;
    static final int GOLD          = 0xFF4ADE80;
    static final int ACCENT        = GOLD;
    static final int ACCENT_DARK   = 0xFF14532D;
    static final int ACCENT_SOFT   = 0xFF132C1D;
    static final int ACCENT_STROKE = 0xFF1E3B2A;
    static final int BTN_TEXT_DARK = 0xFF052E16;
    static final int WARN          = 0xFFFDBA74;
    static final int WARN_BG       = 0xFF2B1C10;
    static final int WARN_STROKE   = 0xFF59381E;
    static final int MUTED_BG      = 0xFF1E2A22;
    static final int RIPPLE        = 0x264ADE80;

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

    static Drawable buttonBackground(Context c, boolean compatible) {
        GradientDrawable base = pillBackground(c, compatible ? ACCENT : MUTED_BG);
        return new RippleDrawable(
                ColorStateList.valueOf(compatible ? 0x33052E16 : 0x22FFFFFF), base, null);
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
            sub.setLayoutParams(margins(c, 4));
            left.addView(sub);
        }
        if (meta != null && !meta.isEmpty()) {
            TextView m = text(c, meta, 12, ACCENT);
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
        b.setTextSize(14);
        b.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        b.setTextColor(primary ? BTN_TEXT_DARK : TEXT);
        b.setBackground(buttonBackground(c, primary));
        b.setMinimumHeight(dp(c, 44));
        b.setPadding(dp(c, 16), dp(c, 10), dp(c, 16), dp(c, 10));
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