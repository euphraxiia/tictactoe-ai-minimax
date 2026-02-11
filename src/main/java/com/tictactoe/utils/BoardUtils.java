package com.tictactoe.utils;

import com.tictactoe.models.Board;
import com.tictactoe.models.CellState;
import com.tictactoe.models.Move;

// static utility methods for board analysis and position conversion
public final class BoardUtils {

    private BoardUtils() {}

    // converts a 1-based position number to [row, col] indices
    // e.g. on a 3x3 board: 1->(0,0), 5->(1,1), 9->(2,2)
    public static int[] positionToRowCol(int position, int boardSize) {
        if (position < 1 || position > boardSize * boardSize) {
            throw new IllegalArgumentException(
                    String.format("Position %d is out of range [1, %d]", position, boardSize * boardSize));
        }
        int row = (position - 1) / boardSize;
        int col = (position - 1) % boardSize;
        return new int[]{row, col};
    }

    // converts row and column to a 1-based position number
    public static int rowColToPosition(int row, int col, int boardSize) {
        return row * boardSize + col + 1;
    }

    // counts the number of a specific mark type on the board
    public static int countMarks(Board board, CellState mark) {
        int count = 0;
        CellState[][] grid = board.getGrid();
        for (int row = 0; row < board.getSize(); row++) {
            for (int col = 0; col < board.getSize(); col++) {
                if (grid[row][col] == mark) {
                    count++;
                }
            }
        }
        return count;
    }

    // true if the board is in a terminal state (win or draw)
    public static boolean isTerminal(Board board) {
        return board.checkWin(CellState.X) || board.checkWin(CellState.O) || board.isFull();
    }

    // returns the winner's mark, or null if no winner
    public static CellState getWinner(Board board) {
        if (board.checkWin(CellState.X)) return CellState.X;
        if (board.checkWin(CellState.O)) return CellState.O;
        return null;
    }

    // checks if a player has a fork (two or more ways to win)
    public static boolean hasFork(Board board, CellState player) {
        int winningMoves = 0;
        for (Move move : board.getAvailableMoves()) {
            Board temp = board.deepCopy();
            temp.placeMark(move.getRow(), move.getCol(), player);
            if (temp.checkWin(player)) {
                winningMoves++;
            }
        }
        return winningMoves >= 2;
    }

    // generates a numbered reference grid (1-9) for display
    public static String getPositionReference(int size) {
        StringBuilder sb = new StringBuilder();
        for (int row = 0; row < size; row++) {
            sb.append("  ");
            for (int col = 0; col < size; col++) {
                int pos = rowColToPosition(row, col, size);
                sb.append(String.format(" %d ", pos));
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

    // element-by-element comparison of two boards
    public static boolean areBoardsEqual(Board board1, Board board2) {
        if (board1.getSize() != board2.getSize()) return false;
        CellState[][] grid1 = board1.getGrid();
        CellState[][] grid2 = board2.getGrid();
        for (int row = 0; row < board1.getSize(); row++) {
            for (int col = 0; col < board1.getSize(); col++) {
                if (grid1[row][col] != grid2[row][col]) {
                    return false;
                }
            }
        }
        return true;
    }

    // returns the strategic value of a position: centre > corner > edge
    public static int getPositionPriority(int row, int col, int size) {
        int centre = size / 2;
        if (row == centre && col == centre) return 4;
        if ((row == 0 || row == size - 1) && (col == 0 || col == size - 1)) return 3;
        return 2;
    }

    // compact serialised representation: "XO_|_X_|OOX"
    public static String toBoardString(Board board) {
        StringBuilder sb = new StringBuilder();
        CellState[][] grid = board.getGrid();
        for (int row = 0; row < board.getSize(); row++) {
            if (row > 0) sb.append('|');
            for (int col = 0; col < board.getSize(); col++) {
                sb.append(grid[row][col] == CellState.EMPTY ? '_' : grid[row][col].getSymbol());
            }
        }
        return sb.toString();
    }
}
