package io.github.turnipdownloader;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.graphics.Typeface;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public final class SourceActivity extends Activity {
    static final String EXTRA_REPO = "repo";
    static final String EXTRA_LABEL = "label";

    private final Handler ui = new Handler(Looper.getMainLooper());
    private LinearLayout root;
    private String repo, label;
    private List<GitHubReleases.Release> releases;
    private String error;
    private boolean loading;
    private final Set<String> openNotes = new HashSet<>();

    private volatile long done, total;
    private volatile boolean downloading;
    private ProgressBar bar;
    private TextView barText;

    private final Runnable poll = new Runnable() {
        @Override public void run() {
            if (!downloading) return;
            if (bar != null && barText != null) {
                int pct = total > 0 ? (int) Math.min(1000, done * 1000 / total) : 0;
                bar.setProgress(pct);
                String status = mb(done) + (total > 0 ? " / " + mb(total) : "");
                barText.setText(getString(R.string.downloading_progress, status));
            }
            ui.postDelayed(this, 150);
        }
    };

    @Override
    protected void attachBaseContext(Context newBase) {
        super.attachBaseContext(Prefs.wrapLocale(newBase));
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Ui.applyTheme(this);

        repo = getIntent().getStringExtra(EXTRA_REPO);
        label = getIntent().getStringExtra(EXTRA_LABEL);
        if (repo == null) repo = "";
        if (label == null) label = repo;

        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Ui.BG);
        int pad = Ui.dp(this, 18);
        root.setPadding(pad, Ui.dp(this, 16), pad, Ui.dp(this, 24));

        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(Ui.BG);
        scroll.addView(root);
        setContentView(scroll);

        releases = GitHubReleases.cached(repo);
        if (releases == null) load();
        else render();

        if (GpuProbe.name() == null) {
            new Thread(() -> {
                GpuProbe.probe();
                ui.post(() -> { if (!downloading) render(); });
            }, "gpu-probe").start();
        }
    }

    private void load() {
        loading = true;
        error = null;
        render();
        String theRepo = repo;
        new Thread(() -> {
            List<GitHubReleases.Release> got = null;
            String fail = null;
            try {
                got = GitHubReleases.list(theRepo);
                GitHubReleases.putCached(theRepo, got);
            } catch (Throwable e) {
                fail = GitHubReleases.why(e);
            }
            final List<GitHubReleases.Release> res = got;
            final String f = fail;
            ui.post(() -> {
                if (isFinishing() || isDestroyed()) return;
                loading = false;
                releases = res;
                error = f;
                render();
            });
        }, "releases-load").start();
    }

    private void render() {
        root.removeAllViews();

        TextView back = Ui.text(this, "‹  " + getString(R.string.action_back), 14.5f, Ui.ACCENT);
        back.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        back.setPadding(0, Ui.dp(this, 6), Ui.dp(this, 12), Ui.dp(this, 10));
        back.setOnClickListener(v -> finish());
        root.addView(back);

        root.addView(Ui.title(this, label, 23));
        TextView addr = Ui.text(this, "github.com/" + repo, 12.5f, Ui.SUB);
        addr.setLayoutParams(Ui.margins(this, 2));
        root.addView(addr);

        String about = Sources.about(this, repo);
        if (about != null && !about.isEmpty()) {
            TextView desc = Ui.text(this, about, 13.5f, Ui.SUB);
            desc.setLayoutParams(Ui.margins(this, 8));
            root.addView(desc);
        }

        if (downloading) {
            LinearLayout progCard = new LinearLayout(this);
            progCard.setOrientation(LinearLayout.VERTICAL);
            progCard.setBackground(Ui.cardBackground(this, false, Ui.ACCENT_SOFT, Ui.ACCENT_STROKE));
            int p = Ui.dp(this, 14);
            progCard.setPadding(p, p, p, p);
            progCard.setLayoutParams(Ui.margins(this, 14));

            barText = Ui.text(this, getString(R.string.downloading_progress, mb(done)), 13, Ui.TEXT);
            progCard.addView(barText);
            bar = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
            bar.setMax(1000);
            bar.setLayoutParams(Ui.margins(this, 8));
            progCard.addView(bar);
            root.addView(progCard);
        }

        if (loading) {
            TextView t = Ui.text(this, getString(R.string.loading_releases), 14, Ui.SUB);
            t.setLayoutParams(Ui.margins(this, 20));
            root.addView(t);
            ProgressBar p = new ProgressBar(this);
            p.setLayoutParams(Ui.margins(this, 12));
            root.addView(p);
            return;
        }
        if (error != null) {
            TextView t = Ui.text(this, repo + ": " + error, 14, Ui.WARN);
            t.setLayoutParams(Ui.margins(this, 20));
            root.addView(t);
            root.addView(Ui.button(this, getString(R.string.action_retry), v -> load()));
            return;
        }
        if (releases == null || releases.isEmpty()) {
            TextView t = Ui.text(this, getString(R.string.empty_releases), 14, Ui.SUB);
            t.setLayoutParams(Ui.margins(this, 20));
            root.addView(t);
            root.addView(Ui.button(this, getString(R.string.action_retry), v -> load()));
            return;
        }
        for (GitHubReleases.Release r : releases) root.addView(releaseCard(r));
    }

    private LinearLayout releaseCard(GitHubReleases.Release r) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(Ui.cardBackground(this));
        int px = Ui.dp(this, 16), py = Ui.dp(this, 14);
        card.setPadding(px, py, px, py);
        card.setLayoutParams(Ui.margins(this, 14));

        boolean single = r.assets.size() == 1;
        GitHubReleases.Asset only = single ? r.assets.get(0) : null;
        String notes = r.notes == null ? "" : r.notes.trim();
        String key = r.title + "@" + r.date;

        final TextView notesView;
        if (!notes.isEmpty()) {
            notesView = Ui.text(this, notes, 12.5f, Ui.SUB);
            notesView.setBackground(Ui.badgeBackground(this, Ui.SURFACE_ALT, Ui.STROKE));
            int np = Ui.dp(this, 10);
            notesView.setPadding(np, np, np, np);
            notesView.setLayoutParams(Ui.margins(this, 10));
            notesView.setVisibility(openNotes.contains(key) ? TextView.VISIBLE : TextView.GONE);
        } else {
            notesView = null;
        }

        // Full-width title & metadata (no squeeze from buttons)
        card.addView(Ui.title(this, r.title, 16.5f));

        String sub;
        if (single) {
            String words = DriverMatch.words(only.gpus);
            sub = Dates.shortDay(r.date) + " · " + mb(only.size) + (words.isEmpty() ? "" : " · " + words);
        } else {
            String filesLabel = getResources().getQuantityString(R.plurals.files_count, r.assets.size(), r.assets.size());
            sub = Dates.shortDay(r.date) + " · " + filesLabel;
        }
        TextView subView = Ui.text(this, sub, 12.5f, Ui.SUB);
        subView.setLayoutParams(Ui.margins(this, 4));
        card.addView(subView);

        if (single) {
            card.addView(gpuVerdict(only));
            // Clean right-aligned action row below metadata
            LinearLayout actions = new LinearLayout(this);
            actions.setOrientation(LinearLayout.HORIZONTAL);
            actions.setGravity(Gravity.CENTER_VERTICAL | Gravity.END);
            actions.setLayoutParams(Ui.margins(this, 12));
            if (notesView != null) actions.addView(notesToggle(key, notesView));
            actions.addView(downloadButton(only));
            card.addView(actions);
        } else if (notesView != null) {
            LinearLayout notesRow = new LinearLayout(this);
            notesRow.setOrientation(LinearLayout.HORIZONTAL);
            notesRow.setGravity(Gravity.END);
            notesRow.setLayoutParams(Ui.margins(this, 8));
            notesRow.addView(notesToggle(key, notesView));
            card.addView(notesRow);
        }

        if (notesView != null) card.addView(notesView);

        if (!single) {
            for (GitHubReleases.Asset a : r.assets) card.addView(assetBlock(a));
        }
        return card;
    }

    private TextView notesToggle(String key, TextView notesView) {
        TextView toggle = Ui.text(this, getString(R.string.action_notes), 13.5f, Ui.ACCENT);
        toggle.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        toggle.setPadding(Ui.dp(this, 12), Ui.dp(this, 8), Ui.dp(this, 14), Ui.dp(this, 8));
        toggle.setOnClickListener(v -> {
            if (openNotes.remove(key)) notesView.setVisibility(TextView.GONE);
            else { openNotes.add(key); notesView.setVisibility(TextView.VISIBLE); }
        });
        return toggle;
    }

    private LinearLayout assetBlock(GitHubReleases.Asset a) {
        LinearLayout block = new LinearLayout(this);
        block.setOrientation(LinearLayout.VERTICAL);
        block.setBackground(Ui.badgeBackground(this, Ui.SURFACE_ALT, Ui.STROKE));
        int p = Ui.dp(this, 12);
        block.setPadding(p, p, p, p);
        block.setLayoutParams(Ui.margins(this, 10));

        TextView name = Ui.title(this, a.name, 13f);
        name.setTypeface(Typeface.MONOSPACE, Typeface.BOLD);
        name.setSingleLine(true);
        name.setEllipsize(TextUtils.TruncateAt.MIDDLE);
        block.addView(name);

        String words = DriverMatch.words(a.gpus);
        TextView size = Ui.text(this, mb(a.size) + (words.isEmpty() ? "" : " · " + words), 12f, Ui.SUB);
        size.setLayoutParams(Ui.margins(this, 3));
        block.addView(size);

        LinearLayout bottomRow = new LinearLayout(this);
        bottomRow.setOrientation(LinearLayout.HORIZONTAL);
        bottomRow.setGravity(Gravity.CENTER_VERTICAL);
        bottomRow.setLayoutParams(Ui.margins(this, 8));

        TextView verdict = gpuVerdict(a);
        LinearLayout.LayoutParams vlp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        verdict.setLayoutParams(vlp);
        bottomRow.addView(verdict);

        bottomRow.addView(downloadButton(a));
        block.addView(bottomRow);
        return block;
    }

    private TextView gpuVerdict(GitHubReleases.Asset a) {
        boolean bad = incompatible(a);
        String gpuName = GpuProbe.name();
        TextView t;
        if (bad) {
            t = Ui.text(this, getString(R.string.incompatible_label, gpuName == null ? "GPU" : gpuName), 12, Ui.WARN);
            t.setBackground(Ui.badgeBackground(this, Ui.WARN_BG, Ui.WARN_STROKE));
            t.setPadding(Ui.dp(this, 8), Ui.dp(this, 3), Ui.dp(this, 8), Ui.dp(this, 3));
        } else {
            t = Ui.text(this, getString(R.string.compatible_label, gpuName == null ? "GPU" : gpuName), 12, Ui.ACCENT);
        }
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, Ui.dp(this, 5), 0, 0);
        t.setLayoutParams(lp);
        return t;
    }

    private boolean incompatible(GitHubReleases.Asset a) {
        return DriverMatch.otherGpu(a.gpus, GpuProbe.family());
    }

    private Button downloadButton(GitHubReleases.Asset a) {
        Button b = Ui.actionButton(this, getString(R.string.action_download), !incompatible(a), v -> onAssetTap(a));
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        p.setMargins(Ui.dp(this, 8), 0, 0, 0);
        b.setLayoutParams(p);
        return b;
    }

    private void onAssetTap(GitHubReleases.Asset a) {
        if (downloading) {
            toast(getString(R.string.download_wait));
            return;
        }
        if (a.size > Downloader.MAX_ZIP) {
            toast("File is larger than 512 MB");
            return;
        }
        if (incompatible(a)) {
            new AlertDialog.Builder(this)
                    .setTitle(getString(R.string.incompatible_title, a.name))
                    .setMessage(getString(R.string.incompatible_body, DriverMatch.words(a.gpus), GpuProbe.name()))
                    .setPositiveButton(getString(R.string.action_download), (d, w) -> startDownload(a))
                    .setNegativeButton(android.R.string.cancel, null)
                    .show();
        } else {
            startDownload(a);
        }
    }

    private void startDownload(GitHubReleases.Asset a) {
        downloading = true;
        done = 0;
        total = a.size;
        render();
        ui.post(poll);
        new Thread(() -> {
            String saved = null, fail = null;
            try {
                saved = Downloader.download(getApplicationContext(), a, (d, t) -> {
                    done = d;
                    if (t > 0) total = t;
                });
            } catch (Throwable e) {
                fail = GitHubReleases.why(e);
            }
            final String result = saved, failure = fail;
            downloading = false;
            ui.post(() -> {
                if (isFinishing() || isDestroyed()) return;
                if (failure != null) toast(getString(R.string.download_failed, failure));
                else toast(getString(R.string.download_saved, result));
                render();
            });
        }, "driver-download").start();
    }

    private void toast(String s) {
        Toast.makeText(this, s, Toast.LENGTH_LONG).show();
    }

    private static String mb(long bytes) {
        return bytes >= 1 << 20 ? String.format(Locale.US, "%.1f MB", bytes / 1048576.0)
                : String.format(Locale.US, "%.0f KB", bytes / 1024.0);
    }
}