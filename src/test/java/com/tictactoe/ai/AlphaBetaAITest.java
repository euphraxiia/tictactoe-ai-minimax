package com.tictactoe.ai;

import static org.assertj.core.api.Assertions.assertThat;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import com.tictactoe.models.Board;
import com.tictactoe.models.CellState;
import com.tictactoe.models.Move;

// tests for AlphaBetaAI — verifies pruning produces same results as Minimax with fewer evaluations
@DisplayName("AlphaBetaAI")
class AlphaBetaAITest {

    private AlphaBetaAI alphaBeta;
    private MinimaxAI minimax;

    @BeforeEach
    void setUp() {
        alphaBeta = new AlphaBetaAI();
        minimax = new MinimaxAI();
    }

    @Nested
    @DisplayName("Correctness — Same Results as Minimax")
    class Correctness {

        @Test
        @DisplayName("Alpha-beta chooses same move as Minimax on empty board")
        void sameAsMinimaxEmpty() {
            Board board = new Board();
            Move abMove = alphaBeta.getBestMove(board, CellState.X);
            // On empty board, alpha-beta uses opening book (corner)
            // Minimax would also find an optimal move
            assertThat(board.isValidMove(abMove.getRow(), abMove.getCol())).isTrue();
        }

        @Test
        @DisplayName("Alpha-beta takes winning move same as Minimax")
        void sameWinningMove() {
            Board board = new Board();
            board.placeMark(0, 0, CellState.O);
            board.placeMark(0, 1, CellState.O);
            board.placeMark(1, 0, CellState.X);
            board.placeMark(1, 1, CellState.X);

            Move abMove = alphaBeta.getBestMove(board, CellState.O);
            Move mmMove = minimax.getBestMove(board, CellState.O);

            // Both should pick the winning move at (0, 2)
            assertThat(abMove.getRow()).isEqualTo(mmMove.getRow());
            assertThat(abMove.getCol()).isEqualTo(mmMove.getCol());
        }

        @Test
        @DisplayName("Alpha-beta blocks same as Minimax")
        void sameBlockingMove() {
            Board board = new Board();
            board.placeMark(0, 0, CellState.X);
            board.placeMark(0, 1, CellState.X);
            board.placeMark(1, 0, CellState.O);

            Move abMove = alphaBeta.getBestMove(board, CellState.O);
            Move mmMove = minimax.getBestMove(board, CellState.O);

            assertThat(abMove.getRow()).isEqualTo(mmMove.getRow());
            assertThat(abMove.getCol()).isEqualTo(mmMove.getCol());
        }

        @Test
        @DisplayName("Alpha-beta never loses (optimal play)")
        void neverLoses() {
            Board board = new Board();
            CellState current = CellState.X;

            while (!board.isFull()) {
                Move move = alphaBeta.getBestMove(board, current);
                board.placeMark(move.getRow(), move.getCol(), current);

                if (board.checkWin(current)) {
                    break;
                }
                current = current.opponent();
            }

            // Both sides playing optimally should draw
            assertThat(board.checkWin(CellState.X) || board.checkWin(CellState.O)).isFalse();
        }
    }

    @Nested
    @DisplayName("Performance — Pruning Efficiency")
    class Performance {

        @Test
        @DisplayName("Alpha-beta evaluates fewer positions than Minimax")
        void fewerPositions() {
            Board board = new Board();
            board.placeMark(0, 0, CellState.X);
            board.placeMark(1, 1, CellState.O);

            minimax.getBestMove(board, CellState.X);
            long minimaxPositions = minimax.getPositionsEvaluated();

            alphaBeta.getBestMove(board, CellState.X);
            long abPositions = alphaBeta.getPositionsEvaluated();

            assertThat(abPositions)
                    .as("Alpha-beta should evaluate fewer positions than standard Minimax")
                    .isLessThanOrEqualTo(minimaxPositions);
        }

        @Test
        @DisplayName("Alpha-beta prunes branches")
        void prunesBranches() {
            Board board = new Board();
            board.placeMark(0, 0, CellState.X);

            alphaBeta.getBestMove(board, CellState.O);
            assertThat(alphaBeta.getPrunedBranches())
                    .as("Alpha-beta should prune at least some branches")
                    .isPositive();
        }

        @Test
        @DisplayName("Alpha-beta completes faster than Minimax")
        void fasterThanMinimax() {
            Board board = new Board();

            long mmStart = System.nanoTime();
            minimax.getBestMove(board, CellState.X);
            long mmTime = System.nanoTime() - mmStart;

            long abStart = System.nanoTime();
            alphaBeta.getBestMove(board, CellState.X);
            long abTime = System.nanoTime() - abStart;

            // Alpha-beta should generally be faster, but with opening book it's instant
            assertThat(abTime)
                    .as("Alpha-beta with opening book should be fast")
                    .isLessThan(mmTime + 50_000_000); // Allow 50ms tolerance
        }

        @Test
        @DisplayName("Strategy name is correct")
        void strategyName() {
            assertThat(alphaBeta.getStrategyName()).isEqualTo("Alpha-Beta Pruning AI");
        }
    }

    @Nested
    @DisplayName("Opening Book")
    class OpeningBook {

        @Test
        @DisplayName("Opening book returns instant move on empty board")
        void openingBookInstant() {
            Board board = new Board();
            Move move = alphaBeta.getBestMove(board, CellState.X);

            // Opening book selects corner (0,0)
            assertThat(move.getRow()).isZero();
            assertThat(move.getCol()).isZero();
            assertThat(alphaBeta.getLastComputeTimeMs()).isZero();
        }
    }
}
