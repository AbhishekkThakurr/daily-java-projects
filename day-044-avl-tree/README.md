# Day 44: AVL Tree

A self-balancing binary search tree. A plain BST degenerates into a linked list when keys arrive in sorted order, making search O(n). An AVL tree prevents that: after every insertion it updates each node's height, checks the balance factor (left height − right height), and if a node is unbalanced (|balance| > 1) it restores balance with one of four rotations — LL, RR, LR, or RL.

The demo inserts keys in sorted order (the worst case), prints the root, height, and rotation count after each insert, verifies the tree really is balanced, and then inserts 1..100 in order to show the height stays near log₂(n) instead of growing to 100.

## Concepts used

- AVL tree: balance factor, stored node heights, LL/RR/LR/RL rotations
- Recursive insertion with rebalancing on the way back up
- In-order and pre-order traversals, iterative search
- Nested `Node` class, `ArrayList` for traversal results, balance verification

## How to run

```bash
javac AvlTree.java
java AvlTree
```

## Sample run

```text
Inserting keys in order: 10 20 30 40 50 25
  after 10 -> root=10, height=1, rotations so far=0
  after 20 -> root=10, height=2, rotations so far=0
  after 30 -> root=20, height=2, rotations so far=1
  after 40 -> root=20, height=3, rotations so far=1
  after 50 -> root=20, height=3, rotations so far=2
  after 25 -> root=30, height=3, rotations so far=4

In-order  (sorted): [10, 20, 25, 30, 40, 50]
Pre-order (shape) : [30, 20, 10, 25, 40, 50]
Tree height       : 3
Total rotations   : 4
Balanced (AVL)    : true
Contains 25       : true
Contains 99       : false

Inserted 1..100 in sorted order:
  root=64, height=7 (a plain BST would have height 100)
  balanced=true, rotations=93
```
