import java.util.ArrayList;
import java.util.List;

/**
 * Day 50: Floyd-Warshall All-Pairs Shortest Path
 *
 * Dijkstra (Day 24) answers "shortest path from ONE start node".
 * Floyd-Warshall answers the bigger question: the shortest path between
 * EVERY pair of nodes, in one run, even when some edges have negative
 * weights (as long as there is no negative cycle).
 *
 * The idea is dynamic programming over "allowed intermediate stops":
 *   dist[i][j] = best distance from i to j using only intermediate
 *                vertices from the set {0, 1, ..., k}
 * When we allow vertex k as a new stop, every pair either keeps its old
 * route or improves by going i -> k -> j:
 *   dist[i][j] = min(dist[i][j], dist[i][k] + dist[k][j])
 * After k has swept over all vertices, every route is allowed, so the
 * table holds the true shortest distances. That is O(V^3) time, O(V^2)
 * memory - simple, and hard to beat for small dense graphs.
 *
 * A second table, next[i][j], remembers the first step on the best
 * i -> j route, so full paths can be reconstructed, not just distances.
 * If any dist[i][i] ends up negative, a negative cycle exists and
 * "shortest" stops meaning anything (you could loop forever to get
 * cheaper), so that is reported instead of silently returning nonsense.
 */
public class FloydWarshall {

    /** Marker for "no direct edge" in the input matrix. */
    public static final int NO_EDGE = 1_000_000_000;

    private static final long INF = Long.MAX_VALUE / 4;

    /** Result of one Floyd-Warshall run: distances plus path recovery. */
    public static final class Result {
        private final long[][] dist;
        private final int[][] next;
        private final boolean negativeCycle;

        private Result(long[][] dist, int[][] next, boolean negativeCycle) {
            this.dist = dist;
            this.next = next;
            this.negativeCycle = negativeCycle;
        }

        public int size() {
            return dist.length;
        }

        public boolean hasNegativeCycle() {
            return negativeCycle;
        }

        /** Shortest distance from i to j, or Long.MAX_VALUE if unreachable. */
        public long distance(int i, int j) {
            checkIndex(i);
            checkIndex(j);
            return dist[i][j] >= INF ? Long.MAX_VALUE : dist[i][j];
        }

        public boolean reachable(int i, int j) {
            return distance(i, j) != Long.MAX_VALUE;
        }

        /**
         * The vertices on a shortest i -> j path, endpoints included.
         * Empty list if j cannot be reached from i.
         */
        public List<Integer> path(int i, int j) {
            checkIndex(i);
            checkIndex(j);
            List<Integer> route = new ArrayList<>();
            if (next[i][j] == -1) {
                return route; // unreachable
            }
            int current = i;
            route.add(current);
            while (current != j) {
                current = next[current][j];
                route.add(current);
            }
            return route;
        }

        private void checkIndex(int v) {
            if (v < 0 || v >= dist.length) {
                throw new IllegalArgumentException(
                        "vertex " + v + " out of range 0.." + (dist.length - 1));
            }
        }
    }

    /**
     * Computes all-pairs shortest paths.
     *
     * @param weight weight[i][j] = weight of edge i -> j, or NO_EDGE if
     *               there is no direct edge. Diagonal entries are ignored
     *               unless negative (a negative self-loop is a cycle).
     */
    public static Result compute(int[][] weight) {
        if (weight == null || weight.length == 0) {
            throw new IllegalArgumentException("weight matrix must be non-empty");
        }
        int n = weight.length;
        long[][] dist = new long[n][n];
        int[][] next = new int[n][n];

        for (int i = 0; i < n; i++) {
            if (weight[i] == null || weight[i].length != n) {
                throw new IllegalArgumentException("weight matrix must be square");
            }
            for (int j = 0; j < n; j++) {
                if (i == j) {
                    dist[i][j] = Math.min(0, weight[i][j]);
                    next[i][j] = i;
                } else if (weight[i][j] == NO_EDGE) {
                    dist[i][j] = INF;
                    next[i][j] = -1;
                } else {
                    dist[i][j] = weight[i][j];
                    next[i][j] = j;
                }
            }
        }

        // k = the newest vertex allowed as an intermediate stop.
        // k MUST be the outermost loop: after iteration k, dist[i][j] is
        // the best route whose intermediate vertices all lie in {0..k}.
        for (int k = 0; k < n; k++) {
            for (int i = 0; i < n; i++) {
                if (dist[i][k] == INF) {
                    continue; // i cannot reach k, so k helps nobody from i
                }
                for (int j = 0; j < n; j++) {
                    long viaK = dist[i][k] + dist[k][j];
                    if (dist[k][j] != INF && viaK < dist[i][j]) {
                        dist[i][j] = viaK;
                        next[i][j] = next[i][k]; // first step is towards k
                    }
                }
            }
        }

        boolean negativeCycle = false;
        for (int i = 0; i < n; i++) {
            if (dist[i][i] < 0) {
                negativeCycle = true; // i can reach itself cheaper than 0
                break;
            }
        }
        return new Result(dist, next, negativeCycle);
    }

