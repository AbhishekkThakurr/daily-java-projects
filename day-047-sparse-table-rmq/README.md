# Day 47: Sparse Table (Range Minimum / Maximum Query)

A sparse table over daily temperatures. It answers "coldest day" and
"warmest day" for any range in O(1) time after an O(n log n) build — as
long as the array never changes. That trade-off is the point: when data is
static and queries are many, precomputing overlapping blocks beats both a
linear scan and a segment tree (Day 32).

## What it does

- Builds min and max tables in O(n log n): `table[k][i]` covers the
  `2^k` values starting at index `i`
- `rangeMin(from, to)` — smallest value on an inclusive range in O(1),
  from two overlapping blocks
- `rangeMax(from, to)` — largest value on an inclusive range in O(1)
- The demo cross-checks every possible range against a brute-force scan

## Concepts used

- Sparse table, powers of two, precomputed floor-log table
- Idempotent operations (min/max): overlapping blocks are safe, unlike sums
- Bit shifts (`1 << k`), `Integer.numberOfLeadingZeros`
- 2D arrays, `System.arraycopy`
- Input validation with `IllegalArgumentException` /
  `IndexOutOfBoundsException`

## How to run

```bash
javac SparseTable.java
java SparseTable
```

## Sample run

```text
Daily temperatures: [18, 21, 15, 24, 19, 12, 22, 20, 16, 25]
Coldest overall (days 0-9): 12
Warmest overall (days 0-9): 25
Coldest on days 2-5: 12
Warmest on days 2-5: 24
Coldest on days 4-8: 12
Warmest on days 4-8: 22
Single day 3 min/max: 24 / 24

Brute-force check over all ranges: true
```
