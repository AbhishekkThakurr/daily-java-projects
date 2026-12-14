# Day 32: Segment Tree Range Query

A menu-driven program that builds a **segment tree** over an array of numbers.
It answers "what is the sum from index L to index R?" and supports updating a
single value — both in **O(log n)** time instead of scanning the whole range
on every question.

## How it works

- The tree is stored in a flat array of size `4 * n`. Node `i` holds the sum
  of its segment; its children live at `2*i + 1` and `2*i + 2`.
- **Build** splits the array in half recursively until each leaf holds one value.
- **Query** returns a node's stored sum when its segment is fully inside the
  range, `0` when fully outside, and recurses into both halves when partial.
- **Update** walks down to the leaf, changes it, and refreshes every sum on
  the way back up.
- Invalid ranges and indexes are rejected with a clear error message instead
  of crashing.

## Concepts used

- Segment tree (range query data structure)
- Recursion and divide and conquer
- Flat-array tree representation (`2*i + 1`, `2*i + 2`)
- Classes, encapsulation and defensive copying with `Arrays.copyOf`
- `IllegalArgumentException` for input validation
- Switch expressions and `Scanner` input validation

## How to run

```bash
javac SegmentTreeRangeQuery.java
java SegmentTreeRangeQuery
```

## Sample run

```text
=== Segment Tree Range Query ===
How many numbers? 8
Enter 8 numbers (space separated):
5 3 8 6 2 7 4 9
Array: [5, 3, 8, 6, 2, 7, 4, 9]

1. Range sum query
2. Update a value
3. Show array
4. Exit
Choose an option: 1
Left index (0-based): 1
Right index (inclusive): 5
Sum of [1..5] = 26

1. Range sum query
2. Update a value
3. Show array
4. Exit
Choose an option: 1
Left index (0-based): 0
Right index (inclusive): 7
Sum of [0..7] = 44

1. Range sum query
2. Update a value
3. Show array
4. Exit
Choose an option: 2
Index to update: 4
New value: 10
Updated. Array: [5, 3, 8, 6, 10, 7, 4, 9]

1. Range sum query
2. Update a value
3. Show array
4. Exit
Choose an option: 1
Left index (0-based): 3
Right index (inclusive): 6
Sum of [3..6] = 27

1. Range sum query
2. Update a value
3. Show array
4. Exit
Choose an option: 4
Goodbye!
```
