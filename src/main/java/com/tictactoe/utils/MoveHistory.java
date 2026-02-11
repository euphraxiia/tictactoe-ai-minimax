package com.tictactoe.utils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Stack;

import com.tictactoe.models.Move;

// tracks all moves with undo/redo support using two stacks
// moveStack holds completed moves, redoStack holds undone moves
public class MoveHistory {

    private final Stack<Move> moveStack;
    private final Stack<Move> redoStack;
    private final List<Move> allMoves;

    public MoveHistory() {
        this.moveStack = new Stack<>();
        this.redoStack = new Stack<>();
        this.allMoves = new ArrayList<>();
    }

    // records a new move and clears the redo stack
    public void addMove(Move move) {
        moveStack.push(move);
        allMoves.add(move);
        redoStack.clear();
    }

    // undoes the most recent move
    public Move undo() {
        if (moveStack.isEmpty()) {
            throw new IllegalStateException("No moves to undo");
        }
        Move undone = moveStack.pop();
        redoStack.push(undone);
        return undone;
    }

    // redoes the most recently undone move
    public Move redo() {
        if (redoStack.isEmpty()) {
            throw new IllegalStateException("No moves to redo");
        }
        Move redone = redoStack.pop();
        moveStack.push(redone);
        return redone;
    }

    public boolean canUndo() { return !moveStack.isEmpty(); }
    public boolean canRedo() { return !redoStack.isEmpty(); }
    public int size() { return moveStack.size(); }

    // returns the most recent move without removing it
    public Move getLastMove() {
        if (moveStack.isEmpty()) {
            throw new IllegalStateException("No moves in history");
        }
        return moveStack.peek();
    }

    // returns an unmodifiable view of the current move stack
    public List<Move> getMoves() {
        return Collections.unmodifiableList(new ArrayList<>(moveStack));
    }

    // returns all moves ever made (including undone ones)
    public List<Move> getAllMoves() {
        return Collections.unmodifiableList(allMoves);
    }

    @Override
    public String toString() {
        return "MoveHistory{moves=" + moveStack.size() + ", redoable=" + redoStack.size() + "}";
    }

    // resets all history
    public void clear() {
        moveStack.clear();
        redoStack.clear();
        allMoves.clear();
    }
}
