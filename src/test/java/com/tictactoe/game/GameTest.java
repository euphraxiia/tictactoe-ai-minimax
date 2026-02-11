package com.tictactoe.game;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import com.tictactoe.exceptions.GameOverException;
import com.tictactoe.exceptions.InvalidMoveException;
import com.tictactoe.models.AIPlayer;
import com.tictactoe.models.CellState;
import com.tictactoe.models.Difficulty;
import com.tictactoe.models.GameState;
import com.tictactoe.models.HumanPlayer;
import com.tictactoe.models.Move;
import com.tictactoe.models.Player;

// tests for the Game class — game flow, state transitions, undo/redo, and win/draw detection
@DisplayName("Game")
class GameTest {

    private Game game;
    private Player playerX;
    private Player playerO;

    @BeforeEach
    void setUp() {
        playerX = new HumanPlayer("Player X", CellState.X);
        playerO = new HumanPlayer("Player O", CellState.O);
        game = new Game(playerX, playerO);
    }

    @Nested
    @DisplayName("Initial State")
    class InitialState {

        @Test
        @DisplayName("Game starts in START state")
        void startsInStartState() {
            assertThat(game.getGameState()).isEqualTo(GameState.START);
        }

        @Test
        @DisplayName("X moves first")
        void xMovesFirst() {
            assertThat(game.getCurrentPlayer()).isEqualTo(playerX);
        }

        @Test
        @DisplayName("Move count is zero")
        void moveCountZero() {
            assertThat(game.getMoveCount()).isZero();
        }

        @Test
        @DisplayName("No winner initially")
        void noWinnerInitially() {
            assertThat(game.getWinner()).isNull();
        }
    }

    @Nested
    @DisplayName("Move Execution")
    class MoveExecution {

        @Test
        @DisplayName("First move transitions to IN_PROGRESS")
        void firstMoveTransitions() {
            game.makeMove(0, 0);
            assertThat(game.getGameState()).isEqualTo(GameState.IN_PROGRESS);
        }

        @Test
        @DisplayName("Players alternate turns")
        void playersAlternate() {
            game.makeMove(0, 0);
            assertThat(game.getCurrentPlayer()).isEqualTo(playerO);

            game.makeMove(1, 1);
            assertThat(game.getCurrentPlayer()).isEqualTo(playerX);
        }

        @Test
        @DisplayName("Move count increments correctly")
        void moveCountIncrements() {
            game.makeMove(0, 0);
            assertThat(game.getMoveCount()).isEqualTo(1);

            game.makeMove(1, 1);
            assertThat(game.getMoveCount()).isEqualTo(2);
        }

        @Test
        @DisplayName("Move by position works correctly")
        void moveByPosition() {
            game.makeMoveByPosition(5); // Center (1,1)
            assertThat(game.getBoard().getCell(1, 1)).isEqualTo(CellState.X);
        }

        @Test
        @DisplayName("Invalid move throws exception")
        void invalidMoveThrows() {
            game.makeMove(0, 0);
            assertThrows(InvalidMoveException.class, () -> game.makeMove(0, 0));
        }
    }

    @Nested
    @DisplayName("Win Detection")
    class WinDetection {

        @Test
        @DisplayName("X wins with horizontal line")
        void xWinsHorizontal() {
            // X moves: (0,0), (0,1), (0,2)
            // O moves: (1,0), (1,1)
            game.makeMove(0, 0); // X
            game.makeMove(1, 0); // O
            game.makeMove(0, 1); // X
            game.makeMove(1, 1); // O
            game.makeMove(0, 2); // X wins

            assertThat(game.getGameState()).isEqualTo(GameState.X_WON);
            assertThat(game.getWinner()).isEqualTo(playerX);
        }

        @Test
        @DisplayName("O wins with vertical line")
        void oWinsVertical() {
            game.makeMove(0, 0); // X
            game.makeMove(0, 1); // O
            game.makeMove(1, 0); // X
            game.makeMove(1, 1); // O
            game.makeMove(2, 2); // X
            game.makeMove(2, 1); // O wins

            assertThat(game.getGameState()).isEqualTo(GameState.O_WON);
            assertThat(game.getWinner()).isEqualTo(playerO);
        }

