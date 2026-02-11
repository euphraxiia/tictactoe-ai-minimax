package com.tictactoe.ai;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import com.tictactoe.models.Board;
import com.tictactoe.models.CellState;
import com.tictactoe.models.Move;

// rule-based heuristic AI for the MEDIUM difficulty level
// decision priority: win -> block opponent -> take centre -> take corner -> take edge
public class HeuristicAI implements AIStrategy {

    private final Random random;
    private long positionsEvaluated;
    private long lastComputeTimeMs;

    public HeuristicAI() {
        this.random = new Random();
    }

    public HeuristicAI(long seed) {
        this.random = new Random(seed);
    }

    @Override
    public Move getBestMove(Board board, CellState player) {
        long startTime = System.nanoTime();
        positionsEvaluated = 0;

        List<Move> available = board.getAvailableMoves();
        if (available.isEmpty()) {
            throw new IllegalStateException("No available moves on the board");
        }

        // priority 1: win if possible
        Move winningMove = findWinningMove(board, player);
        if (winningMove != null) {
            lastComputeTimeMs = (System.nanoTime() - startTime) / 1_000_000;
            return winningMove;
        }

        // priority 2: block opponent's winning move
        Move blockingMove = findWinningMove(board, player.opponent());
        if (blockingMove != null) {
            lastComputeTimeMs = (System.nanoTime() - startTime) / 1_000_000;
            return blockingMove;
        }

        int size = board.getSize();

        // priority 3: take centre
        int centre = size / 2;
        if (board.isValidMove(centre, centre)) {
            lastComputeTimeMs = (System.nanoTime() - startTime) / 1_000_000;
            return new Move(centre, centre);
        }

        // priority 4: take a corner
        int[][] corners = {{0, 0}, {0, size - 1}, {size - 1, 0}, {size - 1, size - 1}};
        List<Move> cornerMoves = new ArrayList<>();
        for (int[] corner : corners) {
            if (board.isValidMove(corner[0], corner[1])) {
                cornerMoves.add(new Move(corner[0], corner[1]));
            }
        }
        if (!cornerMoves.isEmpty()) {
            lastComputeTimeMs = (System.nanoTime() - startTime) / 1_000_000;
            return cornerMoves.get(random.nextInt(cornerMoves.size()));
        }

        // priority 5: take any available edge
        lastComputeTimeMs = (System.nanoTime() - startTime) / 1_000_000;
        return available.get(random.nextInt(available.size()));
    }

    // searches for an immediate winning move by simulating each available position
    private Move findWinningMove(Board board, CellState player) {
        for (Move move : board.getAvailableMoves()) {
            positionsEvaluated++;
            Board tempBoard = board.deepCopy();
            tempBoard.placeMark(move.getRow(), move.getCol(), player);
            if (tempBoard.checkWin(player)) {
                return move;
            }
        }
        return null;
    }

    @Override
    public String getStrategyName() { return "Heuristic AI"; }

    @Override
    public long getPositionsEvaluated() { return positionsEvaluated; }

    @Override
    public long getLastComputeTimeMs() { return lastComputeTimeMs; }
}
