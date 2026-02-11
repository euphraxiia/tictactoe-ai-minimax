package com.tictactoe.ai;

import com.tictactoe.models.Board;
import com.tictactoe.models.CellState;
import com.tictactoe.models.Move;

// strategy interface for AI move selection — follows the Strategy design pattern
// different implementations provide different levels of play
public interface AIStrategy {

    // selects the best move for the given player on the current board
    Move getBestMove(Board board, CellState player);

    // returns the name of this strategy for display
    String getStrategyName();

    // number of positions evaluated during the last computation
    default long getPositionsEvaluated() {
        return 0;
    }

    // computation time of the last move in milliseconds
    default long getLastComputeTimeMs() {
        return 0;
    }
}
