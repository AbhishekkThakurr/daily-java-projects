# Day 35: Kruskal Minimum Spanning Tree

## What it does

Finds the cheapest set of edges that connects every node in an undirected,
weighted graph without forming a cycle — like laying cable between buildings
so that every building is connected and the total cable length is as small
as possible.

The program has a menu:

1. **Run the demo network** — six buildings with nine possible cables.
2. **Enter my own graph** — choose the node and edge counts, then type each
   edge as `from to weight`. Invalid input (out-of-range nodes, self-loops,
   negative weights, non-numbers) is rejected with a clear message.
3. **Exit.**

For each graph it prints the chosen edges, any edges skipped because they
would form a cycle, and the total weight. If the graph cannot be fully
connected, it says so instead of pretending a tree exists.

## How Kruskal's algorithm works

1. Sort all edges from cheapest to most expensive.
2. Take an edge only if its two ends are still in different groups —
   otherwise it would create a cycle, so skip it.
3. Stop once the tree has `nodes - 1` edges; every node is then connected
   at the lowest possible total cost.

## Concepts used

- Greedy algorithm (always take the cheapest safe edge)
- Union-Find / disjoint set with path compression and union by rank
- Sorting with `Comparator.comparingInt`
- Nested classes (`Edge`, `UnionFind`, `Result`)
- `ArrayList` and `List.of`
- Switch expressions and input validation with `Scanner`

## How to run

```bash
javac KruskalMinimumSpanningTree.java
java KruskalMinimumSpanningTree
```

## Sample run

Choosing option `1` (demo network), then `3` to exit:

```text
=== Kruskal Minimum Spanning Tree ===
Connect every node at the lowest total cost,
without ever forming a cycle.

1. Run the demo network
2. Enter my own graph
3. Exit
Choose (1-3): 1

Demo network: 6 buildings (nodes 0 to 5), 9 possible cables.

Edges considered cheapest first; an edge is
skipped when it would form a cycle.

Chosen edges (the minimum spanning tree):
  1 -- 2  (weight 1)
  1 -- 3  (weight 2)
  4 -- 5  (weight 2)
  0 -- 2  (weight 3)
  2 -- 4  (weight 5)
Skipped edges (would form a cycle):
  0 -- 1  (weight 4)
  2 -- 3  (weight 4)

All 6 nodes connected with 5 edges.
Total weight: 13

1. Run the demo network
2. Enter my own graph
3. Exit
Choose (1-3): 3
Goodbye!
```
