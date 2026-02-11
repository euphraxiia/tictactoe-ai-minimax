package com.tictactoe.ai;

import java.util.List;

import com.tictactoe.models.Board;
import com.tictactoe.models.CellState;
import com.tictactoe.models.Move;

// minimax algorithm implementation for the HARD difficulty level
//
// how it works:
//   1. generate all possible moves from the current position
//   2. for each move, recursively simulate the game to a terminal state
//   3. evaluate terminal states: win = +10 - depth, loss = depth - 10, draw = 0
//   4. maximise own score, minimise opponent's score
//   5. choose the move with the best outcome
//
// depth penalty ensures the AI prefers faster wins and slower losses
// time complexity: O(b^d) where b = branching factor, d = depth
public class MinimaxAI implements AIStrategy {

    private static final int WIN_SCORE = 10;

    private long positionsEvaluated;
    private long lastComputeTimeMs;

    @Override
    public Move getBestMove(Board board, CellState player) {
        long startTime = System.nanoTime();
        positionsEvaluated = 0;

        List<Move> availableMoves = board.getAvailableMoves();
        if (availableMoves.isEmpty()) {
            throw new IllegalStateException("No available moves on the board");
        }

        Move bestMove = null;
        int bestScore = Integer.MIN_VALUE;

        // try each available move and evaluate via minimax
        for (Move move : availableMoves) {
            Board tempBoard = board.deepCopy();
            tempBoard.placeMark(move.getRow(), move.getCol(), player);
            positionsEvaluated++;

            // opponent plays next (minimising)
            int score = minimax(tempBoard, 0, false, player);

            if (score > bestScore) {
                bestScore = score;
                bestMove = move;
            }
        }

        lastComputeTimeMs = (System.nanoTime() - startTime) / 1_000_000;
        return bestMove;
    }

    // recursive minimax evaluation
    // isMaximising = true when it's the AI's turn, false for the opponent
    protected int minimax(Board board, int depth, boolean isMaximising, CellState aiPlayer) {
        CellState opponent = aiPlayer.opponent();

        // terminal state checks
        if (board.checkWin(aiPlayer)) return WIN_SCORE - depth;
        if (board.checkWin(opponent)) return depth - WIN_SCORE;
        if (board.isFull()) return 0;

        List<Move> availableMoves = board.getAvailableMoves();

        if (isMaximising) {
            // AI's turn — maximise the score
            int maxScore = Integer.MIN_VALUE;
            for (Move move : availableMoves) {
                Board tempBoard = board.deepCopy();
                tempBoard.placeMark(move.getRow(), move.getCol(), aiPlayer);
                positionsEvaluated++;
                int score = minimax(tempBoard, depth + 1, false, aiPlayer);
                maxScore = Math.max(maxScore, score);
            }
            return maxScore;
        } else {
            // opponent's turn — minimise the score
            int minScore = Integer.MAX_VALUE;
            for (Move move : availableMoves) {
                Board tempBoard = board.deepCopy();
                tempBoard.placeMark(move.getRow(), move.getCol(), opponent);
                positionsEvaluated++;
                int score = minimax(tempBoard, depth + 1, true, aiPlayer);
                minScore = Math.min(minScore, score);
            }
            return minScore;
        }
    }

    @Override
    public String getStrategyName() { return "Minimax AI"; }

    @Override
    public long getPositionsEvaluated() { return positionsEvaluated; }

    @Override
    public long getLastComputeTimeMs() { return lastComputeTimeMs; }
}
