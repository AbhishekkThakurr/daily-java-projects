# Day 51: Edit Distance (Levenshtein) with Alignment

How many single-character edits — **insert**, **delete**, or **substitute** — does it take to turn one string into another? That minimum is the Levenshtein edit distance, and it sits behind spell checkers ("did you mean...?"), fuzzy search, and DNA sequence comparison.

## How it works

Dynamic programming over prefixes: `dp[i][j]` is the distance between the first `i` characters of `a` and the first `j` characters of `b`.

1. Base cases: turning a string into the empty string costs one delete per character; building one from empty costs one insert per character.
2. Each cell takes the cheapest of three moves: delete `a[i-1]` (`dp[i-1][j] + 1`), insert `b[j-1]` (`dp[i][j-1] + 1`), or match/substitute (`dp[i-1][j-1] + cost`, where `cost` is 0 when the characters are equal).
3. The answer is the bottom-right cell. Walking the table **backwards** from there, always stepping to a cell that explains the current value, recovers one optimal edit script (the alignment) — not just the count.
4. On top of the distance sit two small tools: a similarity score (`1 - distance / longer length`) and a spell-check suggestion that picks the dictionary word with the smallest distance.

Running time and memory are both O(m × n) for strings of length m and n.

## Concepts used

- Dynamic programming over string prefixes, 2D DP table
- Backtracking through a DP table to reconstruct an optimal solution
- `record` for an edit step, switch expressions, `List.of`, streams
- Similarity scoring and nearest-word (spell-check) search
- Input validation, built-in self-checks that throw `AssertionError` on any regression

## How to run

```bash
javac EditDistance.java
java EditDistance            # built-in demo: kitten -> sitting
java EditDistance flaw lawn  # or compare any two words
```

## Sample run

```text
Edit distance: "kitten" -> "sitting"
Distance   : 3 edits
Similarity : 57.1%
One optimal edit script:
  substitute 'k' -> 's'
  keep 'i'
  keep 't'
  keep 't'
  substitute 'e' -> 'i'
  keep 'n'
  insert 'g'

Did you mean "receive" for "receve"?
Did you mean "believe" for "beleive"?
Did you mean "achieve" for "acheive"?

All self-checks passed.
```
