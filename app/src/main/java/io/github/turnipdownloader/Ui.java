// Small programmatic-Views helpers shared by the two screens (framework only, no AndroidX),
// styled after dev.nxnative.android.peanuts' driver pages: near-black brown ground, dark
// rounded cards, cream text, gold accents.
package io.github.turnipdownloader;

import android.content.Context;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

final class Ui {
    private Ui() {}

    static final int BG = 0xFF171008;
    static final int CARD_FILL = 0xFF271D11;
    static final int CARD_STROKE = 0xFF5A4630;
    static final int TEXT = 0xFFFFEFC7;
    static final int SUB = 0xFFD8BE93;
    static final int GOLD = 0xFFFFCF3F;
    static final int ACCENT = GOLD;
    static final int WARN = 0xFFFF9E7A;
    static final int MUTED_BG = 0xFF3A2F1E;
    static final int BTN_TEXT_DARK = 0xFF2A1F08;

    static int dp(Context c, float v) {
        return (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v, c.getResources().getDisplayMetrics());
    }

    /** A release card's ground: dark fill, thin lighter stroke, wide corners. */
    static GradientDrawable cardBackground(Context c) {
        GradientDrawable g = new GradientDrawable();
        g.setShape(GradientDrawable.RECTANGLE);
        g.setCornerRadius(dp(c, 18));
        g.setColor(CARD_FILL);
        g.setStroke(Math.max(1, dp(c, 1)), CARD_STROKE);
        return g;
    }

    /** A pill button's ground in the given fill (gold when compatible, muted when not). */
    static GradientDrawable pillBackground(Context c, int fill) {
        GradientDrawable g = new GradientDrawable();
        g.setShape(GradientDrawable.RECTANGLE);
        g.setCornerRadius(dp(c, 14));
        g.setColor(fill);
        return g;
    }

    static TextView text(Context c, String s, float sp, int color) {
        TextView t = new TextView(c);
        t.setText(s);
        t.setTextSize(sp);
        t.setTextColor(color);
        t.setLineSpacing(0, 1.15f);
        return t;
    }

    static TextView title(Context c, String s, float sp) {
        TextView t = text(c, s, sp, TEXT);
        t.setTypeface(Typeface.DEFAULT_BOLD);
        return t;
    }

    /** A tappable card row: a bold title over one or two lines, with a gold chevron. */
    static LinearLayout row(Context c, String title, String line, View.OnClickListener l) {
        LinearLayout r = new LinearLayout(c);
        r.setOrientation(LinearLayout.HORIZONTAL);
        r.setGravity(Gravity.CENTER_VERTICAL);
        r.setPadding(dp(c, 16), dp(c, 13), dp(c, 16), dp(c, 13));
        r.setBackground(cardBackground(c));
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        p.setMargins(0, 0, 0, dp(c, 10));
        r.setLayoutParams(p);

        LinearLayout left = new LinearLayout(c);
        left.setOrientation(LinearLayout.VERTICAL);
        left.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));
        left.addView(title(c, title, 17));
        if (line != null && !line.isEmpty()) {
            TextView s = text(c, line, 14, SUB);
            LinearLayout.LayoutParams sp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            sp.setMargins(0, dp(c, 4), 0, 0);
            s.setLayoutParams(sp);
            left.addView(s);
        }
        r.addView(left);

        TextView chevron = title(c, "›", 24);
        chevron.setTextColor(GOLD);
        chevron.setPadding(dp(c, 10), 0, 0, 0);
        r.addView(chevron);

        if (l != null) {
            r.setClickable(true);
            r.setOnClickListener(l);
        }
        return r;
    }

    static Button button(Context c, String s, View.OnClickListener l) {
        Button b = new Button(c);
        b.setText(s);
        b.setAllCaps(false);
        b.setTypeface(Typeface.DEFAULT_BOLD);
        b.setTextColor(BTN_TEXT_DARK);
        b.setBackground(pillBackground(c, GOLD));
        b.setPadding(dp(c, 18), dp(c, 10), dp(c, 18), dp(c, 10));
        b.setOnClickListener(l);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        p.gravity = Gravity.START;
        p.setMargins(0, dp(c, 12), 0, 0);
        b.setLayoutParams(p);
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
