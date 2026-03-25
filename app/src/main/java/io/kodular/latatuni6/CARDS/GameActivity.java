package io.kodular.latatuni6.CARDS;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class GameActivity extends AppCompatActivity {

    private static final String PREFS_NAME = "SeqoraXPrefs";
    private static final String KEY_HISTORY = "history";
    private static final String KEY_BEST = "best_level";
    private static final int TILE_COUNT = 4;
    private static final int INITIAL_SEQ_LENGTH = 3;
    private static final long SHOW_DELAY = 600L;
    private static final long BETWEEN_DELAY = 300L;

    private CardView[] tiles;
    private TextView tvLevel, tvSeqLength, tvBest, tvStatus, tvProgress;

    private List<Integer> sequence = new ArrayList<>();
    private int playerIndex = 0;
    private int level = 1;
    private boolean playerTurn = false;

    private Handler handler = new Handler(Looper.getMainLooper());
    private Random random = new Random();

    // Accent color per tile
    private int[] tileColors = {
            0xFF7C4DFF, // purple
            0xFF00BCD4, // cyan
            0xFFFF6D00, // orange
            0xFF00E676  // green
    };
    private int colorDefault = 0xFF252545;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_game);

        tvLevel = findViewById(R.id.tvLevel);
        tvSeqLength = findViewById(R.id.tvSeqLength);
        tvBest = findViewById(R.id.tvBest);
        tvStatus = findViewById(R.id.tvStatus);
        tvProgress = findViewById(R.id.tvProgress);

        tiles = new CardView[]{
                findViewById(R.id.tile0),
                findViewById(R.id.tile1),
                findViewById(R.id.tile2),
                findViewById(R.id.tile3)
        };

        for (int i = 0; i < TILE_COUNT; i++) {
            final int idx = i;
            tiles[i].setOnClickListener(v -> onTileTapped(idx));
        }

        loadBest();
        startGame();
    }

    private void startGame() {
        sequence.clear();
        level = 1;
        playerIndex = 0;
        playerTurn = false;
        buildSequence(INITIAL_SEQ_LENGTH);
        updateHeader();
        setTilesEnabled(false);
        handler.postDelayed(this::playSequence, 800);
    }

    private void buildSequence(int length) {
        sequence.clear();
        for (int i = 0; i < length; i++) {
            sequence.add(random.nextInt(TILE_COUNT));
        }
    }

    private void playSequence() {
        tvStatus.setText("Watch the sequence...");
        setTilesEnabled(false);
        playerTurn = false;
        playStep(0);
    }

    private void playStep(int idx) {
        if (idx >= sequence.size()) {
            handler.postDelayed(() -> {
                tvStatus.setText("Your turn! Repeat the sequence");
                playerIndex = 0;
                playerTurn = true;
                setTilesEnabled(true);
                updateProgress();
            }, BETWEEN_DELAY);
            return;
        }

        int tileIdx = sequence.get(idx);
        handler.postDelayed(() -> {
            flashTile(tileIdx, () -> playStep(idx + 1));
        }, idx == 0 ? 0 : BETWEEN_DELAY);
    }

    private void flashTile(int tileIdx, Runnable onDone) {
        setTileHighlight(tileIdx, true);
        handler.postDelayed(() -> {
            setTileHighlight(tileIdx, false);
            handler.postDelayed(onDone, 100);
        }, SHOW_DELAY);
    }

    private void setTileHighlight(int tileIdx, boolean on) {
        if (on) {
            tiles[tileIdx].setCardBackgroundColor(tileColors[tileIdx]);
        } else {
            tiles[tileIdx].setCardBackgroundColor(colorDefault);
        }
    }

    private void onTileTapped(int tileIdx) {
        if (!playerTurn) return;

        int expected = sequence.get(playerIndex);

        // Brief tap feedback
        setTileHighlight(tileIdx, true);
        handler.postDelayed(() -> setTileHighlight(tileIdx, false), 150);

        if (tileIdx == expected) {
            playerIndex++;
            updateProgress();

            if (playerIndex == sequence.size()) {
                // Level complete
                playerTurn = false;
                setTilesEnabled(false);
                level++;
                updateBest(level - 1);
                tvStatus.setText("✅ Correct! Next level...");
                updateHeader();
                // Add one more tile to sequence
                sequence.add(random.nextInt(TILE_COUNT));
                handler.postDelayed(this::playSequence, 1200);
            }
        } else {
            // Wrong tap
            playerTurn = false;
            setTilesEnabled(false);
            updateBest(level);
            saveToHistory(level);
            flashWrongTile(tileIdx);
        }
    }

    private void flashWrongTile(int tileIdx) {
        tiles[tileIdx].setCardBackgroundColor(0xFFFF1744);
        handler.postDelayed(() -> {
            tiles[tileIdx].setCardBackgroundColor(colorDefault);
            goToGameOver();
        }, 600);
    }

    private void goToGameOver() {
        Intent intent = new Intent(this, GameOverActivity.class);
        intent.putExtra("level", level);
        intent.putExtra("best", getBest());
        startActivity(intent);
        finish();
    }

    private void updateHeader() {
        tvLevel.setText(String.valueOf(level));
        tvSeqLength.setText(String.valueOf(sequence.size()));
        tvBest.setText(String.valueOf(getBest()));
    }

    private void updateProgress() {
        tvProgress.setText("Tap: " + playerIndex + " / " + sequence.size());
    }

    private void setTilesEnabled(boolean enabled) {
        for (CardView tile : tiles) {
            tile.setEnabled(enabled);
            tile.setAlpha(enabled ? 1.0f : 0.7f);
        }
    }

    // ── SharedPreferences ──────────────────────────────────────────

    private void loadBest() {
        tvBest.setText(String.valueOf(getBest()));
    }

    private int getBest() {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        return prefs.getInt(KEY_BEST, 0);
    }

    private void updateBest(int lvl) {
        int current = getBest();
        if (lvl > current) {
            getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
                    .edit().putInt(KEY_BEST, lvl).apply();
        }
    }

    private void saveToHistory(int lvl) {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        String existing = prefs.getString(KEY_HISTORY, "");
        String entry = "Level " + lvl + " | " + getCurrentDate();
        String updated;
        if (existing.isEmpty()) {
            updated = entry;
        } else {
            String[] parts = existing.split(",");
            List<String> list = new ArrayList<>();
            list.add(entry);
            for (String p : parts) {
                list.add(p.trim());
            }
            if (list.size() > 20) list = list.subList(0, 20);
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < list.size(); i++) {
                if (i > 0) sb.append(", ");
                sb.append(list.get(i));
            }
            updated = sb.toString();
        }
        prefs.edit().putString(KEY_HISTORY, updated).apply();
    }

    private String getCurrentDate() {
        java.util.Calendar cal = java.util.Calendar.getInstance();
        return (cal.get(java.util.Calendar.MONTH) + 1) + "/"
                + cal.get(java.util.Calendar.DAY_OF_MONTH) + "/"
                + cal.get(java.util.Calendar.YEAR);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        handler.removeCallbacksAndMessages(null);
    }
}
