# Day 49: Aho-Corasick Multi-Pattern Search

Finds **every** occurrence of many patterns in a text in one left-to-right scan — including overlapping and nested matches, like `he` hiding inside `she`.

## How it works

1. All patterns are inserted into a **trie** (Day 22), so shared prefixes share nodes.
2. Each node gets a **failure link** to the longest proper suffix of the string spelled so far that is still a prefix of some pattern. This is KMP's prefix function (Day 31) generalised from one pattern to a whole trie. Links are built **breadth-first** with a queue, because a node's link depends on shallower nodes.
3. Each node **inherits the outputs** of its failure target, so when the scan reaches a node, every pattern ending at that position is reported at once.
4. Scanning never backs up in the text: on a mismatch it follows failure links instead of restarting, giving O(total pattern length + text length + number of matches) overall.

This is the algorithm behind multi-keyword search in text editors, log scanners, and intrusion-detection systems that match thousands of signatures against a stream.

## Concepts used

- Trie with `HashMap` children
- Breadth-first construction of failure links (`ArrayDeque` as a queue)
- Output inheritance along failure chains
- `record` for match results, `List.of`, input validation
- Built-in self-checks that throw `AssertionError` on any regression

## How to run

```bash
javac AhoCorasick.java
java AhoCorasick
```

## Sample run

```text
Patterns: [he, she, his, hers]
Text:     "ushers"
Matches (3):
  "she" at [1, 4)
  "he" at [2, 4)
  "hers" at [2, 6)

Patterns: [java, ava, code, cod, daily]
Text:     "daily java code: javacode daily"
Matches (10):
  "daily" at [0, 5)
  "java" at [6, 10)
  "ava" at [7, 10)
  "cod" at [11, 14)
  "code" at [11, 15)
  "java" at [17, 21)
  "ava" at [18, 21)
  "cod" at [21, 24)
  "code" at [21, 25)
  "daily" at [26, 31)

All self-checks passed.
```
