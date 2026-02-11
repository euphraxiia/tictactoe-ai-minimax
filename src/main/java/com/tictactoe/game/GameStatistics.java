package com.tictactoe.game;

import java.io.IOException;
import java.util.EnumMap;
import java.util.Map;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.tictactoe.models.Difficulty;
import com.tictactoe.utils.FileHandler;
import com.tictactoe.utils.GameDisplay;

// tracks and persists game statistics across sessions
// records wins, losses, draws, streaks, and AI performance metrics
public class GameStatistics {

    private int totalGames;
    private int totalWins;
    private int totalLosses;
    private int totalDraws;
    private int currentWinStreak;
    private int longestWinStreak;
    private int fastestWin;
    private int totalMoves;

    // per-difficulty stats: [wins, losses, draws]
    private final Map<Difficulty, int[]> difficultyStats;

    private long totalAiThinkTimeMs;
    private long totalPositionsEvaluated;
    private int aiGamesPlayed;

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    public GameStatistics() {
        this.difficultyStats = new EnumMap<>(Difficulty.class);
        for (Difficulty d : Difficulty.values()) {
            difficultyStats.put(d, new int[]{0, 0, 0});
        }
        this.fastestWin = Integer.MAX_VALUE;
    }

    // records the outcome of a completed game
    public void recordGame(boolean won, boolean draw, int moves, Difficulty difficulty) {
        totalGames++;
        totalMoves += moves;

        if (draw) {
            totalDraws++;
            currentWinStreak = 0;
            if (difficulty != null) {
                difficultyStats.get(difficulty)[2]++;
            }
        } else if (won) {
            totalWins++;
            currentWinStreak++;
            longestWinStreak = Math.max(longestWinStreak, currentWinStreak);
            if (moves < fastestWin) {
                fastestWin = moves;
            }
            if (difficulty != null) {
                difficultyStats.get(difficulty)[0]++;
            }
        } else {
            totalLosses++;
            currentWinStreak = 0;
            if (difficulty != null) {
                difficultyStats.get(difficulty)[1]++;
            }
        }
    }

    // records AI computation metrics for performance tracking
    public void recordAIPerformance(long thinkTimeMs, long positionsEvaluated) {
        totalAiThinkTimeMs += thinkTimeMs;
        totalPositionsEvaluated += positionsEvaluated;
        aiGamesPlayed++;
    }

    // prints a formatted statistics summary to the console
    public void displayStatistics() {
        System.out.println();
        System.out.println(GameDisplay.BOLD + "  ════════════════════════════════════════" + GameDisplay.RESET);
        System.out.println(GameDisplay.BOLD + "           GAME STATISTICS" + GameDisplay.RESET);
        System.out.println(GameDisplay.BOLD + "  ════════════════════════════════════════" + GameDisplay.RESET);
        System.out.printf("  Total Games Played: %d%n%n", totalGames);

        System.out.println("  Overall Record:");
        System.out.printf("    Wins:   %d (%.1f%%)%n", totalWins, percentage(totalWins));
        System.out.printf("    Losses: %d (%.1f%%)%n", totalLosses, percentage(totalLosses));
        System.out.printf("    Draws:  %d (%.1f%%)%n%n", totalDraws, percentage(totalDraws));

        System.out.println("  By Difficulty:");
        for (Difficulty d : Difficulty.values()) {
            int[] stats = difficultyStats.get(d);
            int total = stats[0] + stats[1] + stats[2];
            if (total > 0) {
                double winRate = (double) stats[0] / total * 100;
                System.out.printf("    %-12s %d-%d-%d  (%.1f%% win rate)%n",
                        d.getDisplayName() + ":", stats[0], stats[1], stats[2], winRate);
            }
        }

        System.out.println();
        if (fastestWin != Integer.MAX_VALUE) {
            System.out.printf("  Fastest Win: %d moves%n", fastestWin);
        }
        if (totalGames > 0) {
            System.out.printf("  Average Game Length: %.1f moves%n", (double) totalMoves / totalGames);
        }
        System.out.printf("  Current Win Streak: %d%n", currentWinStreak);
        System.out.printf("  Longest Win Streak: %d%n", longestWinStreak);

        if (aiGamesPlayed > 0) {
            System.out.println();
            System.out.println("  AI Performance:");
            System.out.printf("    Avg think time: %.2fms%n",
                    (double) totalAiThinkTimeMs / aiGamesPlayed);
            System.out.printf("    Avg positions evaluated: %,.0f%n",
                    (double) totalPositionsEvaluated / aiGamesPlayed);
        }

        System.out.println(GameDisplay.BOLD + "  ════════════════════════════════════════" + GameDisplay.RESET);
        System.out.println();
    }

