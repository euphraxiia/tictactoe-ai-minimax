package com.tictactoe.utils;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import com.tictactoe.models.CellState;
import com.tictactoe.models.Move;

// tests for MoveHistory — add, undo, redo, and history queries
@DisplayName("MoveHistory")
class MoveHistoryTest {

    private MoveHistory history;

    @BeforeEach
    void setUp() {
        history = new MoveHistory();
    }

    @Nested
    @DisplayName("Add Move")
    class AddMove {

        @Test
        @DisplayName("Adding a move increases count")
        void addIncreasesCount() {
            history.addMove(new Move(0, 0, CellState.X, 1));
            assertThat(history.size()).isEqualTo(1);
        }

        @Test
        @DisplayName("Multiple moves tracked in order")
        void multipleMoves() {
            history.addMove(new Move(0, 0, CellState.X, 1));
            history.addMove(new Move(1, 1, CellState.O, 2));
            assertThat(history.size()).isEqualTo(2);
            assertThat(history.getLastMove().getPlayer()).isEqualTo(CellState.O);
        }

        @Test
        @DisplayName("Adding move clears redo stack")
        void addClearsRedo() {
            history.addMove(new Move(0, 0, CellState.X, 1));
            history.undo();
            assertThat(history.canRedo()).isTrue();

            history.addMove(new Move(1, 1, CellState.O, 2));
            assertThat(history.canRedo()).isFalse();
        }
    }

    @Nested
    @DisplayName("Undo")
    class Undo {

        @Test
        @DisplayName("Undo returns last move")
        void undoReturnsLastMove() {
            Move move = new Move(0, 0, CellState.X, 1);
            history.addMove(move);

            Move undone = history.undo();
            assertThat(undone).isEqualTo(move);
        }

        @Test
        @DisplayName("Undo decreases count")
        void undoDecreasesCount() {
            history.addMove(new Move(0, 0, CellState.X, 1));
            history.undo();
            assertThat(history.size()).isZero();
        }

        @Test
        @DisplayName("Cannot undo empty history")
        void cannotUndoEmpty() {
            assertThrows(IllegalStateException.class, () -> history.undo());
        }

        @Test
        @DisplayName("canUndo returns false for empty history")
        void canUndoFalse() {
            assertThat(history.canUndo()).isFalse();
        }

        @Test
        @DisplayName("canUndo returns true after adding move")
        void canUndoTrue() {
            history.addMove(new Move(0, 0, CellState.X, 1));
            assertThat(history.canUndo()).isTrue();
        }
    }

    @Nested
    @DisplayName("Redo")
    class Redo {

        @Test
        @DisplayName("Redo returns undone move")
        void redoReturnsUndoneMove() {
            Move move = new Move(0, 0, CellState.X, 1);
            history.addMove(move);
            history.undo();

            Move redone = history.redo();
            assertThat(redone).isEqualTo(move);
        }

        @Test
        @DisplayName("Redo increases count")
        void redoIncreasesCount() {
            history.addMove(new Move(0, 0, CellState.X, 1));
            history.undo();
            history.redo();
            assertThat(history.size()).isEqualTo(1);
        }

        @Test
        @DisplayName("Cannot redo without undo")
        void cannotRedoWithoutUndo() {
            assertThrows(IllegalStateException.class, () -> history.redo());
        }

        @Test
        @DisplayName("canRedo returns true after undo")
        void canRedoAfterUndo() {
            history.addMove(new Move(0, 0, CellState.X, 1));
            history.undo();
            assertThat(history.canRedo()).isTrue();
        }
    }

    @Nested
    @DisplayName("History Query")
    class HistoryQuery {

        @Test
        @DisplayName("getMoves returns all moves in order")
        void getMovesInOrder() {
            history.addMove(new Move(0, 0, CellState.X, 1));
            history.addMove(new Move(1, 1, CellState.O, 2));
            history.addMove(new Move(2, 2, CellState.X, 3));

            assertThat(history.getMoves()).hasSize(3);
            assertThat(history.getMoves().get(0).getPlayer()).isEqualTo(CellState.X);
            assertThat(history.getMoves().get(1).getPlayer()).isEqualTo(CellState.O);
        }

        @Test
        @DisplayName("getLastMove throws on empty history")
        void lastMoveThrowsOnEmpty() {
            assertThrows(IllegalStateException.class, () -> history.getLastMove());
        }

        @Test
        @DisplayName("getMoves is unmodifiable")
        void movesUnmodifiable() {
            history.addMove(new Move(0, 0, CellState.X, 1));
            assertThrows(UnsupportedOperationException.class, () ->
                    history.getMoves().add(new Move(1, 1, CellState.O)));
        }
    }

    @Nested
    @DisplayName("Clear")
    class Clear {

        @Test
        @DisplayName("Clear removes all history")
        void clearRemovesAll() {
            history.addMove(new Move(0, 0, CellState.X, 1));
            history.addMove(new Move(1, 1, CellState.O, 2));
            history.clear();

            assertThat(history.size()).isZero();
            assertThat(history.canUndo()).isFalse();
            assertThat(history.canRedo()).isFalse();
        }
    }

    @Test
    @DisplayName("toString produces readable output")
    void toStringReadable() {
        history.addMove(new Move(0, 0, CellState.X, 1));
        String str = history.toString();
        assertThat(str).contains("MoveHistory");
        assertThat(str).contains("1");
    }
}
