# Day 34: A* Maze Path Finder

Finds the shortest path through a grid maze using the A* search algorithm, then prints the maze with the route marked.

## What it does

- Represents a maze as a 2D `char` grid: `S` start, `G` goal, `#` wall, `.` open cell.
- Runs A* from the start to the goal, always expanding the cell with the lowest `f = g + h` score, where `g` is the real cost travelled so far and `h` is the Manhattan-distance estimate to the goal.
- Reconstructs the shortest path from the recorded parent of each cell and prints it marked with `*`, along with the path length, how many cells A* explored, and the full route as coordinates.
- Reports `No path found.` if the goal is unreachable.

## Concepts used

- A* search with a Manhattan-distance heuristic
- `PriorityQueue` as the open set, ordered by `f` score with a `Comparator`
- `HashMap` for best-known nodes and parent (`cameFrom`) tracking
- `HashSet` for the closed (already expanded) set
- 2D arrays, direction arrays for 4-direction movement, path reconstruction

## How to run

```bash
javac AStarMazePathFinder.java
java AStarMazePathFinder
```

## Sample run

```text
Maze (S = start, G = goal, # = wall):
S . . # . . .
. # . # . # .
. # . . . # .
. . . # . . .
# # . # # # .
. . . . . . G

Shortest path (*):
S . . # . . .
* # . # . # .
* # . . . # .
* * * # . . .
# # * # # # .
. . * * * * G

Path length: 11 steps (12 cells)
Cells explored by A*: 22
Route: (0,0) -> (1,0) -> (2,0) -> (3,0) -> (3,1) -> (3,2) -> (4,2) -> (5,2) -> (5,3) -> (5,4) -> (5,5) -> (5,6)
```
