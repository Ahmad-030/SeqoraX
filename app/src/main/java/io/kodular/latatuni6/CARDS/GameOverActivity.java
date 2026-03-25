package io.kodular.latatuni6.CARDS;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class GameOverActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_game_over);

        int level = getIntent().getIntExtra("level", 1);
        int best = getIntent().getIntExtra("best", 1);

        ((TextView) findViewById(R.id.tvResultLevel)).setText(String.valueOf(level));
        ((TextView) findViewById(R.id.tvResultBest)).setText(String.valueOf(best));

        findViewById(R.id.btnPlayAgain).setOnClickListener(v -> {
            startActivity(new Intent(this, GameActivity.class));
            finish();
        });

        findViewById(R.id.btnMenu).setOnClickListener(v -> {
            startActivity(new Intent(this, MenuActivity.class));
            finish();
        });
    }

    @Override
    public void onBackPressed() {
        startActivity(new Intent(this, MenuActivity.class));
        finish();
    }
}
