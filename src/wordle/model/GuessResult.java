package wordle.model;

public class GuessResult {
    private final String word;
    private final LetterResult[] results;

    public GuessResult(String word, LetterResult[] results) {
        this.word = word;
        this.results = results;
    }

    public String getWord() {
        return word;
    }

    public LetterResult[] getResults() {
        return results;
    }

    public boolean isCorrect() {
        for (LetterResult r : results) {
            if (r != LetterResult.CORRECT) {
                return false;
            }
        }
        return true;
    }
}
