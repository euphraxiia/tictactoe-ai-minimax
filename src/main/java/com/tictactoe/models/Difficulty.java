package com.tictactoe.models;

// defines the AI difficulty levels available for player vs AI mode
public enum Difficulty {

    EASY("Easy", "Random moves — no strategy"),
    MEDIUM("Medium", "Heuristic AI — blocks and attacks"),
    HARD("Hard", "Minimax — optimal play"),
    UNBEATABLE("Unbeatable", "Alpha-Beta Pruning — optimal and fast");

    private final String displayName;
    private final String description;

    Difficulty(String displayName, String description) {
        this.displayName = displayName;
        this.description = description;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getDescription() {
        return description;
    }

    @Override
    public String toString() {
        return displayName + " (" + description + ")";
    }
}
