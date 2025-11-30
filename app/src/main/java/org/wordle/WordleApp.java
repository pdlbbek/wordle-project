package org.wordle;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class WordleApp {

    private final JFrame frame;
    private final JLabel[][] grid;
    private final JLabel statsLabel;
    private final JButton resetButton;
    private final JPanel keyboardPanel;

    private WordleGame game;
    private final StatsManager stats;

    private int row = 0;

    private static final Color EMPTY_GRAY = new Color(230, 230, 230);
    private static final Color GREEN = new Color(0, 255, 0);
    private static final Color YELLOW = new Color(255, 255, 0);
    private static final Color GRAY = new Color(200, 200, 200);

    private final Map<Character, JButton> keyButtons = new HashMap<>();
    private final Color KEY_DEFAULT_COLOR;

    public WordleApp() {
        stats = new StatsManager();

        List<String> answers = WordListLoader.loadAnswers();
        List<String> guesses = WordListLoader.loadAllowedGuesses();

        game = new WordleGame(answers, guesses);

        frame = new JFrame("Wordle Game");
        frame.setSize(550, 750);
        frame.setLayout(new BorderLayout(10, 10));
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        Color defaultBtnColor = UIManager.getColor("Button.background");
        if (defaultBtnColor == null) {
            defaultBtnColor = new JButton().getBackground();
        }
        KEY_DEFAULT_COLOR = defaultBtnColor;

        // Title + Stats bar + Reset Button
        JPanel northPanel = new JPanel(new BorderLayout());
        northPanel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        // Centered title "WORDLE"
        JLabel titleLabel = new JLabel("WORDLE", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 26));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 4, 0));
        northPanel.add(titleLabel, BorderLayout.NORTH);

        // Stats + Reset row
        JPanel topPanel = new JPanel(new BorderLayout());
        statsLabel = new JLabel("", SwingConstants.CENTER);
        statsLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        updateStatsLabel();

        resetButton = new JButton("Reset Stats");
        resetButton.addActionListener(e -> onResetStats());

        topPanel.add(statsLabel, BorderLayout.CENTER);
        topPanel.add(resetButton, BorderLayout.EAST);

        northPanel.add(topPanel, BorderLayout.SOUTH);

        frame.add(northPanel, BorderLayout.NORTH);

        // 6x5 grid
        JPanel board = new JPanel(new GridLayout(6, 5, 5, 5));
        grid = new JLabel[6][5];

        for (int r = 0; r < 6; r++) {
            for (int c = 0; c < 5; c++) {
                JLabel cell = new JLabel("", SwingConstants.CENTER);
                cell.setOpaque(true);
                cell.setFont(new Font("Segoe UI", Font.BOLD, 30));
                cell.setBackground(EMPTY_GRAY);
                cell.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));
                grid[r][c] = cell;
                board.add(cell);
            }
        }

        frame.add(board, BorderLayout.CENTER);

        // On-screen keyboard
        keyboardPanel = createKeyboardPanel();

        // Bottom panel
        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.add(keyboardPanel, BorderLayout.CENTER);

        // Restart button container
        JPanel restartPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 5));

        JButton restartButton = new JButton("Restart Game");
        restartButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        restartButton.addActionListener(e -> confirmRestart());
        restartPanel.add(restartButton);

        bottomPanel.add(restartPanel, BorderLayout.EAST);

        // Add bottom panel to frame
        frame.add(bottomPanel, BorderLayout.SOUTH);

        // Keyboard input via physical keys
        frame.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                handleKey(e);
            }
        });

        highlightCursor();

        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
        frame.setFocusable(true);
        frame.requestFocusInWindow();
    }

    // Stats bar

    private void updateStatsLabel() {
        statsLabel.setText(String.format(
                "Games: %d | Wins: %d | Win%%: %.1f | Streak: %d | Max Streak: %d",
                stats.getGamesPlayed(),
                stats.getWins(),
                stats.getWinPercent(),
                stats.getCurrentStreak(),
                stats.getMaxStreak()));
    }

    private void onResetStats() {
        int choice = JOptionPane.showConfirmDialog(
                frame,
                "Reset all stats? This cannot be undone.",
                "Reset Stats",
                JOptionPane.YES_NO_OPTION);

        if (choice == JOptionPane.YES_OPTION) {
            stats.resetStats();
            updateStatsLabel();
        }
        frame.requestFocusInWindow();
    }

    // Keyboard

    private JPanel createKeyboardPanel() {
        JPanel keyboard = new JPanel();
        keyboard.setLayout(new GridLayout(3, 1, 5, 5));
        keyboard.setBorder(BorderFactory.createEmptyBorder(5, 5, 10, 5));

        // Row 1: Q W E R T Y U I O P
        JPanel row1 = new JPanel(new FlowLayout(FlowLayout.CENTER, 4, 2));
        String row1Letters = "QWERTYUIOP";
        for (char ch : row1Letters.toCharArray()) {
            row1.add(createKeyButton(String.valueOf(ch)));
        }

        // Row 2: A S D F G H J K L
        JPanel row2 = new JPanel(new FlowLayout(FlowLayout.CENTER, 4, 2));
        String row2Letters = "ASDFGHJKL";
        for (char ch : row2Letters.toCharArray()) {
            row2.add(createKeyButton(String.valueOf(ch)));
        }

        // Row 3: ENTER Z X C V B N M DEL
        JPanel row3 = new JPanel(new FlowLayout(FlowLayout.CENTER, 4, 2));

        JButton enterBtn = new JButton("ENTER");
        enterBtn.addActionListener(e -> {
            submitGuess();
            frame.requestFocusInWindow();
        });
        row3.add(enterBtn);

        String row3Letters = "ZXCVBNM";
        for (char ch : row3Letters.toCharArray()) {
            row3.add(createKeyButton(String.valueOf(ch)));
        }

        JButton delBtn = new JButton("DEL");
        delBtn.addActionListener(e -> {
            backspace();
            frame.requestFocusInWindow();
        });
        row3.add(delBtn);

        keyboard.add(row1);
        keyboard.add(row2);
        keyboard.add(row3);

        return keyboard;
    }

    private JButton createKeyButton(String label) {
        JButton btn = new JButton(label);
        btn.setMargin(new Insets(3, 6, 3, 6));
        btn.setBackground(KEY_DEFAULT_COLOR);

        if (label.length() == 1 && Character.isLetter(label.charAt(0))) {
            char ch = label.charAt(0);
            keyButtons.put(ch, btn);

            btn.addActionListener((ActionEvent e) -> {
                typeLetter(ch);
                frame.requestFocusInWindow();
            });
        }

        return btn;
    }

    // Keyboard (physical)

    private void handleKey(KeyEvent e) {
        if (row > 5)
            return;

        int code = e.getKeyCode();

        if (code >= KeyEvent.VK_A && code <= KeyEvent.VK_Z) {
            typeLetter(Character.toUpperCase(e.getKeyChar()));
            return;
        }

        if (code == KeyEvent.VK_BACK_SPACE) {
            backspace();
            return;
        }

        if (code == KeyEvent.VK_ENTER) {
            submitGuess();
        }
    }

    // Typing behavior

    private void typeLetter(char letter) {
        if (row > 5)
            return;

        for (int c = 0; c < 5; c++) {
            if (grid[row][c].getText().isEmpty()) {
                grid[row][c].setText(String.valueOf(letter));
                resetRowColorsBasedOnLetters();
                highlightCursor();
                return;
            }
        }
    }

    private void backspace() {
        if (row > 5)
            return;

        for (int c = 4; c >= 0; c--) {
            if (!grid[row][c].getText().isEmpty()) {
                grid[row][c].setText("");
                resetRowColorsBasedOnLetters();
                highlightCursor();
                return;
            }
        }
        resetRowColorsBasedOnLetters();
        highlightCursor();
    }

    /**
     * Sets filled cells in the current row to white, empty cells to EMPTY_GRAY.
     */
    private void resetRowColorsBasedOnLetters() {
        for (int c = 0; c < 5; c++) {
            JLabel cell = grid[row][c];
            Color bg = cell.getBackground();
            boolean isResultColor = bg.equals(GREEN) || bg.equals(YELLOW) || bg.equals(GRAY);

            if (!isResultColor) {
                if (cell.getText().isEmpty()) {
                    cell.setBackground(EMPTY_GRAY);
                } else {
                    cell.setBackground(Color.WHITE);
                }
            }
        }
    }

    /**
     * Highlights the next empty position in the current row as white.
     */
    private void highlightCursor() {
        for (int c = 0; c < 5; c++) {
            if (grid[row][c].getText().isEmpty()) {
                grid[row][c].setBackground(Color.WHITE);
                return;
            }
        }
        grid[row][4].setBackground(Color.WHITE);
    }

    // Guess evaluation & game flow

    private void submitGuess() {
        if (row > 5)
            return;

        StringBuilder sb = new StringBuilder();

        for (int c = 0; c < 5; c++) {
            if (grid[row][c].getText().isEmpty()) {
                JOptionPane.showMessageDialog(frame, "Not enough letters!");
                return;
            }
            sb.append(grid[row][c].getText());
        }

        String guess = sb.toString();
        if (!game.isValidWord(guess)) {
            JOptionPane.showMessageDialog(frame, "Not in word list!");
            frame.requestFocusInWindow();
            return;
        }

        char[] result = game.evaluateGuess(guess);

        // Color tiles
        for (int i = 0; i < 5; i++) {
            if (result[i] == 'G') {
                grid[row][i].setBackground(GREEN);
            } else if (result[i] == 'Y') {
                grid[row][i].setBackground(YELLOW);
            } else {
                grid[row][i].setBackground(GRAY);
            }
        }

        // Color keyboard
        updateKeyboardFromResult(guess, result);

        // Win / loss handling + stats update + Play Again dialog
        if (game.isWin(guess)) {
            stats.recordWin();
            updateStatsLabel();
            showEndDialog("You win! Word: " + game.getSecret());
            return;
        }

        if (row == 5) {
            stats.recordLoss();
            updateStatsLabel();
            showEndDialog("You lost! Word was: " + game.getSecret());
            return;
        }

        row++;
        highlightCursor();
    }

    // Keyboard coloring

    private void updateKeyboardFromResult(String guess, char[] result) {
        for (int i = 0; i < guess.length(); i++) {
            char ch = guess.charAt(i);
            JButton btn = keyButtons.get(ch);
            if (btn != null) {
                applyKeyColor(btn, result[i]);
            }
        }
    }

    /**
     * Apply new color to key
     */
    private void applyKeyColor(JButton btn, char resultCode) {
        Color current = btn.getBackground();
        Color target;

        if (resultCode == 'G') {
            target = GREEN;
            btn.setBackground(target);
            return;
        } else if (resultCode == 'Y') {
            target = YELLOW;
            if (!current.equals(GREEN)) {
                btn.setBackground(target);
            }
        } else {
            target = GRAY;

            if (current.equals(KEY_DEFAULT_COLOR)) {
                btn.setBackground(target);
            }
        }
    }

    private void showEndDialog(String message) {
        String[] options = { "Play Again", "Close" };
        int choice = JOptionPane.showOptionDialog(
                frame,
                message,
                "Game Over",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.INFORMATION_MESSAGE,
                null,
                options,
                options[0]);

        frame.dispose();

        if (choice == 0) { // Play Again
            SwingUtilities.invokeLater(WordleApp::new);
        }
    }

    private void confirmRestart() {
        int choice = JOptionPane.showConfirmDialog(
                frame,
                "Restart the game? A new word will be chosen.",
                "Confirm Restart",
                JOptionPane.YES_NO_OPTION);

        if (choice == JOptionPane.YES_OPTION) {
            frame.dispose();
            SwingUtilities.invokeLater(WordleApp::new);
        } else {
            frame.requestFocusInWindow();
        }
    }

    // Entry point

    public static void main(String[] args) {
        SwingUtilities.invokeLater(WordleApp::new);
    }
}
