package com.tictactoe.models;

import java.time.LocalDateTime;
import java.util.Objects;

// encapsulates a single move — stores position, player, move number, and timestamp
public class Move {

    private final int row;
    private final int col;
    private final CellState player;
    private final int moveNumber;
    private final LocalDateTime timestamp;

    // simple constructor for available-move generation
    public Move(int row, int col) {
        this(row, col, CellState.EMPTY, 0);
    }

    // constructor with position and player
    public Move(int row, int col, CellState player) {
        this(row, col, player, 0);
    }

    // full constructor
    public Move(int row, int col, CellState player, int moveNumber) {
        this.row = row;
        this.col = col;
        this.player = player;
        this.moveNumber = moveNumber;
        this.timestamp = LocalDateTime.now();
    }

    // constructor including timestamp (used when loading saved games)
    public Move(int row, int col, CellState player, int moveNumber, LocalDateTime timestamp) {
        this.row = row;
        this.col = col;
        this.player = player;
        this.moveNumber = moveNumber;
        this.timestamp = timestamp;
    }

    public int getRow() { return row; }
    public int getCol() { return col; }
    public CellState getPlayer() { return player; }
    public int getMoveNumber() { return moveNumber; }
    public LocalDateTime getTimestamp() { return timestamp; }

    // converts to a 1-based position number for display
    public int toPositionNumber(int boardSize) {
        return row * boardSize + col + 1;
    }

    // creates a move from a 1-based position number
    public static Move fromPosition(int position, int boardSize, CellState player) {
        int r = (position - 1) / boardSize;
        int c = (position - 1) % boardSize;
        return new Move(r, c, player);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Move move = (Move) o;
        return row == move.row && col == move.col && player == move.player;
    }

    @Override
    public int hashCode() {
        return Objects.hash(row, col, player);
    }

    @Override
    public String toString() {
        return String.format("Move{%s -> (%d,%d) #%d}", player, row, col, moveNumber);
    }
}