    // resets all tracked statistics
    public void reset() {
        totalGames = 0;
        totalWins = 0;
        totalLosses = 0;
        totalDraws = 0;
        currentWinStreak = 0;
        longestWinStreak = 0;
        fastestWin = Integer.MAX_VALUE;
        totalMoves = 0;
        totalAiThinkTimeMs = 0;
        totalPositionsEvaluated = 0;
        aiGamesPlayed = 0;
        for (Difficulty d : Difficulty.values()) {
            difficultyStats.put(d, new int[]{0, 0, 0});
        }
    }

    // saves statistics to disk
    public void save() throws IOException {
        FileHandler.saveStatistics(toJson());
    }

    // loads statistics from disk, returning fresh instance if none found
    public static GameStatistics load() {
        try {
            String json = FileHandler.loadStatistics();
            if (json != null) {
                return fromJson(json);
            }
        } catch (IOException e) {
            System.err.println("Warning: Could not load statistics: " + e.getMessage());
        }
        return new GameStatistics();
    }

    // =========================================================================
    // getters
    // =========================================================================

    public int getTotalGames() { return totalGames; }
    public int getTotalWins() { return totalWins; }
    public int getTotalLosses() { return totalLosses; }
    public int getTotalDraws() { return totalDraws; }
    public int getCurrentWinStreak() { return currentWinStreak; }
    public int getLongestWinStreak() { return longestWinStreak; }
    public int getFastestWin() { return fastestWin; }

    // =========================================================================
    // JSON serialisation
    // =========================================================================

    private String toJson() {
        JsonObject obj = new JsonObject();
        obj.addProperty("totalGames", totalGames);
        obj.addProperty("totalWins", totalWins);
        obj.addProperty("totalLosses", totalLosses);
        obj.addProperty("totalDraws", totalDraws);
        obj.addProperty("currentWinStreak", currentWinStreak);
        obj.addProperty("longestWinStreak", longestWinStreak);
        obj.addProperty("fastestWin", fastestWin == Integer.MAX_VALUE ? -1 : fastestWin);
        obj.addProperty("totalMoves", totalMoves);
        obj.addProperty("totalAiThinkTimeMs", totalAiThinkTimeMs);
        obj.addProperty("totalPositionsEvaluated", totalPositionsEvaluated);
        obj.addProperty("aiGamesPlayed", aiGamesPlayed);

        JsonObject diffObj = new JsonObject();
        for (Map.Entry<Difficulty, int[]> entry : difficultyStats.entrySet()) {
            int[] s = entry.getValue();
            diffObj.addProperty(entry.getKey().name(), s[0] + "-" + s[1] + "-" + s[2]);
        }
        obj.add("difficultyStats", diffObj);

        return GSON.toJson(obj);
    }

    private static GameStatistics fromJson(String json) {
        GameStatistics stats = new GameStatistics();
        JsonObject obj = JsonParser.parseString(json).getAsJsonObject();

        stats.totalGames = obj.get("totalGames").getAsInt();
        stats.totalWins = obj.get("totalWins").getAsInt();
        stats.totalLosses = obj.get("totalLosses").getAsInt();
        stats.totalDraws = obj.get("totalDraws").getAsInt();
        stats.currentWinStreak = obj.get("currentWinStreak").getAsInt();
        stats.longestWinStreak = obj.get("longestWinStreak").getAsInt();
        int fw = obj.get("fastestWin").getAsInt();
        stats.fastestWin = fw == -1 ? Integer.MAX_VALUE : fw;
        stats.totalMoves = obj.get("totalMoves").getAsInt();
        stats.totalAiThinkTimeMs = obj.get("totalAiThinkTimeMs").getAsLong();
        stats.totalPositionsEvaluated = obj.get("totalPositionsEvaluated").getAsLong();
        stats.aiGamesPlayed = obj.get("aiGamesPlayed").getAsInt();

        if (obj.has("difficultyStats")) {
            JsonObject diffObj = obj.getAsJsonObject("difficultyStats");
            for (Difficulty d : Difficulty.values()) {
                if (diffObj.has(d.name())) {
                    String[] parts = diffObj.get(d.name()).getAsString().split("-");
                    stats.difficultyStats.put(d, new int[]{
                            Integer.parseInt(parts[0]),
                            Integer.parseInt(parts[1]),
                            Integer.parseInt(parts[2])
                    });
                }
            }
        }

        return stats;
    }

    private double percentage(int count) {
        return totalGames == 0 ? 0 : (double) count / totalGames * 100;
    }
}
