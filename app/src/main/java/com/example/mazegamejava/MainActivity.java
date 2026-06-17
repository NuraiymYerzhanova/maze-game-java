// Name: Nuraiym Yerzhanova, Student ID: 47151, Lab: 5 (Simple Maze Game)

package com.example.mazegamejava;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

/**
 * MainActivity — Core game screen for the Simple Maze Game.
 *
 * BITMASK ENCODING (per lab specification):
 *   1  (2^0) = LEFT  door open
 *   2  (2^1) = RIGHT door open
 *   4  (2^2) = UP    door open
 *   8  (2^3) = DOWN  door open
 *   16 (2^4) = START room marker (NOT a direction — must be ignored for door checks)
 *   0        = END / EXIT room — reaching this immediately finishes the game
 *
 * IMPORTANT — ONE-WAY MOVEMENT RULE:
 *   If room A allows moving RIGHT into room B, this does NOT mean room B
 *   automatically allows moving LEFT back into room A. Each room's bitmask
 *   is checked independently and doors are NOT assumed to be mirrored.
 *
 * MANDATORY MAZE (from lab specification, 4x4):
 *   {10,  8, 10,  9}
 *   {28,  1,  0, 12}
 *   {12, 10,  9, 13}
 *   { 6,  5,  6,  5}
 *
 *   Start room: [1][0] = 28 = 16(START) + 8(DOWN) + 4(UP)
 *   End room:   [1][2] = 0
 *   Verified solvable in 12 moves: DOWN,DOWN,RIGHT,UP,RIGHT,DOWN,RIGHT,UP,UP,UP,LEFT,DOWN
 */
public class MainActivity extends AppCompatActivity {

    // ── Bitmask constants (exact spec definition) ───────────────────────────
    private static final int LEFT  = 1;
    private static final int RIGHT = 2;
    private static final int UP    = 4;
    private static final int DOWN  = 8;
    private static final int START_MARKER = 16;

    // ── Mandatory maze grid from the lab specification ──────────────────────
    private final int[][] maze = {
            {10,  8, 10,  9},
            {28,  1,  0, 12},
            {12, 10,  9, 13},
            { 6,  5,  6,  5}
    };

    private final int ROWS = maze.length;
    private final int COLS = maze[0].length;

    // ── Player state ──────────────────────────────────────────────────────
    private int playerRow;
    private int playerCol;
    private int moveCount = 0;

    // ── UI references ────────────────────────────────────────────────────
    private TextView tvPosition;
    private TextView tvRoomValue;
    private TextView tvMoveCount;
    private TextView tvHint;
    private Button btnLeft;
    private Button btnRight;
    private Button btnUp;
    private Button btnDown;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Locate the start room by scanning for the START_MARKER bit (Lab 12 requirement)
        findStartRoom();

        // Bind views
        tvPosition  = findViewById(R.id.tvPosition);
        tvRoomValue = findViewById(R.id.tvRoomValue);
        tvMoveCount = findViewById(R.id.tvMoveCount);
        tvHint      = findViewById(R.id.tvHint);
        btnLeft     = findViewById(R.id.btnLeft);
        btnRight    = findViewById(R.id.btnRight);
        btnUp       = findViewById(R.id.btnUp);
        btnDown     = findViewById(R.id.btnDown);

        // Wire up click listeners
        btnLeft.setOnClickListener(v -> move(0, -1, LEFT));
        btnRight.setOnClickListener(v -> move(0, 1, RIGHT));
        btnUp.setOnClickListener(v -> move(-1, 0, UP));
        btnDown.setOnClickListener(v -> move(1, 0, DOWN));

        updateUI();
    }

    /**
     * Scans the maze grid for the room containing the START_MARKER bit (16)
     * and sets the player's starting position there.
     */
    private void findStartRoom() {
        for (int r = 0; r < ROWS; r++) {
            for (int c = 0; c < COLS; c++) {
                if ((maze[r][c] & START_MARKER) != 0) {
                    playerRow = r;
                    playerCol = c;
                    return;
                }
            }
        }
        // Fallback if no start marker found (should not happen with mandatory maze)
        playerRow = 0;
        playerCol = 0;
    }

    // ── Movement ──────────────────────────────────────────────────────────

    /**
     * Attempts to move the player in the given direction.
     *
     * One-way rule: only the CURRENT room's bitmask is checked. We never
     * check or assume the destination room allows moving back.
     *
     * @param dRow     row delta (-1 up, +1 down, 0 otherwise)
     * @param dCol     column delta (-1 left, +1 right, 0 otherwise)
     * @param doorBit  the bit flag representing this movement direction
     */
    private void move(int dRow, int dCol, int doorBit) {
        int currentValue = maze[playerRow][playerCol];

        // Strip the start marker bit so it never interferes with door checks
        int currentDoors = currentValue & ~START_MARKER;

        // Check if the current room's bitmask allows this direction
        if ((currentDoors & doorBit) == 0) {
            return; // door not open — invalid move, do nothing
        }

        int newRow = playerRow + dRow;
        int newCol = playerCol + dCol;

        // Boundary validation (mandatory) — block moves outside the grid
        // even if the bitmask would otherwise allow them
        if (newRow < 0 || newRow >= ROWS || newCol < 0 || newCol >= COLS) {
            return;
        }

        // Commit the move
        playerRow = newRow;
        playerCol = newCol;
        moveCount++;

        // Check win condition: entering a room with value 0 ends the game immediately
        if (maze[playerRow][playerCol] == 0) {
            navigateToResult();
            return;
        }

        updateUI();
    }

    // ── UI Update ─────────────────────────────────────────────────────────

    /**
     * Refreshes the room coordinate display and all 4 button states based
     * on the current room's bitmask (ignoring the start marker bit).
     */
    private void updateUI() {
        int rawValue = maze[playerRow][playerCol];
        int doorBits = rawValue & ~START_MARKER;

        // Display current room coordinates (Lab requirement: row/col)
        tvPosition.setText(getString(R.string.label_room, playerRow, playerCol));
        tvRoomValue.setText("val: " + rawValue);
        tvMoveCount.setText("MOVES: " + moveCount);

        // Update each button's enabled state and color based on the bitmask
        applyButtonState(btnLeft,  (doorBits & LEFT)  != 0 && playerCol > 0);
        applyButtonState(btnRight, (doorBits & RIGHT) != 0 && playerCol < COLS - 1);
        applyButtonState(btnUp,    (doorBits & UP)    != 0 && playerRow > 0);
        applyButtonState(btnDown,  (doorBits & DOWN)  != 0 && playerRow < ROWS - 1);
    }

    /**
     * Applies visual styling to a direction button based on whether
     * the corresponding door is available (Lab 13 requirement).
     */
    private void applyButtonState(Button btn, boolean doorOpen) {
        btn.setEnabled(doorOpen);
        if (doorOpen) {
            btn.setBackgroundTintList(ColorStateList.valueOf(getColor(R.color.btn_available)));
            btn.setTextColor(getColor(R.color.btn_text_available));
        } else {
            btn.setBackgroundTintList(ColorStateList.valueOf(getColor(R.color.btn_unavailable)));
            btn.setTextColor(getColor(R.color.btn_text_unavailable));
        }
    }

    // ── Navigation ────────────────────────────────────────────────────────

    private void navigateToResult() {
        Intent intent = new Intent(MainActivity.this, ResultActivity.class);
        intent.putExtra(ResultActivity.EXTRA_MOVES, moveCount);
        startActivity(intent);
        finish();
    }
}