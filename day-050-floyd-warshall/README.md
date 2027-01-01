# Day 50: Floyd-Warshall All-Pairs Shortest Path

Dijkstra (Day 24) finds shortest paths from **one** start node. Floyd-Warshall finds the shortest path between **every pair** of nodes in a single run — and unlike Dijkstra it tolerates negative edge weights, as long as there is no negative cycle.

## How it works

It is dynamic programming over "allowed intermediate stops":

1. `dist[i][j]` starts as the direct edge weight `i -> j` (or infinity if there is no edge).
2. For each vertex `k`, we allow `k` as a new intermediate stop and relax every pair: `dist[i][j] = min(dist[i][j], dist[i][k] + dist[k][j])`.
3. The `k` loop **must** be outermost: after iteration `k`, `dist[i][j]` is the best route whose intermediate vertices all come from `{0..k}`. When `k` has swept every vertex, all routes are allowed, so the table is final.
4. A second table, `next[i][j]`, stores the first step on the best `i -> j` route, so full paths are reconstructed, not just distances.
5. If any `dist[i][i]` ends up negative, a **negative cycle** exists — looping would make routes cheaper forever — so that is detected and reported.

Running time is O(V³) with O(V²) memory: hard to beat for small, dense graphs where you need every pair (route tables, transitive closure, network diameter).

## Concepts used

- Dynamic programming over intermediate-vertex sets
- 2D arrays, infinity sentinel with overflow-safe `long` arithmetic
- Path reconstruction with a next-hop table
- Negative edge weights and negative-cycle detection
- Input validation, built-in self-checks that throw `AssertionError` on any regression

## How to run

```bash
javac FloydWarshall.java
java FloydWarshall
```

## Sample run

```text
Shortest distances between every pair:
         A    B    C    D    E
    A    0    1   -3    2   -4
    B    3    0   -4    1   -1
    C    7    4    0    5    3
    D    2   -1   -5    0   -2
    E    8    5    1    6    0

A -> C : A -> E -> D -> C  (distance -3)
A -> B : A -> E -> D -> C -> B  (distance 1)
C -> E : C -> B -> D -> A -> E  (distance 3)
D -> B : D -> C -> B  (distance -1)
Negative cycle present: false

All self-checks passed.
```
