package wordle.logic;

import wordle.model.*;
import java.util.Set;

public class WordleGame {
    private final Set<String> validWords;
    private GameState gameState;

    public WordleGame(Set<String> validWords, String answer) {
        this.validWords = validWords;
        this.gameState = new GameState(answer);
    }

    public GameState getGameState() { return gameState; }

    public boolean isValidWord(String word) {
        return validWords.contains(word.toLowerCase());
    }

    public GuessResult evaluate(String guess) {
        String g = guess.toUpperCase();
        String a = gameState.getAnswer();
        LetterResult[] results = new LetterResult[GameState.WORD_LENGTH];
        int[] remaining = new int[26];

        // Pass 1: mark CORRECT positions, count leftover answer letters
        for (int i = 0; i < GameState.WORD_LENGTH; i++) {
            if (g.charAt(i) == a.charAt(i)) {
                results[i] = LetterResult.CORRECT;
            } else {
                remaining[a.charAt(i) - 'A']++;
            }
        }

        // Pass 2: PRESENT or ABSENT for the rest
        for (int i = 0; i < GameState.WORD_LENGTH; i++) {
            if (results[i] != null) {
                continue;
            }

            int idx = g.charAt(i) - 'A';
            if (remaining[idx] > 0) {
                results[i] = LetterResult.PRESENT;
                remaining[idx]--;
            } else {
                results[i] = LetterResult.ABSENT;
            }
        }

        return new GuessResult(g, results);
    }

    public void submitGuess(GuessResult result) {
        gameState.addGuessResult(result);
    }

    public void newGame(String answer) {
        gameState = new GameState(answer);
    }
}
