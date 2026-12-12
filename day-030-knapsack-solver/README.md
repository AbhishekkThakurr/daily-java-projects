# Day 30: 0/1 Knapsack Solver

A console program that solves the classic **0/1 knapsack problem**: given a bag with a fixed weight capacity and a list of items (each with a weight and a value, each usable at most once), it finds the combination of items with the maximum total value that still fits in the bag.

## What it does

- Asks for the bag capacity and how many items there are
- Reads each item's name, weight, and value, with input validation (non-numeric or non-positive entries are rejected and re-asked)
- Solves the problem with dynamic programming and prints the chosen items with their total weight and total value
- Handles the case where no item fits at all

## Concepts used

- **Dynamic programming** — a table `dp[i][w]` = best value using some of the first `i` items with capacity `w`; each item is either skipped or taken, whichever gives the better value
- **Solution reconstruction** — walking the DP table backwards to recover exactly which items were chosen
- Nested static classes (`Item`, `Solution`) as simple data holders
- `ArrayList`, `Collections.reverse`, `Math.max`
- `Scanner` line-based input with `try-catch` validation (`NumberFormatException`)
- Complexity: O(n × capacity) time and space

## How to run

```bash
javac KnapsackSolver.java
java KnapsackSolver
```

## Sample run

Input: capacity `50`, then three items — Gold Bar (weight 10, value 60), Silver Bar (weight 20, value 100), Diamond Box (weight 30, value 120).

```
=== 0/1 Knapsack Solver ===
Pick the most valuable set of items that fits in your bag.

Bag capacity (max total weight): 50
How many items are there? 3

Item 1:
  Name: Gold Bar
  Weight: 10
  Value: 60

Item 2:
  Name: Silver Bar
  Weight: 20
  Value: 100

Item 3:
  Name: Diamond Box
  Weight: 30
  Value: 120

=== Best combination ===
  - Silver Bar (weight 20, value 100)
  - Diamond Box (weight 30, value 120)
Total weight: 50 / 50
Total value:  220
```

Note that greedily taking the Gold Bar first would give only 60 + 100 = 160 (or 60 + 120 = 180); the DP table finds the true optimum of 220.
