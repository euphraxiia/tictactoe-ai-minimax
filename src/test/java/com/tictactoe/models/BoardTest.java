package com.tictactoe.models;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import com.tictactoe.exceptions.InvalidMoveException;
import com.tictactoe.exceptions.InvalidPositionException;

// tests for the Board class — covers 2D array operations, win detection, and state management
@DisplayName("Board")
class BoardTest {

    private Board board;

    @BeforeEach
    void setUp() {
        board = new Board();
    }

    // =========================================================================
    // initialisation
    // =========================================================================

    @Nested
    @DisplayName("Initialisation")
    class Initialisation {

        @Test
        @DisplayName("New board has all cells empty")
        void newBoardAllCellsEmpty() {
            CellState[][] grid = board.getGrid();
            for (int row = 0; row < 3; row++) {
                for (int col = 0; col < 3; col++) {
                    assertThat(grid[row][col]).isEqualTo(CellState.EMPTY);
                }
            }
        }

        @Test
        @DisplayName("Default board is 3x3")
        void defaultBoardSize() {
            assertThat(board.getSize()).isEqualTo(3);
        }

        @Test
        @DisplayName("Default win length is 3")
        void defaultWinLength() {
            assertThat(board.getWinLength()).isEqualTo(3);
        }

        @Test
        @DisplayName("Custom board size")
        void customBoardSize() {
            Board customBoard = new Board(5);
            assertThat(customBoard.getSize()).isEqualTo(5);
            assertThat(customBoard.getWinLength()).isEqualTo(5);
        }

        @Test
        @DisplayName("Custom board size with different win length")
        void customBoardWithWinLength() {
            Board customBoard = new Board(5, 3);
            assertThat(customBoard.getSize()).isEqualTo(5);
            assertThat(customBoard.getWinLength()).isEqualTo(3);
        }

        @Test
        @DisplayName("Board size less than 3 throws exception")
        void invalidBoardSize() {
            assertThrows(IllegalArgumentException.class, () -> new Board(2));
        }

        @Test
        @DisplayName("Win length greater than size throws exception")
        void invalidWinLength() {
            assertThrows(IllegalArgumentException.class, () -> new Board(3, 4));
        }

        @Test
        @DisplayName("New board has zero mark count")
        void newBoardZeroMarks() {
            assertThat(board.getMarkCount()).isZero();
        }
    }

    // =========================================================================
    // place mark
    // =========================================================================

    @Nested
    @DisplayName("Place Mark")
    class PlaceMark {

        @Test
        @DisplayName("Place X in valid empty cell")
        void placeMarkValidCell() {
            board.placeMark(0, 0, CellState.X);
            assertThat(board.getCell(0, 0)).isEqualTo(CellState.X);
        }

        @Test
        @DisplayName("Place O in valid empty cell")
        void placeOValidCell() {
            board.placeMark(1, 1, CellState.O);
            assertThat(board.getCell(1, 1)).isEqualTo(CellState.O);
        }

        @Test
        @DisplayName("Mark count increments after placing mark")
        void markCountIncrements() {
            board.placeMark(0, 0, CellState.X);
            assertThat(board.getMarkCount()).isEqualTo(1);
            board.placeMark(1, 1, CellState.O);
            assertThat(board.getMarkCount()).isEqualTo(2);
        }

        @Test
        @DisplayName("Placing mark in occupied cell throws InvalidMoveException")
        void placeMarkOccupiedCell() {
            board.placeMark(0, 0, CellState.X);
            assertThrows(InvalidMoveException.class, () -> board.placeMark(0, 0, CellState.O));
        }

        @Test
        @DisplayName("Placing mark out of bounds throws InvalidPositionException")
        void placeMarkOutOfBounds() {
            assertThrows(InvalidPositionException.class, () -> board.placeMark(3, 0, CellState.X));
            assertThrows(InvalidPositionException.class, () -> board.placeMark(-1, 0, CellState.X));
            assertThrows(InvalidPositionException.class, () -> board.placeMark(0, 3, CellState.X));
            assertThrows(InvalidPositionException.class, () -> board.placeMark(0, -1, CellState.X));
        }
    }

    // =========================================================================
    // remove mark
    // =========================================================================

    @Nested
    @DisplayName("Remove Mark")
    class RemoveMark {

        @Test
        @DisplayName("Remove mark restores cell to empty")
        void removeMarkRestoresEmpty() {
            board.placeMark(0, 0, CellState.X);
            board.removeMark(0, 0);
            assertThat(board.getCell(0, 0)).isEqualTo(CellState.EMPTY);
        }

        @Test
        @DisplayName("Mark count decrements after removing mark")
        void markCountDecrements() {
            board.placeMark(0, 0, CellState.X);
            board.removeMark(0, 0);
            assertThat(board.getMarkCount()).isZero();
        }

