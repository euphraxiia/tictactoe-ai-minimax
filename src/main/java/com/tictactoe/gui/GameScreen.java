package com.tictactoe.gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.Timer;

import com.tictactoe.ai.AIStrategy;
import com.tictactoe.game.Game;
import com.tictactoe.models.AIPlayer;
import com.tictactoe.models.Board;
import com.tictactoe.models.CellState;
import com.tictactoe.models.Difficulty;
import com.tictactoe.models.GameState;
import com.tictactoe.models.HumanPlayer;
import com.tictactoe.models.Move;
import com.tictactoe.models.Player;

// main game screen with the board grid, player info, and controls
public class GameScreen extends JPanel {

    private final String playerName;
    private final Difficulty difficulty;
    private final Runnable onBackToMenu;

    private Game game;
    private CellButton[][] cells;
    private JLabel statusLabel;
    private JLabel infoLabel;
    private boolean inputLocked = false;

    public GameScreen(String playerName, Difficulty difficulty, Runnable onBackToMenu) {
        this.playerName = playerName;
        this.difficulty = difficulty;
        this.onBackToMenu = onBackToMenu;

        setLayout(new BorderLayout(0, 0));
        setBackground(StyleConstants.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));

        initGame();
        buildUI();
        updateStatus();
    }

    // set up the game engine with human vs AI players
    private void initGame() {
        Player human = new HumanPlayer(playerName, CellState.X);
        Player ai = new AIPlayer("Computer", CellState.O, difficulty);
        game = new Game(human, ai, new Board());
    }

    // build all UI components
    private void buildUI() {
        // top info bar
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setOpaque(false);
        topPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 16, 0));

        infoLabel = new JLabel(playerName + "  (X)  vs  Computer  (O)");
        infoLabel.setFont(StyleConstants.LABEL_FONT);
        infoLabel.setForeground(StyleConstants.TEXT_DARK);

        String diffText = difficulty.getDisplayName();
        JLabel diffLabel = new JLabel(diffText);
        diffLabel.setFont(StyleConstants.SMALL_FONT);
        diffLabel.setForeground(StyleConstants.TEXT_LIGHT);
        diffLabel.setHorizontalAlignment(SwingConstants.RIGHT);

        topPanel.add(infoLabel, BorderLayout.WEST);
        topPanel.add(diffLabel, BorderLayout.EAST);

        add(topPanel, BorderLayout.NORTH);

        // centre — game board inside a rounded card
        RoundedPanel boardCard = new RoundedPanel();
        boardCard.setLayout(new BoxLayout(boardCard, BoxLayout.Y_AXIS));
        boardCard.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JPanel gridPanel = new JPanel(new GridLayout(3, 3, 6, 6));
        gridPanel.setOpaque(false);
        gridPanel.setMaximumSize(new Dimension(378, 378));
        gridPanel.setPreferredSize(new Dimension(378, 378));
        gridPanel.setAlignmentX(Component.CENTER_ALIGNMENT);

        cells = new CellButton[3][3];
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 3; col++) {
                CellButton cell = new CellButton(row, col);
                cells[row][col] = cell;

                final int r = row;
                final int c = col;
                cell.addActionListener(e -> onCellClicked(r, c));

                gridPanel.add(cell);
            }
        }

        boardCard.add(Box.createVerticalGlue());
        boardCard.add(gridPanel);
        boardCard.add(Box.createVerticalGlue());

        add(boardCard, BorderLayout.CENTER);

        // bottom — status and controls
        JPanel bottomPanel = new JPanel();
        bottomPanel.setLayout(new BoxLayout(bottomPanel, BoxLayout.Y_AXIS));
        bottomPanel.setOpaque(false);
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(16, 0, 0, 0));

        statusLabel = new JLabel("Your turn");
        statusLabel.setFont(StyleConstants.STATUS_FONT);
        statusLabel.setForeground(StyleConstants.TEXT_MEDIUM);
        statusLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        bottomPanel.add(statusLabel);
        bottomPanel.add(Box.createVerticalStrut(14));

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 0));
        buttonPanel.setOpaque(false);

        RoundedButton restartBtn = new RoundedButton("Restart");
        restartBtn.setPreferredSize(new Dimension(130, 40));
        restartBtn.addActionListener(e -> restartGame());

        RoundedButton menuBtn = new RoundedButton("Menu", StyleConstants.ACCENT_PINK, StyleConstants.BORDER_PINK);
        menuBtn.setForeground(StyleConstants.TEXT_DARK);
        menuBtn.setPreferredSize(new Dimension(130, 40));
        menuBtn.addActionListener(e -> onBackToMenu.run());

        buttonPanel.add(restartBtn);
        buttonPanel.add(menuBtn);
        bottomPanel.add(buttonPanel);

        add(bottomPanel, BorderLayout.SOUTH);
    }

    // handle a cell click from the human player
    private void onCellClicked(int row, int col) {
        if (inputLocked || game.getGameState().isTerminal()) {
            return;
        }

        // only accept moves when it is the human player's turn
        if (game.isAITurn()) {
            return;
        }

        // validate the move
        if (!game.getBoard().isValidMove(row, col)) {
            return;
        }

        // execute the human move
        game.makeMove(row, col);
        refreshBoard();

        if (game.getGameState().isTerminal()) {
            showResult();
            return;
        }

        // trigger AI move after a short delay for visual feedback
        inputLocked = true;
        statusLabel.setText("Computer is thinking...");

        Timer aiTimer = new Timer(400, e -> {
            executeAIMove();
            ((Timer) e.getSource()).stop();
        });
        aiTimer.setRepeats(false);
        aiTimer.start();
    }

    // execute the AI's move
    private void executeAIMove() {
        if (game.getGameState().isTerminal()) {
            inputLocked = false;
            return;
        }

        AIPlayer aiPlayer = (AIPlayer) game.getCurrentPlayer();
        AIStrategy strategy = aiPlayer.getStrategy();
        Move aiMove = strategy.getBestMove(game.getBoard(), aiPlayer.getMark());
        game.makeMove(aiMove.getRow(), aiMove.getCol());

        refreshBoard();
        inputLocked = false;

        if (game.getGameState().isTerminal()) {
            showResult();
        } else {
            updateStatus();
        }
    }

    // update all cell buttons to reflect the current board state
    private void refreshBoard() {
        Board board = game.getBoard();
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 3; col++) {
                CellState state = board.getCell(row, col);
                cells[row][col].setMark(state);
            }
        }
    }

    // update the status text based on game state
    private void updateStatus() {
        if (game.isAITurn()) {
            statusLabel.setText("Computer is thinking...");
        } else {
            statusLabel.setText("Your turn, " + playerName);
        }
    }

    // display the final result
    private void showResult() {
        GameState state = game.getGameState();
        if (state == GameState.X_WON) {
            statusLabel.setText("You win, " + playerName + "!");
            statusLabel.setForeground(StyleConstants.X_COLOUR);
            highlightWin();
        } else if (state == GameState.O_WON) {
            statusLabel.setText("Computer wins!");
            statusLabel.setForeground(StyleConstants.O_COLOUR);
            highlightWin();
        } else if (state == GameState.DRAW) {
            statusLabel.setText("It's a draw!");
            statusLabel.setForeground(StyleConstants.TEXT_MEDIUM);
        }
    }

    // highlight winning cells with a subtle background change
    private void highlightWin() {
        CellState winner = game.getGameState() == GameState.X_WON ? CellState.X : CellState.O;
        Board board = game.getBoard();

        // check rows
        for (int row = 0; row < 3; row++) {
            if (board.getCell(row, 0) == winner &&
                board.getCell(row, 1) == winner &&
                board.getCell(row, 2) == winner) {
                cells[row][0].setHighlighted(true);
                cells[row][1].setHighlighted(true);
                cells[row][2].setHighlighted(true);
                return;
            }
        }

        // check columns
        for (int col = 0; col < 3; col++) {
            if (board.getCell(0, col) == winner &&
                board.getCell(1, col) == winner &&
                board.getCell(2, col) == winner) {
                cells[0][col].setHighlighted(true);
                cells[1][col].setHighlighted(true);
                cells[2][col].setHighlighted(true);
                return;
            }
        }

        // check main diagonal
        if (board.getCell(0, 0) == winner &&
            board.getCell(1, 1) == winner &&
            board.getCell(2, 2) == winner) {
            cells[0][0].setHighlighted(true);
            cells[1][1].setHighlighted(true);
            cells[2][2].setHighlighted(true);
            return;
        }

        // check anti-diagonal
        if (board.getCell(0, 2) == winner &&
            board.getCell(1, 1) == winner &&
            board.getCell(2, 0) == winner) {
            cells[0][2].setHighlighted(true);
            cells[1][1].setHighlighted(true);
            cells[2][0].setHighlighted(true);
        }
    }

    // reset the game to a fresh state
    private void restartGame() {
        initGame();
        inputLocked = false;
        statusLabel.setForeground(StyleConstants.TEXT_MEDIUM);
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 3; col++) {
                cells[row][col].reset();
            }
        }
        updateStatus();
    }

    // =========================================================================
    // inner class — a single cell button on the game board
    // =========================================================================
    private static class CellButton extends JButton {

        private CellState mark = CellState.EMPTY;
        private boolean hovering = false;
        private boolean highlighted = false;
        private final int radius = StyleConstants.CELL_RADIUS;

        public CellButton(int row, int col) {
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setFont(StyleConstants.MARK_FONT);
            setCursor(new Cursor(Cursor.HAND_CURSOR));
            setPreferredSize(new Dimension(StyleConstants.CELL_SIZE, StyleConstants.CELL_SIZE));

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    hovering = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hovering = false;
                    repaint();
                }
            });
        }

        public void setMark(CellState state) {
            this.mark = state;
            repaint();
        }

        public void setHighlighted(boolean highlighted) {
            this.highlighted = highlighted;
            repaint();
        }

        public void reset() {
            this.mark = CellState.EMPTY;
            this.highlighted = false;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();

            // choose background colour based on state
            Color bg;
            if (highlighted) {
                bg = StyleConstants.WIN_HIGHLIGHT;
            } else if (hovering && mark == CellState.EMPTY) {
                bg = StyleConstants.CELL_HOVER;
            } else {
                bg = StyleConstants.CELL_BG;
            }

            // draw rounded cell background
            g2.setColor(bg);
            g2.fillRoundRect(0, 0, w, h, radius, radius);

            // draw subtle border
            g2.setColor(StyleConstants.BORDER_PINK);
            g2.drawRoundRect(0, 0, w - 1, h - 1, radius, radius);

            // draw mark text centred in the cell
            if (mark != CellState.EMPTY) {
                String text = mark.toString();
                Color markColour = (mark == CellState.X) ? StyleConstants.X_COLOUR : StyleConstants.O_COLOUR;
                g2.setColor(markColour);
                g2.setFont(StyleConstants.MARK_FONT);

                java.awt.FontMetrics fm = g2.getFontMetrics();
                int textX = (w - fm.stringWidth(text)) / 2;
                int textY = (h - fm.getHeight()) / 2 + fm.getAscent();
                g2.drawString(text, textX, textY);
            }

            g2.dispose();
        }
    }
}
