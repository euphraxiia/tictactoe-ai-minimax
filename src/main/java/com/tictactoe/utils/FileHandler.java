package com.tictactoe.utils;

import java.io.File;
import java.io.IOException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.tictactoe.models.Board;
import com.tictactoe.models.CellState;
import com.tictactoe.models.Difficulty;
import com.tictactoe.models.GameState;
import com.tictactoe.models.Move;

// handles save/load operations — serialises game state to JSON using Gson
public final class FileHandler {

    private static final String SAVE_DIRECTORY = "saves";
    private static final String STATS_DIRECTORY = "data";

    private static final DateTimeFormatter TIMESTAMP_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss");

    private static final Gson GSON = new GsonBuilder()
            .setPrettyPrinting()
            .create();

    private FileHandler() {}

    // saves the complete game state to a JSON file
    public static String saveGame(Board board, List<Move> moves, GameState gameState,
                                  CellState currentMark, Difficulty difficulty,
                                  String fileName) throws IOException {
        ensureDirectoryExists(SAVE_DIRECTORY);

        JsonObject saveData = new JsonObject();

        // serialise the board as a 2D array
        JsonArray boardArray = new JsonArray();
        CellState[][] grid = board.getGrid();
        for (int row = 0; row < board.getSize(); row++) {
            JsonArray rowArray = new JsonArray();
            for (int col = 0; col < board.getSize(); col++) {
                rowArray.add(grid[row][col] == CellState.EMPTY ? "" : grid[row][col].toString());
            }
            boardArray.add(rowArray);
        }
        saveData.add("board", boardArray);
        saveData.addProperty("boardSize", board.getSize());
        saveData.addProperty("winLength", board.getWinLength());
        saveData.addProperty("currentPlayer", currentMark.toString());
        saveData.addProperty("gameState", gameState.name());

        if (difficulty != null) {
            saveData.addProperty("difficulty", difficulty.name());
        }

        // serialise move history
        JsonArray moveArray = new JsonArray();
        for (Move move : moves) {
            JsonObject moveObj = new JsonObject();
            moveObj.addProperty("row", move.getRow());
            moveObj.addProperty("col", move.getCol());
            moveObj.addProperty("player", move.getPlayer().toString());
            moveObj.addProperty("moveNumber", move.getMoveNumber());
            moveArray.add(moveObj);
        }
        saveData.add("moveHistory", moveArray);

        saveData.addProperty("timestamp", LocalDateTime.now().toString());
        saveData.addProperty("movesPlayed", moves.size());

        String filePath = SAVE_DIRECTORY + File.separator + fileName + ".json";
        Files.writeString(Path.of(filePath), GSON.toJson(saveData));

        return filePath;
    }

    // generates a timestamped file name for saves
    public static String generateSaveFileName() {
        return "game_" + LocalDateTime.now().format(TIMESTAMP_FORMAT);
    }

    // loads a saved game from a JSON file
    public static SavedGameData loadGame(String filePath) throws IOException {
        String json = Files.readString(Path.of(filePath));
        JsonObject saveData = JsonParser.parseString(json).getAsJsonObject();

        int boardSize = saveData.has("boardSize") ? saveData.get("boardSize").getAsInt() : 3;
        int winLength = saveData.has("winLength") ? saveData.get("winLength").getAsInt() : boardSize;

        // reconstruct the board from the serialised 2D array
        Board board = new Board(boardSize, winLength);
        JsonArray boardArray = saveData.getAsJsonArray("board");
        for (int row = 0; row < boardSize; row++) {
            JsonArray rowArray = boardArray.get(row).getAsJsonArray();
            for (int col = 0; col < boardSize; col++) {
                String cellValue = rowArray.get(col).getAsString();
                if (!cellValue.isEmpty()) {
                    CellState mark = CellState.valueOf(cellValue);
                    board.placeMark(row, col, mark);
                }
            }
        }

        CellState currentPlayer = CellState.valueOf(saveData.get("currentPlayer").getAsString());
        GameState gameState = GameState.valueOf(saveData.get("gameState").getAsString());

        Difficulty difficulty = null;
        if (saveData.has("difficulty") && !saveData.get("difficulty").isJsonNull()) {
            difficulty = Difficulty.valueOf(saveData.get("difficulty").getAsString());
        }

        // reconstruct move history
        List<Move> moves = new ArrayList<>();
        JsonArray moveArray = saveData.getAsJsonArray("moveHistory");
        for (JsonElement elem : moveArray) {
            JsonObject moveObj = elem.getAsJsonObject();
            int row = moveObj.get("row").getAsInt();
            int col = moveObj.get("col").getAsInt();
            CellState player = CellState.valueOf(moveObj.get("player").getAsString());
            int moveNumber = moveObj.get("moveNumber").getAsInt();
            moves.add(new Move(row, col, player, moveNumber));
        }

        return new SavedGameData(board, moves, gameState, currentPlayer, difficulty);
    }

    // lists all saved game files in the saves directory
    public static List<String> listSavedGames() throws IOException {
        Path saveDir = Path.of(SAVE_DIRECTORY);
        if (!Files.exists(saveDir)) {
            return List.of();
        }

        List<String> files = new ArrayList<>();
        try (DirectoryStream<Path> stream = Files.newDirectoryStream(saveDir, "*.json")) {
            for (Path entry : stream) {
                files.add(entry.toString());
            }
        }
        return files;
    }

    // persists statistics to a JSON file
    public static void saveStatistics(String statsJson) throws IOException {
        ensureDirectoryExists(STATS_DIRECTORY);
        String filePath = STATS_DIRECTORY + File.separator + "statistics.json";
        Files.writeString(Path.of(filePath), statsJson);
    }

    // loads statistics from disk, returns null if no file exists
    public static String loadStatistics() throws IOException {
        Path filePath = Path.of(STATS_DIRECTORY + File.separator + "statistics.json");
        if (!Files.exists(filePath)) {
            return null;
        }
        return Files.readString(filePath);
    }

    // creates a directory if it does not exist
    private static void ensureDirectoryExists(String dirPath) throws IOException {
        Path dir = Path.of(dirPath);
        if (!Files.exists(dir)) {
            Files.createDirectories(dir);
        }
    }

    // data record holding all restored state from a saved game
    public record SavedGameData(
            Board board,
            List<Move> moves,
            GameState gameState,
            CellState currentPlayer,
            Difficulty difficulty
    ) {}
}
