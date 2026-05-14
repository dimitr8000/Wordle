package wordle.ui;

import wordle.model.LetterResult;
import javax.swing.*;
import java.awt.*;

public class TilePanel extends JPanel {

    private char letter = 0;
    private LetterResult result = null;

    public TilePanel() {
        setBackground(Colors.BACKGROUND);
        setOpaque(true);
    }

    public void setLetter(char c) {
        this.letter = c;
        repaint();
    }

    public void clearLetter() {
        this.letter = 0;
        repaint();
    }

    public void reveal(LetterResult r) {
        this.result = r;
        repaint();
    }

    public void reset() {
        this.letter = 0;
        this.result = null;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int w = getWidth(), h = getHeight();

        // Background
        Color bg = Colors.BACKGROUND;
        if (result == LetterResult.CORRECT) {
            bg = Colors.CORRECT;
        } else if (result == LetterResult.PRESENT) {
            bg = Colors.PRESENT;
        } else if (result == LetterResult.ABSENT) {
            bg = Colors.ABSENT;
        }
        g2.setColor(bg);
        g2.fillRect(0, 0, w, h);

        // Border (only before reveal)
        if (result == null) {
            Color border = (letter != 0) ? Colors.TILE_FILLED_BORDER : Colors.TILE_EMPTY_BORDER;
            g2.setColor(border);
            float stroke = Math.max(1.5f, w / 30f);
            g2.setStroke(new BasicStroke(stroke));
            int s = (int)(stroke / 2) + 1;
            g2.drawRect(s, s, w - s * 2, h - s * 2);
        }

        if (letter != 0) {
            g2.setColor(Colors.TILE_TEXT);
            int fontSize = Math.max(12, (int)(h * 0.55));
            g2.setFont(new Font("Arial", Font.BOLD, fontSize));
            FontMetrics fm = g2.getFontMetrics();
            String s = String.valueOf(letter);
            int x = (w - fm.stringWidth(s)) / 2;
            int y = (h - fm.getHeight()) / 2 + fm.getAscent();
            g2.drawString(s, x, y);
        }
    }
}