        @Test
        @DisplayName("Removing from empty cell is safe (no-op)")
        void removeFromEmptyCell() {
            assertDoesNotThrow(() -> board.removeMark(0, 0));
            assertThat(board.getMarkCount()).isZero();
        }
    }

    // =========================================================================
    // valid move checks
    // =========================================================================

    @Nested
    @DisplayName("Valid Move Check")
    class ValidMoveCheck {

        @Test
        @DisplayName("Empty cell is valid move")
        void emptyCellIsValid() {
            assertThat(board.isValidMove(0, 0)).isTrue();
        }

        @Test
        @DisplayName("Occupied cell is not valid move")
        void occupiedCellNotValid() {
            board.placeMark(0, 0, CellState.X);
            assertThat(board.isValidMove(0, 0)).isFalse();
        }

        @Test
        @DisplayName("Out of bounds is not valid move")
        void outOfBoundsNotValid() {
            assertThat(board.isValidMove(-1, 0)).isFalse();
            assertThat(board.isValidMove(3, 0)).isFalse();
        }
    }

    // =========================================================================
    // board full detection
    // =========================================================================

    @Nested
    @DisplayName("Board Full Detection")
    class BoardFullDetection {

        @Test
        @DisplayName("Empty board is not full")
        void emptyBoardNotFull() {
            assertThat(board.isFull()).isFalse();
        }

        @Test
        @DisplayName("Partially filled board is not full")
        void partialBoardNotFull() {
            board.placeMark(0, 0, CellState.X);
            board.placeMark(1, 1, CellState.O);
            assertThat(board.isFull()).isFalse();
        }

        @Test
        @DisplayName("Completely filled board is full")
        void filledBoardIsFull() {
            fillBoard();
            assertThat(board.isFull()).isTrue();
        }

        @Test
        @DisplayName("Empty cell count reflects remaining spaces")
        void emptyCellCount() {
            assertThat(board.getEmptyCellCount()).isEqualTo(9);
            board.placeMark(0, 0, CellState.X);
            assertThat(board.getEmptyCellCount()).isEqualTo(8);
        }
    }

    // =========================================================================
    // clear board
    // =========================================================================

    @Nested
    @DisplayName("Clear Board")
    class ClearBoard {

        @Test
        @DisplayName("Clear resets all cells to empty")
        void clearResetsAllCells() {
            board.placeMark(0, 0, CellState.X);
            board.placeMark(1, 1, CellState.O);
            board.clear();

            CellState[][] grid = board.getGrid();
            for (int row = 0; row < 3; row++) {
                for (int col = 0; col < 3; col++) {
                    assertThat(grid[row][col]).isEqualTo(CellState.EMPTY);
                }
            }
        }

        @Test
        @DisplayName("Clear resets mark count")
        void clearResetsMarkCount() {
            board.placeMark(0, 0, CellState.X);
            board.clear();
            assertThat(board.getMarkCount()).isZero();
        }
    }

    // =========================================================================
    // deep copy
    // =========================================================================

    @Nested
    @DisplayName("Deep Copy")
    class DeepCopy {

        @Test
        @DisplayName("Deep copy creates independent board")
        void deepCopyIsIndependent() {
            board.placeMark(0, 0, CellState.X);
            Board copy = board.deepCopy();

            copy.placeMark(1, 1, CellState.O);

            assertThat(board.getCell(1, 1)).isEqualTo(CellState.EMPTY);
            assertThat(copy.getCell(1, 1)).isEqualTo(CellState.O);
        }

        @Test
        @DisplayName("Deep copy preserves all cell states")
        void deepCopyPreservesState() {
            board.placeMark(0, 0, CellState.X);
            board.placeMark(1, 1, CellState.O);
            board.placeMark(2, 2, CellState.X);

            Board copy = board.deepCopy();

            assertThat(copy.getCell(0, 0)).isEqualTo(CellState.X);
            assertThat(copy.getCell(1, 1)).isEqualTo(CellState.O);
            assertThat(copy.getCell(2, 2)).isEqualTo(CellState.X);
        }

        @Test
        @DisplayName("Deep copy preserves mark count")
        void deepCopyPreservesMarkCount() {
            board.placeMark(0, 0, CellState.X);
            board.placeMark(1, 1, CellState.O);

            Board copy = board.deepCopy();
            assertThat(copy.getMarkCount()).isEqualTo(2);
        }

        @Test
        @DisplayName("Deep copy equals original")
        void deepCopyEqualsOriginal() {
            board.placeMark(0, 0, CellState.X);
            Board copy = board.deepCopy();
            assertThat(copy).isEqualTo(board);
        }

