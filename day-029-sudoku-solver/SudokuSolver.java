/**
 * Sudoku Solver — Day 29
 *
 * Solves a 9x9 Sudoku puzzle using BACKTRACKING, the classic
 * "try it, and if it fails, undo it and try the next option" technique.
 *
 * How it works:
 *  1. Find the first empty cell (value 0).
 *  2. Try numbers 1 to 9 in that cell.
 *  3. A number is allowed only if it does not already appear in the
 *     same row, the same column, or the same 3x3 box.
 *  4. Place the number and recursively try to solve the rest of the board.
 *  5. If the recursion gets stuck, remove the number (backtrack) and
 *     try the next one. If no number works, report failure to the caller
 *     so it can backtrack one step further.
 *
 * Concepts: recursion, backtracking, 2D arrays, nested loops, methods.
 */
public class SudokuSolver {

    private static final int SIZE = 9;      // 9 rows and 9 columns
    private static final int BOX = 3;       // each box is 3x3
    private static final int EMPTY = 0;     // 0 means "cell not filled yet"

    // Counts how many numbers we tried — shows how much work backtracking did.
    private static int attempts = 0;

    public static void main(String[] args) {
        // 0 = empty cell. This is a well-known puzzle with one unique solution.
        int[][] puzzle = {
            {5, 3, 0, 0, 7, 0, 0, 0, 0},
            {6, 0, 0, 1, 9, 5, 0, 0, 0},
            {0, 9, 8, 0, 0, 0, 0, 6, 0},
            {8, 0, 0, 0, 6, 0, 0, 0, 3},
            {4, 0, 0, 8, 0, 3, 0, 0, 1},
            {7, 0, 0, 0, 2, 0, 0, 0, 6},
            {0, 6, 0, 0, 0, 0, 2, 8, 0},
            {0, 0, 0, 4, 1, 9, 0, 0, 5},
            {0, 0, 0, 0, 8, 0, 0, 7, 9}
        };

        System.out.println("Sudoku puzzle:");
        printBoard(puzzle);

        if (solve(puzzle)) {
            System.out.println("\nSolved! (after " + attempts + " tries)");
            printBoard(puzzle);
        } else {
            System.out.println("\nNo solution exists for this puzzle.");
        }
    }

    /**
     * Tries to solve the board. Returns true when the whole board is filled
     * correctly, false when this path is a dead end (caller must backtrack).
     */
    public static boolean solve(int[][] board) {
        for (int row = 0; row < SIZE; row++) {
            for (int col = 0; col < SIZE; col++) {
                if (board[row][col] == EMPTY) {
                    // Try every number from 1 to 9 in this empty cell.
                    for (int num = 1; num <= SIZE; num++) {
                        attempts++;
                        if (isSafe(board, row, col, num)) {
                            board[row][col] = num;          // tentatively place it
                            if (solve(board)) {             // solve the rest
                                return true;
                            }
                            board[row][col] = EMPTY;        // undo: backtrack
                        }
                    }
                    // No number fits here — this path is a dead end.
                    return false;
                }
            }
        }
        // No empty cell left: the board is solved.
        return true;
    }

    /**
     * A number is safe in a cell only if it is missing from the row,
     * the column, AND the 3x3 box that contains the cell.
     */
    public static boolean isSafe(int[][] board, int row, int col, int num) {
        // Same row?
        for (int c = 0; c < SIZE; c++) {
            if (board[row][c] == num) {
                return false;
            }
        }
        // Same column?
        for (int r = 0; r < SIZE; r++) {
            if (board[r][col] == num) {
                return false;
            }
        }
        // Same 3x3 box? (row / 3) * 3 gives the box's first row, same for col.
        int boxRowStart = (row / BOX) * BOX;
        int boxColStart = (col / BOX) * BOX;
        for (int r = 0; r < BOX; r++) {
            for (int c = 0; c < BOX; c++) {
                if (board[boxRowStart + r][boxColStart + c] == num) {
                    return false;
                }
            }
        }
        return true;
    }

    /** Prints the board with lines separating the 3x3 boxes. */
    public static void printBoard(int[][] board) {
        for (int row = 0; row < SIZE; row++) {
            if (row % BOX == 0) {
                System.out.println("+-------+-------+-------+");
            }
            for (int col = 0; col < SIZE; col++) {
                if (col % BOX == 0) {
                    System.out.print("| ");
                }
                int value = board[row][col];
                System.out.print(value == EMPTY ? ". " : value + " ");
            }
            System.out.println("|");
        }
        System.out.println("+-------+-------+-------+");
    }
}
