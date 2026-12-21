package io.github.turnipdownloader;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.Locale;

public final class MainActivity extends Activity {
    private TextView gpuTitleView;
    private TextView gpuHintView;
    private LinearLayout sourceList;
    private LinearLayout filterBar;
    private TextView countView;

    private String query = "";
    private String filter = "all";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Ui.BG);
        int pad = Ui.dp(this, 18);
        root.setPadding(pad, Ui.dp(this, 22), pad, Ui.dp(this, 24));

        // Header
        root.addView(Ui.title(this, getString(R.string.home_title), 26));
        TextView intro = Ui.text(this, getString(R.string.home_intro), 13.5f, Ui.SUB);
        intro.setLayoutParams(Ui.margins(this, 6));
        root.addView(intro);

        // Highlighted GPU Card
        LinearLayout gpuCard = new LinearLayout(this);
        gpuCard.setOrientation(LinearLayout.VERTICAL);
        gpuCard.setBackground(Ui.cardBackground(this, false, Ui.ACCENT_SOFT, Ui.ACCENT_STROKE));
        int gp = Ui.dp(this, 16);
        gpuCard.setPadding(gp, gp, gp, gp);
        gpuCard.setLayoutParams(Ui.margins(this, 16));

        TextView gpuLabel = Ui.sectionLabel(this, getString(R.string.gpu_section));
        gpuCard.addView(gpuLabel);

        gpuTitleView = Ui.title(this, getString(R.string.gpu_detecting), 19);
        gpuTitleView.setLayoutParams(Ui.margins(this, 6));
        gpuCard.addView(gpuTitleView);

        gpuHintView = Ui.text(this, "", 13, 0xFFB7DEC4);
        gpuHintView.setLayoutParams(Ui.margins(this, 2));
        gpuCard.addView(gpuHintView);
        root.addView(gpuCard);

        // Search input
        EditText search = new EditText(this);
        search.setHint(getString(R.string.search_hint));
        search.setTextColor(Ui.TEXT);
        search.setHintTextColor(0xFF6B7D72);
        search.setTextSize(14);
        search.setSingleLine(true);
        search.setBackground(Ui.cardBackground(this, false, Ui.SURFACE, Ui.STROKE));
        search.setPadding(Ui.dp(this, 14), Ui.dp(this, 12), Ui.dp(this, 14), Ui.dp(this, 12));
        search.setLayoutParams(Ui.margins(this, 16));
        search.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                query = s == null ? "" : s.toString().trim().toLowerCase(Locale.ROOT);
                renderSources();
            }
            @Override public void afterTextChanged(Editable s) {}
        });
        root.addView(search);

        // Category Filter Bar
        filterBar = new LinearLayout(this);
        filterBar.setOrientation(LinearLayout.HORIZONTAL);
        filterBar.setBackground(Ui.badgeBackground(this, Ui.SURFACE_ALT, Ui.STROKE));
        filterBar.setPadding(Ui.dp(this, 4), Ui.dp(this, 4), Ui.dp(this, 4), Ui.dp(this, 4));
        filterBar.setLayoutParams(Ui.margins(this, 10));
        root.addView(filterBar);

        // Section Header
        LinearLayout secRow = new LinearLayout(this);
        secRow.setOrientation(LinearLayout.HORIZONTAL);
        secRow.setGravity(Gravity.CENTER_VERTICAL);
        secRow.setLayoutParams(Ui.margins(this, 20));
        TextView secTitle = Ui.sectionLabel(this, getString(R.string.sources_section));
        secTitle.setLayoutParams(Ui.weighted());
        countView = Ui.text(this, "", 12, Ui.SUB);
        secRow.addView(secTitle);
        secRow.addView(countView);
        root.addView(secRow);

        TextView hint = Ui.text(this, getString(R.string.sources_hint), 13, Ui.SUB);
        hint.setLayoutParams(Ui.margins(this, 4));
        root.addView(hint);

        // Sources list container
        sourceList = new LinearLayout(this);
        sourceList.setOrientation(LinearLayout.VERTICAL);
        sourceList.setLayoutParams(Ui.margins(this, 6));
        root.addView(sourceList);

        TextView footer = Ui.text(this, getString(R.string.footer_disclaimer), 12.5f, Ui.SUB);
        footer.setLayoutParams(Ui.margins(this, 18));
        root.addView(footer);

        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(Ui.BG);
        scroll.addView(root);
        setContentView(scroll);

        renderFilters();
        renderSources();

        if (GpuProbe.name() != null) {
            showGpu();
        } else {
            new Thread(() -> {
                GpuProbe.probe();
                runOnUiThread(this::showGpu);
            }, "gpu-probe").start();
        }
    }

    private void renderFilters() {
        filterBar.removeAllViews();
        String[][] tabs = {
            {"all", getString(R.string.filter_all)},
            {"turnip", getString(R.string.filter_turnip)},
            {"qualcomm", getString(R.string.filter_qualcomm)},
            {"panvk", getString(R.string.filter_panvk)},
        };
        for (String[] t : tabs) {
            boolean active = filter.equals(t[0]);
            Button b = new Button(this);
            b.setText(t[1]);
            b.setAllCaps(false);
            b.setTextSize(12);
            b.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
            b.setTextColor(active ? Ui.BTN_TEXT_DARK : Ui.SUB);
            b.setBackground(Ui.badgeBackground(this, active ? Ui.ACCENT : 0x00000000, 0));
            b.setMinimumHeight(Ui.dp(this, 36));
            b.setPadding(Ui.dp(this, 6), Ui.dp(this, 6), Ui.dp(this, 6), Ui.dp(this, 6));
            b.setStateListAnimator(null);
            b.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));
            b.setOnClickListener(v -> {
                filter = t[0];
                renderFilters();
                renderSources();
            });
            filterBar.addView(b);
        }
    }

    private void renderSources() {
        sourceList.removeAllViews();
        int shown = 0;
        for (String[] s : Sources.REPOS) {
            String repo = s[0];
            String label = s[1];
            String about = Sources.ABOUT.get(repo);
            if (!matchesFilter(repo)) continue;
            if (!query.isEmpty()) {
                String haystack = (label + " " + repo + " " + (about == null ? "" : about)).toLowerCase(Locale.ROOT);
                if (!haystack.contains(query)) continue;
            }
            shown++;
            String subtitle = about == null ? "" : about;
            String meta = "github.com/" + repo;
            sourceList.addView(Ui.sourceRow(this, label, subtitle, meta, v -> openSource(s)));
        }
        countView.setText(shown + " / " + Sources.REPOS.length);
        if (shown == 0) {
            TextView empty = Ui.text(this, getString(R.string.search_empty), 13.5f, Ui.SUB);
            empty.setPadding(Ui.dp(this, 12), Ui.dp(this, 20), Ui.dp(this, 12), Ui.dp(this, 20));
            sourceList.addView(empty);
        }
    }

    private boolean matchesFilter(String repo) {
        if ("all".equals(filter)) return true;
        String r = repo.toLowerCase(Locale.ROOT);
        boolean isPanvk = r.contains("panvk");
        boolean isQcom = r.contains("gamehub") || r.contains("adreno-tools") || r.contains("adrenotools");
        boolean isTurnip = !isPanvk && !r.contains("gamehub");
        if ("panvk".equals(filter)) return isPanvk;
        if ("qualcomm".equals(filter)) return isQcom;
        if ("turnip".equals(filter)) return isTurnip;
        return true;
    }

    private void showGpu() {
        String name = GpuProbe.name();
        String fam = GpuProbe.family();
        if (name == null) {
            gpuTitleView.setText(getString(R.string.gpu_unknown));
            gpuHintView.setText("");
        } else {
            gpuTitleView.setText(name);
            gpuHintView.setText(fam == null ? "" : getString(R.string.gpu_match_hint, fam));
        }
    }

    private void openSource(String[] s) {
        Intent i = new Intent(this, SourceActivity.class);
        i.putExtra(SourceActivity.EXTRA_REPO, s[0]);
        i.putExtra(SourceActivity.EXTRA_LABEL, s[1]);
        startActivity(i);
    }
}