import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Scanner;

/**
 * Day 35: Kruskal Minimum Spanning Tree
 *
 * Finds the cheapest set of edges that connects every node in an
 * undirected, weighted graph without forming a cycle. Think of laying
 * cable between buildings: every building must be connected, and the
 * total cable length should be as small as possible.
 *
 * Kruskal's idea is greedy and simple:
 *   1. Sort all edges from cheapest to most expensive.
 *   2. Take an edge only if its two ends are still in different groups
 *      (taking it would not create a cycle).
 *   3. Stop when the tree has (nodes - 1) edges.
 *
 * A Union-Find (disjoint set) structure tracks which nodes are already
 * connected, using path compression and union by rank.
 */
public class KruskalMinimumSpanningTree {

    /** One undirected, weighted edge between two nodes. */
    static class Edge {
        final int from;
        final int to;
        final int weight;

        Edge(int from, int to, int weight) {
            this.from = from;
            this.to = to;
            this.weight = weight;
        }

        @Override
        public String toString() {
            return from + " -- " + to + "  (weight " + weight + ")";
        }
    }

    /** Union-Find with path compression and union by rank. */
    static class UnionFind {
        private final int[] parent;
        private final int[] rank;

        UnionFind(int size) {
            parent = new int[size];
            rank = new int[size];
            for (int i = 0; i < size; i++) {
                parent[i] = i; // every node starts in its own group
            }
        }

        int find(int node) {
            if (parent[node] != node) {
                parent[node] = find(parent[node]); // path compression
            }
            return parent[node];
        }

        /** Merges the groups of a and b. Returns false if already together. */
        boolean union(int a, int b) {
            int rootA = find(a);
            int rootB = find(b);
            if (rootA == rootB) {
                return false; // same group: this edge would form a cycle
            }
            if (rank[rootA] < rank[rootB]) {
                parent[rootA] = rootB;
            } else if (rank[rootA] > rank[rootB]) {
                parent[rootB] = rootA;
            } else {
                parent[rootB] = rootA;
                rank[rootA]++;
            }
            return true;
        }
    }

    /** Result of running Kruskal: chosen edges plus the total weight. */
    static class Result {
        final List<Edge> chosen = new ArrayList<>();
        final List<Edge> skipped = new ArrayList<>();
        int totalWeight = 0;
    }

    static Result kruskal(int nodeCount, List<Edge> edges) {
        List<Edge> sorted = new ArrayList<>(edges);
        sorted.sort(Comparator.comparingInt(edge -> edge.weight));

        Result result = new Result();
        UnionFind groups = new UnionFind(nodeCount);

        for (Edge edge : sorted) {
            if (result.chosen.size() == nodeCount - 1) {
                break; // tree is complete
            }
            if (groups.union(edge.from, edge.to)) {
                result.chosen.add(edge);
                result.totalWeight += edge.weight;
            } else {
                result.skipped.add(edge);
            }
        }
        return result;
    }

    static void printResult(int nodeCount, List<Edge> edges) {
        Result result = kruskal(nodeCount, edges);

        System.out.println("\nEdges considered cheapest first; an edge is");
        System.out.println("skipped when it would form a cycle.\n");
        System.out.println("Chosen edges (the minimum spanning tree):");
        for (Edge edge : result.chosen) {
            System.out.println("  " + edge);
        }
        if (!result.skipped.isEmpty()) {
            System.out.println("Skipped edges (would form a cycle):");
            for (Edge edge : result.skipped) {
                System.out.println("  " + edge);
            }
        }
        if (result.chosen.size() < nodeCount - 1) {
            System.out.println("\nThe graph is not fully connected: only "
                    + result.chosen.size() + " of the " + (nodeCount - 1)
                    + " edges needed could be chosen.");
        } else {
            System.out.println("\nAll " + nodeCount + " nodes connected with "
                    + result.chosen.size() + " edges.");
        }
        System.out.println("Total weight: " + result.totalWeight);
    }

    /** Built-in example: connecting six buildings with cable. */
    static void runDemo() {
        int nodeCount = 6;
        List<Edge> edges = List.of(
                new Edge(0, 1, 4),
                new Edge(0, 2, 3),
                new Edge(1, 2, 1),
                new Edge(1, 3, 2),
                new Edge(2, 3, 4),
                new Edge(2, 4, 5),
                new Edge(3, 4, 6),
                new Edge(3, 5, 7),
                new Edge(4, 5, 2));
        System.out.println("\nDemo network: 6 buildings (nodes 0 to 5), "
                + edges.size() + " possible cables.");
        printResult(nodeCount, edges);
    }

    static int readInt(Scanner scanner, String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine().trim();
            try {
                int value = Integer.parseInt(line);
                if (value >= min && value <= max) {
                    return value;
                }
                System.out.println("Please enter a number from " + min + " to " + max + ".");
            } catch (NumberFormatException e) {
                System.out.println("That is not a whole number. Try again.");
            }
        }
    }

    static void runCustom(Scanner scanner) {
        int nodeCount = readInt(scanner, "\nHow many nodes? (2-26): ", 2, 26);
        int edgeCount = readInt(scanner, "How many edges? (1-200): ", 1, 200);
        List<Edge> edges = new ArrayList<>();
        System.out.println("Enter each edge as: from to weight   "
                + "(nodes 0 to " + (nodeCount - 1) + ")");
        for (int i = 1; i <= edgeCount; i++) {
            while (true) {
                System.out.print("Edge " + i + ": ");
                String[] parts = scanner.nextLine().trim().split("\\s+");
                try {
                    if (parts.length != 3) {
                        throw new NumberFormatException();
                    }
                    int from = Integer.parseInt(parts[0]);
                    int to = Integer.parseInt(parts[1]);
                    int weight = Integer.parseInt(parts[2]);
                    if (from < 0 || from >= nodeCount || to < 0 || to >= nodeCount) {
                        System.out.println("Nodes must be from 0 to " + (nodeCount - 1) + ".");
                    } else if (from == to) {
                        System.out.println("An edge cannot connect a node to itself.");
                    } else if (weight < 0) {
                        System.out.println("Weight cannot be negative.");
                    } else {
                        edges.add(new Edge(from, to, weight));
                        break;
                    }
                } catch (NumberFormatException e) {
                    System.out.println("Use the format: from to weight, e.g. 0 1 4");
                }
            }
        }
        printResult(nodeCount, edges);
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        System.out.println("=== Kruskal Minimum Spanning Tree ===");
        System.out.println("Connect every node at the lowest total cost,");
        System.out.println("without ever forming a cycle.");

        boolean running = true;
        while (running) {
            System.out.println("\n1. Run the demo network");
            System.out.println("2. Enter my own graph");
            System.out.println("3. Exit");
            int choice = readInt(scanner, "Choose (1-3): ", 1, 3);
            switch (choice) {
                case 1 -> runDemo();
                case 2 -> runCustom(scanner);
                case 3 -> running = false;
                default -> System.out.println("Unknown choice.");
            }
        }
        System.out.println("Goodbye!");
        scanner.close();
    }
}
