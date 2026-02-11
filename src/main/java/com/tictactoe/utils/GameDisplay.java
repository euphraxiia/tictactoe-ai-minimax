package com.tictactoe.utils;

import java.util.List;

import com.tictactoe.ai.AIStrategy;
import com.tictactoe.ai.AlphaBetaAI;
import com.tictactoe.models.Board;
import com.tictactoe.models.CellState;
import com.tictactoe.models.Difficulty;
import com.tictactoe.models.GameState;
import com.tictactoe.models.Move;
import com.tictactoe.models.Player;

// handles all console display output with ANSI colour formatting
public final class GameDisplay {

    // ANSI colour codes
    public static final String RESET = "\033[0m";
    public static final String BOLD = "\033[1m";
    public static final String RED = "\033[31m";
    public static final String GREEN = "\033[32m";
    public static final String YELLOW = "\033[33m";
    public static final String BLUE = "\033[34m";
    public static final String CYAN = "\033[36m";
    public static final String WHITE = "\033[37m";

    private GameDisplay() {}

    public static void printTitle() {
        System.out.println(BOLD + CYAN);
        System.out.println("  ╔════════════════════════════════════╗");
        System.out.println("  ║         TIC-TAC-TOE with AI       ║");
        System.out.println("  ║    Minimax + Alpha-Beta Pruning    ║");
        System.out.println("  ╚════════════════════════════════════╝");
        System.out.println(RESET);
    }

    public static void printMainMenu() {
        System.out.println(BOLD + WHITE + "  ═══════════ MAIN MENU ═══════════" + RESET);
        System.out.println("  1. Player vs Player");
        System.out.println("  2. Player vs AI");
        System.out.println("  3. Load Saved Game");
        System.out.println("  4. View Statistics");
        System.out.println("  5. Replay Last Game");
        System.out.println("  6. Settings");
        System.out.println("  7. Exit");
        System.out.println(BOLD + WHITE + "  ═════════════════════════════════" + RESET);
        System.out.print("  Select option: ");
    }

    public static void printDifficultyMenu() {
        System.out.println();
        System.out.println(BOLD + "  Select AI Difficulty:" + RESET);
        for (Difficulty d : Difficulty.values()) {
            System.out.printf("  %d. %s%n", d.ordinal() + 1, d);
        }
        System.out.print("  Choice: ");
    }

    // renders the board with colour-coded marks
    public static void printBoard(Board board) {
        System.out.println();
        CellState[][] grid = board.getGrid();
        int size = board.getSize();

        for (int row = 0; row < size; row++) {
            System.out.print("    ");
            for (int col = 0; col < size; col++) {
                CellState cell = grid[row][col];
                String display = switch (cell) {
                    case X -> RED + BOLD + " X " + RESET;
                    case O -> BLUE + BOLD + " O " + RESET;
                    case EMPTY -> " " + YELLOW + (row * size + col + 1) + RESET + " ";
                };
                System.out.print(display);
                if (col < size - 1) System.out.print("│");
            }
            System.out.println();
            if (row < size - 1) {
                System.out.print("    ");
                System.out.println("───┼".repeat(size - 1) + "───");
            }
        }
        System.out.println();
    }

    public static void printBoardWithReference(Board board) {
        printBoard(board);
    }

    public static void printGameStatus(Player currentPlayer, GameState gameState, int moveCount) {
        System.out.printf("  %sPlayer:%s %s (%s)%n",
                BOLD, RESET, currentPlayer.getName(), currentPlayer.getMark());
        System.out.printf("  %sStatus:%s %s%n", BOLD, RESET, gameState.getDisplayText());
        System.out.printf("  %sMoves played:%s %d%n", BOLD, RESET, moveCount);
    }

