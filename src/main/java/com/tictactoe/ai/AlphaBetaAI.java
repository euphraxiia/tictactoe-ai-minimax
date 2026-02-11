package com.tictactoe.ai;

import java.util.List;
import java.util.Map;

import com.tictactoe.models.Board;
import com.tictactoe.models.CellState;
import com.tictactoe.models.Move;

// minimax with alpha-beta pruning for the UNBEATABLE difficulty level
//
// alpha-beta pruning eliminates branches of the game tree that cannot
// influence the final decision, dramatically reducing the search space
//
// pruning mechanism:
//   - alpha: best score the maximiser can guarantee
//   - beta: best score the minimiser can guarantee
//   - when alpha >= beta, remaining siblings are pruned
//
// best case complexity: O(b^(d/2)) — square root of standard minimax
// includes an opening book for instant first moves on empty boards
public class AlphaBetaAI implements AIStrategy {

    private static final int WIN_SCORE = 10;

    // precomputed optimal first moves for empty boards
    private static final Map<Integer, Move> OPENING_BOOK = Map.of(
            3, new Move(0, 0),
            4, new Move(0, 0),
            5, new Move(2, 2)
    );

    private long positionsEvaluated;
    private long prunedBranches;
    private long lastComputeTimeMs;

    @Override
    public Move getBestMove(Board board, CellState player) {
        long startTime = System.nanoTime();
        positionsEvaluated = 0;
        prunedBranches = 0;

        List<Move> availableMoves = board.getAvailableMoves();
        if (availableMoves.isEmpty()) {
            throw new IllegalStateException("No available moves on the board");
        }

        // consult opening book for empty boards
        if (board.getMarkCount() == 0 && OPENING_BOOK.containsKey(board.getSize())) {
            lastComputeTimeMs = 0;
            return OPENING_BOOK.get(board.getSize());
        }

        Move bestMove = null;
        int bestScore = Integer.MIN_VALUE;
        int alpha = Integer.MIN_VALUE;
        int beta = Integer.MAX_VALUE;

        for (Move move : availableMoves) {
            Board tempBoard = board.deepCopy();
            tempBoard.placeMark(move.getRow(), move.getCol(), player);
            positionsEvaluated++;

            int score = alphaBeta(tempBoard, 0, alpha, beta, false, player);

            if (score > bestScore) {
                bestScore = score;
                bestMove = move;
            }
            alpha = Math.max(alpha, bestScore);
        }

        lastComputeTimeMs = (System.nanoTime() - startTime) / 1_000_000;
        return bestMove;
    }

    // recursive alpha-beta search with pruning
    private int alphaBeta(Board board, int depth, int alpha, int beta,
                          boolean isMaximising, CellState aiPlayer) {
        CellState opponent = aiPlayer.opponent();

        // terminal state evaluation
        if (board.checkWin(aiPlayer)) return WIN_SCORE - depth;
        if (board.checkWin(opponent)) return depth - WIN_SCORE;
        if (board.isFull()) return 0;

        List<Move> availableMoves = board.getAvailableMoves();

        if (isMaximising) {
            int maxScore = Integer.MIN_VALUE;
            for (Move move : availableMoves) {
                Board tempBoard = board.deepCopy();
                tempBoard.placeMark(move.getRow(), move.getCol(), aiPlayer);
                positionsEvaluated++;

                int score = alphaBeta(tempBoard, depth + 1, alpha, beta, false, aiPlayer);
                maxScore = Math.max(maxScore, score);
                alpha = Math.max(alpha, score);

                // beta cutoff — minimiser already has a better option
                if (beta <= alpha) {
                    prunedBranches++;
                    break;
                }
            }
            return maxScore;
        } else {
            int minScore = Integer.MAX_VALUE;
            for (Move move : availableMoves) {
                Board tempBoard = board.deepCopy();
                tempBoard.placeMark(move.getRow(), move.getCol(), opponent);
                positionsEvaluated++;

                int score = alphaBeta(tempBoard, depth + 1, alpha, beta, true, aiPlayer);
                minScore = Math.min(minScore, score);
                beta = Math.min(beta, score);

                // alpha cutoff — maximiser already has a better option
                if (beta <= alpha) {
                    prunedBranches++;
                    break;
                }
            }
            return minScore;
        }
    }

    // number of branches pruned during the last search
    public long getPrunedBranches() {
        return prunedBranches;
    }

    @Override
    public String getStrategyName() { return "Alpha-Beta Pruning AI"; }

    @Override
    public long getPositionsEvaluated() { return positionsEvaluated; }

    @Override
    public long getLastComputeTimeMs() { return lastComputeTimeMs; }
}
