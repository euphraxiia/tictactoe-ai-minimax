package com.tictactoe.utils;

import com.tictactoe.models.Board;

// centralised input validation for all game operations
public final class InputValidator {

    private InputValidator() {}

    // validates that a 1-based position number is within range
    public static boolean isValidPosition(int position, int boardSize) {
        return position >= 1 && position <= boardSize * boardSize;
    }

    // validates that row and column indices are within board bounds
    public static boolean isValidRowCol(int row, int col, int boardSize) {
        return row >= 0 && row < boardSize && col >= 0 && col < boardSize;
    }

    // validates a move is legal: within bounds and cell is empty
    public static boolean isValidMove(int position, Board board) {
        if (!isValidPosition(position, board.getSize())) {
            return false;
        }
        int[] rowCol = BoardUtils.positionToRowCol(position, board.getSize());
        return board.isValidMove(rowCol[0], rowCol[1]);
    }

    // checks whether a string is parseable as an integer
    public static boolean isInteger(String input) {
        if (input == null || input.isBlank()) return false;
        try {
            Integer.parseInt(input.trim());
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    // validates that a menu selection falls within the given range
    public static boolean isValidMenuSelection(int selection, int min, int max) {
        return selection >= min && selection <= max;
    }

    // validates the board size for expandable configurations
    public static boolean isValidBoardSize(int size) {
        return size >= 3 && size <= 10;
    }

    // returns a descriptive error message for an invalid position
    public static String getPositionErrorMessage(int position, int boardSize) {
        int maxPos = boardSize * boardSize;
        if (position < 1 || position > maxPos) {
            return String.format("Position must be between 1 and %d. You entered: %d", maxPos, position);
        }
        return String.format("Position %d is already occupied. Choose another.", position);
    }
}
