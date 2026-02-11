package com.tictactoe.exceptions;

// thrown when a player attempts an invalid move (e.g. occupied cell)
public class InvalidMoveException extends RuntimeException {

    public InvalidMoveException(String message) {
        super(message);
    }

    public InvalidMoveException(String message, Throwable cause) {
        super(message, cause);
    }
}
