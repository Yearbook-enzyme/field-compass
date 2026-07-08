package org.fieldcompass.app;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Typeface;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

public final class PermissionsRationaleActivity extends Activity {
    private static final int BG = 0xFF101613;
    private static final int PANEL = 0xFF18221E;
    private static final int TEXT = 0xFFEAF3EC;
    private static final int MUTED = 0xFFAAB8AF;
    private static final int ACCENT = 0xFF9AD7A8;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(BG);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(20), dp(28), dp(20), dp(28));
        scroll.addView(root);

        root.addView(text("Field Compass Health Data", 28, TEXT, true));
        root.addView(text("Local-only permission rationale", 14, MUTED, false));

        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setBackgroundColor(PANEL);
        box.setPadding(dp(15), dp(14), dp(15), dp(14));
        LinearLayout.LayoutParams boxParams = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        boxParams.setMargins(0, dp(16), 0, dp(12));
        box.setLayoutParams(boxParams);

        box.addView(text("What Field Compass reads", 14, ACCENT, true));
        box.addView(text("• Steps: to treat movement as evidence.\n• Sleep sessions: to treat recent sleep as rest/evidence.\n\nWhat it does not do:\n• no cloud sync\n• no account\n• no medical diagnosis\n• no hidden health score\n• no data sale or analytics", 16, TEXT, false));
        root.addView(box);

        root.addView(text("Health data is stored only in this app's local SharedPreferences snapshot and JSON backup. You can revoke Health Connect permissions in Android settings any time.", 14, MUTED, false));

        Button close = new Button(this);
        close.setText("Close");
        close.setAllCaps(false);
        close.setTextColor(TEXT);
        close.setBackgroundColor(PANEL);
        close.setOnClickListener(view -> finish());
        root.addView(close);

        setContentView(scroll);
    }

    private TextView text(String value, int sp, int color, boolean bold) {
        TextView tv = new TextView(this);
        tv.setText(value);
        tv.setTextSize(sp);
        tv.setTextColor(color);
        tv.setPadding(0, dp(6), 0, dp(6));
        if (bold) {
            tv.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        }
        return tv;
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
