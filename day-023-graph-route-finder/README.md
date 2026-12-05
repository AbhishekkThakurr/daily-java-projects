# Day 23: Graph Route Finder (BFS / DFS)

A small city road map built as an undirected graph in Java. Cities are nodes and roads are edges. The program finds the shortest route (fewest hops) between two cities with Breadth-First Search and lists every city reachable from a start city with Depth-First Search — the same two traversals behind maps, network routing, and "friends of friends" features.

## What it does

- Starts with a sample map of 8 cities (Delhi, Jaipur, Agra, Lucknow, Patna, Udaipur, Ahmedabad, Mumbai) so it works immediately
- Adds a new city, or a road between any two cities (roads work both ways, duplicates are ignored)
- Shows the full map as an adjacency list, sorted alphabetically
- Shortest route (BFS): prints the route with the minimum number of hops, or reports when no route exists
- Reachable cities (DFS): lists every city reachable from a start city, in visit order
- Validates input, so empty names, a road from a city to itself, and wrong menu choices do not crash the program

## Concepts used

- Graph as an adjacency list: `HashMap<String, List<String>>`, with `putIfAbsent` for adding cities
- Breadth-First Search with a `Queue` (`ArrayDeque`), a `HashSet` of visited nodes, and a parent map to rebuild the shortest path
- Depth-First Search with recursion and a visited set
- `ArrayList`, `Collections.sort`, and `Collections.reverse` for ordering and path reconstruction
- `String.join` for clean route output, `Scanner` input with validation, and `switch` expressions
- Encapsulation: the adjacency map stays private, with public methods as the only way in

## How to run

```bash
javac GraphRouteFinder.java
java GraphRouteFinder
```

## Sample run

```text
=== Graph Route Finder (BFS / DFS) ===
Sample map loaded with 8 cities.

1. Add city
2. Add road between two cities
3. Show map
4. Shortest route (BFS)
5. Reachable cities (DFS)
6. Exit
Choose an option: Agra -> [Jaipur, Lucknow]
Ahmedabad -> [Mumbai, Udaipur]
Delhi -> [Jaipur, Lucknow]
Jaipur -> [Agra, Delhi, Udaipur]
Lucknow -> [Agra, Delhi, Patna]
Mumbai -> [Ahmedabad]
Patna -> [Lucknow]
Udaipur -> [Ahmedabad, Jaipur]

1. Add city
2. Add road between two cities
3. Show map
4. Shortest route (BFS)
5. Reachable cities (DFS)
6. Exit
Choose an option: Start city: Destination city: Shortest route (4 hops): Delhi -> Jaipur -> Udaipur -> Ahmedabad -> Mumbai

1. Add city
2. Add road between two cities
3. Show map
4. Shortest route (BFS)
5. Reachable cities (DFS)
6. Exit
Choose an option: Start city: Reachable from Delhi (8 cities): Delhi, Jaipur, Agra, Lucknow, Patna, Udaipur, Ahmedabad, Mumbai

1. Add city
2. Add road between two cities
3. Show map
4. Shortest route (BFS)
5. Reachable cities (DFS)
6. Exit
Choose an option: Start city: Destination city: Shortest route (2 hops): Delhi -> Lucknow -> Patna

1. Add city
2. Add road between two cities
3. Show map
4. Shortest route (BFS)
5. Reachable cities (DFS)
6. Exit
Choose an option: Goodbye!
```
