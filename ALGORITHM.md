# Algorithm Documentation

## Minimax Algorithm

The Minimax algorithm is a decision-making algorithm used in two-player, zero-sum games. It works by recursively exploring all possible game outcomes and selecting the move that maximises the AI's minimum guaranteed outcome.

### Core Concept

In tic-tac-toe, one player tries to **maximise** their score while the opponent tries to **minimise** it. The algorithm alternates between these two perspectives as it traverses the game tree:

- **Maximiser** (AI's turn): chooses the move with the highest score
- **Minimiser** (opponent's turn): chooses the move with the lowest score

### Scoring

Terminal states are evaluated as follows:

| Outcome        | Score         |
|----------------|---------------|
| AI wins        | `+10 - depth` |
| Opponent wins  | `depth - 10`  |
| Draw           | `0`           |

The depth penalty ensures the AI prefers **faster wins** and **slower losses** — it will always go for the quickest victory and delay defeat as long as possible.

### Pseudocode

```
function minimax(board, depth, isMaximising, aiPlayer):
    if board has a winner or is full:
        return evaluate(board, depth)

    if isMaximising:
        bestScore = -infinity
        for each available move:
            make the move for aiPlayer
            score = minimax(board, depth + 1, false, aiPlayer)
            undo the move
            bestScore = max(bestScore, score)
        return bestScore
    else:
        bestScore = +infinity
        for each available move:
            make the move for opponent
            score = minimax(board, depth + 1, true, aiPlayer)
            undo the move
            bestScore = min(bestScore, score)
        return bestScore
```

### Game Tree Example

Consider a late-game position where X (AI) needs to choose between two moves:

```
Current board:          Position A (X plays 2,2):    Position B (X plays 2,0):
  X | O | X              X | O | X                   X | O | X
 -----------             -----------                  -----------
  _ | X | O              _ | X | O                   _ | X | O
 -----------             -----------                  -----------
  _ | _ | O              _ | _ | O                   X | _ | O
                              ^                       ^
                         (does not win)           (X wins!)
```

The algorithm evaluates both positions:
- **Position A**: O can still win → score is low
- **Position B**: X wins immediately → score is `+10 - depth` (highest)

Minimax selects Position B (the winning move).

## Alpha-Beta Pruning

Alpha-Beta Pruning is an optimisation that eliminates branches of the game tree which **cannot possibly influence the final decision**. This dramatically reduces the number of positions the AI needs to evaluate.

### How It Works

Two values are maintained during the search:

- **Alpha (α)**: the best score the **maximiser** can guarantee so far
- **Beta (β)**: the best score the **minimiser** can guarantee so far

The pruning rule: if at any node `β ≤ α`, the remaining children of that node can be skipped because:
- The maximiser already has a move at least as good as α
- The minimiser already has a move at least as good as β
- Neither player would choose to enter this branch

### Pruning Example

```
                    MAX
                   / | \
                  /  |  \
               MIN  MIN  MIN
              / \    |   (pruned)
             7   3   5
                     ^
           alpha=7, beta=5 → prune remaining branches
```

In this example:
1. The left subtree returns **7** (the max of 7 and 3)
2. Alpha is now **7**
3. The middle subtree finds a score of **5**
4. Since 5 < 7 (beta ≤ alpha), the right subtree is **pruned** entirely

### Pseudocode

```
function alphaBeta(board, depth, alpha, beta, isMaximising, aiPlayer):
    if board has a winner or is full:
        return evaluate(board, depth)

    if isMaximising:
        maxScore = -infinity
        for each available move:
            make the move for aiPlayer
            score = alphaBeta(board, depth + 1, alpha, beta, false, aiPlayer)
            undo the move
            maxScore = max(maxScore, score)
            alpha = max(alpha, score)
            if beta <= alpha:
                break   // beta cutoff — minimiser has a better option
        return maxScore
    else:
        minScore = +infinity
        for each available move:
            make the move for opponent
            score = alphaBeta(board, depth + 1, alpha, beta, true, aiPlayer)
            undo the move
            minScore = min(minScore, score)
            beta = min(beta, score)
            if beta <= alpha:
                break   // alpha cutoff — maximiser has a better option
        return minScore
```

## Complexity Analysis

### Time Complexity

| Algorithm    | Best Case     | Average Case  | Worst Case    |
|-------------|---------------|---------------|---------------|
| Minimax     | O(b^d)        | O(b^d)        | O(b^d)        |
| Alpha-Beta  | O(b^(d/2))    | O(b^(3d/4))   | O(b^d)        |

Where:
- **b** = branching factor (average number of available moves)
- **d** = maximum depth (number of remaining moves)

### Space Complexity

Both algorithms use **O(d)** space for the recursion stack, where d is the maximum depth of the game tree.

### Practical Performance on a 3×3 Board

| Board State       | Minimax Evaluations | Alpha-Beta Evaluations | Reduction |
|-------------------|---------------------|------------------------|-----------|
| Empty (9 moves)   | ~550,000            | ~30,000                | ~95%      |
| 3 moves played    | ~30,000             | ~3,000                 | ~90%      |
| 5 moves played    | ~800                | ~150                   | ~81%      |
| 7 moves played    | ~60                 | ~20                    | ~67%      |

Alpha-Beta Pruning achieves the most significant gains when the game tree is large (early game). In the best case, it effectively takes the **square root** of Minimax's search space.

## Opening Book

For the first move on an empty board, the AI consults a precomputed **opening book** rather than running the full search. This provides an instant response since the optimal first move is well known (a corner position).

## Strategy Summary

| Difficulty  | Strategy        | Behaviour                                |
|-------------|-----------------|------------------------------------------|
| Easy        | Random          | Picks any valid move at random           |
| Medium      | Heuristic       | Prioritises: win → block → centre → corner |
| Hard        | Alpha-Beta      | Explores the full game tree optimally    |
