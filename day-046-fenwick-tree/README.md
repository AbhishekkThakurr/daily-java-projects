# Day 46: Fenwick Tree (Binary Indexed Tree)

A Fenwick tree over daily sales figures. It answers "total so far" and
"total between two days" questions fast, even while values keep changing:
point updates and prefix-sum queries both take O(log n) time with just one
extra array — much simpler than a segment tree (Day 32) when you only need
sums.

## What it does

- Builds the tree from an array in O(n) time
- `add(index, delta)` — point update in O(log n)
- `prefixSum(index)` — sum of everything up to an index in O(log n)
- `rangeSum(from, to)` — sum of any inclusive range, from two prefix sums
- `pointValue(index)` — current value of one element
- `findByPrefixSum(target)` — first index where the cumulative sum reaches
  a target, by binary lifting on the tree in O(log n)
- The demo cross-checks the tree total against a brute-force loop

## Concepts used

- Fenwick tree / Binary Indexed Tree, 1-based internal indexing
- Lowest set bit trick (`i & -i`) to find each cell's responsibility range
- Bitwise operators, binary lifting, `Integer.highestOneBit`
- Input validation with `IllegalArgumentException` /
  `IndexOutOfBoundsException`
- `long` sums to avoid overflow on large totals

## How to run

```bash
javac FenwickTree.java
java FenwickTree
```

## Sample run

```text
Daily sales: [12, 7, 19, 4, 15, 9, 21, 6]
Total (days 0-7): 93
Prefix sum up to day 3: 42
Range sum days 2-5: 47
Day 4 value: 15

Adding 10 to day 3 (a late order arrives)...
Day 3 value now: 14
Prefix sum up to day 3 now: 52
Total now: 103

First day where cumulative sales reach 50: day 3
First day where cumulative sales reach 100: day 7

Brute-force total check: 103 (matches tree: true)
```
