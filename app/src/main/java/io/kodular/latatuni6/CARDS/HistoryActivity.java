package io.kodular.latatuni6.CARDS;

import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

public class HistoryActivity extends AppCompatActivity {

    private static final String PREFS_NAME = "SeqoraXPrefs";
    private static final String KEY_HISTORY = "history";

    private LinearLayout layoutHistory;
    private LinearLayout layoutEmpty;
    private View scrollHistory;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        layoutHistory = findViewById(R.id.layoutHistory);
        layoutEmpty = findViewById(R.id.layoutEmpty);
        scrollHistory = findViewById(R.id.scrollHistory);

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        findViewById(R.id.btnClear).setOnClickListener(v -> confirmClear());

        loadHistory();
    }

    private void loadHistory() {
        layoutHistory.removeAllViews();
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        String raw = prefs.getString(KEY_HISTORY, "");

        if (raw.isEmpty()) {
            showEmpty(true);
            return;
        }

        showEmpty(false);
        String[] entries = raw.split(",");

        for (int i = 0; i < entries.length; i++) {
            String entry = entries[i].trim();
            if (entry.isEmpty()) continue;

            CardView card = new CardView(this);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT);
            params.setMargins(0, 0, 0, dpToPx(10));
            card.setLayoutParams(params);
            card.setCardBackgroundColor(0xFF1A1A2E);
            card.setRadius(dpToPx(12));
            card.setCardElevation(dpToPx(2));

            LinearLayout inner = new LinearLayout(this);
            inner.setOrientation(LinearLayout.HORIZONTAL);
            inner.setGravity(Gravity.CENTER_VERTICAL);
            int pad = dpToPx(14);
            inner.setPadding(pad, pad, pad, pad);

            // Number badge
            TextView badge = new TextView(this);
            badge.setText(String.valueOf(i + 1));
            badge.setTextColor(0xFF7C4DFF);
            badge.setTextSize(13);
            badge.setTypeface(null, android.graphics.Typeface.BOLD);
            LinearLayout.LayoutParams badgeParams = new LinearLayout.LayoutParams(
                    dpToPx(32), dpToPx(32));
            badgeParams.setMarginEnd(dpToPx(12));
            badge.setLayoutParams(badgeParams);
            badge.setGravity(Gravity.CENTER);
            badge.setBackground(buildBadgeBg());

            // Entry text
            TextView tv = new TextView(this);
            tv.setText(entry);
            tv.setTextColor(0xFFCCCCEE);
            tv.setTextSize(14);
            LinearLayout.LayoutParams tvParams = new LinearLayout.LayoutParams(
                    0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
            tv.setLayoutParams(tvParams);

            inner.addView(badge);
            inner.addView(tv);
            card.addView(inner);
            layoutHistory.addView(card);
        }
    }

    private android.graphics.drawable.GradientDrawable buildBadgeBg() {
        android.graphics.drawable.GradientDrawable gd = new android.graphics.drawable.GradientDrawable();
        gd.setShape(android.graphics.drawable.GradientDrawable.OVAL);
        gd.setColor(0xFF3D2080);
        return gd;
    }

    private void showEmpty(boolean empty) {
        layoutEmpty.setVisibility(empty ? View.VISIBLE : View.GONE);
        scrollHistory.setVisibility(empty ? View.GONE : View.VISIBLE);
    }

    private void confirmClear() {
        new AlertDialog.Builder(this)
                .setTitle("Delete History")
                .setMessage("Are you sure you want to delete all history?")
                .setPositiveButton("Delete", (d, w) -> clearHistory())
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void clearHistory() {
        getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
                .edit().remove(KEY_HISTORY).apply();
        loadHistory();
    }

    private int dpToPx(int dp) {
        float density = getResources().getDisplayMetrics().density;
        return Math.round(dp * density);
    }
}
