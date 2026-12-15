import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Scanner;

/**
 * Day 33: Topological Sort Task Scheduler
 *
 * Tasks often depend on other tasks: "deploy" cannot happen before "test",
 * and "test" cannot happen before "build". This program models those
 * dependencies as a directed graph and uses Kahn's algorithm (topological
 * sort) to print an order in which every task runs only after all the
 * tasks it depends on. If the dependencies form a cycle, no such order
 * exists and the program reports the tasks stuck in the cycle.
 */
public class TopologicalSortScheduler {

    /** Adjacency list: task -> tasks that directly depend on it. */
    private final Map<String, List<String>> dependents = new HashMap<>();
    /** How many unfinished prerequisites each task still has. */
    private final Map<String, Integer> indegree = new HashMap<>();

    /** Adds a task if it is not already present. Returns true if added. */
    public boolean addTask(String name) {
        if (dependents.containsKey(name)) {
            return false;
        }
        dependents.put(name, new ArrayList<>());
        indegree.put(name, 0);
        return true;
    }

    /**
     * Records that {@code task} depends on {@code prerequisite}, i.e. the
     * prerequisite must run first. Both tasks are created if needed.
     * Returns false if that dependency already exists.
     */
    public boolean addDependency(String prerequisite, String task) {
        addTask(prerequisite);
        addTask(task);
        if (dependents.get(prerequisite).contains(task)) {
            return false;
        }
        dependents.get(prerequisite).add(task);
        indegree.merge(task, 1, Integer::sum);
        return true;
    }

    public int taskCount() {
        return dependents.size();
    }

    public List<String> taskNames() {
        List<String> names = new ArrayList<>(dependents.keySet());
        Collections.sort(names);
        return names;
    }

    /**
     * Kahn's algorithm: repeatedly take a task with no remaining
     * prerequisites, append it to the order, and "complete" it by
     * reducing the indegree of everything that depends on it.
     * Alphabetical tie-breaking keeps the output deterministic.
     *
     * @return the schedule, or an empty list if a cycle makes one impossible
     */
    public List<String> schedule() {
        Map<String, Integer> remaining = new HashMap<>(indegree);
        Queue<String> ready = new ArrayDeque<>();
        List<String> sorted = taskNames();
        for (String name : sorted) {
            if (remaining.get(name) == 0) {
                ready.add(name);
            }
        }

        List<String> order = new ArrayList<>();
        while (!ready.isEmpty()) {
            String current = ready.poll();
            order.add(current);
            List<String> next = new ArrayList<>(dependents.get(current));
            Collections.sort(next);
            for (String dependent : next) {
                int updated = remaining.merge(dependent, -1, Integer::sum);
                if (updated == 0) {
                    ready.add(dependent);
                }
            }
        }
        return order.size() == dependents.size() ? order : List.of();
    }

    /** Tasks that can never run because they sit in (or behind) a cycle. */
    public List<String> cyclicTasks() {
        List<String> order = schedule();
        if (!order.isEmpty() || dependents.isEmpty()) {
            return List.of();
        }
        // Re-run Kahn's algorithm and collect whatever never became ready.
        Map<String, Integer> remaining = new HashMap<>(indegree);
        Queue<String> ready = new ArrayDeque<>();
        for (String name : taskNames()) {
            if (remaining.get(name) == 0) {
                ready.add(name);
            }
        }
        while (!ready.isEmpty()) {
            String current = ready.poll();
            for (String dependent : dependents.get(current)) {
                if (remaining.merge(dependent, -1, Integer::sum) == 0) {
                    ready.add(dependent);
                }
            }
        }
        List<String> stuck = new ArrayList<>();
        for (String name : taskNames()) {
            if (remaining.get(name) > 0) {
                stuck.add(name);
            }
        }
        return stuck;
    }

    private static String readNonEmpty(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine().trim();
            if (!line.isEmpty()) {
                return line;
            }
            System.out.println("Please enter a non-empty name.");
        }
    }

    public static void main(String[] args) {
        TopologicalSortScheduler scheduler = new TopologicalSortScheduler();
        Scanner scanner = new Scanner(System.in);

        System.out.println("=== Topological Sort Task Scheduler ===");

        boolean running = true;
        while (running) {
            System.out.println();
            System.out.println("1. Add a task");
            System.out.println("2. Add a dependency (A must run before B)");
            System.out.println("3. Show schedule");
            System.out.println("4. Show all tasks");
            System.out.println("5. Exit");
            System.out.print("Choose an option: ");

            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1" -> {
                    String name = readNonEmpty(scanner, "Task name: ");
                    System.out.println(scheduler.addTask(name)
                            ? "Added task: " + name
                            : "Task already exists: " + name);
                }
                case "2" -> {
                    String prerequisite = readNonEmpty(scanner, "Must run first: ");
                    String task = readNonEmpty(scanner, "Runs after it: ");
                    if (prerequisite.equals(task)) {
                        System.out.println("A task cannot depend on itself.");
                    } else {
                        System.out.println(scheduler.addDependency(prerequisite, task)
                                ? "Dependency added: " + prerequisite + " -> " + task
                                : "That dependency already exists.");
                    }
                }
                case "3" -> {
                    if (scheduler.taskCount() == 0) {
                        System.out.println("No tasks yet. Add a task first.");
                    } else {
                        List<String> order = scheduler.schedule();
                        if (order.isEmpty()) {
                            System.out.println("No valid schedule: dependencies contain a cycle.");
                            System.out.println("Stuck tasks: "
                                    + String.join(", ", scheduler.cyclicTasks()));
                        } else {
                            System.out.println("Schedule (run in this order):");
                            for (int i = 0; i < order.size(); i++) {
                                System.out.println((i + 1) + ". " + order.get(i));
                            }
                        }
                    }
                }
                case "4" -> {
                    if (scheduler.taskCount() == 0) {
                        System.out.println("No tasks yet.");
                    } else {
                        System.out.println("Tasks: "
                                + String.join(", ", scheduler.taskNames()));
                    }
                }
                case "5" -> {
                    running = false;
                    System.out.println("Goodbye!");
                }
                default -> System.out.println("Invalid option. Enter a number from 1 to 5.");
            }
        }
        scanner.close();
    }
}
