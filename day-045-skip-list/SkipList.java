import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Day 45: Skip List
 *
 * An ordered set built from layered linked lists. The bottom layer (level 0)
 * holds every key in sorted order. Each higher layer is a sparser "express
 * lane" containing a random subset of the keys, so a search can skip ahead
 * on the top layers and only drop down when it would overshoot. With each
 * key promoted to the next layer with probability 1/2, search, insert and
 * delete all run in expected O(log n) time — the same guarantee a balanced
 * tree gives, but with no rotations and much simpler code.
 *
 * A seeded Random is used so the demo output is identical on every run.
 */
public class SkipList {

    private static final int MAX_LEVEL = 16;

    private static class Node {
        final int key;
        final Node[] forward; // forward[i] = next node on layer i

        Node(int key, int level) {
            this.key = key;
            this.forward = new Node[level];
        }

        int level() {
            return forward.length;
        }
    }

    private final Node head = new Node(Integer.MIN_VALUE, MAX_LEVEL);
    private final Random random;
    private int currentLevel = 1; // layers actually in use
    private int size;

    public SkipList(long seed) {
        this.random = new Random(seed);
    }

    /** Coin-flip promotion: level 1 always, each extra layer with p = 1/2. */
    private int randomLevel() {
        int level = 1;
        while (level < MAX_LEVEL && random.nextBoolean()) {
            level++;
        }
        return level;
    }

    /**
     * Walks down from the top layer, recording in update[i] the last node on
     * layer i whose key is smaller than the target. Those predecessors are
     * exactly the nodes whose forward pointers an insert/delete must splice.
     * Returns the node after the search position on the bottom layer.
     */
    private Node findPredecessors(int key, Node[] update) {
        Node current = head;
        for (int i = currentLevel - 1; i >= 0; i--) {
            while (current.forward[i] != null && current.forward[i].key < key) {
                current = current.forward[i];
            }
            if (update != null) {
                update[i] = current;
            }
        }
        return current.forward[0];
    }

    /** Inserts the key; returns false if it was already present. */
    public boolean insert(int key) {
        Node[] update = new Node[MAX_LEVEL];
        Node next = findPredecessors(key, update);
        if (next != null && next.key == key) {
            return false; // set semantics: no duplicates
        }
        int level = randomLevel();
        if (level > currentLevel) {
            for (int i = currentLevel; i < level; i++) {
                update[i] = head;
            }
            currentLevel = level;
        }
        Node node = new Node(key, level);
        for (int i = 0; i < level; i++) {
            node.forward[i] = update[i].forward[i];
            update[i].forward[i] = node;
        }
        size++;
        return true;
    }

    public boolean contains(int key) {
        Node next = findPredecessors(key, null);
        return next != null && next.key == key;
    }

    /** Deletes the key; returns false if it was not present. */
    public boolean delete(int key) {
        Node[] update = new Node[MAX_LEVEL];
        Node target = findPredecessors(key, update);
        if (target == null || target.key != key) {
            return false;
        }
        for (int i = 0; i < target.level(); i++) {
            update[i].forward[i] = target.forward[i];
        }
        while (currentLevel > 1 && head.forward[currentLevel - 1] == null) {
            currentLevel--;
        }
        size--;
        return true;
    }

    /** All keys from low to high (inclusive), in sorted order. */
    public List<Integer> range(int low, int high) {
        List<Integer> result = new ArrayList<>();
        Node current = findPredecessors(low, null);
        while (current != null && current.key <= high) {
            result.add(current.key);
            current = current.forward[0];
        }
        return result;
    }

    /** Every key in sorted order, read straight off the bottom layer. */
    public List<Integer> toList() {
        List<Integer> result = new ArrayList<>();
        for (Node n = head.forward[0]; n != null; n = n.forward[0]) {
            result.add(n.key);
        }
        return result;
    }

    public int size() {
        return size;
    }

    public int levelsInUse() {
        return currentLevel;
    }

    /** Prints each layer top-down so the express lanes are visible. */
    public void printLayers() {
        for (int i = currentLevel - 1; i >= 0; i--) {
            StringBuilder line = new StringBuilder("  level " + i + ": ");
            for (Node n = head.forward[i]; n != null; n = n.forward[i]) {
                line.append(n.key).append(" -> ");
            }
            line.append("null");
            System.out.println(line);
        }
    }

    public static void main(String[] args) {
        SkipList list = new SkipList(42L);
        int[] keys = {30, 10, 50, 20, 40, 70, 60, 90, 80, 100};
        System.out.println("Inserting keys: 30 10 50 20 40 70 60 90 80 100");
        for (int key : keys) {
            list.insert(key);
        }
        System.out.println("Layers (top = sparsest express lane):");
        list.printLayers();
        System.out.println("Sorted keys   : " + list.toList());
        System.out.println("Size          : " + list.size());
        System.out.println("Contains 40   : " + list.contains(40));
        System.out.println("Contains 45   : " + list.contains(45));
        System.out.println("Insert 40 again (duplicate): " + list.insert(40));

        System.out.println("\nDeleting 50: " + list.delete(50));
        System.out.println("Deleting 50 again: " + list.delete(50));
        System.out.println("Sorted keys   : " + list.toList());
        System.out.println("Range 25..85  : " + list.range(25, 85));

        SkipList big = new SkipList(7L);
        for (int i = 1; i <= 1000; i++) {
            big.insert(i);
        }
        List<Integer> sorted = big.toList();
        boolean isSorted = true;
        for (int i = 1; i < sorted.size(); i++) {
            if (sorted.get(i) <= sorted.get(i - 1)) {
                isSorted = false;
                break;
            }
        }
        System.out.println("\nInserted 1..1000:");
        System.out.println("  size=" + big.size() + ", layers in use=" + big.levelsInUse()
                + " (expected ~log2(1000) = 10), sorted=" + isSorted);
        System.out.println("  contains 777=" + big.contains(777)
                + ", contains 1001=" + big.contains(1001));
    }
}
