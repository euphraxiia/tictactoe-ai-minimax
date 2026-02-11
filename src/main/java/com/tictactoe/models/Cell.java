package com.tictactoe.models;

import java.util.Objects;

// represents a single cell on the game board with its position and state
public class Cell {

    private final int row;
    private final int col;
    private CellState state;

    public Cell(int row, int col) {
        this(row, col, CellState.EMPTY);
    }

    public Cell(int row, int col, CellState state) {
        this.row = row;
        this.col = col;
        this.state = state;
    }

    public int getRow() { return row; }
    public int getCol() { return col; }
    public CellState getState() { return state; }
    public void setState(CellState state) { this.state = state; }

    // true if this cell is unoccupied
    public boolean isEmpty() {
        return state == CellState.EMPTY;
    }

    // converts position to a 1-based number (1-9 for a 3x3 board)
    public int toPositionNumber(int boardSize) {
        return row * boardSize + col + 1;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Cell cell = (Cell) o;
        return row == cell.row && col == cell.col && state == cell.state;
    }

    @Override
    public int hashCode() {
        return Objects.hash(row, col, state);
    }

    @Override
    public String toString() {
        return String.format("Cell[%d,%d]=%s", row, col, state);
    }
}
