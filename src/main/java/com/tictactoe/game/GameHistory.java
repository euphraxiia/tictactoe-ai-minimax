package com.tictactoe.game;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import com.tictactoe.models.Board;
import com.tictactoe.models.CellState;
import com.tictactoe.models.GameState;
import com.tictactoe.models.Move;
import com.tictactoe.utils.GameDisplay;

// records and replays completed game sessions for post-game analysis
public class GameHistory {

    // snapshot of a single game session
    public record GameRecord(
            List<Move> moves,
            GameState finalState,
            int boardSize,
            int winLength
    ) {}

    private final List<GameRecord> records;

    public GameHistory() {
        this.records = new ArrayList<>();
    }

    // stores a completed game in the history
    public void recordGame(List<Move> moves, GameState finalState, int boardSize, int winLength) {
        records.add(new GameRecord(new ArrayList<>(moves), finalState, boardSize, winLength));
    }

    // returns the most recently completed game, or null if empty
    public GameRecord getLastGame() {
        return records.isEmpty() ? null : records.get(records.size() - 1);
    }

    public List<GameRecord> getAllGames() {
        return Collections.unmodifiableList(records);
    }

    public int getGameCount() {
        return records.size();
    }

    // replays a game record step by step to the console
    public static void replayGame(GameRecord record) {
        if (record == null) {
            GameDisplay.printError("No game to replay.");
            return;
        }

        Board board = new Board(record.boardSize(), record.winLength());
        System.out.println();
        System.out.println(GameDisplay.BOLD + "  ═══════════ GAME REPLAY ═══════════" + GameDisplay.RESET);
        System.out.println("  Board size: " + record.boardSize() + "x" + record.boardSize());
        System.out.println("  Total moves: " + record.moves().size());
        System.out.println("  Result: " + record.finalState().getDisplayText());
        System.out.println();

        GameDisplay.printBoard(board);
        System.out.println("  Starting position");
        System.out.println();

        for (Move move : record.moves()) {
            board.placeMark(move.getRow(), move.getCol(), move.getPlayer());
            GameDisplay.printBoard(board);

            String colour = move.getPlayer() == CellState.X ? GameDisplay.RED : GameDisplay.BLUE;
            System.out.printf("  Move #%d: %s%s%s%s → position %d (%d,%d)%n",
                    move.getMoveNumber(),
                    colour, GameDisplay.BOLD, move.getPlayer(), GameDisplay.RESET,
                    move.toPositionNumber(record.boardSize()),
                    move.getRow(), move.getCol());
            System.out.println();

            // brief pause between moves for readability
            try {
                Thread.sleep(500);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }

        System.out.println(GameDisplay.BOLD + "  Final result: " +
                record.finalState().getDisplayText() + GameDisplay.RESET);
        System.out.println(GameDisplay.BOLD + "  ═════════════════════════════════════" + GameDisplay.RESET);
        System.out.println();
    }
}
