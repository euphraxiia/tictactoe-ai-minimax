package com.tictactoe.exceptions;

// thrown when a move is attempted after the game has already ended
public class GameOverException extends RuntimeException {

    public GameOverException(String message) {
        super(message);
    }

    public GameOverException(String message, Throwable cause) {
        super(message, cause);
    }
}
