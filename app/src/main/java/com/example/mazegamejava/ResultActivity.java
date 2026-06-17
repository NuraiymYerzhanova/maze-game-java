package com.example.mazegamejava;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

/**
 * ResultActivity — displayed when the player enters a room with value 0.
 * Provides Restart (new game) and Back to Menu options as required by the spec.
 */
public class ResultActivity extends AppCompatActivity {

    public static final String EXTRA_MOVES = "extra_moves";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_result);

        // Read move count passed from MainActivity
        int moves = getIntent().getIntExtra(EXTRA_MOVES, 0);

        // Bind views
        TextView tvMovesResult = findViewById(R.id.tvMovesResult);
        Button btnRestart = findViewById(R.id.btnRestart);
        Button btnBackMenu = findViewById(R.id.btnBackMenu);

        tvMovesResult.setText(String.valueOf(moves));

        // Restart — starts a brand new game directly (skips start screen)
        btnRestart.setOnClickListener(v -> {
            Intent intent = new Intent(ResultActivity.this, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish();
        });

        // Back to Menu — returns to the start screen
        btnBackMenu.setOnClickListener(v -> {
            Intent intent = new Intent(ResultActivity.this, StartActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish();
        });
    }
}