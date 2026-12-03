import java.util.Scanner;

/**
 * Day 21: Binary Search Tree
 *
 * A generic Binary Search Tree (BST) built from scratch. Values smaller
 * than a node go to its left subtree and larger values go to its right
 * subtree, which keeps searching fast and makes an in-order traversal
 * print the values in sorted order.
 */
public class BinarySearchTree<T extends Comparable<T>> {

    private static class Node<T> {
        T value;
        Node<T> left;
        Node<T> right;

        Node(T value) {
            this.value = value;
        }
    }

    private Node<T> root;
    private int size;

    // ---------------- Insert ----------------

    public void insert(T value) {
        if (value == null) {
            throw new IllegalArgumentException("Value cannot be null.");
        }
        root = insert(root, value);
    }

    private Node<T> insert(Node<T> node, T value) {
        if (node == null) {
            size++;
            return new Node<>(value);
        }
        int cmp = value.compareTo(node.value);
        if (cmp < 0) {
            node.left = insert(node.left, value);
        } else if (cmp > 0) {
            node.right = insert(node.right, value);
        }
        // Duplicates are ignored: a BST stores each value only once.
        return node;
    }

    // ---------------- Search ----------------

    public boolean contains(T value) {
        return contains(root, value);
    }

    private boolean contains(Node<T> node, T value) {
        if (node == null) {
            return false;
        }
        int cmp = value.compareTo(node.value);
        if (cmp == 0) {
            return true;
        }
        return cmp < 0 ? contains(node.left, value) : contains(node.right, value);
    }

    // ---------------- Delete ----------------

    public boolean delete(T value) {
        if (!contains(value)) {
            return false;
        }
        root = delete(root, value);
        size--;
        return true;
    }

    private Node<T> delete(Node<T> node, T value) {
        int cmp = value.compareTo(node.value);
        if (cmp < 0) {
            node.left = delete(node.left, value);
        } else if (cmp > 0) {
            node.right = delete(node.right, value);
        } else {
            // Found the node to remove.
            if (node.left == null) {
                return node.right; // no child or only a right child
            }
            if (node.right == null) {
                return node.left; // only a left child
            }
            // Two children: replace with the smallest value in the
            // right subtree (the in-order successor), then delete it.
            node.value = minValue(node.right);
            node.right = delete(node.right, node.value);
        }
        return node;
    }

    // ---------------- Min / Max / Height / Size ----------------

    public T min() {
        return root == null ? null : minValue(root);
    }

    private T minValue(Node<T> node) {
        while (node.left != null) {
            node = node.left;
        }
        return node.value;
    }

    public T max() {
        if (root == null) {
            return null;
        }
        Node<T> node = root;
        while (node.right != null) {
            node = node.right;
        }
        return node.value;
    }

    public int height() {
        return height(root);
    }

    private int height(Node<T> node) {
        if (node == null) {
            return 0;
        }
        return 1 + Math.max(height(node.left), height(node.right));
    }

    public int size() {
        return size;
    }

    public boolean isEmpty() {
        return root == null;
    }

    // ---------------- Traversals ----------------

    public void printInorder() {
        printInorder(root);
    }

    private void printInorder(Node<T> node) {
        if (node == null) {
            return;
        }
        printInorder(node.left);
        System.out.print(node.value + " ");
        printInorder(node.right);
    }

    public void printPreorder() {
        printPreorder(root);
    }

    private void printPreorder(Node<T> node) {
        if (node == null) {
            return;
        }
        System.out.print(node.value + " ");
        printPreorder(node.left);
        printPreorder(node.right);
    }

    public void printPostorder() {
        printPostorder(root);
    }

    private void printPostorder(Node<T> node) {
        if (node == null) {
            return;
        }
        printPostorder(node.left);
        printPostorder(node.right);
        System.out.print(node.value + " ");
    }

    // ---------------- Demo ----------------

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        BinarySearchTree<Integer> tree = new BinarySearchTree<>();

        // Start with a few values so the tree is not empty.
        int[] starter = {50, 30, 70, 20, 40, 60, 80};
        for (int value : starter) {
            tree.insert(value);
        }

        System.out.println("=== Binary Search Tree ===");
        System.out.println("Started with: 50 30 70 20 40 60 80");
        System.out.println("----------------------------------------");

        boolean running = true;
        while (running) {
            System.out.println("1. Insert a value");
            System.out.println("2. Search for a value");
            System.out.println("3. Delete a value");
            System.out.println("4. Show traversals (inorder / preorder / postorder)");
            System.out.println("5. Show tree info (size, height, min, max)");
            System.out.println("6. Exit");
            System.out.print("Enter your choice: ");

            String choice = sc.nextLine().trim();
            switch (choice) {
                case "1" -> {
                    Integer value = readInt(sc, "Enter value to insert: ");
                    if (value != null) {
                        if (tree.contains(value)) {
                            System.out.println(value + " is already in the tree (duplicates are ignored).");
                        } else {
                            tree.insert(value);
                            System.out.println("Inserted " + value + ".");
                        }
                    }
                }
                case "2" -> {
                    Integer value = readInt(sc, "Enter value to search: ");
                    if (value != null) {
                        System.out.println(tree.contains(value)
                                ? value + " found in the tree."
                                : value + " not found in the tree.");
                    }
                }
                case "3" -> {
                    Integer value = readInt(sc, "Enter value to delete: ");
                    if (value != null) {
                        System.out.println(tree.delete(value)
                                ? "Deleted " + value + "."
                                : value + " was not in the tree, nothing deleted.");
                    }
                }
                case "4" -> {
                    if (tree.isEmpty()) {
                        System.out.println("The tree is empty.");
                    } else {
                        System.out.print("Inorder   (sorted): ");
                        tree.printInorder();
                        System.out.println();
                        System.out.print("Preorder         : ");
                        tree.printPreorder();
                        System.out.println();
                        System.out.print("Postorder        : ");
                        tree.printPostorder();
                        System.out.println();
                    }
                }
                case "5" -> {
                    if (tree.isEmpty()) {
                        System.out.println("The tree is empty.");
                    } else {
                        System.out.println("Size: " + tree.size()
                                + " | Height: " + tree.height()
                                + " | Min: " + tree.min()
                                + " | Max: " + tree.max());
                    }
                }
                case "6" -> {
                    running = false;
                    System.out.println("Goodbye!");
                }
                default -> System.out.println("Invalid choice. Please enter 1 to 6.");
            }
        }
        sc.close();
    }

    private static Integer readInt(Scanner sc, String prompt) {
        System.out.print(prompt);
        String line = sc.nextLine().trim();
        try {
            return Integer.parseInt(line);
        } catch (NumberFormatException e) {
            System.out.println("Please enter a whole number.");
            return null;
        }
    }
}