        @Test
        @DisplayName("Modifying deep copy does not affect original")
        void modifyingCopyDoesNotAffectOriginal() {
            board.placeMark(0, 0, CellState.X);
            Board copy = board.deepCopy();
            copy.placeMark(2, 2, CellState.O);

            assertThat(board.getCell(2, 2)).isEqualTo(CellState.EMPTY);
        }
    }

    // =========================================================================
    // win detection
    // =========================================================================

    @Nested
    @DisplayName("Win Detection")
    class WinDetection {

        @Nested
        @DisplayName("Horizontal Wins")
        class HorizontalWins {

            @ParameterizedTest(name = "Row {0} horizontal win for X")
            @CsvSource({"0", "1", "2"})
            @DisplayName("X wins horizontally in each row")
            void horizontalWinX(int row) {
                board.placeMark(row, 0, CellState.X);
                board.placeMark(row, 1, CellState.X);
                board.placeMark(row, 2, CellState.X);
                assertThat(board.checkWin(CellState.X)).isTrue();
            }

            @ParameterizedTest(name = "Row {0} horizontal win for O")
            @CsvSource({"0", "1", "2"})
            @DisplayName("O wins horizontally in each row")
            void horizontalWinO(int row) {
                board.placeMark(row, 0, CellState.O);
                board.placeMark(row, 1, CellState.O);
                board.placeMark(row, 2, CellState.O);
                assertThat(board.checkWin(CellState.O)).isTrue();
            }
        }

        @Nested
        @DisplayName("Vertical Wins")
        class VerticalWins {

            @ParameterizedTest(name = "Column {0} vertical win for X")
            @CsvSource({"0", "1", "2"})
            @DisplayName("X wins vertically in each column")
            void verticalWinX(int col) {
                board.placeMark(0, col, CellState.X);
                board.placeMark(1, col, CellState.X);
                board.placeMark(2, col, CellState.X);
                assertThat(board.checkWin(CellState.X)).isTrue();
            }

            @ParameterizedTest(name = "Column {0} vertical win for O")
            @CsvSource({"0", "1", "2"})
            @DisplayName("O wins vertically in each column")
            void verticalWinO(int col) {
                board.placeMark(0, col, CellState.O);
                board.placeMark(1, col, CellState.O);
                board.placeMark(2, col, CellState.O);
                assertThat(board.checkWin(CellState.O)).isTrue();
            }
        }

        @Nested
        @DisplayName("Diagonal Wins")
        class DiagonalWins {

            @Test
            @DisplayName("Main diagonal win (top-left to bottom-right)")
            void mainDiagonalWin() {
                board.placeMark(0, 0, CellState.X);
                board.placeMark(1, 1, CellState.X);
                board.placeMark(2, 2, CellState.X);
                assertThat(board.checkWin(CellState.X)).isTrue();
            }

            @Test
            @DisplayName("Anti-diagonal win (top-right to bottom-left)")
            void antiDiagonalWin() {
                board.placeMark(0, 2, CellState.O);
                board.placeMark(1, 1, CellState.O);
                board.placeMark(2, 0, CellState.O);
                assertThat(board.checkWin(CellState.O)).isTrue();
            }
        }

        @Test
        @DisplayName("No false positive on empty board")
        void noFalsePositiveEmpty() {
            assertThat(board.checkWin(CellState.X)).isFalse();
            assertThat(board.checkWin(CellState.O)).isFalse();
        }

        @Test
        @DisplayName("No false positive on full board with no winner")
        void noFalsePositiveFullDraw() {
            // X O X / X X O / O X O — a known draw configuration
            board.placeMark(0, 0, CellState.X);
            board.placeMark(0, 1, CellState.O);
            board.placeMark(0, 2, CellState.X);
            board.placeMark(1, 0, CellState.X);
            board.placeMark(1, 1, CellState.X);
            board.placeMark(1, 2, CellState.O);
            board.placeMark(2, 0, CellState.O);
            board.placeMark(2, 1, CellState.X);
            board.placeMark(2, 2, CellState.O);

            assertThat(board.checkWin(CellState.X)).isFalse();
            assertThat(board.checkWin(CellState.O)).isFalse();
        }

        @Test
        @DisplayName("Partial row does not count as win")
        void partialRowNoWin() {
            board.placeMark(0, 0, CellState.X);
            board.placeMark(0, 1, CellState.X);
            assertThat(board.checkWin(CellState.X)).isFalse();
        }
    }

    // =========================================================================
    // available moves
    // =========================================================================

    @Nested
    @DisplayName("Available Moves")
    class AvailableMoves {

        @Test
        @DisplayName("Empty board returns 9 available moves")
        void emptyBoardNineMoves() {
            List<Move> moves = board.getAvailableMoves();
            assertThat(moves).hasSize(9);
        }

