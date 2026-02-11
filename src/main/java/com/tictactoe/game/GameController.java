package com.tictactoe.game;

import java.io.IOException;
import java.util.List;
import java.util.Scanner;

import com.tictactoe.ai.AIStrategy;
import com.tictactoe.models.AIPlayer;
import com.tictactoe.models.Board;
import com.tictactoe.models.CellState;
import com.tictactoe.models.Difficulty;
import com.tictactoe.models.GameState;
import com.tictactoe.models.HumanPlayer;
import com.tictactoe.models.Move;
import com.tictactoe.models.Player;
import com.tictactoe.utils.FileHandler;
import com.tictactoe.utils.GameDisplay;
import com.tictactoe.utils.InputValidator;

// orchestrates console-based game flow, user input, and AI interaction
public class GameController {

    private final Scanner scanner;
    private final GameStatistics statistics;
    private final GameHistory gameHistory;
    private int boardSize;

    public GameController(Scanner scanner, GameStatistics statistics, GameHistory history) {
        this.scanner = scanner;
        this.statistics = statistics;
        this.gameHistory = history;
        this.boardSize = Board.DEFAULT_SIZE;
    }

    // starts a player vs player session
    public void startPvPGame() {
        System.out.print("  Player 1 name (X): ");
        String name1 = scanner.nextLine().trim();
        if (name1.isEmpty()) name1 = "Player 1";

        System.out.print("  Player 2 name (O): ");
        String name2 = scanner.nextLine().trim();
        if (name2.isEmpty()) name2 = "Player 2";

        Player playerX = new HumanPlayer(name1, CellState.X);
        Player playerO = new HumanPlayer(name2, CellState.O);
        Board board = new Board(boardSize);

        Game game = new Game(playerX, playerO, board);
        runGameLoop(game, null);
    }

    // starts a player vs AI session
    public void startPvAIGame() {
        System.out.print("  Enter your name: ");
        String name = scanner.nextLine().trim();
        if (name.isEmpty()) name = "Player";

        GameDisplay.printDifficultyMenu();
        int choice = readIntInput(1, 4);
        Difficulty difficulty = Difficulty.values()[choice - 1];

        Player human = new HumanPlayer(name, CellState.X);
        Player ai = new AIPlayer("AI (" + difficulty.getDisplayName() + ")", CellState.O, difficulty);
        Board board = new Board(boardSize);

        Game game = new Game(human, ai, board);
        runGameLoop(game, difficulty);
    }

    // loads and resumes a saved game from disk
    public void loadGame() {
        try {
            List<String> savedGames = FileHandler.listSavedGames();
            if (savedGames.isEmpty()) {
                GameDisplay.printError("No saved games found.");
                return;
            }

            System.out.println();
            System.out.println(GameDisplay.BOLD + "  Saved Games:" + GameDisplay.RESET);
            for (int i = 0; i < savedGames.size(); i++) {
                System.out.printf("  %d. %s%n", i + 1, savedGames.get(i));
            }
            System.out.print("  Select game (or 0 to cancel): ");

            int choice = readIntInput(0, savedGames.size());
            if (choice == 0) return;

            FileHandler.SavedGameData data = FileHandler.loadGame(savedGames.get(choice - 1));

            // reconstruct players from save data
            Player playerX;
            Player playerO;
            Difficulty difficulty = data.difficulty();

            if (difficulty != null) {
                playerX = new HumanPlayer("Player", CellState.X);
                playerO = new AIPlayer("AI (" + difficulty.getDisplayName() + ")",
                        CellState.O, difficulty);
            } else {
                playerX = new HumanPlayer("Player 1", CellState.X);
                playerO = new HumanPlayer("Player 2", CellState.O);
            }

            Game game = new Game(playerX, playerO, data.board());
            game.setGameState(data.gameState());

            GameDisplay.printSuccess("Game loaded successfully!");
            runGameLoop(game, difficulty);

        } catch (IOException e) {
            GameDisplay.printError("Failed to load game: " + e.getMessage());
        }
    }

    // replays the most recently completed game
    public void replayLastGame() {
        GameHistory.GameRecord lastGame = gameHistory.getLastGame();
        if (lastGame == null) {
            GameDisplay.printError("No games to replay. Play a game first!");
            return;
        }
        GameHistory.replayGame(lastGame);
        System.out.println("  Press Enter to continue...");
        scanner.nextLine();
    }

    // main game loop — runs until game ends or player quits
    private void runGameLoop(Game game, Difficulty difficulty) {
        GameDisplay.printInGameHelp();

        while (!game.getGameState().isTerminal()) {
            GameDisplay.printBoard(game.getBoard());
            GameDisplay.printGameStatus(game.getCurrentPlayer(), game.getGameState(), game.getMoveCount());

            if (game.isAITurn()) {
                handleAITurn(game);
            } else {
                if (!handleHumanTurn(game)) {
                    return;
                }
            }
        }

        // game over — display result and record stats
        GameDisplay.printBoard(game.getBoard());
        GameDisplay.printGameResult(game.getGameState(), game.getWinner());

        recordGameResult(game, difficulty);

        gameHistory.recordGame(
                game.getMoveHistory().getMoves(),
                game.getGameState(),
                game.getBoard().getSize(),
                game.getBoard().getWinLength()
        );

        try {
            statistics.save();
        } catch (IOException e) {
            System.err.println("Warning: Could not save statistics: " + e.getMessage());
        }

        System.out.println("  Press Enter to continue...");
        scanner.nextLine();
    }

