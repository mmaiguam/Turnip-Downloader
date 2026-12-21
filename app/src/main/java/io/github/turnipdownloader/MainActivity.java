package io.github.turnipdownloader;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.graphics.Outline;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.view.ViewOutlineProvider;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public final class MainActivity extends Activity {
    private static final String TAB_SOURCES = "sources";
    private static final String TAB_DOWNLOADS = "downloads";
    private static final String TAB_SETTINGS = "settings";

    private String currentTab = TAB_SOURCES;
    private String lastTheme;
    private String query = "";
    private String filter = "all";

    private LinearLayout content;
    private LinearLayout bottomBar;
    private ScrollView scroll;

    private TextView gpuTitleView;
    private TextView gpuHintView;
    private LinearLayout sourceList;
    private LinearLayout filterBar;

    private List<SavedDrivers.Item> savedItems = new ArrayList<>();
    private final Map<Uri, SavedDrivers.MetaInfo> metaCache = new HashMap<>();
    private Uri expandedUri;

    @Override
    protected void attachBaseContext(Context newBase) {
        super.attachBaseContext(Prefs.wrapLocale(newBase));
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (savedInstanceState != null) {
            currentTab = savedInstanceState.getString("tab", TAB_SOURCES);
        }
        Ui.applyTheme(this);
        lastTheme = Prefs.theme(this);

        LinearLayout shell = new LinearLayout(this);
        shell.setOrientation(LinearLayout.VERTICAL);
        shell.setBackgroundColor(Ui.BG);

        scroll = new ScrollView(this);
        scroll.setBackgroundColor(Ui.BG);
        scroll.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));

        content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        int pad = Ui.dp(this, 18);
        content.setPadding(pad, Ui.dp(this, 20), pad, Ui.dp(this, 24));
        scroll.addView(content);
        shell.addView(scroll);

        View divider = new View(this);
        divider.setBackgroundColor(Ui.STROKE);
        divider.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, Math.max(1, Ui.dp(this, 1))));
        shell.addView(divider);

        bottomBar = new LinearLayout(this);
        bottomBar.setOrientation(LinearLayout.HORIZONTAL);
        bottomBar.setBackgroundColor(Ui.NAV_BG);
        bottomBar.setPadding(Ui.dp(this, 8), Ui.dp(this, 6), Ui.dp(this, 8), Ui.dp(this, 10));
        shell.addView(bottomBar);

        setContentView(shell);

        if (GpuProbe.name() == null) {
            new Thread(() -> {
                GpuProbe.probe();
                runOnUiThread(this::showGpu);
            }, "gpu-probe").start();
        }

        renderTab();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (lastTheme != null && !lastTheme.equals(Prefs.theme(this))) {
            recreate();
            return;
        }
        if (TAB_DOWNLOADS.equals(currentTab)) {
            refreshDownloads();
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString("tab", currentTab);
    }

    private void switchTab(String tab) {
        if (currentTab.equals(tab)) return;
        currentTab = tab;
        scroll.scrollTo(0, 0);
        renderTab();
    }

    private void renderTab() {
        renderBottomBar();
        content.removeAllViews();
        if (TAB_DOWNLOADS.equals(currentTab)) {
            renderDownloadsTab();
            refreshDownloads();
        } else if (TAB_SETTINGS.equals(currentTab)) {
            renderSettingsTab();
        } else {
            renderSourcesTab();
        }
    }

    private void renderBottomBar() {
        bottomBar.removeAllViews();
        String[][] tabs = {
            {TAB_SOURCES, getString(R.string.nav_sources)},
            {TAB_DOWNLOADS, getString(R.string.nav_downloads)},
            {TAB_SETTINGS, getString(R.string.nav_settings)},
        };
        for (String[] t : tabs) {
            boolean active = currentTab.equals(t[0]);
            LinearLayout item = new LinearLayout(this);
            item.setOrientation(LinearLayout.VERTICAL);
            item.setGravity(Gravity.CENTER);
            item.setMinimumHeight(Ui.dp(this, 48));
            item.setPadding(Ui.dp(this, 6), Ui.dp(this, 6), Ui.dp(this, 6), Ui.dp(this, 4));
            item.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

            View indicator = new View(this);
            indicator.setBackground(Ui.pillBackground(this, active ? Ui.ACCENT : 0x00000000));
            LinearLayout.LayoutParams indLp = new LinearLayout.LayoutParams(Ui.dp(this, 24), Ui.dp(this, 3));
            indLp.bottomMargin = Ui.dp(this, 5);
            indicator.setLayoutParams(indLp);
            item.addView(indicator);

            TextView label = Ui.text(this, t[1], 12.5f, active ? Ui.ACCENT : Ui.SUB);
            label.setTypeface(Typeface.create("sans-serif-medium", active ? Typeface.BOLD : Typeface.NORMAL));
            label.setGravity(Gravity.CENTER);
            item.addView(label);

            final String key = t[0];
            item.setOnClickListener(v -> switchTab(key));
            bottomBar.addView(item);
        }
    }

    private void renderSourcesTab() {
        // Header like docs/screenshots/01: app icon + title left, no version text
        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        ImageView icon = new ImageView(this);
        icon.setImageResource(R.mipmap.ic_launcher);
        icon.setScaleType(ImageView.ScaleType.CENTER_CROP);
        icon.setLayoutParams(new LinearLayout.LayoutParams(Ui.dp(this, 34), Ui.dp(this, 34)));
        icon.setOutlineProvider(new ViewOutlineProvider() {
            @Override public void getOutline(View v, Outline out) {
                out.setRoundRect(0, 0, v.getWidth(), v.getHeight(), Ui.dp(MainActivity.this, 9));
            }
        });
        icon.setClipToOutline(true);
        header.addView(icon);
        TextView homeTitle = Ui.title(this, getString(R.string.home_title), 23);
        LinearLayout.LayoutParams titleLp = Ui.weighted();
        titleLp.setMargins(Ui.dp(this, 10), 0, 0, 0);
        homeTitle.setLayoutParams(titleLp);
        header.addView(homeTitle);
        content.addView(header);

        // GPU card: real circuit photo under a left-to-right gradient (docs/screenshots/01)
        boolean lightTheme = Ui.IS_LIGHT;
        boolean classicTheme = Prefs.THEME_CLASSIC.equals(Prefs.theme(this));
        int gpuFill = lightTheme ? 0xFFE5F2EA : classicTheme ? Ui.ACCENT_SOFT : 0xFF0B1711;
        int gpuStroke = lightTheme ? 0xFFC2DEC9 : classicTheme ? Ui.ACCENT_STROKE : 0xFF1E3B2A;
        FrameLayout gpuCard = new FrameLayout(this);
        gpuCard.setBackground(Ui.cardBackground(this, false, gpuFill, gpuStroke));
        LinearLayout.LayoutParams gpuLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, Ui.dp(this, 114));
        gpuLp.setMargins(0, Ui.dp(this, 14), 0, 0);
        gpuCard.setLayoutParams(gpuLp);
        gpuCard.setClipToOutline(true);

        ImageView circuit = new ImageView(this);
        circuit.setImageResource(R.drawable.gpu_card_bg);
        circuit.setScaleType(ImageView.ScaleType.CENTER_CROP);
        circuit.setAlpha(lightTheme ? 0.14f : 0.30f);
        circuit.setLayoutParams(new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));
        gpuCard.addView(circuit);

        View gradient = new View(this);
        gradient.setBackground(circuitGradient());
        gradient.setLayoutParams(new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));
        gpuCard.addView(gradient);

        LinearLayout gpuBody = new LinearLayout(this);
        gpuBody.setOrientation(LinearLayout.VERTICAL);
        FrameLayout.LayoutParams bodyLp = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.WRAP_CONTENT, Gravity.CENTER_VERTICAL);
        gpuBody.setLayoutParams(bodyLp);
        gpuBody.setPadding(Ui.dp(this, 16), Ui.dp(this, 12), Ui.dp(this, 16), Ui.dp(this, 12));

        gpuBody.addView(Ui.sectionLabel(this, getString(R.string.gpu_section)));
        gpuTitleView = Ui.title(this, getString(R.string.gpu_detecting), 23);
        gpuTitleView.setLayoutParams(Ui.margins(this, 6));
        gpuBody.addView(gpuTitleView);

        gpuHintView = Ui.text(this, "", 13, Ui.ACCENT_SUB);
        gpuHintView.setLayoutParams(Ui.margins(this, 2));
        gpuBody.addView(gpuHintView);
        gpuCard.addView(gpuBody);
        content.addView(gpuCard);

        EditText search = new EditText(this);
        search.setHint(getString(R.string.search_hint));
        search.setText(query);
        search.setTextColor(Ui.TEXT);
        search.setHintTextColor(Ui.SUB);
        search.setTextSize(14);
        search.setSingleLine(true);
        search.setBackground(Ui.cardBackground(this, false, Ui.SURFACE, Ui.STROKE));
        search.setPadding(Ui.dp(this, 14), Ui.dp(this, 12), Ui.dp(this, 14), Ui.dp(this, 12));
        search.setLayoutParams(Ui.margins(this, 14));
        search.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                query = s == null ? "" : s.toString().trim().toLowerCase(Locale.ROOT);
                renderSourcesList();
            }
            @Override public void afterTextChanged(Editable s) {}
        });
        content.addView(search);

        filterBar = new LinearLayout(this);
        filterBar.setOrientation(LinearLayout.HORIZONTAL);
        filterBar.setBackground(Ui.badgeBackground(this, Ui.SURFACE_ALT, Ui.STROKE));
        filterBar.setPadding(Ui.dp(this, 4), Ui.dp(this, 4), Ui.dp(this, 4), Ui.dp(this, 4));
        filterBar.setLayoutParams(Ui.margins(this, 10));
        content.addView(filterBar);

        sourceList = new LinearLayout(this);
        sourceList.setOrientation(LinearLayout.VERTICAL);
        sourceList.setLayoutParams(Ui.margins(this, 6));
        content.addView(sourceList);

        TextView footer = Ui.text(this, getString(R.string.footer_disclaimer), 12.5f, Ui.SUB);
        footer.setLayoutParams(Ui.margins(this, 16));
        content.addView(footer);

        showGpu();
        renderFilterButtons();
        renderSourcesList();
    }

    private void renderFilterButtons() {
        if (filterBar == null) return;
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
                renderFilterButtons();
                renderSourcesList();
            });
            filterBar.addView(b);
        }
    }

    private void renderSourcesList() {
        if (sourceList == null) return;
        sourceList.removeAllViews();
        int shown = 0;
        for (String[] s : Sources.REPOS) {
            String repo = s[0];
            String label = s[1];
            String about = Sources.about(this, repo);
            String tagline = Sources.tagline(this, repo);
            if (!matchesFilter(repo)) continue;
            if (!query.isEmpty()) {
                String haystack = (label + " " + repo + " " + (about == null ? "" : about) + " " + tagline).toLowerCase(Locale.ROOT);
                if (!haystack.contains(query)) continue;
            }
            shown++;
            int tagColor = Sources.matchesGpu(repo) ? Ui.ACCENT : Ui.SUB;
            sourceList.addView(Ui.sourceRow(this, label, about == null ? "" : about, tagline, tagColor, v -> openSource(s)));
        }
        if (shown == 0) {
            TextView empty = Ui.text(this, getString(R.string.search_empty), 13.5f, Ui.SUB);
            empty.setPadding(Ui.dp(this, 8), Ui.dp(this, 18), Ui.dp(this, 8), Ui.dp(this, 18));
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
        if (gpuTitleView == null || gpuHintView == null) return;
        String name = GpuProbe.name();
        String fam = GpuProbe.family();
        if (name == null) {
            gpuTitleView.setText(getString(R.string.gpu_detecting));
            gpuHintView.setText("");
        } else {
            gpuTitleView.setText(name);
            gpuHintView.setText(fam == null ? "" : getString(R.string.gpu_match_hint, fam));
        }
    }

    private void renderDownloadsTab() {
        content.addView(Ui.title(this, getString(R.string.downloads_title), 25));
        TextView path = Ui.text(this, "Download/TurnipDownloader/", 12.5f, Ui.SUB);
        path.setTypeface(Typeface.MONOSPACE);
        path.setLayoutParams(Ui.margins(this, 4));
        content.addView(path);

        if (savedItems.isEmpty()) {
            LinearLayout empty = new LinearLayout(this);
            empty.setOrientation(LinearLayout.VERTICAL);
            empty.setBackground(Ui.cardBackground(this));
            int p = Ui.dp(this, 20);
            empty.setPadding(p, p, p, p);
            empty.setLayoutParams(Ui.margins(this, 16));
            empty.addView(Ui.title(this, getString(R.string.downloads_empty_title), 16));
            TextView msg = Ui.text(this, getString(R.string.downloads_empty_body), 13.5f, Ui.SUB);
            msg.setLayoutParams(Ui.margins(this, 6));
            empty.addView(msg);
            content.addView(empty);
            return;
        }

        for (SavedDrivers.Item item : savedItems) {
            boolean expanded = item.uri.equals(expandedUri);
            LinearLayout card = new LinearLayout(this);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setBackground(Ui.cardBackground(this));
            int px = Ui.dp(this, 16), py = Ui.dp(this, 14);
            card.setPadding(px, py, px, py);
            card.setLayoutParams(Ui.margins(this, 12));

            TextView name = Ui.title(this, item.name, 12.5f);
            name.setTypeface(Typeface.MONOSPACE, Typeface.BOLD);
            name.setSingleLine(!expanded);
            if (!expanded) name.setEllipsize(TextUtils.TruncateAt.MIDDLE);
            card.addView(name);

            String metaLine = mb(item.size) + " · " + SavedDrivers.formatDate(item.dateModifiedSec);
            TextView sub = Ui.text(this, metaLine, 12.5f, Ui.SUB);
            sub.setLayoutParams(Ui.margins(this, 4));
            card.addView(sub);

            SavedDrivers.MetaInfo info = metaCache.get(item.uri);

            if (expanded) {
                // Verified line sits right above the meta.json box (docs/screenshots/03)
                if (info != null) {
                    TextView status = Ui.text(this,
                            info.valid ? "\u2713 " + getString(R.string.meta_verified) : getString(R.string.meta_invalid),
                            12.5f, info.valid ? Ui.ACCENT : Ui.WARN);
                    status.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
                    status.setLayoutParams(Ui.margins(this, 8));
                    card.addView(status);
                }

                LinearLayout box = new LinearLayout(this);
                box.setOrientation(LinearLayout.VERTICAL);
                box.setBackground(Ui.badgeBackground(this, Ui.SURFACE_ALT, Ui.STROKE));
                int bp = Ui.dp(this, 12);
                box.setPadding(bp, bp, bp, bp);
                box.setLayoutParams(Ui.margins(this, 10));

                if (info == null) {
                    box.addView(Ui.text(this, getString(R.string.meta_reading), 12, Ui.SUB));
                    inspectAsync(item.uri);
                } else {
                    TextView boxTitle = Ui.text(this, "meta.json", 12, Ui.ACCENT);
                    boxTitle.setTypeface(Typeface.MONOSPACE);
                    box.addView(boxTitle);
                    box.addView(metaRow("libraryName:", info.libraryName.isEmpty() ? "-" : info.libraryName, Ui.TEXT, Ui.TEXT));
                    box.addView(metaRow("driverVersion:", info.driverVersion.isEmpty() ? "-" : info.driverVersion, Ui.TEXT, Ui.TEXT));
                    if (!info.author.isEmpty()) {
                        box.addView(metaRow("author:", info.author, Ui.SUB, Ui.TEXT));
                    }
                    box.addView(metaRow("sha256:", shaShort(info.sha256), Ui.SUB, Ui.SUB));
                }
                card.addView(box);

                TextView ready = Ui.text(this, getString(R.string.downloads_ready), 12, Ui.SUB);
                ready.setLayoutParams(Ui.margins(this, 10));
                card.addView(ready);

                Button del = Ui.actionButton(this, getString(R.string.action_delete), false, v -> confirmDelete(item));
                del.setTextColor(Ui.WARN);
                LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
                dlp.setMargins(0, Ui.dp(this, 10), 0, 0);
                del.setLayoutParams(dlp);
                card.addView(del);
            }

            card.setOnClickListener(v -> {
                expandedUri = expanded ? null : item.uri;
                if (expandedUri != null && !metaCache.containsKey(expandedUri)) {
                    inspectAsync(expandedUri);
                }
                renderTab();
            });
            content.addView(card);
        }
    }

    /** One aligned monospace row inside the meta.json box (docs/screenshots/03). */
    private LinearLayout metaRow(String key, String value, int keyColor, int valueColor) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setLayoutParams(Ui.margins(this, 6));

        TextView k = Ui.text(this, key, 12, keyColor);
        k.setTypeface(Typeface.MONOSPACE);
        LinearLayout.LayoutParams klp = new LinearLayout.LayoutParams(
                Ui.dp(this, 112), LinearLayout.LayoutParams.WRAP_CONTENT);
        k.setLayoutParams(klp);
        row.addView(k);

        TextView v = Ui.text(this, value, 12, valueColor);
        v.setTypeface(Typeface.MONOSPACE);
        v.setSingleLine(true);
        v.setEllipsize(TextUtils.TruncateAt.END);
        v.setLayoutParams(Ui.weighted());
        row.addView(v);
        return row;
    }

    private static String shaShort(String sha) {
        if (sha == null || sha.isEmpty()) return "-";
        return sha.length() > 16 ? sha.substring(0, 16) + "\u2026" : sha;
    }

    /** Left-to-right wash over the GPU card photo: text stays sharp on the left, chip peeks through on the right. */
    private GradientDrawable circuitGradient() {
        int[] colors;
        if (Ui.IS_LIGHT) {
            colors = new int[] {0xF0E5F2EA, 0xD8E5F2EA, 0x8CE5F2EA};
        } else if (Prefs.THEME_CLASSIC.equals(Prefs.theme(this))) {
            int rgb = Ui.ACCENT_SOFT & 0x00FFFFFF;
            colors = new int[] {(0xF0 << 24) | rgb, (0xD8 << 24) | rgb, (0x8C << 24) | rgb};
        } else {
            colors = new int[] {0xF009150F, 0xD80B1711, 0x8C0B1711};
        }
        return new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT, colors);
    }

    private void refreshDownloads() {
        new Thread(() -> {
            List<SavedDrivers.Item> items = SavedDrivers.list(getApplicationContext());
            runOnUiThread(() -> {
                if (isFinishing() || isDestroyed()) return;
                savedItems = items;
                if (TAB_DOWNLOADS.equals(currentTab)) {
                    content.removeAllViews();
                    renderDownloadsTab();
                }
            });
        }, "downloads-scan").start();
    }

    private void inspectAsync(Uri uri) {
        new Thread(() -> {
            SavedDrivers.MetaInfo info = SavedDrivers.inspectMeta(getApplicationContext(), uri);
            runOnUiThread(() -> {
                if (isFinishing() || isDestroyed()) return;
                metaCache.put(uri, info);
                if (TAB_DOWNLOADS.equals(currentTab)) {
                    content.removeAllViews();
                    renderDownloadsTab();
                }
            });
        }, "meta-inspect").start();
    }

    private void confirmDelete(SavedDrivers.Item item) {
        new AlertDialog.Builder(this)
                .setTitle(getString(R.string.delete_title, item.name))
                .setMessage(getString(R.string.delete_body))
                .setPositiveButton(getString(R.string.action_delete), (d, w) -> {
                    boolean ok = SavedDrivers.delete(this, item.uri);
                    metaCache.remove(item.uri);
                    expandedUri = null;
                    Toast.makeText(this,
                            ok ? getString(R.string.deleted_ok) : getString(R.string.deleted_fail),
                            Toast.LENGTH_SHORT).show();
                    refreshDownloads();
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    private void renderSettingsTab() {
        content.addView(Ui.title(this, getString(R.string.settings_title), 25));

        LinearLayout themeCard = settingsCard(getString(R.string.settings_theme), getString(R.string.settings_theme_hint));
        themeCard.addView(segmentedRow(
                new String[][] {
                    {Prefs.THEME_EMERALD, getString(R.string.theme_emerald)},
                    {Prefs.THEME_LIGHT, getString(R.string.theme_light)},
                    {Prefs.THEME_CLASSIC, getString(R.string.theme_classic)},
                },
                Prefs.theme(this),
                choice -> {
                    Prefs.setTheme(this, choice);
                    recreate();
                }));
        content.addView(themeCard);

        LinearLayout langCard = settingsCard(getString(R.string.settings_lang), getString(R.string.settings_lang_hint));
        langCard.addView(segmentedRow(
                new String[][] {
                    {Prefs.LANG_SYSTEM, getString(R.string.lang_system)},
                    {Prefs.LANG_ES, "Español"},
                    {Prefs.LANG_EN, "English"},
                },
                Prefs.lang(this),
                choice -> {
                    Prefs.setLang(this, choice);
                    recreate();
                }));
        content.addView(langCard);

        int count = GitHubReleases.cacheCount();
        String cacheLine = getResources().getQuantityString(R.plurals.cache_sources_count, count, count);
        LinearLayout cacheCard = settingsCard(getString(R.string.settings_cache), cacheLine);
        Button clearBtn = Ui.actionButton(this, getString(R.string.action_clear_cache), false, v -> {
            GitHubReleases.clearCache();
            Toast.makeText(this, getString(R.string.cache_cleared), Toast.LENGTH_SHORT).show();
            renderTab();
        });
        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        clp.setMargins(0, Ui.dp(this, 10), 0, 0);
        clearBtn.setLayoutParams(clp);
        cacheCard.addView(clearBtn);
        content.addView(cacheCard);

        LinearLayout aboutCard = settingsCard(
                getString(R.string.settings_about),
                getString(R.string.settings_about_body));
        content.addView(aboutCard);
    }

    private LinearLayout settingsCard(String title, String subtitle) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(Ui.cardBackground(this));
        int p = Ui.dp(this, 16);
        card.setPadding(p, p, p, p);
        card.setLayoutParams(Ui.margins(this, 14));
        card.addView(Ui.title(this, title, 16));
        TextView sub = Ui.text(this, subtitle, 13, Ui.SUB);
        sub.setLayoutParams(Ui.margins(this, 4));
        card.addView(sub);
        return card;
    }

    private interface ChoiceListener { void onSelect(String value); }

    private LinearLayout segmentedRow(String[][] options, String selected, ChoiceListener listener) {
        LinearLayout bar = new LinearLayout(this);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setBackground(Ui.badgeBackground(this, Ui.SURFACE_ALT, Ui.STROKE));
        bar.setPadding(Ui.dp(this, 4), Ui.dp(this, 4), Ui.dp(this, 4), Ui.dp(this, 4));
        bar.setLayoutParams(Ui.margins(this, 12));
        for (String[] opt : options) {
            boolean active = opt[0].equals(selected);
            Button b = new Button(this);
            b.setText(opt[1]);
            b.setAllCaps(false);
            b.setTextSize(12);
            b.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
            b.setTextColor(active ? Ui.BTN_TEXT_DARK : Ui.SUB);
            b.setBackground(Ui.badgeBackground(this, active ? Ui.ACCENT : 0x00000000, 0));
            b.setMinimumHeight(Ui.dp(this, 36));
            b.setPadding(Ui.dp(this, 6), Ui.dp(this, 6), Ui.dp(this, 6), Ui.dp(this, 6));
            b.setStateListAnimator(null);
            b.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));
            b.setOnClickListener(v -> { if (!active) listener.onSelect(opt[0]); });
            bar.addView(b);
        }
        return bar;
    }

    private void openSource(String[] s) {
        Intent i = new Intent(this, SourceActivity.class);
        i.putExtra(SourceActivity.EXTRA_REPO, s[0]);
        i.putExtra(SourceActivity.EXTRA_LABEL, s[1]);
        startActivity(i);
    }

    private static String mb(long bytes) {
        return bytes >= 1 << 20 ? String.format(Locale.US, "%.1f MB", bytes / 1048576.0)
                : String.format(Locale.US, "%.0f KB", bytes / 1024.0);
    }
}