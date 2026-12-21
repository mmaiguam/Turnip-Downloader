package io.github.turnipdownloader;

import android.app.Activity;
import android.app.AlertDialog;
import android.graphics.Typeface;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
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

/**
 * One source's releases page, laid out as Peanuts Native's driver page: one dark card per
 * release, its date (and file count, or its single file's size and GPU), a gold "Notes"
 * toggle, and a pill button per file: gold when the file is made for this phone's GPU (or
 * names none), muted dark with an orange "Not made for this phone's …" line when it is not.
 */
public final class SourceActivity extends Activity {

    static final String EXTRA_REPO = "repo";
    static final String EXTRA_LABEL = "label";

    private final Handler ui = new Handler(Looper.getMainLooper());
    private LinearLayout root;
    private String repo, label;

    private List<GitHubReleases.Release> releases;
    private String error;
    private boolean loading;
    private final Set<String> openNotes = new HashSet<>();   // releases whose notes are showing

    // The download in progress, if any: its page polls these two numbers.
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

        // Header: a back key in a rounded square, the source's label over its gold address.
        LinearLayout head = new LinearLayout(this);
        head.setOrientation(LinearLayout.HORIZONTAL);
        head.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout backBox = new LinearLayout(this);
        backBox.setBackground(Ui.pillBackground(this, Ui.MUTED_BG));
        LinearLayout.LayoutParams bb = new LinearLayout.LayoutParams(Ui.dp(this, 46), Ui.dp(this, 46));
        bb.setMargins(0, 0, Ui.dp(this, 14), 0);
        backBox.setLayoutParams(bb);
        backBox.setGravity(Gravity.CENTER);
        TextView back = Ui.title(this, "←", 22);
        backBox.addView(back);
        backBox.setClickable(true);
        backBox.setOnClickListener(v -> finish());
        head.addView(backBox);
        LinearLayout titles = new LinearLayout(this);
        titles.setOrientation(LinearLayout.VERTICAL);
        titles.addView(Ui.title(this, label, 24));
        TextView addr = Ui.text(this, "github.com/" + repo, 14, Ui.GOLD);
        addr.setLayoutParams(Ui.margins(this, 2));
        titles.addView(addr);
        head.addView(titles);
        root.addView(head);

        String about = Sources.ABOUT.get(repo);
        if (about != null) {
            TextView t = Ui.text(this, about, 16, Ui.TEXT);
            t.setLayoutParams(Ui.margins(this, 14));
            root.addView(t);
        }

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

