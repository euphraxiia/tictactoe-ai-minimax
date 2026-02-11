# Tic-Tac-Toe with Minimax AI

A tic-tac-toe application featuring a graphical user interface and multiple AI difficulty levels, built in Java. The AI opponent uses the **Minimax algorithm with Alpha-Beta Pruning** to play optimally, making it unbeatable on the hardest setting.

## Features

- **Graphical User Interface** — polished Swing-based UI with a pastel pink and white colour scheme, rounded components, and smooth hover effects
- **Start Screen** — enter your name and choose a difficulty level before each game
- **Multiple AI Difficulties**
  - **Easy** — random move selection, great for casual play
  - **Medium** — heuristic-based AI that blocks and attacks intelligently
  - **Hard (Unbeatable)** — full Minimax with Alpha-Beta Pruning; optimal play at every turn
- **Visual Feedback** — clear win, loss, and draw result displays with highlighted winning cells
- **Restart & Menu** — quickly restart a game or return to the setup screen at any time
- **Undo/Redo** — full move history with undo and redo support (console mode)
- **Save/Load** — persist game state to JSON and resume later (console mode)
- **Game Statistics** — track wins, losses, draws, streaks, and AI performance metrics
- **Expandable Board** — supports custom board sizes (3×3 up to 10×10)

## Screenshots

The application opens with a clean welcome screen where you enter your name and select a difficulty:

```
┌──────────────────────────────┐
│       Tic-Tac-Toe            │
│   powered by Minimax AI      │
│                              │
│  Your Name: [___________]    │
│                              │
│  Difficulty:                 │
│  ○ Easy  ○ Medium  ● Hard   │
│                              │
│  [     Start Game     ]      │
└──────────────────────────────┘
```

## Getting Started

### Prerequisites

- **Java 17** or later
- **Apache Maven 3.8+**

### Build

```bash
git clone https://github.com/yourusername/tictactoe-ai-minimax.git
cd tictactoe-ai-minimax
mvn clean install
```

### Run

```bash
java -jar target/tictactoe-ai-minimax-1.0.0.jar
```

### Run Tests

```bash
mvn test
```

## Project Structure

```
src/main/java/com/tictactoe/
├── Main.java                        # application entry point
├── ai/                              # AI strategy implementations
│   ├── AIStrategy.java              # strategy interface
│   ├── RandomAI.java                # easy — random moves
│   ├── HeuristicAI.java            # medium — rule-based heuristics
│   ├── MinimaxAI.java              # hard — full minimax search
│   └── AlphaBetaAI.java            # unbeatable — minimax + alpha-beta pruning
├── exceptions/                      # custom exception types
│   ├── GameOverException.java
│   ├── InvalidMoveException.java
│   └── InvalidPositionException.java
├── game/                            # core game engine
│   ├── Game.java                    # state machine and move execution
│   ├── GameController.java          # console game flow controller
│   ├── GameHistory.java             # replay support
│   └── GameStatistics.java          # persistent statistics tracking
├── gui/                             # graphical user interface
│   ├── GameScreen.java              # game board and controls
│   ├── GameWindow.java              # main window with screen navigation
│   ├── RoundedButton.java           # custom rounded button component
│   ├── RoundedPanel.java            # custom rounded panel component
│   ├── RoundedTextField.java        # custom rounded text field component
│   ├── StartScreen.java             # welcome and setup screen
│   └── StyleConstants.java          # centralised colour and font constants
├── models/                          # data models
│   ├── AIPlayer.java                # AI-controlled player
│   ├── Board.java                   # 2D array game board
│   ├── Cell.java                    # single board cell
│   ├── CellState.java               # cell state enum (EMPTY, X, O)
│   ├── Difficulty.java              # difficulty level enum
│   ├── GameState.java               # game state enum
│   ├── HumanPlayer.java             # human-controlled player
│   ├── Move.java                    # encapsulated move data
│   └── Player.java                  # abstract player base class
└── utils/                           # utility classes
    ├── BoardUtils.java              # board analysis utilities
    ├── FileHandler.java             # JSON save/load
    ├── GameDisplay.java             # console display formatting
    ├── InputValidator.java          # input validation
    └── MoveHistory.java             # undo/redo stack
```

## Technical Highlights

### 2D Array Operations

The `Board` class demonstrates comprehensive 2D array manipulation:

- **Initialisation** — filling the grid with default values
- **Row, column, and diagonal traversal** — for win detection across all axes
- **Deep copying** — creating independent copies for AI game tree simulation
- **Bounds checking** — validating positions before array access
- **State comparison** — element-by-element equality testing between boards
- **Available move scanning** — iterating the grid to find empty cells

### AI Algorithms

| Difficulty  | Algorithm           | Description                                |
|-------------|---------------------|--------------------------------------------|
| Easy        | Random              | Selects a random valid move                |
| Medium      | Heuristic           | Priority-based: win → block → centre → corner |
| Hard        | Minimax + Alpha-Beta | Optimal play with pruning optimisation     |

The Minimax algorithm recursively explores all possible game outcomes, scoring terminal states and propagating scores up the tree. Alpha-Beta Pruning reduces the search space by eliminating branches that cannot influence the final decision.

See [ALGORITHM.md](ALGORITHM.md) for a detailed explanation with examples.

### Design Patterns

- **Strategy Pattern** — `AIStrategy` interface with swappable implementations per difficulty
- **State Machine** — `GameState` enum governs game flow transitions
- **MVC Separation** — game logic, data models, and UI are cleanly separated
- **Template Method** — abstract `Player` base class with specialised subclasses

## Testing

The test suite includes **161 tests** covering:

- Board 2D array operations (initialisation, placement, removal, deep copy)
- Win detection across rows, columns, and diagonals
- Game state transitions and move execution
- AI correctness (Minimax always plays optimally)
- Alpha-Beta pruning (same results as Minimax, fewer evaluations)
- Undo/redo functionality
- Input validation and edge cases

Run with coverage:

```bash
mvn verify
```

Coverage reports are generated in `target/site/jacoco/`.

## Performance

Alpha-Beta Pruning evaluates significantly fewer positions than standard Minimax:

| Board State | Minimax Positions | Alpha-Beta Positions | Reduction |
|-------------|-------------------|----------------------|-----------|
| Empty board | ~550,000          | ~30,000              | ~95%      |
| Mid-game    | ~8,000            | ~800                 | ~90%      |
| Late-game   | ~60               | ~20                  | ~67%      |

## Colour Palette

The UI uses a cohesive pastel pink and white colour scheme:

| Colour       | Hex       | Usage                |
|--------------|-----------|----------------------|
| Lavender Blush | `#FFF0F5` | Background          |
| Light Pink    | `#FFB6C1` | Primary buttons      |
| Misty Rose    | `#FFE4E1` | Accent elements      |
| Floral White  | `#FFFAF0` | Cream highlights     |
| White         | `#FFFFFF` | Card backgrounds     |

## Licence

This project is open source and available under the [MIT Licence](LICENCE).
