package com.tictactoe.utils;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import com.tictactoe.models.Board;
import com.tictactoe.models.CellState;

// tests for BoardUtils — position conversion, board analysis, and serialisation
@DisplayName("BoardUtils")
class BoardUtilsTest {

    @Nested
    @DisplayName("Position Conversion")
    class PositionConversion {

        @ParameterizedTest(name = "Position {0} → ({1},{2})")
        @CsvSource({
                "1, 0, 0",
                "2, 0, 1",
                "3, 0, 2",
                "4, 1, 0",
                "5, 1, 1",
                "6, 1, 2",
                "7, 2, 0",
                "8, 2, 1",
                "9, 2, 2"
        })
        @DisplayName("Position to row/col for 3x3 board")
        void positionToRowCol(int pos, int expectedRow, int expectedCol) {
            int[] result = BoardUtils.positionToRowCol(pos, 3);
            assertThat(result[0]).isEqualTo(expectedRow);
            assertThat(result[1]).isEqualTo(expectedCol);
        }

        @ParameterizedTest(name = "({0},{1}) → Position {2}")
        @CsvSource({
                "0, 0, 1",
                "0, 2, 3",
                "1, 1, 5",
                "2, 2, 9"
        })
        @DisplayName("Row/col to position for 3x3 board")
        void rowColToPosition(int row, int col, int expectedPos) {
            assertThat(BoardUtils.rowColToPosition(row, col, 3)).isEqualTo(expectedPos);
        }

        @Test
        @DisplayName("Invalid position throws exception")
        void invalidPositionThrows() {
            assertThrows(IllegalArgumentException.class, () -> BoardUtils.positionToRowCol(0, 3));
            assertThrows(IllegalArgumentException.class, () -> BoardUtils.positionToRowCol(10, 3));
        }
    }

    @Nested
    @DisplayName("Board Analysis")
    class BoardAnalysis {

        @Test
        @DisplayName("countMarks counts correctly")
        void countMarks() {
            Board board = new Board();
            board.placeMark(0, 0, CellState.X);
            board.placeMark(1, 1, CellState.X);
            board.placeMark(0, 1, CellState.O);

            assertThat(BoardUtils.countMarks(board, CellState.X)).isEqualTo(2);
            assertThat(BoardUtils.countMarks(board, CellState.O)).isEqualTo(1);
            assertThat(BoardUtils.countMarks(board, CellState.EMPTY)).isEqualTo(6);
        }

        @Test
        @DisplayName("isTerminal detects win")
        void isTerminalWin() {
            Board board = new Board();
            board.placeMark(0, 0, CellState.X);
            board.placeMark(0, 1, CellState.X);
            board.placeMark(0, 2, CellState.X);

            assertThat(BoardUtils.isTerminal(board)).isTrue();
        }

        @Test
        @DisplayName("isTerminal detects non-terminal state")
        void isTerminalFalse() {
            Board board = new Board();
            board.placeMark(0, 0, CellState.X);

            assertThat(BoardUtils.isTerminal(board)).isFalse();
        }

        @Test
        @DisplayName("getWinner returns correct winner")
        void getWinner() {
            Board board = new Board();
            board.placeMark(0, 0, CellState.O);
            board.placeMark(0, 1, CellState.O);
            board.placeMark(0, 2, CellState.O);

            assertThat(BoardUtils.getWinner(board)).isEqualTo(CellState.O);
        }

        @Test
        @DisplayName("getWinner returns null when no winner")
        void getWinnerNull() {
            Board board = new Board();
            assertThat(BoardUtils.getWinner(board)).isNull();
        }
    }

    @Nested
    @DisplayName("Board Comparison")
    class BoardComparison {

        @Test
        @DisplayName("Equal boards are detected")
        void equalBoards() {
            Board b1 = new Board();
            Board b2 = new Board();
            b1.placeMark(0, 0, CellState.X);
            b2.placeMark(0, 0, CellState.X);

            assertThat(BoardUtils.areBoardsEqual(b1, b2)).isTrue();
        }

        @Test
        @DisplayName("Different boards are detected")
        void differentBoards() {
            Board b1 = new Board();
            Board b2 = new Board();
            b1.placeMark(0, 0, CellState.X);
            b2.placeMark(0, 0, CellState.O);

            assertThat(BoardUtils.areBoardsEqual(b1, b2)).isFalse();
        }
    }

    @Nested
    @DisplayName("Position Priority")
    class PositionPriority {

        @Test
        @DisplayName("Center has highest priority")
        void centerHighest() {
            assertThat(BoardUtils.getPositionPriority(1, 1, 3)).isEqualTo(4);
        }

        @Test
        @DisplayName("Corners have second highest priority")
        void cornersPriority() {
            assertThat(BoardUtils.getPositionPriority(0, 0, 3)).isEqualTo(3);
            assertThat(BoardUtils.getPositionPriority(0, 2, 3)).isEqualTo(3);
            assertThat(BoardUtils.getPositionPriority(2, 0, 3)).isEqualTo(3);
            assertThat(BoardUtils.getPositionPriority(2, 2, 3)).isEqualTo(3);
        }

        @Test
        @DisplayName("Edges have lowest priority")
        void edgesPriority() {
            assertThat(BoardUtils.getPositionPriority(0, 1, 3)).isEqualTo(2);
            assertThat(BoardUtils.getPositionPriority(1, 0, 3)).isEqualTo(2);
        }
    }

    @Nested
    @DisplayName("Serialization")
    class Serialization {

        @Test
        @DisplayName("toBoardString produces correct format")
        void toBoardString() {
            Board board = new Board();
            board.placeMark(0, 0, CellState.X);
            board.placeMark(0, 2, CellState.O);

            String result = BoardUtils.toBoardString(board);
            assertThat(result).isEqualTo("X_O|___|___");
        }

        @Test
        @DisplayName("Position reference grid is generated")
        void positionReference() {
            String ref = BoardUtils.getPositionReference(3);
            assertThat(ref).contains("1");
            assertThat(ref).contains("9");
            assertThat(ref).contains("|");
        }
    }
}
