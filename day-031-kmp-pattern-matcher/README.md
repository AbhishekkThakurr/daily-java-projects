# Day 31: KMP Pattern Matcher

Finds every occurrence of a pattern inside a text using the
Knuth-Morris-Pratt (KMP) string-matching algorithm — including
overlapping matches.

## What it does

- Reads a text and a pattern from the user (empty input is rejected).
- Builds and prints the pattern's prefix function (the LPS table:
  for each position, the length of the longest proper prefix that is
  also a suffix).
- Scans the text once, using the LPS table to skip ahead after a
  mismatch instead of restarting the comparison, and prints the
  start index of every match.

## Concepts used

- KMP algorithm, prefix function (LPS table), fallback on mismatch
- String scanning with `charAt`, `ArrayList` for match indices
- Overlapping matches, input validation with `Scanner`
- Time complexity O(n + m), where n is the text length and m is the
  pattern length

## How to run

```bash
javac KmpPatternMatcher.java
java KmpPatternMatcher
```

## Sample run

```text
=== KMP Pattern Matcher ===
Enter the text: ABABDABACDABABCABAB
Enter the pattern to search for: ABABCABAB
Prefix function (LPS) for "ABABCABAB": 0 0 1 2 0 1 2 3 4
Pattern "ABABCABAB" found 1 time(s) at index: [10]
  index 10: "ABABCABAB"
```