    // processes human player input (move, undo, redo, hint, etc.)
    private boolean handleHumanTurn(Game game) {
        int maxPos = game.getBoard().getSize() * game.getBoard().getSize();
        System.out.printf("  Enter move (1-%d), u=undo, r=redo, h=hint, m=history, s=save, q=quit: ",
                maxPos);

        String input = scanner.nextLine().trim().toLowerCase();

        switch (input) {
            case "q" -> {
                GameDisplay.printInfo("Returning to main menu...");
                return false;
            }
            case "u" -> {
                if (game.canUndo()) {
                    int undone = game.undoMove();
                    GameDisplay.printSuccess("Undid " + undone + " move(s).");
                } else {
                    GameDisplay.printError("No moves to undo.");
                }
            }
            case "r" -> {
                if (game.canRedo()) {
                    Move redone = game.redoMove();
                    GameDisplay.printSuccess("Redone move to position " +
                            redone.toPositionNumber(game.getBoard().getSize()));
                } else {
                    GameDisplay.printError("No moves to redo.");
                }
            }
            case "h" -> {
                Move hint = game.getHint();
                GameDisplay.printHint(hint, game.getBoard().getSize());
            }
            case "m" -> GameDisplay.printMoveHistory(
                    game.getMoveHistory().getMoves(),
                    game.getBoard().getSize());
            case "s" -> saveCurrentGame(game);
            case "?" -> GameDisplay.printInGameHelp();
            default -> {
                if (InputValidator.isInteger(input)) {
                    int position = Integer.parseInt(input);
                    if (InputValidator.isValidMove(position, game.getBoard())) {
                        game.makeMoveByPosition(position);
                    } else {
                        GameDisplay.printError(
                                InputValidator.getPositionErrorMessage(position, game.getBoard().getSize()));
                    }
                } else {
                    GameDisplay.printError("Invalid input. Enter a position number or command.");
                }
            }
        }

        return true;
    }

    // computes and executes the AI's move, recording performance metrics
    private void handleAITurn(Game game) {
        AIPlayer aiPlayer = (AIPlayer) game.getCurrentPlayer();
        AIStrategy strategy = aiPlayer.getStrategy();

        Move aiMove = strategy.getBestMove(game.getBoard(), aiPlayer.getMark());
        GameDisplay.printAIThinking(strategy, aiMove);

        game.makeMove(aiMove.getRow(), aiMove.getCol());

        statistics.recordAIPerformance(
                strategy.getLastComputeTimeMs(),
                strategy.getPositionsEvaluated()
        );
    }

    // saves the current game state to a JSON file
    private void saveCurrentGame(Game game) {
        try {
            System.out.print("  Save name (Enter for auto): ");
            String name = scanner.nextLine().trim();
            if (name.isEmpty()) {
                name = FileHandler.generateSaveFileName();
            }

            Difficulty diff = null;
            if (game.getPlayerO() instanceof AIPlayer aiPlayer) {
                diff = aiPlayer.getDifficulty();
            }

            String path = FileHandler.saveGame(
                    game.getBoard(),
                    game.getMoveHistory().getMoves(),
                    game.getGameState(),
                    game.getCurrentPlayer().getMark(),
                    diff,
                    name
            );
            GameDisplay.printSuccess("Game saved to: " + path);
        } catch (IOException e) {
            GameDisplay.printError("Failed to save game: " + e.getMessage());
        }
    }

    // records the final result in the statistics tracker
    private void recordGameResult(Game game, Difficulty difficulty) {
        GameState state = game.getGameState();
        boolean playerWon = state == GameState.X_WON;
        boolean isDraw = state == GameState.DRAW;
        statistics.recordGame(playerWon, isDraw, game.getMoveCount(), difficulty);
    }

    // reads and validates integer input within a range
    private int readIntInput(int min, int max) {
        while (true) {
            String input = scanner.nextLine().trim();
            if (InputValidator.isInteger(input)) {
                int value = Integer.parseInt(input);
                if (value >= min && value <= max) {
                    return value;
                }
            }
            System.out.printf("  Please enter a number between %d and %d: ", min, max);
        }
    }

    public int getBoardSize() { return boardSize; }

    public void setBoardSize(int boardSize) {
        if (InputValidator.isValidBoardSize(boardSize)) {
            this.boardSize = boardSize;
        }
    }

    public GameStatistics getStatistics() { return statistics; }
    public GameHistory getGameHistory() { return gameHistory; }
}
