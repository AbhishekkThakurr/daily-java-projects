import java.util.BitSet;
import java.util.Scanner;

/**
 * A Bloom filter used as a fast "is this username maybe taken?" checker.
 *
 * A Bloom filter is a space-efficient probabilistic set. It can answer:
 *   - "definitely not present"  (always correct), or
 *   - "possibly present"        (usually correct, but may be a false positive).
 * It never produces a false negative: anything added is always reported
 * as possibly present.
 *
 * The filter sizes itself from the expected number of items and the
 * desired false-positive rate, then uses double hashing to derive k
 * bit positions from just two hash values.
 */
public class BloomFilter {

    private final BitSet bits;
    private final int bitCount;      // m: number of bits in the filter
    private final int hashCount;     // k: number of hash positions per item
    private int itemCount;           // items added so far

    /**
     * @param expectedItems       how many items the filter is sized for (n)
     * @param falsePositiveRate   target false-positive probability (p), 0 < p < 1
     */
    public BloomFilter(int expectedItems, double falsePositiveRate) {
        if (expectedItems <= 0) {
            throw new IllegalArgumentException("expectedItems must be positive");
        }
        if (falsePositiveRate <= 0.0 || falsePositiveRate >= 1.0) {
            throw new IllegalArgumentException("falsePositiveRate must be between 0 and 1");
        }
        // Optimal bit count:  m = -n * ln(p) / (ln 2)^2
        double ln2 = Math.log(2);
        this.bitCount = Math.max(8,
                (int) Math.ceil(-expectedItems * Math.log(falsePositiveRate) / (ln2 * ln2)));
        // Optimal hash count: k = (m / n) * ln 2
        this.hashCount = Math.max(1,
                (int) Math.round((double) bitCount / expectedItems * ln2));
        this.bits = new BitSet(bitCount);
    }

    /** Adds an item by setting its k bit positions. */
    public void add(String item) {
        for (int index : indexesFor(item)) {
            bits.set(index);
        }
        itemCount++;
    }

    /**
     * Returns false if the item is definitely not in the filter,
     * true if it was probably added (with a small false-positive chance).
     */
    public boolean mightContain(String item) {
        for (int index : indexesFor(item)) {
            if (!bits.get(index)) {
                return false;
            }
        }
        return true;
    }

    /** Double hashing: position i = (h1 + i * h2) mod m. */
    private int[] indexesFor(String item) {
        long h1 = hash(item, 0xcbf29ce484222325L);
        long h2 = hash(item, 0x84222325cbf29ce4L);
        int[] indexes = new int[hashCount];
        for (int i = 0; i < hashCount; i++) {
            long combined = h1 + (long) i * h2;
            indexes[i] = (int) Math.floorMod(combined, (long) bitCount);
        }
        return indexes;
    }

    /** FNV-1a 64-bit hash with a splitmix64-style finalizer for good spread. */
    private long hash(String item, long seed) {
        long hash = seed;
        for (int i = 0; i < item.length(); i++) {
            hash ^= item.charAt(i);
            hash *= 0x100000001b3L;
        }
        hash ^= hash >>> 33;
        hash *= 0xff51afd7ed558ccdL;
        hash ^= hash >>> 33;
        hash *= 0xc4ceb9fe1a85ec53L;
        hash ^= hash >>> 33;
        return hash;
    }

    /** Estimated false-positive rate at the current fill level: (setBits / m)^k. */
    public double estimatedFalsePositiveRate() {
        return Math.pow((double) bits.cardinality() / bitCount, hashCount);
    }

    public int bitCount() {
        return bitCount;
    }

    public int hashCount() {
        return hashCount;
    }

    public int itemCount() {
        return itemCount;
    }

    public int bitsSet() {
        return bits.cardinality();
    }

    public static void main(String[] args) {
        // Sized for 1,000 usernames at a 1% false-positive rate.
        BloomFilter takenUsernames = new BloomFilter(1000, 0.01);
        String[] existing = {"thakur", "abhishek", "admin", "root", "lucifer", "devops"};
        for (String name : existing) {
            takenUsernames.add(name);
        }

        System.out.println("=== Bloom Filter Username Checker ===");
        System.out.printf("Filter: %d bits, %d hash functions, %d usernames preloaded.%n",
                takenUsernames.bitCount(), takenUsernames.hashCount(),
                takenUsernames.itemCount());
        System.out.println("'Possibly taken' may rarely be a false positive; "
                + "'definitely available' is always correct.");

        try (Scanner scanner = new Scanner(System.in)) {
            boolean running = true;
            while (running) {
                System.out.println();
                System.out.println("1) Check username");
                System.out.println("2) Add username");
                System.out.println("3) Filter stats");
                System.out.println("4) Exit");
                System.out.print("Choose an option: ");

                String choice = scanner.hasNextLine() ? scanner.nextLine().trim() : "4";
                switch (choice) {
                    case "1" -> {
                        System.out.print("Username to check: ");
                        String name = readUsername(scanner);
                        if (name == null) {
                            System.out.println("Username cannot be empty.");
                        } else if (takenUsernames.mightContain(name)) {
                            System.out.println("'" + name + "' is possibly taken "
                                    + "(check the real database to be sure).");
                        } else {
                            System.out.println("'" + name + "' is definitely available.");
                        }
                    }
                    case "2" -> {
                        System.out.print("Username to add: ");
                        String name = readUsername(scanner);
                        if (name == null) {
                            System.out.println("Username cannot be empty.");
                        } else {
                            takenUsernames.add(name);
                            System.out.println("Added '" + name + "'.");
                        }
                    }
                    case "3" -> System.out.printf(
                            "Items added: %d | Bits set: %d/%d | Estimated false-positive rate: %.4f%%%n",
                            takenUsernames.itemCount(), takenUsernames.bitsSet(),
                            takenUsernames.bitCount(),
                            takenUsernames.estimatedFalsePositiveRate() * 100);
                    case "4" -> running = false;
                    default -> System.out.println("Please enter a number from 1 to 4.");
                }
            }
        }
        System.out.println("Goodbye!");
    }

    /** Reads a non-empty, lower-cased username, or null if the line is blank. */
    private static String readUsername(Scanner scanner) {
        if (!scanner.hasNextLine()) {
            return null;
        }
        String name = scanner.nextLine().trim().toLowerCase();
        return name.isEmpty() ? null : name;
    }
}
