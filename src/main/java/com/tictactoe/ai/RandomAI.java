package com.tictactoe.ai;

import java.util.List;
import java.util.Random;

import com.tictactoe.models.Board;
import com.tictactoe.models.CellState;
import com.tictactoe.models.Move;

// selects moves randomly from available positions — no strategy at all
// serves as the EASY difficulty level
public class RandomAI implements AIStrategy {

    private final Random random;
    private long lastComputeTimeMs;

    public RandomAI() {
        this.random = new Random();
    }

    // fixed seed constructor for deterministic testing
    public RandomAI(long seed) {
        this.random = new Random(seed);
    }

    @Override
    public Move getBestMove(Board board, CellState player) {
        long startTime = System.nanoTime();

        List<Move> availableMoves = board.getAvailableMoves();
        if (availableMoves.isEmpty()) {
            throw new IllegalStateException("No available moves on the board");
        }

        Move selected = availableMoves.get(random.nextInt(availableMoves.size()));
        lastComputeTimeMs = (System.nanoTime() - startTime) / 1_000_000;
        return selected;
    }

    @Override
    public String getStrategyName() { return "Random AI"; }

    @Override
    public long getPositionsEvaluated() { return 1; }

    @Override
    public long getLastComputeTimeMs() { return lastComputeTimeMs; }
}
