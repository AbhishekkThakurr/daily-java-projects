# Day 45: Skip List

An ordered set built from layered linked lists. The bottom layer holds every key in sorted order; each higher layer is a sparser "express lane" holding a random subset of the keys. A search rides the top layers to skip ahead, dropping down only when the next key would overshoot. Each key is promoted to the next layer with probability 1/2 (a coin flip), so search, insert, and delete all run in expected O(log n) time — the same guarantee a balanced tree like yesterday's AVL tree gives, but with no rotations and far simpler code.

The demo inserts ten keys, prints every layer so the express lanes are visible, checks membership and duplicate handling, deletes a key, runs a range query, and finally inserts 1..1000 to show the layer count landing near log₂(1000) = 10. A seeded `Random` keeps the output identical on every run.

## Concepts used

- Skip list: layered linked lists, probabilistic promotion (p = 1/2), expected O(log n) operations
- Predecessor tracking (`update[]` array) to splice forward pointers on insert/delete
- Sentinel head node, per-node forward-pointer arrays, set semantics (no duplicates)
- Range query by walking the bottom layer, seeded `Random` for a reproducible demo

## How to run

```bash
javac SkipList.java
java SkipList
```

## Sample run

```text
Inserting keys: 30 10 50 20 40 70 60 90 80 100
Layers (top = sparsest express lane):
  level 2: 40 -> null
  level 1: 10 -> 20 -> 30 -> 40 -> 70 -> 100 -> null
  level 0: 10 -> 20 -> 30 -> 40 -> 50 -> 60 -> 70 -> 80 -> 90 -> 100 -> null
Sorted keys   : [10, 20, 30, 40, 50, 60, 70, 80, 90, 100]
Size          : 10
Contains 40   : true
Contains 45   : false
Insert 40 again (duplicate): false

Deleting 50: true
Deleting 50 again: false
Sorted keys   : [10, 20, 30, 40, 60, 70, 80, 90, 100]
Range 25..85  : [30, 40, 60, 70, 80]

Inserted 1..1000:
  size=1000, layers in use=10 (expected ~log2(1000) = 10), sorted=true
  contains 777=true, contains 1001=false
```
