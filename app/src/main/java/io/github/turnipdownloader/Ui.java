// Small programmatic-Views helpers shared by the two screens (framework only, no AndroidX).
package io.github.turnipdownloader;

import android.content.Context;
import android.graphics.Typeface;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

final class Ui {
    private Ui() {}

    static final int BG = 0xFF141414;
    static final int CARD = 0xFF212121;
    static final int TEXT = 0xFFFFFFFF;
    static final int SUB = 0xFFBDBDBD;
    static final int ACCENT = 0xFF8BC98B;
    static final int WARN = 0xFFFFB74D;

    static int dp(Context c, float v) {
        return (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v, c.getResources().getDisplayMetrics());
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

    /** A tappable card row: a bold title over one or two lines. */
    static LinearLayout row(Context c, String title, String line, View.OnClickListener l) {
        LinearLayout r = new LinearLayout(c);
        r.setOrientation(LinearLayout.VERTICAL);
        r.setPadding(dp(c, 14), dp(c, 12), dp(c, 14), dp(c, 12));
        r.setBackgroundColor(CARD);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        p.setMargins(0, 0, 0, dp(c, 10));
        r.setLayoutParams(p);
        r.addView(title(c, title, 17));
        if (line != null && !line.isEmpty()) {
            TextView s = text(c, line, 14, SUB);
            LinearLayout.LayoutParams sp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            sp.setMargins(0, dp(c, 4), 0, 0);
            s.setLayoutParams(sp);
            r.addView(s);
        }
        if (l != null) {
            r.setClickable(true);
            r.setOnClickListener(l);
        }
        return r;
    }

    static Button button(Context c, String s, View.OnClickListener l) {
        Button b = new Button(c);
        b.setText(s);
        b.setOnClickListener(l);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        p.gravity = Gravity.START;
        b.setLayoutParams(p);
        return b;
    }

    static LinearLayout.LayoutParams margins(Context c, int topDp) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        p.setMargins(0, dp(c, topDp), 0, 0);
        return p;
    }
}
