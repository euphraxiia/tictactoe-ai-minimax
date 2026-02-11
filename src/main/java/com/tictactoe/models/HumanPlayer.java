package com.tictactoe.models;

// represents a human-controlled player
public class HumanPlayer extends Player {

    public HumanPlayer(String name, CellState mark) {
        super(name, mark);
    }

    @Override
    public boolean isAI() {
        return false;
    }
}
