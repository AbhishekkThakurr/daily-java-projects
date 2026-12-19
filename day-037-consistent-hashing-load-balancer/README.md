# Day 37: Consistent Hashing Load Balancer

A small load balancer that assigns keys (for example user ids or cache
keys) to servers using **consistent hashing** — the technique behind
distributed caches and databases such as Memcached, Cassandra and
Dynamo-style stores.

## What it does

- Places three servers (`server-A`, `server-B`, `server-C`) on a hash ring.
- Each server gets 100 **virtual nodes** on the ring, so its share of
  keys is spread over many small arcs and the load stays even.
- A key is hashed and assigned to the first server found clockwise
  from the key's position, wrapping around the end of the ring.
- Menu options let you look up the server for any key, add a server,
  remove a server, and run a distribution demo over 1,000 keys.
- The demo also shows the main benefit: when a new server joins, only
  about a quarter of the keys move (roughly `1 / (n + 1)`), instead of
  almost every key moving as with `hash(key) % numberOfServers`.

## Concepts used

- Consistent hashing and virtual nodes
- `TreeMap` as a sorted hash ring (`ceilingEntry`, `firstEntry`)
- MD5 hashing with `MessageDigest` to map strings onto the ring
- `LinkedHashSet`, `HashMap`, `ArrayList`
- Switch expressions, try-with-resources, input validation

## How to run

```bash
javac ConsistentHashingLoadBalancer.java
java ConsistentHashingLoadBalancer
```

## Sample run

```text
=== Consistent Hashing Load Balancer ===
Servers: [server-A, server-B, server-C] (300 virtual nodes)
1. Find server for a key
2. Add a server
3. Remove a server
4. Show key distribution demo
0. Exit
Choose an option: 1
Enter a key (for example a user id): user-42
Key "user-42" -> server-C

=== Consistent Hashing Load Balancer ===
Servers: [server-A, server-B, server-C] (300 virtual nodes)
1. Find server for a key
2. Add a server
3. Remove a server
4. Show key distribution demo
0. Exit
Choose an option: 4
Distribution of 1,000 keys:
  server-A      310 keys (31.0%)
  server-C      314 keys (31.4%)
  server-B      376 keys (37.6%)
If one more server joined, only 253 of 1,000 keys (25.3%) would move.
With hash % serverCount, almost every key would move instead.
```
