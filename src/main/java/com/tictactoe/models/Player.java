package com.tictactoe.models;

import java.util.Objects;

// abstract base class for all player types (human and AI)
public abstract class Player {

    private final String name;
    private final CellState mark;

    protected Player(String name, CellState mark) {
        Objects.requireNonNull(name, "Player name must not be null");
        Objects.requireNonNull(mark, "Player mark must not be null");
        if (mark == CellState.EMPTY) {
            throw new IllegalArgumentException("Player mark cannot be EMPTY");
        }
        this.name = name;
        this.mark = mark;
    }

    public String getName() { return name; }
    public CellState getMark() { return mark; }

    // true if this player is controlled by the AI
    public abstract boolean isAI();

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Player player = (Player) o;
        return Objects.equals(name, player.name) && mark == player.mark;
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, mark);
    }

    @Override
    public String toString() {
        return String.format("%s (%s)", name, mark);
    }
}
