package com.tictactoe.models;

// represents the possible states of a cell on the board
public enum CellState {

    EMPTY(' '),
    X('X'),
    O('O');

    private final char symbol;

    CellState(char symbol) {
        this.symbol = symbol;
    }

    // display character for rendering
    public char getSymbol() {
        return symbol;
    }

    // returns the opposing player's mark
    public CellState opponent() {
        return switch (this) {
            case X -> O;
            case O -> X;
            case EMPTY -> throw new IllegalStateException("EMPTY has no opponent");
        };
    }

    // true if this represents an actual player mark (X or O)
    public boolean isPlayerMark() {
        return this != EMPTY;
    }

    @Override
    public String toString() {
        return String.valueOf(symbol);
    }
}
