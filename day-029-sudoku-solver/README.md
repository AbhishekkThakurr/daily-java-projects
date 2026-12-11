# Sudoku Solver

Solves a 9x9 Sudoku puzzle using **backtracking** — try a number, and if it
leads to a dead end, undo it and try the next one.

## What it does

- Takes a built-in puzzle (0 = empty cell) and prints it.
- Fills every empty cell with a number from 1 to 9 that is legal in its
  row, column, and 3x3 box.
- Prints the solved board, plus how many numbers it tried along the way.

## Concepts used

- **Recursion** — `solve()` calls itself to fill the next empty cell.
- **Backtracking** — when a guess leads nowhere, the cell is reset to 0
  and the next number is tried.
- **2D arrays** — the board is an `int[9][9]`.
- **Integer division trick** — `(row / 3) * 3` finds the first row of a 3x3 box.
- **Methods** — `solve()`, `isSafe()`, and `printBoard()` each do one job.
- **Constants** — `SIZE`, `BOX`, and `EMPTY` keep the magic numbers in one place.

## How to run

```bash
javac SudokuSolver.java
java SudokuSolver
```

## Sample run

```
Sudoku puzzle:
+-------+-------+-------+
| 5 3 . | . 7 . | . . . |
| 6 . . | 1 9 5 | . . . |
| . 9 8 | . . . | . 6 . |
+-------+-------+-------+
| 8 . . | . 6 . | . . 3 |
| 4 . . | 8 . 3 | . . 1 |
| 7 . . | . 2 . | . . 6 |
+-------+-------+-------+
| . 6 . | . . . | 2 8 . |
| . . . | 4 1 9 | . . 5 |
| . . . | . 8 . | . 7 9 |
+-------+-------+-------+

Solved! (after 37652 tries)
+-------+-------+-------+
| 5 3 4 | 6 7 8 | 9 1 2 |
| 6 7 2 | 1 9 5 | 3 4 8 |
| 1 9 8 | 3 4 2 | 5 6 7 |
+-------+-------+-------+
| 8 5 9 | 7 6 1 | 4 2 3 |
| 4 2 6 | 8 5 3 | 7 9 1 |
| 7 1 3 | 9 2 4 | 8 5 6 |
+-------+-------+-------+
| 9 6 1 | 5 3 7 | 2 8 4 |
| 2 8 7 | 4 1 9 | 6 3 5 |
| 3 4 5 | 2 8 6 | 1 7 9 |
+-------+-------+-------+
```

## Try it yourself

- Change the numbers in the `puzzle` array in `main()` and solve a
  different puzzle (use 0 for empty cells).
- Set a cell to a number that breaks the rules and see the solver report
  "No solution exists".
