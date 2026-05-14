package wordle.ui;

import wordle.model.GuessResult;
import wordle.model.LetterResult;
import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

public class KeyboardPanel extends JPanel {
    static final String DELETE_KEY = "⌫";

    private static final String[] ROW1 = {"Q","W","E","R","T","Y","U","I","O","P"};
    private static final String[] ROW2 = {"A","S","D","F","G","H","J","K","L"};
    private static final String[] ROW3 = {"ENTER","Z","X","C","V","B","N","M", DELETE_KEY};
    private static final int KEY_GAP = 6;

    private final Map<Character, KeyButton> letterKeys = new HashMap<>();
    private final List<KeyButton> allButtons = new ArrayList<>();
    private final Consumer<String> keyHandler;
    private int lastKeyW = -1;

    public KeyboardPanel(Consumer<String> keyHandler) {
        this.keyHandler = keyHandler;
        setBackground(Colors.BACKGROUND);
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(BorderFactory.createEmptyBorder(5, 5, 15, 5));

        addRow(ROW1);
        add(Box.createVerticalStrut(KEY_GAP));
        addRow(ROW2);
        add(Box.createVerticalStrut(KEY_GAP));
        addRow(ROW3);
    }

    private void addRow(String[] keys) {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.CENTER, KEY_GAP, 0));
        row.setBackground(Colors.BACKGROUND);
        for (String key : keys) {
            boolean wide = key.equals("ENTER") || key.equals(DELETE_KEY);
            KeyButton btn = new KeyButton(key, wide);
            btn.addActionListener(e -> keyHandler.accept(key));
            if (key.length() == 1 && Character.isLetter(key.charAt(0))) {
                letterKeys.put(key.charAt(0), btn);
            }
            allButtons.add(btn);
            row.add(btn);
        }
        add(row);
    }

    public int computeKeyW(int availableWidth) {
        int totalGaps = (ROW1.length - 1) * KEY_GAP;
        int padding = getInsets().left + getInsets().right + 10;
        int keyW = (availableWidth - totalGaps - padding) / ROW1.length;
        return Math.max(28, Math.min(keyW, 90));
    }

    public void applyKeyW(int keyW) {
        if (keyW == lastKeyW) {
            return;
        }
        lastKeyW = keyW;
        int keyH = Math.max(42, (int)(keyW * 1.35));
        int wideW = (int)(keyW * 1.52);
        for (KeyButton btn : allButtons) {
            btn.updateSize(btn.isWide() ? wideW : keyW, keyH);
        }
        revalidate();
        repaint();
    }

    public void updateKeys(GuessResult result) {
        String word = result.getWord();
        LetterResult[] results = result.getResults();
        for (int i = 0; i < word.length(); i++) {
            KeyButton btn = letterKeys.get(word.charAt(i));
            if (btn != null) btn.updateState(results[i]);
        }
    }

    public void reset() {
        lastKeyW = -1;
        letterKeys.values().forEach(KeyButton::reset);
    }
}
