package com.tictactoe.models;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import com.tictactoe.exceptions.InvalidMoveException;
import com.tictactoe.exceptions.InvalidPositionException;

// represents the tic-tac-toe game board using a 2D array
// this is the primary data structure — a CellState[][] grid where each element
// tracks whether a cell is empty, X, or O
//
// key 2D array operations demonstrated:
//   - initialisation (filling grid with EMPTY)
//   - row traversal (horizontal win checks)
//   - column traversal (vertical win checks)
//   - diagonal traversal (both diagonal win checks)
//   - deep copy (independent copies for AI simulation)
//   - bounds checking (validating positions before access)
//   - state comparison (comparing board configurations)
public class Board {

    public static final int DEFAULT_SIZE = 3;

    private final CellState[][] grid;   // the 2D array representing the board
    private final int size;             // board dimension (rows and columns)
    private final int winLength;        // consecutive marks needed to win
    private int markCount;              // tracks placed marks for O(1) isFull checks

    public Board() {
        this(DEFAULT_SIZE);
    }

    public Board(int size) {
        this(size, size);
    }

    public Board(int size, int winLength) {
        if (size < 3) {
            throw new IllegalArgumentException("Board size must be at least 3, got: " + size);
        }
        if (winLength < 3 || winLength > size) {
            throw new IllegalArgumentException(
                    "Win length must be between 3 and " + size + ", got: " + winLength);
        }
        this.size = size;
        this.winLength = winLength;
        this.grid = new CellState[size][size];
        this.markCount = 0;
        initialiseBoard();
    }

    // fills every cell in the 2D array with EMPTY
    private void initialiseBoard() {
        for (int row = 0; row < size; row++) {
            for (int col = 0; col < size; col++) {
                grid[row][col] = CellState.EMPTY;
            }
        }
    }

    // places a mark at the given position after validating bounds and occupancy
    public void placeMark(int row, int col, CellState mark) {
        validatePosition(row, col);
        if (grid[row][col] != CellState.EMPTY) {
            throw new InvalidMoveException(
                    String.format("Cell (%d, %d) is already occupied by %s", row, col, grid[row][col]));
        }
        grid[row][col] = mark;
        markCount++;
    }

    // removes a mark (restores to empty) — used by AI during game tree exploration
    public void removeMark(int row, int col) {
        validatePosition(row, col);
        if (grid[row][col] != CellState.EMPTY) {
            grid[row][col] = CellState.EMPTY;
            markCount--;
        }
    }

    // checks whether a position is valid and unoccupied
    public boolean isValidMove(int row, int col) {
        return isWithinBounds(row, col) && grid[row][col] == CellState.EMPTY;
    }

    // returns the state of the cell at the given position
    public CellState getCell(int row, int col) {
        validatePosition(row, col);
        return grid[row][col];
    }

    // true if all cells are filled — uses mark counter for O(1) performance
    public boolean isFull() {
        return markCount >= size * size;
    }

    // returns the number of empty cells remaining
    public int getEmptyCellCount() {
        return (size * size) - markCount;
    }

    // resets all cells to EMPTY
    public void clear() {
        markCount = 0;
        initialiseBoard();
    }

    // creates a deep copy of the board for AI simulation
    // performs an element-by-element copy of the 2D array so the copy
    // can be modified without affecting the original
    public Board deepCopy() {
        Board copy = new Board(size, winLength);
        for (int row = 0; row < size; row++) {
            for (int col = 0; col < size; col++) {
                copy.grid[row][col] = this.grid[row][col];
            }
        }
        copy.markCount = this.markCount;
        return copy;
    }

    // =========================================================================
    // win detection — 2D array traversal patterns
    // =========================================================================

    // checks all rows, columns, and diagonals for a win
    public boolean checkWin(CellState player) {
        return checkRows(player) || checkColumns(player) || checkDiagonals(player);
    }