    // displays AI performance metrics after computing a move
    public static void printAIThinking(AIStrategy strategy, Move move) {
        System.out.printf("  %s%sAI is thinking...%s ", BOLD, CYAN, RESET);
        System.out.printf("(%s evaluated %,d positions in %dms)%n",
                strategy.getStrategyName(),
                strategy.getPositionsEvaluated(),
                strategy.getLastComputeTimeMs());

        if (strategy instanceof AlphaBetaAI abAI) {
            System.out.printf("  %sPruned branches:%s %,d%n", BOLD, RESET, abAI.getPrunedBranches());
        }

        System.out.printf("  %sAI plays:%s position %d (%d,%d)%n",
                BOLD, RESET,
                move.toPositionNumber(3),
                move.getRow(), move.getCol());
    }

    public static void printGameResult(GameState gameState, Player winner) {
        System.out.println();
        System.out.println(BOLD + "  ═══════════ GAME OVER ═══════════" + RESET);
        if (gameState == GameState.DRAW) {
            System.out.println(YELLOW + BOLD + "  It's a draw!" + RESET);
        } else if (winner != null) {
            String colour = winner.getMark() == CellState.X ? RED : BLUE;
            System.out.printf("  %s%s%s wins!%s%n", colour, BOLD, winner.getName(), RESET);
        }
        System.out.println(BOLD + "  ═════════════════════════════════" + RESET);
        System.out.println();
    }

    public static void printMoveHistory(List<Move> moves, int boardSize) {
        System.out.println();
        System.out.println(BOLD + "  ═══════════ MOVE HISTORY ═══════════" + RESET);
        if (moves.isEmpty()) {
            System.out.println("  No moves yet.");
        } else {
            for (Move move : moves) {
                String colour = move.getPlayer() == CellState.X ? RED : BLUE;
                System.out.printf("  %s#%d%s  %s%s%s → position %d (%d,%d)%n",
                        BOLD, move.getMoveNumber(), RESET,
                        colour + BOLD, move.getPlayer(), RESET,
                        move.toPositionNumber(boardSize),
                        move.getRow(), move.getCol());
            }
        }
        System.out.println(BOLD + "  ═════════════════════════════════════" + RESET);
    }

    public static void printHint(Move move, int boardSize) {
        System.out.printf("  %s%sHint:%s Best move is position %d (%d,%d)%n",
                BOLD, GREEN, RESET,
                move.toPositionNumber(boardSize),
                move.getRow(), move.getCol());
    }

    public static void printInGameHelp() {
        System.out.println();
        System.out.println(BOLD + "  ═══════════ COMMANDS ═══════════" + RESET);
        System.out.println("  1-9  : Place mark at position");
        System.out.println("  u    : Undo last move");
        System.out.println("  r    : Redo undone move");
        System.out.println("  h    : Get hint (best move)");
        System.out.println("  m    : Show move history");
        System.out.println("  s    : Save game");
        System.out.println("  q    : Quit to menu");
        System.out.println(BOLD + "  ═════════════════════════════════" + RESET);
        System.out.println();
    }

    public static void printError(String message) {
        System.out.println(RED + "  ✗ " + message + RESET);
    }

    public static void printSuccess(String message) {
        System.out.println(GREEN + "  ✓ " + message + RESET);
    }

    public static void printInfo(String message) {
        System.out.println(CYAN + "  ℹ " + message + RESET);
    }

    public static void printSeparator() {
        System.out.println("  " + "─".repeat(35));
    }

    public static void clearScreen() {
        System.out.print("\033[H\033[2J");
        System.out.flush();
    }

    public static void printSettingsMenu(int currentBoardSize) {
        System.out.println();
        System.out.println(BOLD + "  ═══════════ SETTINGS ═══════════" + RESET);
        System.out.println("  Current board size: " + currentBoardSize + "x" + currentBoardSize);
        System.out.println();
        System.out.println("  1. Change board size (3-10)");
        System.out.println("  2. Reset statistics");
        System.out.println("  3. Back to main menu");
        System.out.println(BOLD + "  ═════════════════════════════════" + RESET);
        System.out.print("  Choice: ");
    }
}
