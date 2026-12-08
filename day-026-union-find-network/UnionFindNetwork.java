import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

/**
 * Day 26: Union-Find Network
 *
 * Models connections between people and answers questions such as
 * "are these two people in the same group?" using the Disjoint Set
 * Union (Union-Find) data structure with path compression and
 * union by rank.
 */
public class UnionFindNetwork {

    /** Maps a person's name to a numeric id used by the parent/rank lists. */
    private final Map<String, Integer> ids = new HashMap<>();
    private final List<String> names = new ArrayList<>();
    private final List<Integer> parent = new ArrayList<>();
    private final List<Integer> rank = new ArrayList<>();

    /** Returns the id for a name, creating a new single-person set if needed. */
    private int idFor(String name) {
        Integer existing = ids.get(name);
        if (existing != null) {
            return existing;
        }
        int id = names.size();
        ids.put(name, id);
        names.add(name);
        parent.add(id); // every new person starts as their own root
        rank.add(0);
        return id;
    }

    /**
     * Finds the root of a set, compressing the path so future
     * lookups for nodes on this path are almost constant time.
     */
    private int find(int x) {
        if (parent.get(x) != x) {
            parent.set(x, find(parent.get(x)));
        }
        return parent.get(x);
    }

    /** Connects two people. Returns true if two separate groups were merged. */
    public boolean connect(String first, String second) {
        int rootFirst = find(idFor(first));
        int rootSecond = find(idFor(second));
        if (rootFirst == rootSecond) {
            return false; // already in the same group
        }
        // Union by rank: attach the shorter tree under the taller one.
        if (rank.get(rootFirst) < rank.get(rootSecond)) {
            parent.set(rootFirst, rootSecond);
        } else if (rank.get(rootFirst) > rank.get(rootSecond)) {
            parent.set(rootSecond, rootFirst);
        } else {
            parent.set(rootSecond, rootFirst);
            rank.set(rootFirst, rank.get(rootFirst) + 1);
        }
        return true;
    }

    /** True when both people belong to the same group. */
    public boolean areConnected(String first, String second) {
        return find(idFor(first)) == find(idFor(second));
    }

    /** Groups every known person by the root of their set. */
    public Map<Integer, List<String>> groups() {
        Map<Integer, List<String>> result = new LinkedHashMap<>();
        for (String name : names) {
            int root = find(ids.get(name));
            result.computeIfAbsent(root, key -> new ArrayList<>()).add(name);
        }
        return result;
    }

    public static void main(String[] args) {
        UnionFindNetwork network = new UnionFindNetwork();
        Scanner scanner = new Scanner(System.in);

        System.out.println("=== Union-Find Network ===");
        boolean running = true;
        while (running) {
            System.out.println();
            System.out.println("1. Connect two people");
            System.out.println("2. Check if two people are connected");
            System.out.println("3. Show all groups");
            System.out.println("4. Exit");
            System.out.print("Enter your choice: ");

            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1" -> {
                    System.out.print("First name: ");
                    String first = scanner.nextLine().trim();
                    System.out.print("Second name: ");
                    String second = scanner.nextLine().trim();
                    if (first.isEmpty() || second.isEmpty()) {
                        System.out.println("Names cannot be empty.");
                    } else if (network.connect(first, second)) {
                        System.out.println(first + " and " + second + " are now connected.");
                    } else {
                        System.out.println(first + " and " + second
                                + " are already in the same group.");
                    }
                }
                case "2" -> {
                    System.out.print("First name: ");
                    String first = scanner.nextLine().trim();
                    System.out.print("Second name: ");
                    String second = scanner.nextLine().trim();
                    if (first.isEmpty() || second.isEmpty()) {
                        System.out.println("Names cannot be empty.");
                    } else if (network.areConnected(first, second)) {
                        System.out.println("Yes, " + first + " and " + second
                                + " are in the same group.");
                    } else {
                        System.out.println("No, " + first + " and " + second
                                + " are in different groups.");
                    }
                }
                case "3" -> {
                    Map<Integer, List<String>> groups = network.groups();
                    if (groups.isEmpty()) {
                        System.out.println("No people added yet.");
                    } else {
                        System.out.println("Groups (" + groups.size() + "):");
                        int number = 1;
                        for (List<String> group : groups.values()) {
                            System.out.println("  " + number++ + ". "
                                    + String.join(", ", group));
                        }
                    }
                }
                case "4" -> {
                    running = false;
                    System.out.println("Goodbye!");
                }
                default -> System.out.println("Invalid choice. Please enter 1-4.");
            }
        }
        scanner.close();
    }
}
