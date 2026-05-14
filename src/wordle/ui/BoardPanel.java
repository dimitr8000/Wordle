package wordle.ui;

import wordle.model.GameState;
import wordle.model.GuessResult;
import wordle.model.LetterResult;
import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class BoardPanel extends JPanel {
    private static final int GAP = 5;
    private static final int TILE_DELAY_MS = 250;

    private final TilePanel[][] tiles;
    private final List<Timer> activeTimers = new ArrayList<>();

    public BoardPanel() {
        setLayout(new GridLayout(GameState.MAX_GUESSES, GameState.WORD_LENGTH, GAP, GAP));
        setBackground(Colors.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        tiles = new TilePanel[GameState.MAX_GUESSES][GameState.WORD_LENGTH];
        for (int row = 0; row < GameState.MAX_GUESSES; row++) {
            for (int col = 0; col < GameState.WORD_LENGTH; col++) {
                tiles[row][col] = new TilePanel();
                add(tiles[row][col]);
            }
        }
    }

    public void setCurrentInput(int row, String input) {
        for (int col = 0; col < GameState.WORD_LENGTH; col++) {
            if (col < input.length()) {
                tiles[row][col].setLetter(input.charAt(col));
            } else {
                tiles[row][col].clearLetter();
            }
        }
    }

    public void revealGuess(int row, GuessResult result, Runnable onComplete) {
        String word = result.getWord();
        LetterResult[] results = result.getResults();

        for (int col = 0; col < GameState.WORD_LENGTH; col++) {
            final int c = col;
            tiles[row][c].setLetter(word.charAt(c));
            Timer t = new Timer(TILE_DELAY_MS * col, e -> tiles[row][c].reveal(results[c]));
            t.setRepeats(false);
            t.start();
            activeTimers.add(t);
        }

        Timer done = new Timer(TILE_DELAY_MS * GameState.WORD_LENGTH, e -> onComplete.run());
        done.setRepeats(false);
        done.start();
        activeTimers.add(done);
    }

    public void reset() {
        for (Timer t : activeTimers) t.stop();
        activeTimers.clear();

        for (int row = 0; row < GameState.MAX_GUESSES; row++) {
            for (int col = 0; col < GameState.WORD_LENGTH; col++) {
                tiles[row][col].reset();
            }
        }
        repaint();
    }
}
