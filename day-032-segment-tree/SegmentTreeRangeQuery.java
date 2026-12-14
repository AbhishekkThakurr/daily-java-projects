import java.util.Arrays;
import java.util.Scanner;

/**
 * Day 32: Segment Tree Range Query
 *
 * A segment tree answers range-sum questions over an array in O(log n)
 * time and supports point updates in O(log n) time, instead of scanning
 * the whole range on every query.
 *
 * The tree is stored in a flat array: node i keeps the sum of its segment,
 * its children live at 2*i + 1 and 2*i + 2.
 */
public class SegmentTreeRangeQuery {

    private final int[] values;
    private final long[] tree;

    public SegmentTreeRangeQuery(int[] values) {
        if (values == null || values.length == 0) {
            throw new IllegalArgumentException("Array must not be empty.");
        }
        this.values = Arrays.copyOf(values, values.length);
        this.tree = new long[4 * values.length];
        build(0, 0, values.length - 1);
    }

    private void build(int node, int start, int end) {
        if (start == end) {
            tree[node] = values[start];
            return;
        }
        int mid = (start + end) / 2;
        build(2 * node + 1, start, mid);
        build(2 * node + 2, mid + 1, end);
        tree[node] = tree[2 * node + 1] + tree[2 * node + 2];
    }

    /** Sum of values[left..right], both indexes inclusive. */
    public long rangeSum(int left, int right) {
        checkRange(left, right);
        return query(0, 0, values.length - 1, left, right);
    }

    private long query(int node, int start, int end, int left, int right) {
        if (right < start || end < left) {
            return 0; // segment fully outside the query range
        }
        if (left <= start && end <= right) {
            return tree[node]; // segment fully inside: use the stored sum
        }
        int mid = (start + end) / 2;
        return query(2 * node + 1, start, mid, left, right)
                + query(2 * node + 2, mid + 1, end, left, right);
    }

    /** Sets values[index] to newValue and refreshes the sums above it. */
    public void update(int index, int newValue) {
        if (index < 0 || index >= values.length) {
            throw new IllegalArgumentException(
                    "Index " + index + " is outside 0.." + (values.length - 1) + ".");
        }
        values[index] = newValue;
        update(0, 0, values.length - 1, index, newValue);
    }

    private void update(int node, int start, int end, int index, int newValue) {
        if (start == end) {
            tree[node] = newValue;
            return;
        }
        int mid = (start + end) / 2;
        if (index <= mid) {
            update(2 * node + 1, start, mid, index, newValue);
        } else {
            update(2 * node + 2, mid + 1, end, index, newValue);
        }
        tree[node] = tree[2 * node + 1] + tree[2 * node + 2];
    }

    public int size() {
        return values.length;
    }

    public int[] values() {
        return Arrays.copyOf(values, values.length);
    }

    private void checkRange(int left, int right) {
        if (left < 0 || right >= values.length || left > right) {
            throw new IllegalArgumentException(
                    "Range " + left + ".." + right + " is invalid for size " + values.length + ".");
        }
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        System.out.println("=== Segment Tree Range Query ===");
        System.out.print("How many numbers? ");
        int n = readInt(scanner);
        if (n <= 0) {
            System.out.println("Size must be positive. Exiting.");
            return;
        }

        int[] values = new int[n];
        System.out.println("Enter " + n + " numbers (space separated):");
        for (int i = 0; i < n; i++) {
            values[i] = readInt(scanner);
        }

        SegmentTreeRangeQuery segmentTree = new SegmentTreeRangeQuery(values);
        System.out.println("Array: " + Arrays.toString(segmentTree.values()));

        boolean running = true;
        while (running) {
            System.out.println();
            System.out.println("1. Range sum query");
            System.out.println("2. Update a value");
            System.out.println("3. Show array");
            System.out.println("4. Exit");
            System.out.print("Choose an option: ");
            int choice = readInt(scanner);

            try {
                switch (choice) {
                    case 1 -> {
                        System.out.print("Left index (0-based): ");
                        int left = readInt(scanner);
                        System.out.print("Right index (inclusive): ");
                        int right = readInt(scanner);
                        System.out.println("Sum of [" + left + ".." + right + "] = "
                                + segmentTree.rangeSum(left, right));
                    }
                    case 2 -> {
                        System.out.print("Index to update: ");
                        int index = readInt(scanner);
                        System.out.print("New value: ");
                        int newValue = readInt(scanner);
                        segmentTree.update(index, newValue);
                        System.out.println("Updated. Array: "
                                + Arrays.toString(segmentTree.values()));
                    }
                    case 3 -> System.out.println("Array: "
                            + Arrays.toString(segmentTree.values()));
                    case 4 -> running = false;
                    default -> System.out.println("Invalid option. Choose 1-4.");
                }
            } catch (IllegalArgumentException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
        System.out.println("Goodbye!");
        scanner.close();
    }

    private static int readInt(Scanner scanner) {
        while (!scanner.hasNextInt()) {
            System.out.print("Please enter a whole number: ");
            scanner.next();
        }
        return scanner.nextInt();
    }
}
