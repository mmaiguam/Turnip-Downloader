package io.github.turnipdownloader;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.List;
import java.util.Locale;

/** One source's releases page: its driver zips, which GPU each is for, one tap to download. */
public final class SourceActivity extends Activity {

    static final String EXTRA_REPO = "repo";
    static final String EXTRA_LABEL = "label";

    private final Handler ui = new Handler(Looper.getMainLooper());
    private LinearLayout root;
    private String repo, label;

    private List<GitHubReleases.Release> releases;
    private String error;
    private boolean loading;

    // The download in progress, if any: its page polls these two numbers.
    private volatile long done, total;
    private volatile boolean downloading;
    private ProgressBar bar;
    private TextView barText;

    private final Runnable poll = new Runnable() {
        @Override public void run() {
            if (!downloading) return;
            if (bar != null) {
                int pct = total > 0 ? (int) Math.min(1000, done * 1000 / total) : 0;
                bar.setProgress(pct);
                barText.setText("Downloading… " + mb(done) + (total > 0 ? " of " + mb(total) : ""));
            }
            ui.postDelayed(this, 150);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        repo = getIntent().getStringExtra(EXTRA_REPO);
        label = getIntent().getStringExtra(EXTRA_LABEL);
        if (repo == null) repo = "";
        if (label == null) label = repo;

        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Ui.BG);
        int pad = Ui.dp(this, 18);
        root.setPadding(pad, pad, pad, pad);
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
            final List<GitHubReleases.Release> result = got;
            final String failure = fail;
            ui.post(() -> {
                if (isFinishing() || isDestroyed()) return;
                loading = false;
                releases = result;
                error = failure;
                render();
            });
        }, "driver-releases").start();
    }

    private void render() {
        root.removeAllViews();
        bar = null;
        barText = null;

        // Header: back, then the source's label over its address.
        LinearLayout head = new LinearLayout(this);
        head.setOrientation(LinearLayout.HORIZONTAL);
        head.setGravity(Gravity.CENTER_VERTICAL);
        TextView back = Ui.title(this, "←", 24);
        back.setPadding(0, 0, Ui.dp(this, 14), 0);
        back.setClickable(true);
        back.setOnClickListener(v -> finish());
        head.addView(back);
        LinearLayout titles = new LinearLayout(this);
        titles.setOrientation(LinearLayout.VERTICAL);
        titles.addView(Ui.title(this, label, 22));
        titles.addView(Ui.text(this, "github.com/" + repo, 14, Ui.SUB));
        head.addView(titles);
        root.addView(head);

        if (downloading) {
            TextView now = Ui.title(this, "Downloading", 16);
            now.setLayoutParams(Ui.margins(this, 18));
            root.addView(now);
            bar = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
            bar.setMax(1000);
            bar.setLayoutParams(Ui.margins(this, 8));
            root.addView(bar);
            barText = Ui.text(this, "Downloading…", 14, Ui.SUB);
            barText.setLayoutParams(Ui.margins(this, 6));
            root.addView(barText);
        }

        if (loading) {
            TextView t = Ui.text(this, "Reading the releases of " + repo + "…", 15, Ui.SUB);
            t.setLayoutParams(Ui.margins(this, 20));
            root.addView(t);
            ProgressBar p = new ProgressBar(this);
            p.setLayoutParams(Ui.margins(this, 12));
            root.addView(p);
            return;
        }
        if (error != null) {
            TextView t = Ui.text(this, repo + ": " + error, 15, Ui.WARN);
            t.setLayoutParams(Ui.margins(this, 20));
            root.addView(t);
            root.addView(Ui.button(this, "Try again", v -> load()));
            return;
        }
        if (releases == null || releases.isEmpty()) {
            TextView t = Ui.text(this, "This source has no driver zips in its releases.", 15, Ui.SUB);
            t.setLayoutParams(Ui.margins(this, 20));
            root.addView(t);
            root.addView(Ui.button(this, "Try again", v -> load()));
            return;
        }

        String gpu = GpuProbe.name(), fam = GpuProbe.family();
        if (gpu != null) {
            String line = fam == null ? "This phone's GPU is " + gpu + "."
                    : DriverMatch.MALI.equals(fam) ? "This phone's GPU is " + gpu + ". Look for PanVK builds for Mali and Immortalis."
                    : "This phone's GPU is " + gpu + ". Look for drivers made for Adreno " + fam + ".";
            TextView t = Ui.text(this, line, 15, Ui.SUB);
            t.setLayoutParams(Ui.margins(this, 16));
            root.addView(t);
        }

        String about = Sources.ABOUT.get(repo);
        if (about != null) {
            TextView t = Ui.text(this, about, 14, Ui.SUB);
            t.setLayoutParams(Ui.margins(this, 8));
            root.addView(t);
        }

        for (GitHubReleases.Release r : releases) {
            TextView t = Ui.title(this, r.title, 18);
            t.setLayoutParams(Ui.margins(this, 22));
            root.addView(t);

            String meta = day(r.date) + (r.prerelease ? "  ·  test build" : "");
            if (!meta.trim().isEmpty()) {
                TextView m = Ui.text(this, meta, 13, Ui.SUB);
                root.addView(m);
            }
            String notes = r.notes == null ? "" : r.notes.trim();
            if (!notes.isEmpty()) {
                if (notes.length() > 600) notes = notes.substring(0, 600) + "…";
                TextView n = Ui.text(this, notes, 13, Ui.SUB);
                n.setLayoutParams(Ui.margins(this, 6));
                root.addView(n);
            }

            for (GitHubReleases.Asset a : r.assets) root.addView(assetRow(a));
        }
    }

    private LinearLayout assetRow(GitHubReleases.Asset a) {
        String fam = GpuProbe.family();
        String gpu = GpuProbe.name();
        String words = DriverMatch.words(a.gpus);
        StringBuilder line = new StringBuilder();
        line.append(mb(a.size));
        if (!words.isEmpty()) line.append("  ·  for ").append(words);
        if (DriverMatch.otherGpu(a.gpus, fam)) {
            line.append("\nNot made for this phone's ").append(gpu == null ? "GPU" : gpu).append(": it may not work.");
        } else if (fam != null && a.gpus.contains(fam)) {
            line.append("\nMade for your ").append(gpu).append(".");
        }

        LinearLayout row = Ui.row(this, a.name, line.toString(), v -> onAssetTap(a));
        // The compatibility line deserves its own colour; tint the subtitle view.
        if (row.getChildCount() > 1 && row.getChildAt(1) instanceof TextView) {
            TextView sub = (TextView) row.getChildAt(1);
            if (DriverMatch.otherGpu(a.gpus, fam)) sub.setTextColor(Ui.WARN);
            else if (fam != null && a.gpus.contains(fam)) sub.setTextColor(Ui.ACCENT);
        }
        LinearLayout.LayoutParams p = Ui.margins(this, 10);
        row.setLayoutParams(p);
        return row;
    }

    private void onAssetTap(GitHubReleases.Asset a) {
        if (downloading) {
            toast("Wait for the current download to finish");
            return;
        }
        if (a.size > Downloader.MAX_ZIP) {
            toast("That file is larger than 512 MB, so it is no driver package");
            return;
        }
        String fam = GpuProbe.family();
        if (DriverMatch.otherGpu(a.gpus, fam)) {
            new AlertDialog.Builder(this)
                    .setTitle("Download " + a.name + "?")
                    .setMessage("It is made for " + DriverMatch.words(a.gpus) + ". This phone's GPU is "
                            + GpuProbe.name() + ", so it may not work. You can delete the zip afterwards.")
                    .setPositiveButton("Download", (d, w) -> startDownload(a))
                    .setNegativeButton("Cancel", null)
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
                if (failure != null) toast("Not downloaded: " + failure);
                else toast("Saved to Download/TurnipDownloader/" + result);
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

    private static String day(String date) {
        return date != null && date.length() >= 10 ? date.substring(0, 10) : "";
    }
}
