import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Scanner;

/**
 * Day 25 — LRU Cache.
 *
 * A Least Recently Used (LRU) cache: a fixed-size store that throws away the
 * item that has not been used for the longest time whenever it gets full.
 *
 * The trick is LinkedHashMap in "access-order" mode. Every time you read or
 * write a key, that key moves to the end of the map, so the eldest entry is
 * always the least recently used one. Overriding removeEldestEntry() then
 * evicts it automatically as soon as the cache grows past its capacity.
 */
public class LruCache<K, V> {

    private final int capacity;
    private final LinkedHashMap<K, V> map;

    public LruCache(int capacity) {
        if (capacity <= 0) {
            throw new IllegalArgumentException("Capacity must be positive.");
        }
        this.capacity = capacity;
        // true = access-order: get() and put() move the key to the end.
        this.map = new LinkedHashMap<K, V>(capacity, 0.75f, true) {
            @Override
            protected boolean removeEldestEntry(Map.Entry<K, V> eldest) {
                return size() > LruCache.this.capacity;
            }
        };
    }

    /** Returns the value for the key, or null on a cache miss. Marks the key as recently used. */
    public V get(K key) {
        return map.get(key);
    }

    /** Stores a key-value pair. If the cache is full, the least recently used entry is evicted. */
    public void put(K key, V value) {
        map.put(key, value);
    }

    public boolean contains(K key) {
        return map.containsKey(key);
    }

    public int size() {
        return map.size();
    }

    public int capacity() {
        return capacity;
    }

    @Override
    public String toString() {
        return map.toString();
    }

    // ---------- Demo ----------

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        LruCache<String, String> cache = new LruCache<>(3);

        System.out.println("=== LRU Cache Demo (capacity 3) ===");
        System.out.println("Commands: put <key> <value> | get <key> | show | quit");
        System.out.println();

        // A scripted warm-up so the first run shows eviction in action.
        cache.put("A", "Apple");
        cache.put("B", "Banana");
        cache.put("C", "Cherry");
        System.out.println("After put A, B, C:  " + cache);
        cache.get("A"); // A is now most recently used
        System.out.println("After get A:        " + cache);
        cache.put("D", "Dates"); // cache is full, so B (least recently used) is evicted
        System.out.println("After put D:        " + cache + "   <- B evicted");
        System.out.println();

        while (true) {
            System.out.print("> ");
            String line = sc.nextLine().trim();
            if (line.isEmpty()) {
                continue;
            }
            String[] parts = line.split("\\s+", 3);
            String command = parts[0].toLowerCase();

            switch (command) {
                case "quit" -> {
                    System.out.println("Goodbye!");
                    sc.close();
                    return;
                }
                case "show" -> System.out.println("Cache (" + cache.size() + "/"
                        + cache.capacity() + "): " + cache);
                case "get" -> {
                    if (parts.length < 2) {
                        System.out.println("Usage: get <key>");
                        break;
                    }
                    String value = cache.get(parts[1]);
                    System.out.println(value == null
                            ? "MISS: " + parts[1] + " is not in the cache"
                            : "HIT: " + parts[1] + " = " + value);
                }
                case "put" -> {
                    if (parts.length < 3) {
                        System.out.println("Usage: put <key> <value>");
                        break;
                    }
                    cache.put(parts[1], parts[2]);
                    System.out.println("Stored. Cache: " + cache);
                }
                default -> System.out.println("Unknown command. Try put, get, show or quit.");
            }
        }
    }
}
