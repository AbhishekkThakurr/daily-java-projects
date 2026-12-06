import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Scanner;
import java.util.Set;

/**
 * Day 24: Dijkstra Shortest Path Finder
 *
 * Builds a weighted city road map (distances in km) as an undirected
 * graph and finds the cheapest route between two cities with
 * Dijkstra's algorithm — the algorithm behind Google Maps routing,
 * network packet routing, and flight-connection searches.
 *
 * Concepts: weighted graph adjacency list, Dijkstra's algorithm,
 * PriorityQueue (min-heap), HashMap distances, path reconstruction,
 * Comparator, input validation.
 */
public class DijkstraPathFinder {

    /** One road from a city to a neighbour, with its distance in km. */
    private record Edge(String to, int distanceKm) {
    }

    /** Queue entry: a city plus the best distance known so far. */
    private record NodeDist(String city, int distance) {
    }

    private final Map<String, List<Edge>> adjacency = new HashMap<>();

    public void addCity(String city) {
        adjacency.putIfAbsent(city, new ArrayList<>());
    }

    public boolean hasCity(String city) {
        return adjacency.containsKey(city);
    }

    /** Adds (or updates) a two-way road with a positive distance. */
    public void addRoad(String a, String b, int distanceKm) {
        addCity(a);
        addCity(b);
        putEdge(a, b, distanceKm);
        putEdge(b, a, distanceKm);
    }

    private void putEdge(String from, String to, int distanceKm) {
        List<Edge> edges = adjacency.get(from);
        edges.removeIf(e -> e.to().equals(to));
        edges.add(new Edge(to, distanceKm));
    }

    /** Result of a Dijkstra run: distances + parent links for path rebuilding. */
    private record DijkstraResult(Map<String, Integer> dist, Map<String, String> parent) {
    }

    private DijkstraResult runDijkstra(String start) {
        Map<String, Integer> dist = new HashMap<>();
        Map<String, String> parent = new HashMap<>();
        Set<String> settled = new HashSet<>();
        for (String city : adjacency.keySet()) {
            dist.put(city, Integer.MAX_VALUE);
        }
        dist.put(start, 0);
        parent.put(start, null);

        PriorityQueue<NodeDist> pq =
                new PriorityQueue<>(Comparator.comparingInt(NodeDist::distance));
        pq.add(new NodeDist(start, 0));

        while (!pq.isEmpty()) {
            NodeDist current = pq.poll();
            if (settled.contains(current.city())) {
                continue;
            }
            // Skip stale queue entries left over from an older, worse distance.
            if (current.distance() > dist.getOrDefault(current.city(), Integer.MAX_VALUE)) {
                continue;
            }
            settled.add(current.city());
            for (Edge edge : adjacency.getOrDefault(current.city(), List.of())) {
                int newDist = current.distance() + edge.distanceKm();
                if (newDist < dist.getOrDefault(edge.to(), Integer.MAX_VALUE)) {
                    dist.put(edge.to(), newDist);
                    parent.put(edge.to(), current.city());
                    pq.add(new NodeDist(edge.to(), newDist));
                }
            }
        }
        return new DijkstraResult(dist, parent);
    }

    /** Shortest route by total km. Empty list when unreachable. */
    public List<String> shortestPath(String start, String goal) {
        if (!hasCity(start) || !hasCity(goal)) {
            return Collections.emptyList();
        }
        if (start.equals(goal)) {
            return List.of(start);
        }
        DijkstraResult result = runDijkstra(start);
        if (result.dist().getOrDefault(goal, Integer.MAX_VALUE) == Integer.MAX_VALUE) {
            return Collections.emptyList();
        }
        List<String> path = new ArrayList<>();
        String node = goal;
        while (node != null) {
            path.add(node);
            node = result.parent().get(node);
        }
        Collections.reverse(path);
        return path;
    }

