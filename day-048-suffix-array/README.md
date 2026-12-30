# Day 48: Suffix Array with Kasai LCP

A suffix array over the text `mississippi`. It stores every suffix in
sorted order as just a starting index, so pattern search becomes a binary
search, and the LCP (longest common prefix) array between neighbouring
suffixes reveals repeated substrings and the distinct-substring count.

## What it does

- Builds the suffix array by doubling: sort by the first `k` characters,
  then `2k`, reusing ranks from the previous round — O(n log² n)
- Builds the LCP array with Kasai's algorithm in O(n) comparisons
- `findAll(pattern)` — every occurrence index, via two binary searches
  (lower and upper bound) over the sorted suffixes
- `longestRepeatedSubstring()` — the largest LCP value gives it directly
- `countDistinctSubstrings()` — `n(n+1)/2` minus the sum of all LCP values
- The demo cross-checks the array against naive suffix sorting and the
  search against a brute-force `indexOf` scan

## Concepts used

- Suffix array, rank doubling, comparator-based sorting
- Kasai's LCP algorithm, rank-of-position inverse array
- Binary search bounds (lower/upper), `ArrayList`, `Arrays.sort`
- Input validation with `IllegalArgumentException`

## How to run

```bash
javac SuffixArray.java
java SuffixArray
```

## Sample run

```text
Text: mississippi
Suffix array: [10, 7, 4, 1, 0, 9, 8, 6, 3, 5, 2]
LCP array:    [0, 1, 1, 4, 0, 0, 1, 0, 2, 1, 3]

Sorted suffixes:
  10: i
  7: ippi
  4: issippi
  1: ississippi
  0: mississippi
  9: pi
  8: ppi
  6: sippi
  3: sissippi
  5: ssippi
  2: ssissippi

Occurrences of "issi": [1, 4]
Occurrences of "ss":   [2, 5]
Occurrences of "xyz":  []
Longest repeated substring: "issi"
Distinct substrings: 53

Naive cross-check: true
```
