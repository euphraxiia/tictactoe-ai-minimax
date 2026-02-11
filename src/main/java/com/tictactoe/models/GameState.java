package com.tictactoe.models;

// represents the current state of a tic-tac-toe game
// state machine: START -> IN_PROGRESS -> (X_WON | O_WON | DRAW)
public enum GameState {

    START("Game Ready"),
    IN_PROGRESS("In Progress"),
    X_WON("X Wins!"),
    O_WON("O Wins!"),
    DRAW("Draw!"),
    PAUSED("Paused");

    private final String displayText;

    GameState(String displayText) {
        this.displayText = displayText;
    }

    public String getDisplayText() {
        return displayText;
    }

    // true if the game has concluded (win or draw)
    public boolean isTerminal() {
        return this == X_WON || this == O_WON || this == DRAW;
    }

    // true if the game is still active and playable
    public boolean isPlayable() {
        return this == START || this == IN_PROGRESS;
    }

    // returns the win state for a given player mark
    public static GameState winStateFor(CellState player) {
        return switch (player) {
            case X -> X_WON;
            case O -> O_WON;
            case EMPTY -> throw new IllegalArgumentException("EMPTY cannot win");
        };
    }

    @Override
    public String toString() {
        return displayText;
    }
}
