# Day 26: Union-Find Network

A small Java program that models connections between people and answers
questions like "are these two people in the same group?" — even when they
are only linked through other people.

## What it does

- Connect two people, merging their groups into one.
- Check whether two people belong to the same group.
- Show every group that has formed so far.
- New names are added automatically the first time they are used.

## Concepts used

- Disjoint Set Union (Union-Find) data structure
- Path compression in `find()` for near-constant-time lookups
- Union by rank to keep the trees shallow
- `HashMap` to map names to numeric ids
- `ArrayList` for parent and rank storage
- `LinkedHashMap` and `computeIfAbsent` to build the group listing
- Recursion, switch expressions, and `Scanner` input validation

## How to run

```bash
javac UnionFindNetwork.java
java UnionFindNetwork
```

## Sample run

Connecting Aarav–Ishita, Ishita–Priya, and Rahul–Sneha, then checking
connections and listing the groups:

```text
=== Union-Find Network ===

1. Connect two people
2. Check if two people are connected
3. Show all groups
4. Exit
Enter your choice: 1
First name: Aarav
Second name: Ishita
Aarav and Ishita are now connected.
...
Enter your choice: 2
First name: Aarav
Second name: Priya
Yes, Aarav and Priya are in the same group.
...
Enter your choice: 2
First name: Aarav
Second name: Rahul
No, Aarav and Rahul are in different groups.
...
Enter your choice: 3
Groups (2):
  1. Aarav, Ishita, Priya
  2. Rahul, Sneha
...
Enter your choice: 4
Goodbye!
```
