package com.tictactoe.models;

import static org.assertj.core.api.Assertions.assertThat;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

// tests for the Move class — construction, position conversion, and equality
@DisplayName("Move")
class MoveTest {

    @Test
    @DisplayName("Simple constructor sets row and col")
    void simpleConstructor() {
        Move move = new Move(1, 2);
        assertThat(move.getRow()).isEqualTo(1);
        assertThat(move.getCol()).isEqualTo(2);
        assertThat(move.getPlayer()).isEqualTo(CellState.EMPTY);
    }

    @Test
    @DisplayName("Full constructor sets all fields")
    void fullConstructor() {
        Move move = new Move(0, 0, CellState.X, 1);
        assertThat(move.getRow()).isZero();
        assertThat(move.getCol()).isZero();
        assertThat(move.getPlayer()).isEqualTo(CellState.X);
        assertThat(move.getMoveNumber()).isEqualTo(1);
    }

    @Test
    @DisplayName("Position number conversion for 3x3 board")
    void positionNumber3x3() {
        assertThat(new Move(0, 0).toPositionNumber(3)).isEqualTo(1);
        assertThat(new Move(0, 2).toPositionNumber(3)).isEqualTo(3);
        assertThat(new Move(1, 0).toPositionNumber(3)).isEqualTo(4);
        assertThat(new Move(1, 1).toPositionNumber(3)).isEqualTo(5);
        assertThat(new Move(2, 2).toPositionNumber(3)).isEqualTo(9);
    }

    @Test
    @DisplayName("fromPosition creates correct move")
    void fromPosition() {
        Move move = Move.fromPosition(5, 3, CellState.X);
        assertThat(move.getRow()).isEqualTo(1);
        assertThat(move.getCol()).isEqualTo(1);
        assertThat(move.getPlayer()).isEqualTo(CellState.X);
    }

    @Test
    @DisplayName("fromPosition handles corner positions")
    void fromPositionCorners() {
        Move topLeft = Move.fromPosition(1, 3, CellState.O);
        assertThat(topLeft.getRow()).isZero();
        assertThat(topLeft.getCol()).isZero();

        Move bottomRight = Move.fromPosition(9, 3, CellState.X);
        assertThat(bottomRight.getRow()).isEqualTo(2);
        assertThat(bottomRight.getCol()).isEqualTo(2);
    }

    @Test
    @DisplayName("Moves with same position and player are equal")
    void equalMoves() {
        Move m1 = new Move(1, 1, CellState.X);
        Move m2 = new Move(1, 1, CellState.X);
        assertThat(m1).isEqualTo(m2);
        assertThat(m1.hashCode()).isEqualTo(m2.hashCode());
    }

    @Test
    @DisplayName("Moves with different positions are not equal")
    void unequalMoves() {
        Move m1 = new Move(0, 0, CellState.X);
        Move m2 = new Move(1, 1, CellState.X);
        assertThat(m1).isNotEqualTo(m2);
    }

    @Test
    @DisplayName("toString produces readable output")
    void toStringReadable() {
        Move move = new Move(0, 0, CellState.X, 1);
        String str = move.toString();
        assertThat(str).contains("X");
        assertThat(str).contains("0");
    }

    @Test
    @DisplayName("Timestamp is not null")
    void timestampNotNull() {
        Move move = new Move(0, 0);
        assertThat(move.getTimestamp()).isNotNull();
    }
}
