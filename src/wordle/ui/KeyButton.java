package wordle.ui;

import wordle.model.LetterResult;
import javax.swing.*;
import java.awt.*;

public class KeyButton extends JButton {
    private LetterResult state = null;
    private final boolean wide;

    public KeyButton(String label, boolean wide) {
        super(label);
        this.wide = wide;
        setFocusable(false);
        setForeground(Colors.KEY_TEXT);
        setBackground(Colors.KEY_DEFAULT);
        setContentAreaFilled(false);
        setBorderPainted(false);
        setBorder(null);
        setOpaque(false);
        setMargin(new Insets(0, 0, 0, 0));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        applySize(wide ? 65 : 43, 58);
    }

    public KeyButton(String label) {
        this(label, false);
    }

    public boolean isWide() {
        return wide;
    }

    public void updateSize(int w, int h) {
        applySize(w, h);
    }

    private void applySize(int w, int h) {
        int fontSize = wide ? Math.max(8, (int)(w * 0.20)) : Math.max(10, (int)(w * 0.33));

        boolean isSymbol = getText().equals("⌫");
        setFont(new Font(isSymbol ? "Segoe UI Symbol" : "Arial", Font.BOLD, fontSize));
        setPreferredSize(new Dimension(w, h));
    }

    public void updateState(LetterResult newState) {
        if (state == LetterResult.CORRECT) return;
        if (state == LetterResult.PRESENT && newState != LetterResult.CORRECT) return;
        state = newState;
        switch (state) {
            case CORRECT -> setBackground(Colors.CORRECT);
            case PRESENT -> setBackground(Colors.PRESENT);
            case ABSENT  -> setBackground(Colors.ABSENT);
        }
        repaint();
    }

    public void reset() {
        state = null;
        setBackground(Colors.KEY_DEFAULT);
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        g.setColor(getBackground());
        g.fillRect(0, 0, getWidth(), getHeight());
        super.paintComponent(g);
    }
}
