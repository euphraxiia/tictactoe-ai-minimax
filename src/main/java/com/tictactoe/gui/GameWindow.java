package com.tictactoe.gui;

import java.awt.CardLayout;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

import com.tictactoe.models.Difficulty;

// main application window that manages screen navigation using CardLayout
public class GameWindow extends JFrame {

    private static final String START_SCREEN = "start";
    private static final String GAME_SCREEN = "game";

    private final CardLayout cardLayout;
    private final JPanel mainPanel;
    private final StartScreen startScreen;
    private GameScreen gameScreen;

    public GameWindow() {
        setTitle("Tic-Tac-Toe");
        setSize(StyleConstants.WINDOW_WIDTH, StyleConstants.WINDOW_HEIGHT);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        getContentPane().setBackground(StyleConstants.BACKGROUND);

        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);
        mainPanel.setBackground(StyleConstants.BACKGROUND);

        // create the start screen
        startScreen = new StartScreen(this::onStartGame);
        mainPanel.add(startScreen, START_SCREEN);

        add(mainPanel);
    }

    // called when the user clicks "Start Game" on the start screen
    private void onStartGame(String playerName, Difficulty difficulty) {
        // remove old game screen if it exists
        if (gameScreen != null) {
            mainPanel.remove(gameScreen);
        }

        // create a fresh game screen with the chosen settings
        gameScreen = new GameScreen(playerName, difficulty, this::showStartScreen);
        mainPanel.add(gameScreen, GAME_SCREEN);
        cardLayout.show(mainPanel, GAME_SCREEN);
    }

    // navigate back to the start screen
    public void showStartScreen() {
        cardLayout.show(mainPanel, START_SCREEN);
    }

    // entry point — launch the GUI on the event dispatch thread
    public static void launch() {
        SwingUtilities.invokeLater(() -> {
            GameWindow window = new GameWindow();
            window.setVisible(true);
        });
    }
}
