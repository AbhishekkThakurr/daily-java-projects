import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Scanner;
import java.util.Set;

/**
 * Day 23: Graph BFS/DFS Route Finder
 *
 * Builds a small city road map as an undirected graph and answers:
 *  - shortest route (fewest hops) between two cities using BFS
 *  - all cities reachable from a start city using DFS
 *
 * Concepts: HashMap adjacency list, HashSet, Queue (ArrayDeque),
 * recursion, BFS level order, DFS traversal, path reconstruction.
 */
public class GraphRouteFinder {

    private final Map<String, List<String>> adjacency = new HashMap<>();

    public void addCity(String city) {
        adjacency.putIfAbsent(city, new ArrayList<>());
    }

    public boolean hasCity(String city) {
        return adjacency.containsKey(city);
    }

    public void addRoad(String a, String b) {
        addCity(a);
        addCity(b);
        if (!adjacency.get(a).contains(b)) {
            adjacency.get(a).add(b);
        }
        if (!adjacency.get(b).contains(a)) {
            adjacency.get(b).add(a);
        }
    }

    /** BFS shortest path (minimum hops). Returns empty list if unreachable. */
    public List<String> shortestPath(String start, String goal) {
        if (!hasCity(start) || !hasCity(goal)) {
            return Collections.emptyList();
        }
        if (start.equals(goal)) {
            return List.of(start);
        }
        Queue<String> queue = new ArrayDeque<>();
        Set<String> visited = new HashSet<>();
        Map<String, String> parent = new HashMap<>();
        queue.add(start);
        visited.add(start);
        parent.put(start, null);

        while (!queue.isEmpty()) {
            String current = queue.poll();
            if (current.equals(goal)) {
                break;
            }
            for (String neighbour : adjacency.getOrDefault(current, List.of())) {
                if (!visited.contains(neighbour)) {
                    visited.add(neighbour);
                    parent.put(neighbour, current);
                    queue.add(neighbour);
                }
            }
        }
        if (!visited.contains(goal)) {
            return Collections.emptyList();
        }
        List<String> path = new ArrayList<>();
        String node = goal;
        while (node != null) {
            path.add(node);
            node = parent.get(node);
        }
        Collections.reverse(path);
        return path;
    }

    /** DFS reachable cities in visit order. */
    public List<String> reachableFrom(String start) {
        List<String> order = new ArrayList<>();
        if (!hasCity(start)) {
            return order;
        }
        Set<String> visited = new HashSet<>();
        dfs(start, visited, order);
        return order;
    }

    private void dfs(String node, Set<String> visited, List<String> order) {
        visited.add(node);
        order.add(node);
        for (String neighbour : adjacency.getOrDefault(node, List.of())) {
            if (!visited.contains(neighbour)) {
                dfs(neighbour, visited, order);
            }
        }
    }

    public void printMap() {
        if (adjacency.isEmpty()) {
            System.out.println("Map is empty. Add cities and roads first.");
            return;
        }
        List<String> cities = new ArrayList<>(adjacency.keySet());
        Collections.sort(cities);
        for (String city : cities) {
            List<String> neighbours = new ArrayList<>(adjacency.get(city));
            Collections.sort(neighbours);
            System.out.println(city + " -> " + neighbours);
        }
    }

    private static String readNonEmpty(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine().trim();
            if (!line.isEmpty()) {
                return line;
            }
            System.out.println("Input cannot be empty. Please try again.");
        }
    }

    public static void main(String[] args) {
        GraphRouteFinder finder = new GraphRouteFinder();
        // Seed a small sample map so the program is useful immediately.
        finder.addRoad("Delhi", "Jaipur");
        finder.addRoad("Delhi", "Lucknow");
        finder.addRoad("Jaipur", "Agra");
        finder.addRoad("Agra", "Lucknow");
        finder.addRoad("Lucknow", "Patna");
        finder.addRoad("Jaipur", "Udaipur");
        finder.addRoad("Udaipur", "Ahmedabad");
        finder.addRoad("Ahmedabad", "Mumbai");

        Scanner scanner = new Scanner(System.in);
        System.out.println("=== Graph Route Finder (BFS / DFS) ===");
        System.out.println("Sample map loaded with 8 cities.");

        boolean running = true;
        while (running) {
            System.out.println();
            System.out.println("1. Add city");
            System.out.println("2. Add road between two cities");
            System.out.println("3. Show map");
            System.out.println("4. Shortest route (BFS)");
            System.out.println("5. Reachable cities (DFS)");
            System.out.println("6. Exit");
            System.out.print("Choose an option: ");

            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1" -> {
                    String city = readNonEmpty(scanner, "City name: ");
                    if (finder.hasCity(city)) {
                        System.out.println(city + " is already on the map.");
                    } else {
                        finder.addCity(city);
                        System.out.println("Added city: " + city);
                    }
                }
                case "2" -> {
                    String a = readNonEmpty(scanner, "First city: ");
                    String b = readNonEmpty(scanner, "Second city: ");
                    if (a.equals(b)) {
                        System.out.println("A road needs two different cities.");
                    } else {
                        finder.addRoad(a, b);
                        System.out.println("Road added: " + a + " <-> " + b);
                    }
                }
                case "3" -> finder.printMap();
                case "4" -> {
                    String start = readNonEmpty(scanner, "Start city: ");
                    String goal = readNonEmpty(scanner, "Destination city: ");
                    List<String> path = finder.shortestPath(start, goal);
                    if (path.isEmpty()) {
                        System.out.println("No route found from " + start + " to " + goal + ".");
                    } else {
                        System.out.println("Shortest route (" + (path.size() - 1) + " hops): "
                                + String.join(" -> ", path));
                    }
                }
                case "5" -> {
                    String start = readNonEmpty(scanner, "Start city: ");
                    List<String> reachable = finder.reachableFrom(start);
                    if (reachable.isEmpty()) {
                        System.out.println("City not found: " + start);
                    } else {
                        System.out.println("Reachable from " + start + " (" + reachable.size()
                                + " cities): " + String.join(", ", reachable));
                    }
                }
                case "6" -> {
                    System.out.println("Goodbye!");
                    running = false;
                }
                default -> System.out.println("Invalid option. Please choose 1-6.");
            }
        }
        scanner.close();
    }
}