    // row traversal: checks each row for winLength consecutive marks
    private boolean checkRows(CellState player) {
        for (int row = 0; row < size; row++) {
            for (int colStart = 0; colStart <= size - winLength; colStart++) {
                boolean win = true;
                for (int offset = 0; offset < winLength; offset++) {
                    if (grid[row][colStart + offset] != player) {
                        win = false;
                        break;
                    }
                }
                if (win) return true;
            }
        }
        return false;
    }

    // column traversal: checks each column for winLength consecutive marks
    private boolean checkColumns(CellState player) {
        for (int col = 0; col < size; col++) {
            for (int rowStart = 0; rowStart <= size - winLength; rowStart++) {
                boolean win = true;
                for (int offset = 0; offset < winLength; offset++) {
                    if (grid[rowStart + offset][col] != player) {
                        win = false;
                        break;
                    }
                }
                if (win) return true;
            }
        }
        return false;
    }

    // diagonal traversal: checks main diagonals and anti-diagonals
    private boolean checkDiagonals(CellState player) {
        // main diagonals (top-left to bottom-right)
        for (int row = 0; row <= size - winLength; row++) {
            for (int col = 0; col <= size - winLength; col++) {
                boolean win = true;
                for (int offset = 0; offset < winLength; offset++) {
                    if (grid[row + offset][col + offset] != player) {
                        win = false;
                        break;
                    }
                }
                if (win) return true;
            }
        }

        // anti-diagonals (top-right to bottom-left)
        for (int row = 0; row <= size - winLength; row++) {
            for (int col = winLength - 1; col < size; col++) {
                boolean win = true;
                for (int offset = 0; offset < winLength; offset++) {
                    if (grid[row + offset][col - offset] != player) {
                        win = false;
                        break;
                    }
                }
                if (win) return true;
            }
        }

        return false;
    }

    // =========================================================================
    // available moves — 2D array scan
    // =========================================================================

    // scans the entire grid and returns a list of all empty cell positions
    public List<Move> getAvailableMoves() {
        List<Move> moves = new ArrayList<>();
        for (int row = 0; row < size; row++) {
            for (int col = 0; col < size; col++) {
                if (grid[row][col] == CellState.EMPTY) {
                    moves.add(new Move(row, col));
                }
            }
        }
        return moves;
    }

    // =========================================================================
    // evaluation
    // =========================================================================

    // simple board evaluation: +10 for win, -10 for loss, 0 otherwise
    public int evaluate(CellState player) {
        if (checkWin(player)) return 10;
        if (checkWin(player.opponent())) return -10;
        return 0;
    }

    // =========================================================================
    // getters and utility
    // =========================================================================

    public int getSize() { return size; }
    public int getWinLength() { return winLength; }
    public int getMarkCount() { return markCount; }
    public CellState[][] getGrid() { return grid; }

    public boolean isWithinBounds(int row, int col) {
        return row >= 0 && row < size && col >= 0 && col < size;
    }

    // validates that a position is within bounds
    private void validatePosition(int row, int col) {
        if (!isWithinBounds(row, col)) {
            throw new InvalidPositionException(
                    String.format("Position (%d, %d) is out of bounds for a %dx%d board",
                            row, col, size, size));
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Board board = (Board) o;
        if (size != board.size || winLength != board.winLength) return false;
        return Arrays.deepEquals(grid, board.grid);
    }

    @Override
    public int hashCode() {
        int result = Arrays.deepHashCode(grid);
        result = 31 * result + size;
        return result;
    }

    // formatted string for console display
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        for (int row = 0; row < size; row++) {
            sb.append("  ");
            for (int col = 0; col < size; col++) {
                sb.append(' ').append(grid[row][col].getSymbol()).append(' ');
                if (col < size - 1) sb.append('|');
            }
            sb.append('\n');
            if (row < size - 1) {
                sb.append("  ");
                sb.append("-".repeat(size * 4 - 1));
                sb.append('\n');
            }
        }
        return sb.toString();
    }
}