    // ------------------------------------------------------------------
    // Demo + self-checks
    // ------------------------------------------------------------------

    public static void main(String[] args) {
        // Classic textbook graph (CLRS) with negative edges, no negative
        // cycle. Vertices A..E are 0..4.
        int x = NO_EDGE;
        int[][] weight = {
                {0, 3, 8, x, -4},
                {x, 0, x, 1, 7},
                {x, 4, 0, x, x},
                {2, x, -5, 0, x},
                {x, x, x, 6, 0},
        };
        String[] name = {"A", "B", "C", "D", "E"};

        Result r = compute(weight);
        System.out.println("Shortest distances between every pair:");
        System.out.print("     ");
        for (String s : name) {
            System.out.printf("%5s", s);
        }
        System.out.println();
        for (int i = 0; i < r.size(); i++) {
            System.out.printf("%5s", name[i]);
            for (int j = 0; j < r.size(); j++) {
                if (r.reachable(i, j)) {
                    System.out.printf("%5d", r.distance(i, j));
                } else {
                    System.out.printf("%5s", "inf");
                }
            }
            System.out.println();
        }

        System.out.println();
        printPath(r, name, 0, 2); // A -> C
        printPath(r, name, 0, 1); // A -> B
        printPath(r, name, 2, 4); // C -> E
        printPath(r, name, 3, 1); // D -> B
        System.out.println("Negative cycle present: " + r.hasNegativeCycle());

        selfCheck(r);
        System.out.println();
        System.out.println("All self-checks passed.");
    }

    private static void printPath(Result r, String[] name, int i, int j) {
        List<Integer> route = r.path(i, j);
        StringBuilder sb = new StringBuilder();
        for (int v : route) {
            if (sb.length() > 0) {
                sb.append(" -> ");
            }
            sb.append(name[v]);
        }
        System.out.printf("%s -> %s : %s  (distance %d)%n",
                name[i], name[j], sb, r.distance(i, j));
    }

    private static void selfCheck(Result r) {
        // Known answers for the CLRS graph above.
        long[][] expected = {
                {0, 1, -3, 2, -4},
                {3, 0, -4, 1, -1},
                {7, 4, 0, 5, 3},
                {2, -1, -5, 0, -2},
                {8, 5, 1, 6, 0},
        };
        for (int i = 0; i < expected.length; i++) {
            for (int j = 0; j < expected.length; j++) {
                if (r.distance(i, j) != expected[i][j]) {
                    throw new AssertionError("dist[" + i + "][" + j + "] expected "
                            + expected[i][j] + " but got " + r.distance(i, j));
                }
            }
        }
        if (r.hasNegativeCycle()) {
            throw new AssertionError("CLRS graph must not report a negative cycle");
        }
        if (!r.path(0, 2).equals(List.of(0, 4, 3, 2))) {
            throw new AssertionError("A->C path wrong: " + r.path(0, 2));
        }
        if (!r.path(3, 3).equals(List.of(3))) {
            throw new AssertionError("D->D path must be just [D]");
        }

        // Unreachable pair: two disconnected components.
        int x = NO_EDGE;
        Result split = compute(new int[][]{
                {0, 5, x},
                {x, 0, x},
                {x, x, 0},
        });
        if (split.reachable(0, 2) || !split.path(0, 2).isEmpty()) {
            throw new AssertionError("0->2 must be unreachable with an empty path");
        }
        if (split.distance(0, 1) != 5) {
            throw new AssertionError("0->1 must stay 5");
        }

        // Negative cycle: 0 -> 1 costs 1, 1 -> 0 costs -3, loop = -2.
        Result bad = compute(new int[][]{
                {0, 1},
                {-3, 0},
        });
        if (!bad.hasNegativeCycle()) {
            throw new AssertionError("negative cycle 0<->1 was not detected");
        }

        // Bad input is rejected, not silently mangled.
        try {
            compute(new int[][]{{0, 1}, {1}});
            throw new AssertionError("non-square matrix was accepted");
        } catch (IllegalArgumentException expectedRejection) {
            // correct behaviour
        }
    }
}
