import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.Set;
import java.util.TreeMap;

/**
 * Day 37: Consistent Hashing Load Balancer
 *
 * <p>Consistent hashing places servers and keys on the same hash ring.
 * A key belongs to the first server found while walking clockwise from
 * the key's position. When a server is added or removed, only the keys
 * in the affected arc move, instead of almost every key moving as they
 * would with {@code hash(key) % numberOfServers}.</p>
 *
 * <p>Each physical server is placed on the ring several times as
 * "virtual nodes". This spreads a server's share over many small arcs,
 * which makes the overall distribution much more even.</p>
 */
public class ConsistentHashingLoadBalancer {

    /** Number of ring positions created for each physical server. */
    private static final int VIRTUAL_NODES_PER_SERVER = 100;

    /** Ring position -> physical server name, kept sorted by position. */
    private final TreeMap<Long, String> ring = new TreeMap<>();

    /** Physical servers currently on the ring, in insertion order. */
    private final Set<String> servers = new LinkedHashSet<>();

    /**
     * Hashes a string to a position on the ring using MD5.
     * Only the first eight bytes are used, giving a signed long.
     */
    static long hash(String value) {
        try {
            MessageDigest md5 = MessageDigest.getInstance("MD5");
            byte[] digest = md5.digest(value.getBytes(StandardCharsets.UTF_8));
            long result = 0;
            for (int i = 0; i < 8; i++) {
                result = (result << 8) | (digest[i] & 0xFFL);
            }
            return result;
        } catch (NoSuchAlgorithmException e) {
            // MD5 is guaranteed to exist on every Java platform.
            throw new IllegalStateException("MD5 is not available", e);
        }
    }

    /** Adds a server and all of its virtual nodes to the ring. */
    public boolean addServer(String server) {
        if (server == null || server.isBlank() || servers.contains(server)) {
            return false;
        }
        servers.add(server);
        for (int i = 0; i < VIRTUAL_NODES_PER_SERVER; i++) {
            ring.put(hash(server + "#" + i), server);
        }
        return true;
    }

    /** Removes a server and all of its virtual nodes from the ring. */
    public boolean removeServer(String server) {
        if (!servers.remove(server)) {
            return false;
        }
        for (int i = 0; i < VIRTUAL_NODES_PER_SERVER; i++) {
            ring.remove(hash(server + "#" + i));
        }
        return true;
    }

    /**
     * Returns the server responsible for a key: the first ring position
     * at or after the key's hash, wrapping around to the start of the
     * ring when the key falls past the last position.
     */
    public String getServer(String key) {
        if (ring.isEmpty()) {
            return null;
        }
        Map.Entry<Long, String> entry = ring.ceilingEntry(hash(key));
        if (entry == null) {
            entry = ring.firstEntry();
        }
        return entry.getValue();
    }

    public List<String> servers() {
        return new ArrayList<>(servers);
    }

    public int ringSize() {
        return ring.size();
    }

    /** Counts how many of the given keys land on each server. */
    public Map<String, Integer> distribution(List<String> keys) {
        Map<String, Integer> counts = new HashMap<>();
        for (String server : servers) {
            counts.put(server, 0);
        }
        for (String key : keys) {
            counts.merge(getServer(key), 1, Integer::sum);
        }
        return counts;
    }

    public static void main(String[] args) {
        ConsistentHashingLoadBalancer balancer = new ConsistentHashingLoadBalancer();
        balancer.addServer("server-A");
        balancer.addServer("server-B");
        balancer.addServer("server-C");

        try (Scanner scanner = new Scanner(System.in)) {
            boolean running = true;
            while (running) {
                System.out.println();
                System.out.println("=== Consistent Hashing Load Balancer ===");
                System.out.println("Servers: " + balancer.servers()
                        + " (" + balancer.ringSize() + " virtual nodes)");
                System.out.println("1. Find server for a key");
                System.out.println("2. Add a server");
                System.out.println("3. Remove a server");
                System.out.println("4. Show key distribution demo");
                System.out.println("0. Exit");
                System.out.print("Choose an option: ");

                String choice = scanner.nextLine().trim();
                switch (choice) {
                    case "1" -> {
                        System.out.print("Enter a key (for example a user id): ");
                        String key = scanner.nextLine().trim();
                        if (key.isEmpty()) {
                            System.out.println("Key cannot be empty.");
                        } else {
                            System.out.println("Key \"" + key + "\" -> " + balancer.getServer(key));
                        }
                    }
                    case "2" -> {
                        System.out.print("Enter the new server name: ");
                        String server = scanner.nextLine().trim();
                        if (balancer.addServer(server)) {
                            System.out.println(server + " added. Only keys in its arcs move to it.");
                        } else {
                            System.out.println("Server not added (empty name or already present).");
                        }
                    }
                    case "3" -> {
                        System.out.print("Enter the server name to remove: ");
                        String server = scanner.nextLine().trim();
                        if (balancer.servers().size() <= 1) {
                            System.out.println("At least one server must stay on the ring.");
                        } else if (balancer.removeServer(server)) {
                            System.out.println(server + " removed. Its keys move to the next server clockwise.");
                        } else {
                            System.out.println("No server named \"" + server + "\" on the ring.");
                        }
                    }
                    case "4" -> showDistributionDemo(balancer);
                    case "0" -> running = false;
                    default -> System.out.println("Please enter 0, 1, 2, 3 or 4.");
                }
            }
        }
        System.out.println("Goodbye!");
    }

    /**
     * Assigns 1,000 sample keys, then shows how few of them would move
     * if one more server joined the ring. The temporary server is
     * removed again afterwards so the demo changes nothing.
     */
    private static void showDistributionDemo(ConsistentHashingLoadBalancer balancer) {
        List<String> keys = new ArrayList<>();
        for (int i = 1; i <= 1000; i++) {
            keys.add("user-" + i);
        }

        System.out.println("Distribution of 1,000 keys:");
        balancer.distribution(keys).forEach((server, count) ->
                System.out.printf("  %-12s %4d keys (%.1f%%)%n",
                        server, count, count * 100.0 / keys.size()));

        Map<String, String> before = new HashMap<>();
        for (String key : keys) {
            before.put(key, balancer.getServer(key));
        }

        String temporary = "server-demo-new";
        if (!balancer.addServer(temporary)) {
            return;
        }
        int moved = 0;
        for (String key : keys) {
            if (!balancer.getServer(key).equals(before.get(key))) {
                moved++;
            }
        }
        balancer.removeServer(temporary);

        System.out.printf("If one more server joined, only %d of 1,000 keys (%.1f%%) would move.%n",
                moved, moved * 100.0 / keys.size());
        System.out.println("With hash % serverCount, almost every key would move instead.");
    }
}
