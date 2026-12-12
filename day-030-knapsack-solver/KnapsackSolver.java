import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Scanner;

/**
 * Day 30: 0/1 Knapsack Solver
 *
 * You have a bag with a fixed weight capacity and a list of items, each
 * with a weight and a value. Every item can be taken at most once
 * (that is the "0/1" part). The goal is to pick the combination of items
 * that gives the maximum total value without exceeding the capacity.
 *
 * This program solves it with dynamic programming: it builds a table
 * dp[i][w] = best value using some of the first i items with capacity w,
 * then walks the table backwards to recover which items were chosen.
 */
public class KnapsackSolver {

    /** One item that can go into the bag. */
    static class Item {
        final String name;
        final int weight;
        final int value;

        Item(String name, int weight, int value) {
            this.name = name;
            this.weight = weight;
            this.value = value;
        }

        @Override
        public String toString() {
            return name + " (weight " + weight + ", value " + value + ")";
        }
    }

    /** The result of solving: the chosen items plus their totals. */
    static class Solution {
        final List<Item> chosen;
        final int totalWeight;
        final int totalValue;

        Solution(List<Item> chosen, int totalWeight, int totalValue) {
            this.chosen = chosen;
            this.totalWeight = totalWeight;
            this.totalValue = totalValue;
        }
    }

    /**
     * Solves the 0/1 knapsack problem with a DP table.
     *
     * dp[i][w] holds the best value achievable using only the first i
     * items and a bag capacity of w. For each item we either skip it
     * (dp[i - 1][w]) or take it, if it fits
     * (value + dp[i - 1][w - weight]), and keep whichever is better.
     *
     * Time:  O(n * capacity)
     * Space: O(n * capacity)
     */
    static Solution solve(List<Item> items, int capacity) {
        int n = items.size();
        int[][] dp = new int[n + 1][capacity + 1];

        for (int i = 1; i <= n; i++) {
            Item item = items.get(i - 1);
            for (int w = 0; w <= capacity; w++) {
                int skip = dp[i - 1][w];
                int take = (item.weight <= w)
                        ? item.value + dp[i - 1][w - item.weight]
                        : Integer.MIN_VALUE;
                dp[i][w] = Math.max(skip, take);
            }
        }

        // Walk the table backwards to find which items were taken.
        // If dp[i][w] differs from dp[i - 1][w], item i must be in the bag.
        List<Item> chosen = new ArrayList<>();
        int w = capacity;
        for (int i = n; i >= 1; i--) {
            if (dp[i][w] != dp[i - 1][w]) {
                Item item = items.get(i - 1);
                chosen.add(item);
                w -= item.weight;
            }
        }
        Collections.reverse(chosen);

        int totalWeight = 0;
        int totalValue = 0;
        for (Item item : chosen) {
            totalWeight += item.weight;
            totalValue += item.value;
        }
        return new Solution(chosen, totalWeight, totalValue);
    }

    /** Reads a positive whole number, re-asking until the input is valid. */
    private static int readPositiveInt(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine().trim();
            try {
                int value = Integer.parseInt(line);
                if (value > 0) {
                    return value;
                }
                System.out.println("Please enter a number greater than 0.");
            } catch (NumberFormatException e) {
                System.out.println("That is not a whole number. Try again.");
            }
        }
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        System.out.println("=== 0/1 Knapsack Solver ===");
        System.out.println("Pick the most valuable set of items that fits in your bag.");
        System.out.println();

        int capacity = readPositiveInt(scanner, "Bag capacity (max total weight): ");
        int count = readPositiveInt(scanner, "How many items are there? ");

        List<Item> items = new ArrayList<>();
        for (int i = 1; i <= count; i++) {
            System.out.println();
            System.out.println("Item " + i + ":");
            System.out.print("  Name: ");
            String name = scanner.nextLine().trim();
            if (name.isEmpty()) {
                name = "Item " + i;
            }
            int weight = readPositiveInt(scanner, "  Weight: ");
            int value = readPositiveInt(scanner, "  Value: ");
            items.add(new Item(name, weight, value));
        }

        Solution solution = solve(items, capacity);

        System.out.println();
        System.out.println("=== Best combination ===");
        if (solution.chosen.isEmpty()) {
            System.out.println("No item fits in a bag of capacity " + capacity + ".");
        } else {
            for (Item item : solution.chosen) {
                System.out.println("  - " + item);
            }
            System.out.println("Total weight: " + solution.totalWeight + " / " + capacity);
            System.out.println("Total value:  " + solution.totalValue);
        }

        scanner.close();
    }
}
