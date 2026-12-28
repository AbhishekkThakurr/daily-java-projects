/**
 * Day 46: Fenwick Tree (Binary Indexed Tree)
 *
 * A Fenwick tree stores an array so that both point updates and
 * prefix-sum queries take O(log n) time, using only one extra array.
 * The trick is the lowest set bit of an index: i & -i tells how many
 * original elements the tree cell at i is responsible for.
 *
 * Indices in the public API are 0-based, like a normal Java array;
 * internally the tree is 1-based, which is what makes the bit
 * arithmetic work.
 */
public class FenwickTree {

    private final long[] tree; // 1-based; tree[0] is unused
    private final int size;

    /** Builds a tree over the given values in O(n) time. */
    public FenwickTree(long[] values) {
        if (values == null || values.length == 0) {
            throw new IllegalArgumentException("values must not be empty");
        }
        this.size = values.length;
        this.tree = new long[size + 1];
        for (int i = 0; i < size; i++) {
            tree[i + 1] = values[i];
        }
        // Each cell pushes its total into the next responsible cell.
        for (int i = 1; i <= size; i++) {
            int parent = i + (i & -i);
            if (parent <= size) {
                tree[parent] += tree[i];
            }
        }
    }

    /** Adds delta to the element at index (0-based). O(log n). */
    public void add(int index, long delta) {
        checkIndex(index);
        for (int i = index + 1; i <= size; i += i & -i) {
            tree[i] += delta;
        }
    }

    /** Sum of elements [0..index] inclusive. O(log n). */
    public long prefixSum(int index) {
        checkIndex(index);
        long sum = 0;
        for (int i = index + 1; i > 0; i -= i & -i) {
            sum += tree[i];
        }
        return sum;
    }

    /** Sum of elements [from..to] inclusive. O(log n). */
    public long rangeSum(int from, int to) {
        checkIndex(from);
        checkIndex(to);
        if (from > to) {
            throw new IllegalArgumentException("from must be <= to");
        }
        return prefixSum(to) - (from == 0 ? 0 : prefixSum(from - 1));
    }

    /** Current value of a single element. O(log n). */
    public long pointValue(int index) {
        return rangeSum(index, index);
    }

    /**
     * Smallest index whose prefix sum is at least target.
     * Assumes all values are non-negative and 1 <= target <= total sum.
     * Binary lifting on the tree: O(log n).
     */
    public int findByPrefixSum(long target) {
        long total = prefixSum(size - 1);
        if (target < 1 || target > total) {
            throw new IllegalArgumentException(
                    "target must be between 1 and total sum " + total);
        }
        int index = 0; // 1-based position, always stays below the answer
        int step = Integer.highestOneBit(size);
        for (; step > 0; step >>= 1) {
            int next = index + step;
            if (next <= size && tree[next] < target) {
                target -= tree[next];
                index = next;
            }
        }
        return index; // 1-based answer is index + 1, so 0-based is index
    }

    public int size() {
        return size;
    }

    private void checkIndex(int index) {
        if (index < 0 || index >= size) {
            throw new IndexOutOfBoundsException(
                    "index " + index + " out of range for size " + size);
        }
    }

    public static void main(String[] args) {
        long[] dailySales = {12, 7, 19, 4, 15, 9, 21, 6};
        FenwickTree sales = new FenwickTree(dailySales);

        System.out.println("Daily sales: [12, 7, 19, 4, 15, 9, 21, 6]");
        System.out.println("Total (days 0-7): " + sales.rangeSum(0, 7));
        System.out.println("Prefix sum up to day 3: " + sales.prefixSum(3));
        System.out.println("Range sum days 2-5: " + sales.rangeSum(2, 5));
        System.out.println("Day 4 value: " + sales.pointValue(4));

        System.out.println();
        System.out.println("Adding 10 to day 3 (a late order arrives)...");
        sales.add(3, 10);
        System.out.println("Day 3 value now: " + sales.pointValue(3));
        System.out.println("Prefix sum up to day 3 now: " + sales.prefixSum(3));
        System.out.println("Total now: " + sales.rangeSum(0, 7));

        System.out.println();
        System.out.println("First day where cumulative sales reach 50: day "
                + sales.findByPrefixSum(50));
        System.out.println("First day where cumulative sales reach 100: day "
                + sales.findByPrefixSum(100));

        // Cross-check against a plain loop so the demo verifies itself.
        long[] updated = {12, 7, 19, 14, 15, 9, 21, 6};
        long brute = 0;
        for (long value : updated) {
            brute += value;
        }
        System.out.println();
        System.out.println("Brute-force total check: " + brute
                + " (matches tree: " + (brute == sales.rangeSum(0, 7)) + ")");
    }
}