    /** Total km of the shortest route, or -1 when unreachable. */
    public int shortestDistance(String start, String goal) {
        if (!hasCity(start) || !hasCity(goal)) {
            return -1;
        }
        int d = runDijkstra(start).dist().getOrDefault(goal, Integer.MAX_VALUE);
        return d == Integer.MAX_VALUE ? -1 : d;
    }

    /** Distances from start to every city, sorted nearest first. */
    public List<Map.Entry<String, Integer>> allDistances(String start) {
        if (!hasCity(start)) {
            return Collections.emptyList();
        }
        Map<String, Integer> dist = runDijkstra(start).dist();
        List<Map.Entry<String, Integer>> entries = new ArrayList<>(dist.entrySet());
        entries.sort(Comparator.comparingInt(Map.Entry::getValue));
        return entries;
    }

    public void printMap() {
        if (adjacency.isEmpty()) {
            System.out.println("Map is empty. Add cities and roads first.");
            return;
        }
        List<String> cities = new ArrayList<>(adjacency.keySet());
        Collections.sort(cities);
        for (String city : cities) {
            List<Edge> edges = new ArrayList<>(adjacency.get(city));
            edges.sort(Comparator.comparing(Edge::to));
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < edges.size(); i++) {
                if (i > 0) {
                    sb.append(", ");
                }
                sb.append(edges.get(i).to()).append(" (").append(edges.get(i).distanceKm()).append(" km)");
            }
            System.out.println(city + " -> " + sb);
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

    private static int readPositiveInt(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine().trim();
            try {
                int value = Integer.parseInt(line);
                if (value > 0) {
                    return value;
                }
                System.out.println("Distance must be a positive number of km.");
            } catch (NumberFormatException e) {
                System.out.println("Please enter a whole number of km (for example 280).");
            }
        }
    }

    public static void main(String[] args) {
        DijkstraPathFinder finder = new DijkstraPathFinder();
        // Seed a small weighted map so the program is useful immediately.
        finder.addRoad("Delhi", "Jaipur", 280);
        finder.addRoad("Delhi", "Agra", 230);
        finder.addRoad("Agra", "Jaipur", 240);
        finder.addRoad("Jaipur", "Udaipur", 400);
        finder.addRoad("Agra", "Lucknow", 335);
        finder.addRoad("Delhi", "Lucknow", 555);
        finder.addRoad("Lucknow", "Patna", 530);
        finder.addRoad("Udaipur", "Ahmedabad", 260);
        finder.addRoad("Ahmedabad", "Mumbai", 530);
        finder.addRoad("Jaipur", "Ahmedabad", 660);

        Scanner scanner = new Scanner(System.in);
        System.out.println("=== Dijkstra Shortest Path Finder ===");
        System.out.println("Sample weighted map loaded with 8 cities.");

        boolean running = true;
        while (running) {
            System.out.println();
            System.out.println("1. Add city");
            System.out.println("2. Add road between two cities (with distance)");
            System.out.println("3. Show map");
            System.out.println("4. Shortest route by distance (Dijkstra)");
            System.out.println("5. Distances to all cities from a start city");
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
                        int km = readPositiveInt(scanner, "Distance in km: ");
                        finder.addRoad(a, b, km);
                        System.out.println("Road added: " + a + " <-> " + b + " (" + km + " km)");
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
                        int total = finder.shortestDistance(start, goal);
                        System.out.println("Shortest route (" + total + " km): "
                                + String.join(" -> ", path));
                    }
                }
                case "5" -> {
                    String start = readNonEmpty(scanner, "Start city: ");
                    List<Map.Entry<String, Integer>> all = finder.allDistances(start);
                    if (all.isEmpty()) {
                        System.out.println("City not found: " + start);
                    } else {
                        System.out.println("Distances from " + start + ":");
                        for (Map.Entry<String, Integer> e : all) {
                            String value = e.getValue() == Integer.MAX_VALUE
                                    ? "unreachable"
                                    : e.getValue() + " km";
                            System.out.println("  " + e.getKey() + ": " + value);
                        }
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
