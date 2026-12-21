package io.github.turnipdownloader;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

public final class MainActivity extends Activity {

    private TextView gpuView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Ui.BG);
        int pad = Ui.dp(this, 18);
        root.setPadding(pad, pad, pad, pad);

        root.addView(Ui.title(this, "GPU driver", 28));

        TextView onThisPhone = Ui.title(this, "ON THIS PHONE", 14);
        onThisPhone.setTextColor(Ui.GOLD);
        onThisPhone.setLayoutParams(Ui.margins(this, 18));
        root.addView(onThisPhone);

        LinearLayout gpuCard = new LinearLayout(this);
        gpuCard.setBackground(Ui.cardBackground(this));
        int gp = Ui.dp(this, 16);
        gpuCard.setPadding(gp, Ui.dp(this, 13), gp, Ui.dp(this, 13));
        gpuCard.setLayoutParams(Ui.margins(this, 10));
        gpuView = Ui.text(this, "Your GPU: detecting…", 16, Ui.TEXT);
        gpuCard.addView(gpuView);
        root.addView(gpuCard);

        TextView intro = Ui.text(this,
                "Download a custom Vulkan driver (Turnip and friends) for this phone's GPU. "
                        + "The zip is saved to Download/TurnipDownloader, ready to install from your emulator's driver picker. "
                        + "Nothing is downloaded until you tap a file.", 15, Ui.SUB);
        intro.setLayoutParams(Ui.margins(this, 10));
        root.addView(intro);

        TextView label = Ui.title(this, "ADD A DRIVER", 14);
        label.setTextColor(Ui.GOLD);
        label.setLayoutParams(Ui.margins(this, 22));
        root.addView(label);

        TextView hint = Ui.text(this, "Pick a source to see its releases:", 14, Ui.SUB);
        hint.setLayoutParams(Ui.margins(this, 6));
        root.addView(hint);

        for (String[] s : Sources.REPOS) {
            String about = Sources.ABOUT.get(s[0]);
            String line = (about == null ? "" : about + "\n") + "github.com/" + s[0];
            LinearLayout row = Ui.row(this, s[1], line, v -> openSource(s));
            LinearLayout.LayoutParams p = Ui.margins(this, 10);
            row.setLayoutParams(p);
            root.addView(row);
        }

        TextView footer = Ui.text(this,
                "Driver zips are published by their own repositories; their licences apply to what they publish. "
                        + "This app never bundles a driver and never loads one: it only downloads and checks the zip.",
                13, Ui.SUB);
        footer.setLayoutParams(Ui.margins(this, 14));
        root.addView(footer);

        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(Ui.BG);
        scroll.addView(root);
        setContentView(scroll);

        if (GpuProbe.name() != null) {
            showGpu();
        } else {
            new Thread(() -> {
                GpuProbe.probe();
                runOnUiThread(this::showGpu);
            }, "gpu-probe").start();
        }
    }

    private void showGpu() {
        String name = GpuProbe.name();
        String fam = GpuProbe.family();
        gpuView.setText(name == null ? "Your GPU: not reported by GLES"
                : "Your GPU: " + name + (fam == null ? "" : "  ·  look for " + fam + " drivers"));
    }

    private void openSource(String[] s) {
        Intent i = new Intent(this, SourceActivity.class);
        i.putExtra(SourceActivity.EXTRA_REPO, s[0]);
        i.putExtra(SourceActivity.EXTRA_LABEL, s[1]);
        startActivity(i);
    }
}
