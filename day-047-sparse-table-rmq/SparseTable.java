import java.util.Arrays;

/**
 * Day 47: Sparse Table for Range Minimum / Maximum Queries.
 *
 * A sparse table answers "smallest (or largest) value in any range" in O(1)
 * time after an O(n log n) build, as long as the array never changes.
 * It works for idempotent operations (min, max, gcd) because two overlapping
 * blocks can cover a range without double-counting harming the answer —
 * unlike sums, where a Fenwick tree (Day 46) or segment tree (Day 32) is
 * the right tool.
 */
public class SparseTable {

    private final int n;
    private final int levels;
    private final int[][] minTable; // minTable[k][i] = min of values[i .. i + 2^k - 1]
    private final int[][] maxTable; // maxTable[k][i] = max of values[i .. i + 2^k - 1]
    private final int[] log2;       // log2[x] = floor(log2(x))

    public SparseTable(int[] values) {
        if (values == null || values.length == 0) {
            throw new IllegalArgumentException("values must not be null or empty");
        }
        this.n = values.length;
        this.levels = 32 - Integer.numberOfLeadingZeros(n); // floor(log2(n)) + 1
        this.minTable = new int[levels][n];
        this.maxTable = new int[levels][n];
        this.log2 = new int[n + 1];

        for (int i = 2; i <= n; i++) {
            log2[i] = log2[i / 2] + 1;
        }
        System.arraycopy(values, 0, minTable[0], 0, n);
        System.arraycopy(values, 0, maxTable[0], 0, n);

        for (int k = 1; k < levels; k++) {
            int block = 1 << k;
            int half = block >> 1;
            for (int i = 0; i + block - 1 < n; i++) {
                minTable[k][i] = Math.min(minTable[k - 1][i], minTable[k - 1][i + half]);
                maxTable[k][i] = Math.max(maxTable[k - 1][i], maxTable[k - 1][i + half]);
            }
        }
    }

    private void checkRange(int from, int to) {
        if (from < 0 || to >= n || from > to) {
            throw new IndexOutOfBoundsException(
                    "invalid range [" + from + ", " + to + "] for length " + n);
        }
    }

    /** Minimum on the inclusive range [from, to] in O(1). */
    public int rangeMin(int from, int to) {
        checkRange(from, to);
        int k = log2[to - from + 1];
        int block = 1 << k;
        // Two overlapping blocks of length 2^k cover the whole range.
        return Math.min(minTable[k][from], minTable[k][to - block + 1]);
    }

    /** Maximum on the inclusive range [from, to] in O(1). */
    public int rangeMax(int from, int to) {
        checkRange(from, to);
        int k = log2[to - from + 1];
        int block = 1 << k;
        return Math.max(maxTable[k][from], maxTable[k][to - block + 1]);
    }

    public int size() {
        return n;
    }

    public static void main(String[] args) {
        int[] temperatures = {18, 21, 15, 24, 19, 12, 22, 20, 16, 25};
        SparseTable table = new SparseTable(temperatures);

        System.out.println("Daily temperatures: " + Arrays.toString(temperatures));
        System.out.println("Coldest overall (days 0-9): " + table.rangeMin(0, 9));
        System.out.println("Warmest overall (days 0-9): " + table.rangeMax(0, 9));
        System.out.println("Coldest on days 2-5: " + table.rangeMin(2, 5));
        System.out.println("Warmest on days 2-5: " + table.rangeMax(2, 5));
        System.out.println("Coldest on days 4-8: " + table.rangeMin(4, 8));
        System.out.println("Warmest on days 4-8: " + table.rangeMax(4, 8));
        System.out.println("Single day 3 min/max: " + table.rangeMin(3, 3)
                + " / " + table.rangeMax(3, 3));

        // Cross-check every possible range against a brute-force scan.
        boolean allMatch = true;
        for (int from = 0; from < temperatures.length; from++) {
            int bruteMin = Integer.MAX_VALUE;
            int bruteMax = Integer.MIN_VALUE;
            for (int to = from; to < temperatures.length; to++) {
                bruteMin = Math.min(bruteMin, temperatures[to]);
                bruteMax = Math.max(bruteMax, temperatures[to]);
                if (table.rangeMin(from, to) != bruteMin
                        || table.rangeMax(from, to) != bruteMax) {
                    allMatch = false;
                }
            }
        }
        System.out.println();
        System.out.println("Brute-force check over all ranges: " + allMatch);
    }
}
