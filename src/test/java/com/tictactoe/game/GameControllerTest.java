package com.tictactoe.game;

import java.util.Scanner;

import static org.assertj.core.api.Assertions.assertThat;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

// tests for the GameController class — initialisation and settings management
@DisplayName("GameController")
class GameControllerTest {

    @Test
    @DisplayName("Default board size is 3")
    void defaultBoardSize() {
        Scanner scanner = new Scanner("7\n");
        GameController controller = new GameController(scanner, new GameStatistics(), new GameHistory());
        assertThat(controller.getBoardSize()).isEqualTo(3);
    }

    @Test
    @DisplayName("Board size can be changed")
    void changeBoardSize() {
        Scanner scanner = new Scanner("7\n");
        GameController controller = new GameController(scanner, new GameStatistics(), new GameHistory());
        controller.setBoardSize(5);
        assertThat(controller.getBoardSize()).isEqualTo(5);
    }

    @Test
    @DisplayName("Invalid board size is rejected")
    void invalidBoardSizeRejected() {
        Scanner scanner = new Scanner("7\n");
        GameController controller = new GameController(scanner, new GameStatistics(), new GameHistory());
        controller.setBoardSize(2); // Too small
        assertThat(controller.getBoardSize()).isEqualTo(3); // Unchanged
    }

    @Test
    @DisplayName("Statistics are accessible")
    void statisticsAccessible() {
        GameStatistics stats = new GameStatistics();
        Scanner scanner = new Scanner("7\n");
        GameController controller = new GameController(scanner, stats, new GameHistory());
        assertThat(controller.getStatistics()).isSameAs(stats);
    }

    @Test
    @DisplayName("Game history is accessible")
    void gameHistoryAccessible() {
        GameHistory history = new GameHistory();
        Scanner scanner = new Scanner("7\n");
        GameController controller = new GameController(scanner, new GameStatistics(), history);
        assertThat(controller.getGameHistory()).isSameAs(history);
    }
}
