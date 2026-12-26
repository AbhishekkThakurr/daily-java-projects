import java.util.ArrayList;
import java.util.List;

/**
 * Day 44: AVL Tree
 *
 * A self-balancing binary search tree. After every insertion the height of
 * each node is updated and its balance factor (left height - right height)
 * is checked. If a node becomes unbalanced (|balance| > 1), one of four
 * rotations (LL, RR, LR, RL) restores balance, keeping search, insert and
 * delete at O(log n) even for sorted input that would degenerate a plain BST
 * into a linked list.
 */
public class AvlTree {

    private static class Node {
        int key;
        int height = 1;
        Node left;
        Node right;

        Node(int key) {
            this.key = key;
        }
    }

    private Node root;
    private int rotations;

    private int height(Node node) {
        return node == null ? 0 : node.height;
    }

    private int balance(Node node) {
        return node == null ? 0 : height(node.left) - height(node.right);
    }

    private void updateHeight(Node node) {
        node.height = 1 + Math.max(height(node.left), height(node.right));
    }

    /** Right rotation (fixes the LL case). */
    private Node rotateRight(Node y) {
        rotations++;
        Node x = y.left;
        Node middle = x.right;
        x.right = y;
        y.left = middle;
        updateHeight(y);
        updateHeight(x);
        return x;
    }

    /** Left rotation (fixes the RR case). */
    private Node rotateLeft(Node x) {
        rotations++;
        Node y = x.right;
        Node middle = y.left;
        y.left = x;
        x.right = middle;
        updateHeight(x);
        updateHeight(y);
        return y;
    }

    public void insert(int key) {
        root = insert(root, key);
    }

    private Node insert(Node node, int key) {
        if (node == null) {
            return new Node(key);
        }
        if (key < node.key) {
            node.left = insert(node.left, key);
        } else if (key > node.key) {
            node.right = insert(node.right, key);
        } else {
            return node; // duplicate keys are ignored
        }

        updateHeight(node);
        int balance = balance(node);

        // LL case
        if (balance > 1 && key < node.left.key) {
            return rotateRight(node);
        }
        // RR case
        if (balance < -1 && key > node.right.key) {
            return rotateLeft(node);
        }
        // LR case
        if (balance > 1 && key > node.left.key) {
            node.left = rotateLeft(node.left);
            return rotateRight(node);
        }
        // RL case
        if (balance < -1 && key < node.right.key) {
            node.right = rotateRight(node.right);
            return rotateLeft(node);
        }
        return node;
    }

    public boolean contains(int key) {
        Node current = root;
        while (current != null) {
            if (key == current.key) {
                return true;
            }
            current = key < current.key ? current.left : current.right;
        }
        return false;
    }

    /** True if every node satisfies |balance factor| <= 1 and stored heights are correct. */
    public boolean isBalanced() {
        return checkBalanced(root) >= 0;
    }

    private int checkBalanced(Node node) {
        if (node == null) {
            return 0;
        }
        int left = checkBalanced(node.left);
        int right = checkBalanced(node.right);
        if (left < 0 || right < 0 || Math.abs(left - right) > 1) {
            return -1;
        }
        int expected = 1 + Math.max(left, right);
        return node.height == expected ? expected : -1;
    }

    public List<Integer> inOrder() {
        List<Integer> result = new ArrayList<>();
        inOrder(root, result);
        return result;
    }

    private void inOrder(Node node, List<Integer> result) {
        if (node == null) {
            return;
        }
        inOrder(node.left, result);
        result.add(node.key);
        inOrder(node.right, result);
    }

    public List<Integer> preOrder() {
        List<Integer> result = new ArrayList<>();
        preOrder(root, result);
        return result;
    }

    private void preOrder(Node node, List<Integer> result) {
        if (node == null) {
            return;
        }
        result.add(node.key);
        preOrder(node.left, result);
        preOrder(node.right, result);
    }

    public int rootKey() {
        if (root == null) {
            throw new IllegalStateException("tree is empty");
        }
        return root.key;
    }

    public int treeHeight() {
        return height(root);
    }

    public int rotationCount() {
        return rotations;
    }

    public static void main(String[] args) {
        // Sorted input is the worst case for a plain BST (it becomes a chain).
        int[] keys = {10, 20, 30, 40, 50, 25};
        AvlTree tree = new AvlTree();

        System.out.println("Inserting keys in order: 10 20 30 40 50 25");
        for (int key : keys) {
            tree.insert(key);
            System.out.printf("  after %2d -> root=%d, height=%d, rotations so far=%d%n",
                    key, tree.rootKey(), tree.treeHeight(), tree.rotationCount());
        }

        System.out.println();
        System.out.println("In-order  (sorted): " + tree.inOrder());
        System.out.println("Pre-order (shape) : " + tree.preOrder());
        System.out.println("Tree height       : " + tree.treeHeight());
        System.out.println("Total rotations   : " + tree.rotationCount());
        System.out.println("Balanced (AVL)    : " + tree.isBalanced());
        System.out.println("Contains 25       : " + tree.contains(25));
        System.out.println("Contains 99       : " + tree.contains(99));

        // A longer sorted run: height should stay near log2(n), not grow to n.
        AvlTree big = new AvlTree();
        for (int i = 1; i <= 100; i++) {
            big.insert(i);
        }
        System.out.println();
        System.out.println("Inserted 1..100 in sorted order:");
        System.out.println("  root=" + big.rootKey() + ", height=" + big.treeHeight()
                + " (a plain BST would have height 100)");
        System.out.println("  balanced=" + big.isBalanced()
                + ", rotations=" + big.rotationCount());
    }
}
