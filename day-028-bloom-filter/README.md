# Day 28 — Bloom Filter Username Checker

A Bloom filter that answers "is this username maybe already taken?" using
only a bit array — no stored usernames at all.

A Bloom filter is a space-efficient probabilistic set:

- **"Definitely available"** is always correct (no false negatives, ever).
- **"Possibly taken"** is usually correct, but can rarely be a false
  positive — so a real system would confirm against the database only in
  that case, skipping the database lookup for most available names.

The filter sizes itself from the expected number of items and the target
false-positive rate using the standard formulas
`m = -n·ln(p) / (ln 2)²` bits and `k = (m/n)·ln 2` hash functions.
For 1,000 usernames at a 1% false-positive rate that is 9,586 bits
(about 1.2 KB) and 7 hash positions per name.

## Concepts used

- Bloom filter (probabilistic set membership, false positives vs false negatives)
- `BitSet` for compact bit storage
- Double hashing — deriving k positions from two hash values: `(h1 + i·h2) mod m`
- FNV-1a 64-bit hashing with a splitmix64-style finalizer
- Sizing maths with `Math.log`, `Math.ceil`, and `Math.floorMod`
- Estimated false-positive rate from the current fill level: `(setBits / m)^k`
- Menu loop with `Scanner` input and validation

## How to run

```bash
javac BloomFilter.java
java BloomFilter
```

Six usernames (`thakur`, `abhishek`, `admin`, `root`, `lucifer`, `devops`)
are preloaded. Use the menu to check a username, add one, or view the
filter's stats.

## Sample run

```text
=== Bloom Filter Username Checker ===
Filter: 9586 bits, 7 hash functions, 6 usernames preloaded.
'Possibly taken' may rarely be a false positive; 'definitely available' is always correct.

1) Check username
2) Add username
3) Filter stats
4) Exit
Choose an option: 1
Username to check: thakur
'thakur' is possibly taken (check the real database to be sure).

1) Check username
2) Add username
3) Filter stats
4) Exit
Choose an option: 1
Username to check: newstudent
'newstudent' is definitely available.

1) Check username
2) Add username
3) Filter stats
4) Exit
Choose an option: 2
Username to add: newstudent
Added 'newstudent'.

1) Check username
2) Add username
3) Filter stats
4) Exit
Choose an option: 1
Username to check: newstudent
'newstudent' is possibly taken (check the real database to be sure).

1) Check username
2) Add username
3) Filter stats
4) Exit
Choose an option: 3
Items added: 7 | Bits set: 49/9586 | Estimated false-positive rate: 0.0000%

1) Check username
2) Add username
3) Filter stats
4) Exit
Choose an option: 4
Goodbye!
```
