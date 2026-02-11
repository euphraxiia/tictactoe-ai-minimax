package com.tictactoe.models;

import java.util.Objects;

import com.tictactoe.ai.AIStrategy;
import com.tictactoe.ai.AlphaBetaAI;
import com.tictactoe.ai.HeuristicAI;
import com.tictactoe.ai.MinimaxAI;
import com.tictactoe.ai.RandomAI;

// AI-controlled player that selects moves algorithmically based on difficulty
public class AIPlayer extends Player {

    private final Difficulty difficulty;
    private final AIStrategy strategy;

    public AIPlayer(String name, CellState mark, Difficulty difficulty) {
        super(name, mark);
        this.difficulty = Objects.requireNonNull(difficulty, "Difficulty must not be null");
        this.strategy = createStrategy(difficulty);
    }

    public Difficulty getDifficulty() { return difficulty; }
    public AIStrategy getStrategy() { return strategy; }

    // computes the best move for the current board state
    public Move getMove(Board board) {
        return strategy.getBestMove(board, getMark());
    }

    @Override
    public boolean isAI() {
        return true;
    }

    // maps difficulty level to the corresponding AI strategy
    private static AIStrategy createStrategy(Difficulty difficulty) {
        return switch (difficulty) {
            case EASY -> new RandomAI();
            case MEDIUM -> new HeuristicAI();
            case HARD -> new MinimaxAI();
            case UNBEATABLE -> new AlphaBetaAI();
        };
    }
}
