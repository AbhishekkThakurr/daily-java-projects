import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Set;

/**
 * Day 34: A* Maze Path Finder
 *
 * Finds the shortest path through a grid maze using the A* search
 * algorithm. A* combines the real cost travelled so far (g) with a
 * Manhattan-distance estimate of the remaining distance (h), so it
 * explores promising cells first instead of searching blindly.
 */
public class AStarMazePathFinder {

    /** One cell in the maze, with its A* scores. */
    private static class Node {
        final int row;
        final int col;
        int g; // cost from start to this cell
        int h; // estimated cost from this cell to the goal

        Node(int row, int col) {
            this.row = row;
            this.col = col;
        }

        int f() {
            return g + h;
        }

        String key() {
            return row + "," + col;
        }
    }

    private final char[][] maze;
    private final int rows;
    private final int cols;
    private int explored;

    public AStarMazePathFinder(char[][] maze) {
        this.maze = maze;
        this.rows = maze.length;
        this.cols = maze[0].length;
    }

    /** Manhattan distance: a safe (never over-estimating) heuristic for 4-direction movement. */
    private int heuristic(int row, int col, int goalRow, int goalCol) {
        return Math.abs(row - goalRow) + Math.abs(col - goalCol);
    }

    /**
     * Runs A* from (startRow, startCol) to (goalRow, goalCol).
     * Returns the path as a list of [row, col] pairs, start first,
     * or an empty list when no path exists.
     */
    public List<int[]> findPath(int startRow, int startCol, int goalRow, int goalCol) {
        explored = 0;
        PriorityQueue<Node> open = new PriorityQueue<>(Comparator.comparingInt(Node::f));
        Map<String, Node> best = new HashMap<>();
        Map<String, String> cameFrom = new HashMap<>();
        Set<String> closed = new HashSet<>();

        Node start = new Node(startRow, startCol);
        start.g = 0;
        start.h = heuristic(startRow, startCol, goalRow, goalCol);
        open.add(start);
        best.put(start.key(), start);

        int[][] directions = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}};

        while (!open.isEmpty()) {
            Node current = open.poll();
            if (closed.contains(current.key())) {
                continue;
            }
            closed.add(current.key());
            explored++;

            if (current.row == goalRow && current.col == goalCol) {
                return reconstruct(cameFrom, current);
            }

            for (int[] d : directions) {
                int nr = current.row + d[0];
                int nc = current.col + d[1];
                if (nr < 0 || nr >= rows || nc < 0 || nc >= cols) {
                    continue;
                }
                if (maze[nr][nc] == '#') {
                    continue;
                }
                String key = nr + "," + nc;
                if (closed.contains(key)) {
                    continue;
                }
                int tentativeG = current.g + 1;
                Node neighbour = best.get(key);
                if (neighbour == null || tentativeG < neighbour.g) {
                    if (neighbour == null) {
                        neighbour = new Node(nr, nc);
                        best.put(key, neighbour);
                    }
                    neighbour.g = tentativeG;
                    neighbour.h = heuristic(nr, nc, goalRow, goalCol);
                    cameFrom.put(key, current.key());
                    open.add(neighbour);
                }
            }
        }
        return Collections.emptyList();
    }

    private List<int[]> reconstruct(Map<String, String> cameFrom, Node goal) {
        List<int[]> path = new ArrayList<>();
        String key = goal.key();
        while (key != null) {
            String[] parts = key.split(",");
            path.add(new int[]{Integer.parseInt(parts[0]), Integer.parseInt(parts[1])});
            key = cameFrom.get(key);
        }
        Collections.reverse(path);
        return path;
    }

    public int getExplored() {
        return explored;
    }

    /** Prints the maze, marking the path with '*' (S and G stay visible). */
    public void printMaze(List<int[]> path) {
        Set<String> onPath = new HashSet<>();
        for (int[] cell : path) {
            onPath.add(cell[0] + "," + cell[1]);
        }
        for (int r = 0; r < rows; r++) {
            StringBuilder line = new StringBuilder();
            for (int c = 0; c < cols; c++) {
                char ch = maze[r][c];
                if (ch != '#' && ch != 'S' && ch != 'G' && onPath.contains(r + "," + c)) {
                    ch = '*';
                }
                line.append(ch).append(' ');
            }
            System.out.println(line.toString().trim());
        }
    }

    public static void main(String[] args) {
        char[][] maze = {
            {'S', '.', '.', '#', '.', '.', '.'},
            {'.', '#', '.', '#', '.', '#', '.'},
            {'.', '#', '.', '.', '.', '#', '.'},
            {'.', '.', '.', '#', '.', '.', '.'},
            {'#', '#', '.', '#', '#', '#', '.'},
            {'.', '.', '.', '.', '.', '.', 'G'}
        };

        AStarMazePathFinder finder = new AStarMazePathFinder(maze);

        System.out.println("Maze (S = start, G = goal, # = wall):");
        finder.printMaze(Collections.emptyList());

        List<int[]> path = finder.findPath(0, 0, 5, 6);

        System.out.println();
        if (path.isEmpty()) {
            System.out.println("No path found.");
            return;
        }

        System.out.println("Shortest path (*):");
        finder.printMaze(path);
        System.out.println();
        System.out.println("Path length: " + (path.size() - 1) + " steps (" + path.size() + " cells)");
        System.out.println("Cells explored by A*: " + finder.getExplored());

        StringBuilder route = new StringBuilder("Route: ");
        for (int i = 0; i < path.size(); i++) {
            if (i > 0) {
                route.append(" -> ");
            }
            route.append('(').append(path.get(i)[0]).append(',').append(path.get(i)[1]).append(')');
        }
        System.out.println(route);
    }
}
