# Day 24: Dijkstra Shortest Path Finder

A weighted city road map in Java where every road carries a distance in kilometres. The program finds the cheapest route between two cities with Dijkstra's algorithm and lists the shortest distance from one city to every other city — the same core idea behind Google Maps routing, network packet routing, and flight-connection searches.

## What it does

- Starts with a sample weighted map of 8 cities (Delhi, Jaipur, Agra, Lucknow, Patna, Udaipur, Ahmedabad, Mumbai) so it works immediately
- Adds a new city, or a two-way road with a distance in km (adding the same road again updates its distance)
- Shows the full map as an adjacency list with distances, sorted alphabetically
- Shortest route (Dijkstra): prints the route with the minimum total kilometres, or reports when no route exists
- All distances: prints the shortest distance from a start city to every city, nearest first, marking unreachable cities
- Validates input, so empty names, a road from a city to itself, and non-positive distances do not crash the program

## Concepts used

- Weighted graph as an adjacency list: `HashMap<String, List<Edge>>`, with a `record Edge(String to, int distanceKm)`
- Dijkstra's algorithm: a `HashMap` of best-known distances, a `HashSet` of settled cities, and a parent map to rebuild the shortest path
- `PriorityQueue` as a min-heap ordered by distance with `Comparator.comparingInt`, including the stale-entry skip for outdated queue entries
- `ArrayList`, `Collections.sort`, and `Collections.reverse` for ordering and path reconstruction
- `String.join` for clean route output, `Scanner` input with validation (`Integer.parseInt` in a try-catch), and `switch` expressions
- Encapsulation: the adjacency map stays private, with public methods as the only way in

## How to run

```bash
javac DijkstraPathFinder.java
java DijkstraPathFinder
```

## Sample run

```text
=== Dijkstra Shortest Path Finder ===
Sample weighted map loaded with 8 cities.

1. Add city
2. Add road between two cities (with distance)
3. Show map
4. Shortest route by distance (Dijkstra)
5. Distances to all cities from a start city
6. Exit
Choose an option: Agra -> Delhi (230 km), Jaipur (240 km), Lucknow (335 km)
Ahmedabad -> Jaipur (660 km), Mumbai (530 km), Udaipur (260 km)
Delhi -> Agra (230 km), Jaipur (280 km), Lucknow (555 km)
Jaipur -> Agra (240 km), Ahmedabad (660 km), Delhi (280 km), Udaipur (400 km)
Lucknow -> Agra (335 km), Delhi (555 km), Patna (530 km)
Mumbai -> Ahmedabad (530 km)
Patna -> Lucknow (530 km)
Udaipur -> Ahmedabad (260 km), Jaipur (400 km)

1. Add city
2. Add road between two cities (with distance)
3. Show map
4. Shortest route by distance (Dijkstra)
5. Distances to all cities from a start city
6. Exit
Choose an option: Start city: Destination city: Shortest route (1470 km): Delhi -> Jaipur -> Ahmedabad -> Mumbai

1. Add city
2. Add road between two cities (with distance)
3. Show map
4. Shortest route by distance (Dijkstra)
5. Distances to all cities from a start city
6. Exit
Choose an option: Start city: Distances from Delhi:
  Delhi: 0 km
  Agra: 230 km
  Jaipur: 280 km
  Lucknow: 555 km
  Udaipur: 680 km
  Ahmedabad: 940 km
  Patna: 1085 km
  Mumbai: 1470 km

1. Add city
2. Add road between two cities (with distance)
3. Show map
4. Shortest route by distance (Dijkstra)
5. Distances to all cities from a start city
6. Exit
Choose an option: Start city: Destination city: Shortest route (1085 km): Delhi -> Lucknow -> Patna

1. Add city
2. Add road between two cities (with distance)
3. Show map
4. Shortest route by distance (Dijkstra)
5. Distances to all cities from a start city
6. Exit
Choose an option: Goodbye!
```
