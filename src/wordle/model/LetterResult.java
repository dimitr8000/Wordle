package wordle.model;

public enum LetterResult {
    CORRECT,  // right letter, right position  -> green
    PRESENT,  // right letter, wrong position  -> yellow
    ABSENT    // letter not in word            -> gray
}
