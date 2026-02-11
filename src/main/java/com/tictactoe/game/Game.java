package com.tictactoe.game;

import java.time.Duration;
import java.time.LocalDateTime;

import com.tictactoe.ai.AIStrategy;
import com.tictactoe.ai.AlphaBetaAI;
import com.tictactoe.exceptions.GameOverException;
import com.tictactoe.models.Board;
import com.tictactoe.models.CellState;
import com.tictactoe.models.GameState;
import com.tictactoe.models.Move;
import com.tictactoe.models.Player;
import com.tictactoe.utils.BoardUtils;
import com.tictactoe.utils.MoveHistory;

// core game engine — manages state transitions, move execution, and game flow
// state machine: START -> IN_PROGRESS -> (X_WON | O_WON | DRAW)
public class Game {

    private final Board board;
    private final Player playerX;
    private final Player playerO;
    private final MoveHistory moveHistory;

    private Player currentPlayer;
    private GameState gameState;
    private LocalDateTime startTime;
    private int moveCount;

    public Game(Player playerX, Player playerO) {
        this(playerX, playerO, new Board());
    }

    public Game(Player playerX, Player playerO, Board board) {
        this.playerX = playerX;
        this.playerO = playerO;
        this.board = board;
        this.moveHistory = new MoveHistory();
        this.currentPlayer = playerX;
        this.gameState = GameState.START;
        this.startTime = LocalDateTime.now();
        this.moveCount = 0;
    }

    // executes a move at the specified position for the current player
    // validates move, updates board, records history, advances state, switches player
    public Move makeMove(int row, int col) {
        if (gameState.isTerminal()) {
            throw new GameOverException("Game is already over: " + gameState.getDisplayText());
        }

        board.placeMark(row, col, currentPlayer.getMark());

        moveCount++;
        Move move = new Move(row, col, currentPlayer.getMark(), moveCount);
        moveHistory.addMove(move);

        // transition from START to IN_PROGRESS on first move
        if (gameState == GameState.START) {
            gameState = GameState.IN_PROGRESS;
        }

        updateGameState();

        if (!gameState.isTerminal()) {
            switchPlayer();
        }

        return move;
    }

    // execute a move using a 1-based position number
    public Move makeMoveByPosition(int position) {
        int[] rowCol = BoardUtils.positionToRowCol(position, board.getSize());
        return makeMove(rowCol[0], rowCol[1]);
    }

    // undoes the last move (and AI response if applicable)
    // when playing against AI, undoes two moves to return to the player's turn
    public int undoMove() {
        if (!moveHistory.canUndo()) {
            throw new IllegalStateException("No moves to undo");
        }

        int undoneCount = 0;

        // undo the last move
        Move undone = moveHistory.undo();
        board.removeMark(undone.getRow(), undone.getCol());
        moveCount--;
        undoneCount++;

        // if vs AI, also undo the AI's preceding move
        if (isVsAI() && moveHistory.canUndo()) {
            Move aiUndone = moveHistory.undo();
            board.removeMark(aiUndone.getRow(), aiUndone.getCol());
            moveCount--;
            undoneCount++;
        }

        // recalculate game state
        gameState = moveCount == 0 ? GameState.START : GameState.IN_PROGRESS;
        recalculateCurrentPlayer();

        return undoneCount;
    }

    // redoes the last undone move
    public Move redoMove() {
        if (!moveHistory.canRedo()) {
            throw new IllegalStateException("No moves to redo");
        }

        Move redone = moveHistory.redo();
        board.placeMark(redone.getRow(), redone.getCol(), redone.getPlayer());
        moveCount++;

        updateGameState();
        if (!gameState.isTerminal()) {
            switchPlayer();
        }

        return redone;
    }

    // computes the best move using alpha-beta pruning, without modifying game state
    public Move getHint() {
        AIStrategy hintStrategy = new AlphaBetaAI();
        return hintStrategy.getBestMove(board, currentPlayer.getMark());
    }

    // =========================================================================
    // state management
    // =========================================================================

    // checks for win or draw after a move
    private void updateGameState() {
        CellState mark = moveHistory.getLastMove().getPlayer();
        if (board.checkWin(mark)) {
            gameState = GameState.winStateFor(mark);
        } else if (board.isFull()) {
            gameState = GameState.DRAW;
        }
    }

    // alternates the active player
    private void switchPlayer() {
        currentPlayer = (currentPlayer == playerX) ? playerO : playerX;
    }

    // determines whose turn it is based on total move count
    private void recalculateCurrentPlayer() {
        currentPlayer = (moveCount % 2 == 0) ? playerX : playerO;
    }

    // true if one of the players is AI-controlled
    public boolean isVsAI() {
        return playerX.isAI() || playerO.isAI();
    }

    // true if the current player is controlled by the AI
    public boolean isAITurn() {
        return currentPlayer.isAI();
    }

    // returns the elapsed time since the game started
    public Duration getElapsedTime() {
        return Duration.between(startTime, LocalDateTime.now());
    }

    // formatted elapsed time as "Xm Ys"
    public String getFormattedElapsedTime() {
        Duration d = getElapsedTime();
        long minutes = d.toMinutes();
        long seconds = d.toSecondsPart();
        return String.format("%dm %ds", minutes, seconds);
    }

    // =========================================================================
    // getters
    // =========================================================================

    public Board getBoard() { return board; }
    public Player getCurrentPlayer() { return currentPlayer; }
    public Player getPlayerX() { return playerX; }
    public Player getPlayerO() { return playerO; }
    public GameState getGameState() { return gameState; }
    public MoveHistory getMoveHistory() { return moveHistory; }
    public int getMoveCount() { return moveCount; }
    public LocalDateTime getStartTime() { return startTime; }
    public boolean canUndo() { return moveHistory.canUndo(); }
    public boolean canRedo() { return moveHistory.canRedo(); }

    // returns the winning player, or null if the game hasn't been won
    public Player getWinner() {
        if (gameState == GameState.X_WON) return playerX;
        if (gameState == GameState.O_WON) return playerO;
        return null;
    }

    // used when loading saved games
    public void setGameState(GameState state) {
        this.gameState = state;
    }

    // used when loading saved games
    public void setStartTime(LocalDateTime startTime) {
        this.startTime = startTime;
    }
}
