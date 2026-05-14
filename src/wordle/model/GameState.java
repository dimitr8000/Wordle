package wordle.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class GameState {
    public static final int WORD_LENGTH = 5;
    public static final int MAX_GUESSES = 6;

    private final String answer;
    private final List<GuessResult> guesses;
    private final StringBuilder currentInput;
    private GameStatus status;

    public GameState(String answer) {
        this.answer = answer.toUpperCase();
        this.guesses = new ArrayList<>();
        this.currentInput = new StringBuilder();
        this.status = GameStatus.PLAYING;
    }

    public String getAnswer() {
        return answer;
    }

    public List<GuessResult> getGuesses() {
        return Collections.unmodifiableList(guesses);
    }

    public String getCurrentInput() {
        return currentInput.toString();
    }

    public GameStatus getStatus() {
        return status;
    }

    public int getGuessCount() {
        return guesses.size();
    }

    public boolean canAddLetter() {
        return status == GameStatus.PLAYING && currentInput.length() < WORD_LENGTH;
    }

    public boolean canRemoveLetter() {
        return status == GameStatus.PLAYING && !currentInput.isEmpty();
    }

    public void addLetter(char c) {
        if (canAddLetter()) {
            currentInput.append(Character.toUpperCase(c));
        }
    }

    public void removeLetter() {
        if (canRemoveLetter()) {
            currentInput.deleteCharAt(currentInput.length() - 1);
        }
    }

    public void addGuessResult(GuessResult result) {
        guesses.add(result);
        currentInput.setLength(0);
        if (result.isCorrect()) {
            status = GameStatus.WON;
        } else if (guesses.size() >= MAX_GUESSES) {
            status = GameStatus.LOST;
        }
    }
}
