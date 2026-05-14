package wordle.ui;

import wordle.logic.WordLoader;
import wordle.logic.WordleGame;
import wordle.model.GameState;
import wordle.model.GameStatus;
import wordle.model.GuessResult;
import wordle.model.LetterResult;

import javax.swing.*;
import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

public class GameWindow extends JFrame {
    private WordleGame game;
    private List<String> answerList;
    private BoardPanel boardPanel;
    private KeyboardPanel keyboardPanel;
    private JLabel messageLabel;
    private JButton fullscreenBtn;
    private boolean inputEnabled = true;
    private final Random random = new Random();
    private boolean isFullscreen      = false;
    private boolean togglingFullscreen = false; // blocks resize listener during transition
    private Rectangle preFsBounds;
    // Pre-computed keyboard widths for each display mode.
    // windowedKeyW updates on every resize; fullscreenKeyW is computed once from
    // the screen device width so the toggle never needs to recalculate anything.
    private int windowedKeyW   = -1;
    private int fullscreenKeyW = -1;

    public GameWindow() {
        initWordLists();
        initUI();
        setVisible(true);
        SwingUtilities.invokeLater(() -> {
            windowedKeyW = keyboardPanel.computeKeyW(getContentPane().getWidth());
            keyboardPanel.applyKeyW(windowedKeyW);
        });
    }

    // -------------------------------------------------------------------------
    // Setup
    // -------------------------------------------------------------------------

    private void loadIcon() {
        try {
            java.io.InputStream is = getClass().getClassLoader().getResourceAsStream("icons/icon.png");
            if (is == null) {
                java.io.File f = new java.io.File("icons/icon.png");
                if (f.exists()) is = new java.io.FileInputStream(f);
            }
            if (is != null) {
                BufferedImage img = ImageIO.read(is);
                setIconImage(img);
                is.close();
            }
        } catch (IOException ignored) {}
    }

