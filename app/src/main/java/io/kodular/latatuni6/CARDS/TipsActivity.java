package io.kodular.latatuni6.CARDS;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;

public class TipsActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tips);
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
    }
}
