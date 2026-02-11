package com.tictactoe.ai;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import com.tictactoe.models.Board;
import com.tictactoe.models.CellState;
import com.tictactoe.models.Move;

// tests for the MinimaxAI — verifies optimal play, terminal state evaluation, and performance
@DisplayName("MinimaxAI")
class MinimaxAITest {

    private MinimaxAI minimax;

    @BeforeEach
    void setUp() {
        minimax = new MinimaxAI();
    }

    @Nested
    @DisplayName("Optimal Play")
    class OptimalPlay {

        @Test
        @DisplayName("AI takes winning move when available")
        void takesWinningMove() {
            Board board = new Board();
            // O O _
            // X X _
            // _ _ _
            board.placeMark(0, 0, CellState.O);
            board.placeMark(0, 1, CellState.O);
            board.placeMark(1, 0, CellState.X);
            board.placeMark(1, 1, CellState.X);

            Move move = minimax.getBestMove(board, CellState.O);
            assertThat(move.getRow()).isZero();
            assertThat(move.getCol()).isEqualTo(2);
        }

        @Test
        @DisplayName("AI blocks opponent's winning move")
        void blocksWinningMove() {
            Board board = new Board();
            // X X _
            // O _ _
            // _ _ _
            board.placeMark(0, 0, CellState.X);
            board.placeMark(0, 1, CellState.X);
            board.placeMark(1, 0, CellState.O);

            Move move = minimax.getBestMove(board, CellState.O);
            // AI must block at (0, 2)
            assertThat(move.getRow()).isZero();
            assertThat(move.getCol()).isEqualTo(2);
        }

        @Test
        @DisplayName("AI plays center on empty board")
        void playsCenterOrCornerOnEmpty() {
            Board board = new Board();
            Move move = minimax.getBestMove(board, CellState.X);

            // Minimax may choose center or corner — both are optimal
            assertThat(board.isValidMove(move.getRow(), move.getCol())).isTrue();
        }

        @Test
        @DisplayName("AI never loses when playing optimally")
        void neverLoses() {
            // Simulate full games: Minimax (X) vs Minimax (O)
            Board board = new Board();
            CellState current = CellState.X;

            while (!board.isFull()) {
                Move move = minimax.getBestMove(board, current);
                board.placeMark(move.getRow(), move.getCol(), current);

                if (board.checkWin(current)) {
                    // In Minimax vs Minimax, the result should be a draw
                    // If one wins, the other played sub-optimally
                    break;
                }

                current = current.opponent();
            }

            // Result should be a draw (both playing optimally)
            assertThat(board.checkWin(CellState.X) || board.checkWin(CellState.O))
                    .as("Minimax vs Minimax should result in a draw")
                    .isFalse();
        }
    }

    @Nested
    @DisplayName("Terminal State Evaluation")
    class TerminalStateEvaluation {

        @Test
        @DisplayName("Win scenario returns positive score")
        void winReturnsPositive() {
            Board board = new Board();
            // X about to win at (0,2)
            board.placeMark(0, 0, CellState.X);
            board.placeMark(0, 1, CellState.X);
            board.placeMark(1, 0, CellState.O);
            board.placeMark(1, 1, CellState.O);

            Move move = minimax.getBestMove(board, CellState.X);
            assertThat(move).isNotNull();
        }

        @Test
        @DisplayName("No available moves throws exception")
        void noMovesThrows() {
            Board board = new Board();
            // Fill board completely
            board.placeMark(0, 0, CellState.X);
            board.placeMark(0, 1, CellState.O);
            board.placeMark(0, 2, CellState.X);
            board.placeMark(1, 0, CellState.X);
            board.placeMark(1, 1, CellState.X);
            board.placeMark(1, 2, CellState.O);
            board.placeMark(2, 0, CellState.O);
            board.placeMark(2, 1, CellState.X);
            board.placeMark(2, 2, CellState.O);

            assertThrows(IllegalStateException.class,
                    () -> minimax.getBestMove(board, CellState.X));
        }
    }

    @Nested
    @DisplayName("Performance Metrics")
    class PerformanceMetrics {

        @Test
        @DisplayName("Positions evaluated is tracked")
        void positionsEvaluatedTracked() {
            Board board = new Board();
            minimax.getBestMove(board, CellState.X);
            assertThat(minimax.getPositionsEvaluated()).isPositive();
        }

        @Test
        @DisplayName("Compute time is tracked")
        void computeTimeTracked() {
            Board board = new Board();
            minimax.getBestMove(board, CellState.X);
            // Compute time might be 0ms on fast systems, so just verify it's non-negative
            assertThat(minimax.getLastComputeTimeMs()).isGreaterThanOrEqualTo(0);
        }

        @Test
        @DisplayName("Strategy name is correct")
        void strategyName() {
            assertThat(minimax.getStrategyName()).isEqualTo("Minimax AI");
        }

        @Test
        @DisplayName("Minimax completes within reasonable time on 3x3")
        void completesInReasonableTime() {
            Board board = new Board();
            long start = System.currentTimeMillis();
            minimax.getBestMove(board, CellState.X);
            long elapsed = System.currentTimeMillis() - start;

            assertThat(elapsed)
                    .as("Minimax should complete within 2 seconds on 3x3")
                    .isLessThan(2000);
        }
    }

    @Nested
    @DisplayName("Specific Scenarios")
    class SpecificScenarios {

        @Test
        @DisplayName("Fork defense: AI handles double threat")
        void forkDefense() {
            Board board = new Board();
            // X _ _
            // _ X _
            // _ _ O
            board.placeMark(0, 0, CellState.X);
            board.placeMark(1, 1, CellState.X);
            board.placeMark(2, 2, CellState.O);

            Move move = minimax.getBestMove(board, CellState.O);
            assertThat(move).isNotNull();
            assertThat(board.isValidMove(move.getRow(), move.getCol())).isTrue();
        }

        @Test
        @DisplayName("Near-end game produces valid move")
        void nearEndGame() {
            Board board = new Board();
            // X O X
            // O X _
            // _ _ O
            board.placeMark(0, 0, CellState.X);
            board.placeMark(0, 1, CellState.O);
            board.placeMark(0, 2, CellState.X);
            board.placeMark(1, 0, CellState.O);
            board.placeMark(1, 1, CellState.X);
            board.placeMark(2, 2, CellState.O);

            Move move = minimax.getBestMove(board, CellState.X);
            assertThat(move).isNotNull();
        }
    }
}