    private void initWordLists() {
        try {
            Set<String> validWords = WordLoader.loadWords("words/valid_words.txt");
            answerList = WordLoader.loadWordList("words/answers.txt");
            validWords.addAll(answerList);
            String answer = answerList.get(random.nextInt(answerList.size()));
            game = new WordleGame(validWords, answer);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(null,
                    """
                            Could not load word files.
                            Make sure 'words/valid_words.txt' and 'words/answers.txt' exist
                            in the project root directory.""",
                    "Error", JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }
    }

    private void initUI() {
        setTitle("Wordle");
        loadIcon();
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        // Undecorated: no OS title bar, so toggleFullscreen() never needs dispose()
        // and is near-instant. Resize borders still work on Java 17+ Windows.
        setUndecorated(true);
        setResizable(true);
        final int MIN_W = 490;
        final int MIN_H = 560;
        setMinimumSize(new Dimension(MIN_W, MIN_H));
        getContentPane().setBackground(Colors.BACKGROUND);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Colors.BACKGROUND);
        // 1-px border so the window edge is visible against the desktop
        root.setBorder(BorderFactory.createLineBorder(Colors.HEADER_BORDER, 1));

        JPanel header = buildHeader();
        root.add(header, BorderLayout.NORTH);
        root.add(buildCenter(), BorderLayout.CENTER);

        keyboardPanel = new KeyboardPanel(this::handleKey);
        root.add(keyboardPanel, BorderLayout.SOUTH);

        setContentPane(root);
        setSize(520, 750);
        setLocationRelativeTo(null);

        // Drag-to-move: press anywhere on the header and drag the window
        makeDraggable(header);

        // Debounce the expensive applyKeyW call; windowedKeyW is updated immediately
        // (pure arithmetic) so it stays current even during a fast drag.
        Timer resizeTimer = new Timer(40, e -> {
            if (!isFullscreen && windowedKeyW != -1) keyboardPanel.applyKeyW(windowedKeyW);
        });
        resizeTimer.setRepeats(false);

        addComponentListener(new ComponentAdapter() {
            private boolean enforcing = false;
            @Override
            public void componentResized(ComponentEvent e) {
                if (enforcing) return;
                int w = getWidth(), h = getHeight();
                if (w < MIN_W || h < MIN_H) {
                    enforcing = true;
                    setSize(Math.max(w, MIN_W), Math.max(h, MIN_H));
                    enforcing = false;
                    return;
                }
                if (!isFullscreen && !togglingFullscreen) {
                    windowedKeyW = keyboardPanel.computeKeyW(getContentPane().getWidth());
                    resizeTimer.restart();
                }
            }
        });

        // Physical keyboard input
        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    handleKey("ENTER");
                } else if (e.getKeyCode() == KeyEvent.VK_BACK_SPACE) {
                    handleKey(KeyboardPanel.DELETE_KEY);
                } else {
                    char c = e.getKeyChar();
                    if (Character.isLetter(c)) handleKey(String.valueOf(Character.toUpperCase(c)));
                }
            }
        });

        // F11 fullscreen shortcut
        getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke(KeyEvent.VK_F11, 0), "toggleFS");
        getRootPane().getActionMap().put("toggleFS",
                new AbstractAction() {
                    public void actionPerformed(ActionEvent e) { toggleFullscreen(); }
                });
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Colors.BACKGROUND);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Colors.HEADER_BORDER),
                BorderFactory.createEmptyBorder(10, 12, 10, 12)));

        JLabel title = new JLabel("Wordle", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 28));
        title.setForeground(Colors.HEADER_TEXT);
        header.add(title, BorderLayout.CENTER);

        fullscreenBtn = makeHeaderButton("[ ]");
        fullscreenBtn.setToolTipText("Fullscreen (F11)");
        fullscreenBtn.addActionListener(e -> toggleFullscreen());

        JButton hintBtn = makeHeaderButton("Hint ▼");
        hintBtn.setToolTipText("Get a hint");
        hintBtn.addActionListener(e -> showHintMenu(hintBtn));

        JButton newGameBtn = makeHeaderButton("New Game");
        newGameBtn.addActionListener(e -> startNewGame());

        JButton minimizeBtn = makeHeaderButton("_");
        minimizeBtn.setToolTipText("Minimise");
        minimizeBtn.addActionListener(e -> setState(JFrame.ICONIFIED));

        JButton closeBtn = makeHeaderButton("X");
        closeBtn.setToolTipText("Close");
        closeBtn.setForeground(new Color(220, 80, 80));
        closeBtn.addActionListener(e ->
                dispatchEvent(new WindowEvent(this, WindowEvent.WINDOW_CLOSING)));

        JPanel leftPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        leftPanel.setBackground(Colors.BACKGROUND);
        leftPanel.add(fullscreenBtn);

        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        rightPanel.setBackground(Colors.BACKGROUND);
        rightPanel.add(hintBtn);
        rightPanel.add(newGameBtn);
        rightPanel.add(minimizeBtn);
        rightPanel.add(closeBtn);

        header.add(leftPanel,  BorderLayout.WEST);
        header.add(rightPanel, BorderLayout.EAST);

        return header;
    }

    private void makeDraggable(JPanel header) {
        final Point[] anchor = {null};
        MouseAdapter drag = new MouseAdapter() {
            @Override public void mousePressed(MouseEvent e) {
                if (!isFullscreen) anchor[0] = e.getLocationOnScreen();
            }
            @Override public void mouseReleased(MouseEvent e) {
                anchor[0] = null;
            }
            @Override public void mouseDragged(MouseEvent e) {
                if (anchor[0] == null || isFullscreen) return;
                Point cur = e.getLocationOnScreen();
                setLocation(getX() + cur.x - anchor[0].x,
                            getY() + cur.y - anchor[0].y);
                anchor[0] = cur;
            }
        };
        header.addMouseListener(drag);
        header.addMouseMotionListener(drag);
        for (Component c : header.getComponents()) {
            if (c instanceof JLabel || c instanceof JPanel) {
                c.addMouseListener(drag);
                c.addMouseMotionListener(drag);
            }
        }
    }

    // -------------------------------------------------------------------------
    // Hint system
    // -------------------------------------------------------------------------

    private void showHintMenu(Component invoker) {
        JPopupMenu menu = new JPopupMenu();
        menu.setBackground(Colors.BUTTON_BG);

        String[][] items = {
            { "Letter & Position",  "Reveals a letter at its exact position" },
            { "Letter in Word",          "Reveals a letter that is in the word"    },
            { "Letter not in Word",      "Reveals a letter that is not in the word"}
        };

        for (int i = 0; i < items.length; i++) {
            final int type = i;
            JMenuItem item = new JMenuItem(items[i][0]);
            item.setToolTipText(items[i][1]);
            item.setBackground(Colors.BUTTON_BG);
            item.setForeground(Colors.KEY_TEXT);
            item.setFont(new Font("Arial", Font.PLAIN, 13));
            item.addActionListener(e -> showMessage(computeHint(type)));
            menu.add(item);
        }

        menu.show(invoker, 0, invoker.getHeight());
    }

    private String computeHint(int type) {
        GameState state = game.getGameState();
        if (state.getStatus() != GameStatus.PLAYING) return "The game is already over";

        String answer = state.getAnswer();
        List<GuessResult> guesses = state.getGuesses();

        if (type == 0) {
            // Positions not yet confirmed CORRECT
            boolean[] correctPos = new boolean[GameState.WORD_LENGTH];
            for (GuessResult gr : guesses)
                for (int i = 0; i < GameState.WORD_LENGTH; i++)
                    if (gr.getResults()[i] == LetterResult.CORRECT) correctPos[i] = true;

            List<Integer> unknown = new ArrayList<>();
            for (int i = 0; i < GameState.WORD_LENGTH; i++)
                if (!correctPos[i]) unknown.add(i);

            if (unknown.isEmpty()) return "All positions are already known!";
            int pos = unknown.get(random.nextInt(unknown.size()));
            return "Position " + (pos + 1) + " is " + answer.charAt(pos);

        } else if (type == 1) {
            // Letters in the answer not yet found (no CORRECT/PRESENT result for them)
            Set<Character> answerLetters = new HashSet<>();
            for (char c : answer.toCharArray()) answerLetters.add(c);

            Set<Character> found = new HashSet<>();
            for (GuessResult gr : guesses)
                for (int i = 0; i < GameState.WORD_LENGTH; i++)
                    if (gr.getResults()[i] == LetterResult.CORRECT
                            || gr.getResults()[i] == LetterResult.PRESENT)
                        found.add(gr.getWord().charAt(i));

            List<Character> unknown = new ArrayList<>();
            for (char c : answerLetters)
                if (!found.contains(c)) unknown.add(c);

            if (unknown.isEmpty()) return "All letters in the word are already known!";
            char hint = unknown.get(random.nextInt(unknown.size()));
            return "The word contains " + hint;

        } else {
            // Letters not in the answer, not yet guessed as ABSENT
            Set<Character> answerLetters = new HashSet<>();
            for (char c : answer.toCharArray()) answerLetters.add(c);

            Set<Character> knownAbsent = new HashSet<>();
            for (GuessResult gr : guesses)
                for (int i = 0; i < GameState.WORD_LENGTH; i++)
                    if (gr.getResults()[i] == LetterResult.ABSENT)
                        knownAbsent.add(gr.getWord().charAt(i));

            List<Character> candidates = new ArrayList<>();
            for (char c = 'A'; c <= 'Z'; c++)
                if (!answerLetters.contains(c) && !knownAbsent.contains(c))
                    candidates.add(c);

            if (candidates.isEmpty()) return "All absent letters are already known!";
            char hint = candidates.get(random.nextInt(candidates.size()));
            return hint + " is not in the word";
        }
    }


    private JButton makeHeaderButton(String label) {
        JButton btn = new JButton(label);
        btn.setFocusable(false);
        btn.setFont(new Font("Arial", Font.BOLD, 12));
        btn.setForeground(Colors.KEY_TEXT);
        btn.setBackground(Colors.BUTTON_BG);
        btn.setBorderPainted(false);
        btn.setMargin(new Insets(4, 10, 4, 10));
        btn.setOpaque(true);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private JPanel buildCenter() {
        messageLabel = new JLabel(" ", SwingConstants.CENTER);
        messageLabel.setFont(new Font("Arial", Font.BOLD, 14));
        messageLabel.setForeground(Colors.MESSAGE_TEXT);
        messageLabel.setOpaque(true);
        messageLabel.setBackground(Colors.BACKGROUND);
        messageLabel.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));

        boardPanel = new BoardPanel();

        // Wrapper that keeps the board centered with a 5:6 (tiles-wide:tiles-tall)
        // aspect ratio so tiles always stay square regardless of window shape.
        JPanel boardWrapper = new JPanel(null) {
            @Override
            public void doLayout() {
                int availW = getWidth();
                int availH = getHeight();
                int boardW, boardH;
                if (availW * 6 <= availH * 5) {
                    boardW = availW;
                    boardH = boardW * 6 / 5;
                } else {
                    boardH = availH;
                    boardW = boardH * 5 / 6;
                }
                int x = (availW - boardW) / 2;
                int y = (availH - boardH) / 2;
                boardPanel.setBounds(x, y, boardW, boardH);
            }
        };
        boardWrapper.setBackground(Colors.BACKGROUND);
        boardWrapper.add(boardPanel);

        JPanel center = new JPanel(new BorderLayout());
        center.setBackground(Colors.BACKGROUND);
        center.add(messageLabel,  BorderLayout.NORTH);
        center.add(boardWrapper,  BorderLayout.CENTER);
        return center;
    }

    // -------------------------------------------------------------------------
    // Fullscreen
    // -------------------------------------------------------------------------

    private void toggleFullscreen() {
        GraphicsDevice device = GraphicsEnvironment.getLocalGraphicsEnvironment().getDefaultScreenDevice();
        Rectangle screen = device.getDefaultConfiguration().getBounds();
        togglingFullscreen = true;
        if (!isFullscreen) {
            if (fullscreenKeyW == -1)
                fullscreenKeyW = keyboardPanel.computeKeyW(screen.width);
            preFsBounds = getBounds();
            isFullscreen = true;
            setAlwaysOnTop(true);
            setBounds(screen);
            keyboardPanel.applyKeyW(fullscreenKeyW);
        } else {
            isFullscreen = false;
            setAlwaysOnTop(false);
            if (preFsBounds != null) setBounds(preFsBounds);
            if (windowedKeyW != -1) keyboardPanel.applyKeyW(windowedKeyW);
        }
        togglingFullscreen = false;
        validate();
        repaint();
        updateFullscreenButton();
        requestFocus();
    }

    private void updateFullscreenButton() {
        fullscreenBtn.setText(isFullscreen ? "[X]" : "[ ]");
        fullscreenBtn.setToolTipText(isFullscreen ? "Restore (F11)" : "Fullscreen (F11)");
    }

    // -------------------------------------------------------------------------
    // Input handling
    // -------------------------------------------------------------------------

    private void handleKey(String key) {
        if (!inputEnabled) return;
        GameState state = game.getGameState();
        if (state.getStatus() != GameStatus.PLAYING) return;

        if (key.equals("ENTER")) {
            submitGuess();
        } else {
            if (key.equals(KeyboardPanel.DELETE_KEY)) {
                state.removeLetter();
                boardPanel.setCurrentInput(state.getGuessCount(), state.getCurrentInput());
            } else if (key.length() == 1) {
                state.addLetter(key.charAt(0));
                boardPanel.setCurrentInput(state.getGuessCount(), state.getCurrentInput());
            }
        }
    }

    private void submitGuess() {
        GameState state = game.getGameState();
        String input = state.getCurrentInput();

        if (input.length() < GameState.WORD_LENGTH) {
            flashMessage("Not enough letters");
            return;
        }
        if (!game.isValidWord(input)) {
            flashMessage("Not in word list");
            return;
        }

        GuessResult result = game.evaluate(input);
        int row = state.getGuessCount();
        game.submitGuess(result);

        inputEnabled = false;
        boardPanel.revealGuess(row, result, () -> {
            keyboardPanel.updateKeys(result);
            inputEnabled = true;
            requestFocus();

            GameStatus status = game.getGameState().getStatus();
            if (status == GameStatus.WON) {
                showMessage("Brilliant!");
            } else if (status == GameStatus.LOST) {
                showMessage("The word was: " + game.getGameState().getAnswer());
            }
        });
    }

    private void startNewGame() {
        String answer = answerList.get(random.nextInt(answerList.size()));
        game.newGame(answer);
        boardPanel.reset();
        keyboardPanel.reset();
        messageLabel.setText(" ");
        inputEnabled = true;
        requestFocus();
    }

    private void flashMessage(String msg) {
        messageLabel.setText(msg);
        Timer t = new Timer(2000, e -> messageLabel.setText(" "));
        t.setRepeats(false);
        t.start();
    }

    private void showMessage(String msg) {
        messageLabel.setText(msg);
    }
}
