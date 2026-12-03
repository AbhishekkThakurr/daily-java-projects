# Day 21: Binary Search Tree

A generic Binary Search Tree (BST) built from scratch in Java, with a small menu-driven demo. In a BST, values smaller than a node go to its left subtree and larger values go to its right subtree. That one rule keeps searching fast and makes an in-order traversal print the values in sorted order.

## What it does

- Starts with seven sample values (50, 30, 70, 20, 40, 60, 80) so the tree is ready to explore
- Inserts a new value (duplicates are detected and ignored, since a BST stores each value once)
- Searches for a value and reports whether it was found
- Deletes a value, handling all three cases: leaf node, node with one child, and node with two children (replaced by its in-order successor)
- Prints all three traversals — in-order (sorted), pre-order, and post-order
- Shows tree info: size, height, minimum, and maximum values
- Validates input so non-numeric entries and wrong menu choices do not crash the program

## Concepts used

- Generics (`BinarySearchTree<T extends Comparable<T>>`) so the same tree works for `Integer`, `String`, or any comparable type
- `Comparable` and `compareTo()` to decide left/right placement
- Recursion for insert, search, delete, height, and all three traversals
- A private static nested `Node` class (value, left child, right child)
- Tree deletion with the in-order successor for the two-children case
- `Scanner` input with `try-catch` validation and `switch` expressions
- Encapsulation: the root node and size counter stay private, with public methods as the only way in

## How to run

```bash
javac BinarySearchTree.java
java BinarySearchTree
```

## Sample run

```text
=== Binary Search Tree ===
Started with: 50 30 70 20 40 60 80
----------------------------------------
1. Insert a value
2. Search for a value
3. Delete a value
4. Show traversals (inorder / preorder / postorder)
5. Show tree info (size, height, min, max)
6. Exit
Enter your choice: Inorder   (sorted): 20 30 40 50 60 70 80
Preorder         : 50 30 20 40 70 60 80
Postorder        : 20 40 30 60 80 70 50
1. Insert a value
2. Search for a value
3. Delete a value
4. Show traversals (inorder / preorder / postorder)
5. Show tree info (size, height, min, max)
6. Exit
Enter your choice: Enter value to insert: Inserted 25.
1. Insert a value
2. Search for a value
3. Delete a value
4. Show traversals (inorder / preorder / postorder)
5. Show tree info (size, height, min, max)
6. Exit
Enter your choice: Enter value to delete: Deleted 20.
1. Insert a value
2. Search for a value
3. Delete a value
4. Show traversals (inorder / preorder / postorder)
5. Show tree info (size, height, min, max)
6. Exit
Enter your choice: Size: 7 | Height: 3 | Min: 25 | Max: 80
1. Insert a value
2. Search for a value
3. Delete a value
4. Show traversals (inorder / preorder / postorder)
5. Show tree info (size, height, min, max)
6. Exit
Enter your choice: Goodbye!
```
