package org.fieldcompass.app;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

public final class MainActivity extends Activity {
    private static final int BG = 0xFF101613;
    private static final int PANEL = 0xFF18221E;
    private static final int TEXT = 0xFFEAF3EC;
    private static final int MUTED = 0xFFAAB8AF;
    private static final int ACCENT = 0xFF9AD7A8;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        OperatingState state = StateEngine.currentDemoState();

        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(BG);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(24), dp(32), dp(24), dp(32));
        scroll.addView(root);

        TextView title = text("Field Compass", 30, TEXT, true);
        root.addView(title);

        TextView subtitle = text("Participation-first operating conditions", 15, MUTED, false);
        subtitle.setPadding(0, dp(4), 0, dp(24));
        root.addView(subtitle);

        root.addView(section("Current State", state.name));
        root.addView(section("Confidence", state.confidence));
        root.addView(listSection("Evidence", state.evidence));
        root.addView(listSection("Missing Data", state.missingData));
        root.addView(section("Doorway", state.doorway));

        LinearLayout buttons = new LinearLayout(this);
        buttons.setOrientation(LinearLayout.VERTICAL);
        buttons.setPadding(0, dp(20), 0, 0);
        root.addView(buttons);

        buttons.addView(button("Mark doorway done"));
        buttons.addView(button("This feels wrong"));
        buttons.addView(button("I ate"));
        buttons.addView(button("I need rest"));

        setContentView(scroll);
    }

    private LinearLayout section(String label, String value) {
        LinearLayout box = box();

        TextView l = text(label.toUpperCase(), 12, ACCENT, true);
        TextView v = text(value, 19, TEXT, false);
        v.setPadding(0, dp(6), 0, 0);

        box.addView(l);
        box.addView(v);
        return box;
    }

    private LinearLayout listSection(String label, java.util.List<String> items) {
        LinearLayout box = box();
        box.addView(text(label.toUpperCase(), 12, ACCENT, true));

        for (String item : items) {
            TextView row = text("• " + item, 16, TEXT, false);
            row.setPadding(0, dp(8), 0, 0);
            box.addView(row);
        }

        return box;
    }

    private LinearLayout box() {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setBackgroundColor(PANEL);
        box.setPadding(dp(16), dp(14), dp(16), dp(14));

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        params.setMargins(0, 0, 0, dp(14));
        box.setLayoutParams(params);

        return box;
    }

    private Button button(String label) {
        Button button = new Button(this);
        button.setText(label);
        button.setAllCaps(false);
        button.setGravity(Gravity.CENTER);
        button.setTextColor(TEXT);
        button.setBackgroundColor(PANEL);

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        params.setMargins(0, 0, 0, dp(10));
        button.setLayoutParams(params);

        return button;
    }

    private TextView text(String value, int sp, int color, boolean bold) {
        TextView tv = new TextView(this);
        tv.setText(value);
        tv.setTextSize(sp);
        tv.setTextColor(color);
        if (bold) {
            tv.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        }
        return tv;
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