        @Test
        @DisplayName("Available moves decrease as marks are placed")
        void availableMovesDecrease() {
            board.placeMark(0, 0, CellState.X);
            board.placeMark(1, 1, CellState.O);
            List<Move> moves = board.getAvailableMoves();
            assertThat(moves).hasSize(7);
        }

        @Test
        @DisplayName("Full board returns empty list")
        void fullBoardNoMoves() {
            fillBoard();
            List<Move> moves = board.getAvailableMoves();
            assertThat(moves).isEmpty();
        }

        @Test
        @DisplayName("Available moves contain only empty cells")
        void movesAreEmptyCells() {
            board.placeMark(0, 0, CellState.X);
            List<Move> moves = board.getAvailableMoves();
            for (Move move : moves) {
                assertThat(board.getCell(move.getRow(), move.getCol())).isEqualTo(CellState.EMPTY);
            }
        }
    }

    // =========================================================================
    // board evaluation
    // =========================================================================

    @Nested
    @DisplayName("Board Evaluation")
    class Evaluation {

        @Test
        @DisplayName("Win returns positive score")
        void winPositiveScore() {
            board.placeMark(0, 0, CellState.X);
            board.placeMark(0, 1, CellState.X);
            board.placeMark(0, 2, CellState.X);
            assertThat(board.evaluate(CellState.X)).isEqualTo(10);
        }

        @Test
        @DisplayName("Loss returns negative score")
        void lossNegativeScore() {
            board.placeMark(0, 0, CellState.O);
            board.placeMark(0, 1, CellState.O);
            board.placeMark(0, 2, CellState.O);
            assertThat(board.evaluate(CellState.X)).isEqualTo(-10);
        }

        @Test
        @DisplayName("Neutral position returns zero")
        void neutralZero() {
            assertThat(board.evaluate(CellState.X)).isZero();
        }
    }

    // =========================================================================
    // equality and display
    // =========================================================================

    @Nested
    @DisplayName("Equality and Display")
    class EqualityAndDisplay {

        @Test
        @DisplayName("Boards with same state are equal")
        void equalBoards() {
            Board board2 = new Board();
            board.placeMark(0, 0, CellState.X);
            board2.placeMark(0, 0, CellState.X);
            assertThat(board).isEqualTo(board2);
        }

        @Test
        @DisplayName("Boards with different state are not equal")
        void unequalBoards() {
            Board board2 = new Board();
            board.placeMark(0, 0, CellState.X);
            board2.placeMark(0, 0, CellState.O);
            assertThat(board).isNotEqualTo(board2);
        }

        @Test
        @DisplayName("toString produces readable output")
        void toStringReadable() {
            String output = board.toString();
            assertThat(output).isNotBlank();
            assertThat(output).contains("|");
        }
    }

    // =========================================================================
    // expanded boards
    // =========================================================================

    @Nested
    @DisplayName("Expanded Board (4x4, 5x5)")
    class ExpandedBoard {

        @Test
        @DisplayName("4x4 board with 4-in-a-row win")
        void fourByFourWin() {
            Board b4 = new Board(4);
            b4.placeMark(0, 0, CellState.X);
            b4.placeMark(0, 1, CellState.X);
            b4.placeMark(0, 2, CellState.X);
            b4.placeMark(0, 3, CellState.X);
            assertThat(b4.checkWin(CellState.X)).isTrue();
        }

        @Test
        @DisplayName("5x5 board with 3-in-a-row win (custom win length)")
        void fiveByFiveWithThreeWin() {
            Board b5 = new Board(5, 3);
            b5.placeMark(2, 2, CellState.O);
            b5.placeMark(3, 3, CellState.O);
            b5.placeMark(4, 4, CellState.O);
            assertThat(b5.checkWin(CellState.O)).isTrue();
        }

        @Test
        @DisplayName("4x4 board has 16 available moves when empty")
        void fourByFourAvailableMoves() {
            Board b4 = new Board(4);
            assertThat(b4.getAvailableMoves()).hasSize(16);
        }
    }

    // =========================================================================
    // helpers
    // =========================================================================

    // fills the board with a known draw: X O X / X X O / O X O
    private void fillBoard() {
        board.placeMark(0, 0, CellState.X);
        board.placeMark(0, 1, CellState.O);
        board.placeMark(0, 2, CellState.X);
        board.placeMark(1, 0, CellState.X);
        board.placeMark(1, 1, CellState.X);
        board.placeMark(1, 2, CellState.O);
        board.placeMark(2, 0, CellState.O);
        board.placeMark(2, 1, CellState.X);
        board.placeMark(2, 2, CellState.O);
    }
}