        @Test
        @DisplayName("Diagonal win is detected")
        void diagonalWin() {
            game.makeMove(0, 0); // X
            game.makeMove(0, 1); // O
            game.makeMove(1, 1); // X
            game.makeMove(0, 2); // O
            game.makeMove(2, 2); // X wins diagonal

            assertThat(game.getGameState()).isEqualTo(GameState.X_WON);
        }

        @Test
        @DisplayName("Move after game over throws exception")
        void moveAfterGameOverThrows() {
            game.makeMove(0, 0); // X
            game.makeMove(1, 0); // O
            game.makeMove(0, 1); // X
            game.makeMove(1, 1); // O
            game.makeMove(0, 2); // X wins

            assertThrows(GameOverException.class, () -> game.makeMove(2, 2));
        }
    }

    @Nested
    @DisplayName("Draw Detection")
    class DrawDetection {

        @Test
        @DisplayName("Full board with no winner is draw")
        void fullBoardDraw() {
            // X O X
            // X X O
            // O X O  (draw)
            game.makeMove(0, 0); // X
            game.makeMove(0, 1); // O
            game.makeMove(0, 2); // X
            game.makeMove(1, 2); // O
            game.makeMove(1, 0); // X
            game.makeMove(2, 0); // O
            game.makeMove(1, 1); // X
            game.makeMove(2, 2); // O
            game.makeMove(2, 1); // X — draw

            assertThat(game.getGameState()).isEqualTo(GameState.DRAW);
            assertThat(game.getWinner()).isNull();
        }
    }

    @Nested
    @DisplayName("Undo/Redo")
    class UndoRedo {

        @Test
        @DisplayName("Undo reverts last move")
        void undoRevertsMove() {
            game.makeMove(0, 0);
            game.undoMove();

            assertThat(game.getBoard().getCell(0, 0)).isEqualTo(CellState.EMPTY);
            assertThat(game.getMoveCount()).isZero();
        }

        @Test
        @DisplayName("Redo reapplies undone move")
        void redoReappliesMove() {
            game.makeMove(0, 0);
            game.undoMove();
            game.redoMove();

            assertThat(game.getBoard().getCell(0, 0)).isEqualTo(CellState.X);
            assertThat(game.getMoveCount()).isEqualTo(1);
        }

        @Test
        @DisplayName("Cannot undo with no history")
        void cannotUndoEmpty() {
            assertThrows(IllegalStateException.class, () -> game.undoMove());
        }

        @Test
        @DisplayName("Cannot redo with no undone moves")
        void cannotRedoEmpty() {
            assertThrows(IllegalStateException.class, () -> game.redoMove());
        }

        @Test
        @DisplayName("canUndo and canRedo reflect state correctly")
        void canUndoCanRedo() {
            assertThat(game.canUndo()).isFalse();
            assertThat(game.canRedo()).isFalse();

            game.makeMove(0, 0);
            assertThat(game.canUndo()).isTrue();

            game.undoMove();
            assertThat(game.canRedo()).isTrue();
        }
    }

    @Nested
    @DisplayName("Hint System")
    class HintSystem {

        @Test
        @DisplayName("Hint returns a valid move")
        void hintReturnsValidMove() {
            Move hint = game.getHint();
            assertThat(hint).isNotNull();
            assertThat(game.getBoard().isValidMove(hint.getRow(), hint.getCol())).isTrue();
        }
    }

    @Nested
    @DisplayName("Game Properties")
    class GameProperties {

        @Test
        @DisplayName("isVsAI false for two human players")
        void isVsAIFalse() {
            assertThat(game.isVsAI()).isFalse();
        }

        @Test
        @DisplayName("isVsAI true when one player is AI")
        void isVsAITrue() {
            Player ai = new AIPlayer("AI", CellState.O, Difficulty.HARD);
            Game aiGame = new Game(playerX, ai);
            assertThat(aiGame.isVsAI()).isTrue();
        }

        @Test
        @DisplayName("Elapsed time is tracked")
        void elapsedTimeTracked() {
            assertThat(game.getElapsedTime()).isNotNull();
            assertThat(game.getFormattedElapsedTime()).contains("m");
        }
    }
}