        for (GitHubReleases.Release r : releases) root.addView(releaseCard(r));
    }

    /** One release: its card, with its notes and its files (a single file rides in the header). */
    private LinearLayout releaseCard(GitHubReleases.Release r) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(Ui.cardBackground(this));
        int padX = Ui.dp(this, 18), padY = Ui.dp(this, 14);
        card.setPadding(padX, padY, padX, padY);
        card.setLayoutParams(Ui.margins(this, 16));

        boolean single = r.assets.size() == 1;
        GitHubReleases.Asset only = single ? r.assets.get(0) : null;
        String notes = r.notes == null ? "" : r.notes.trim();
        String key = r.title + "@" + r.date;

        // The notes view exists before the header row, so the gold toggle can reach it.
        final TextView notesView;
        if (!notes.isEmpty()) {
            notesView = Ui.text(this, notes, 14, Ui.SUB);
            notesView.setLayoutParams(Ui.margins(this, 10));
            notesView.setVisibility(openNotes.contains(key) ? TextView.VISIBLE : TextView.GONE);
        } else {
            notesView = null;
        }

        LinearLayout head = new LinearLayout(this);
        head.setOrientation(LinearLayout.HORIZONTAL);
        head.setGravity(Gravity.CENTER_VERTICAL);

        LinearLayout left = new LinearLayout(this);
        left.setOrientation(LinearLayout.VERTICAL);
        left.setLayoutParams(Ui.weighted());
        left.addView(Ui.title(this, r.title, 19));
        String sub;
        if (single) {
            String words = DriverMatch.words(only.gpus);
            sub = Dates.shortDay(r.date) + ", " + mb(only.size) + (words.isEmpty() ? "" : ", for " + words) + ".";
        } else {
            sub = Dates.shortDay(r.date) + ", " + r.assets.size() + " files.";
        }
        TextView subView = Ui.text(this, sub, 14, Ui.SUB);
        subView.setLayoutParams(Ui.margins(this, 3));
        left.addView(subView);
        if (single && incompatible(only)) left.addView(notMadeLine());
        head.addView(left);

        if (notesView != null) {
            TextView toggle = Ui.text(this, "Notes", 15, Ui.GOLD);
            toggle.setTypeface(Typeface.DEFAULT_BOLD);
            toggle.setPadding(Ui.dp(this, 12), Ui.dp(this, 6), 0, Ui.dp(this, 6));
            toggle.setClickable(true);
            toggle.setOnClickListener(v -> {
                if (openNotes.remove(key)) notesView.setVisibility(TextView.GONE);
                else { openNotes.add(key); notesView.setVisibility(TextView.VISIBLE); }
            });
            head.addView(toggle);
        }
        if (single) head.addView(downloadButton(only));
        card.addView(head);

        if (notesView != null) card.addView(notesView);

        if (!single) {
            for (GitHubReleases.Asset a : r.assets) card.addView(assetRow(a));
        }
        return card;
    }

    /** One file of a multi-file release: its name over its size and GPU, its button at the right. */
    private LinearLayout assetRow(GitHubReleases.Asset a) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setLayoutParams(Ui.margins(this, 14));

        LinearLayout left = new LinearLayout(this);
        left.setOrientation(LinearLayout.VERTICAL);
        left.setLayoutParams(Ui.weighted());
        left.addView(Ui.title(this, a.name, 17));
        String words = DriverMatch.words(a.gpus);
        TextView size = Ui.text(this, mb(a.size) + (words.isEmpty() ? "" : ", for " + words) + ".", 14, Ui.SUB);
        size.setLayoutParams(Ui.margins(this, 3));
        left.addView(size);
        if (incompatible(a)) left.addView(notMadeLine());
        row.addView(left);

        row.addView(downloadButton(a));
        return row;
    }

    /** The orange verdict, exactly as the driver page words it. */
    private TextView notMadeLine() {
        TextView t = Ui.text(this, "● Not made for this phone's " + GpuProbe.name(), 15, Ui.WARN);
        t.setLayoutParams(Ui.margins(this, 4));
        return t;
    }

    /** Made for a different GPU than this phone's: the muted button and the warning line. */
    private boolean incompatible(GitHubReleases.Asset a) {
        return DriverMatch.otherGpu(a.gpus, GpuProbe.family());
    }

    /** Gold when the file is for this GPU (or names none), muted dark when it is not. */
    private Button downloadButton(GitHubReleases.Asset a) {
        boolean other = incompatible(a);
        Button b = new Button(this);
        b.setText("Download");
        b.setAllCaps(false);
        b.setTypeface(Typeface.DEFAULT_BOLD);
        b.setTextSize(15);
        b.setTextColor(other ? Ui.TEXT : Ui.BTN_TEXT_DARK);
        b.setBackground(Ui.pillBackground(this, other ? Ui.MUTED_BG : Ui.GOLD));
        b.setMinWidth(Ui.dp(this, 104));
        b.setMinHeight(Ui.dp(this, 48));
        b.setPadding(Ui.dp(this, 14), Ui.dp(this, 10), Ui.dp(this, 14), Ui.dp(this, 10));
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        p.setMargins(Ui.dp(this, 12), 0, 0, 0);
        b.setLayoutParams(p);
        b.setOnClickListener(v -> onAssetTap(a));
        return b;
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
        if (incompatible(a)) {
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
}
