# Day 25 — LRU Cache

A small, complete **Least Recently Used (LRU) cache** in Java.

When the cache is full and a new item arrives, the item that has not been
used for the longest time is thrown out automatically — the same idea behind
web browser caches, database buffer pools, and in-memory caches like Redis.

## What it covers

- **Generics** — `LruCache<K, V>` works with any key and value types.
- **LinkedHashMap in access-order mode** — every `get()` or `put()` moves
  that key to the end, so the first entry is always the least recently used.
- **`removeEldestEntry()` override** — the eviction rule: drop the eldest
  entry as soon as the size passes the capacity.
- **Anonymous inner class** — the `LinkedHashMap` subclass is created inline.
- **Switch expressions** — the interactive command loop (`put` / `get` /
  `show` / `quit`).
- **Input validation** — capacity must be positive; commands are checked
  before use.

## How to run

```bash
javac LruCache.java
java LruCache
```

## Commands

| Command             | What it does                                   |
| ------------------- | ---------------------------------------------- |
| `put <key> <value>` | Store a pair (evicts the LRU entry if full)    |
| `get <key>`         | Read a value — a hit also marks it recently used |
| `show`              | Print the cache, oldest (LRU) first            |
| `quit`              | Exit                                           |

## Sample run

```
=== LRU Cache Demo (capacity 3) ===
Commands: put <key> <value> | get <key> | show | quit

After put A, B, C:  {A=Apple, B=Banana, C=Cherry}
After get A:        {B=Banana, C=Cherry, A=Apple}
After put D:        {C=Cherry, A=Apple, D=Dates}   <- B evicted

> get B
MISS: B is not in the cache
> put E Elderberry
Stored. Cache: {A=Apple, D=Dates, E=Elderberry}
> show
Cache (3/3): {A=Apple, D=Dates, E=Elderberry}
> get A
HIT: A = Apple
> quit
Goodbye!
```

Notice the order in the map: after `get A`, A moved to the end, so when D
was added, B — the least recently used — was evicted. After `put E`,
C was evicted the same way.
