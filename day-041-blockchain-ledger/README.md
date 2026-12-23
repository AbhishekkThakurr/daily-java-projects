# Day 41: Blockchain Ledger

A tiny blockchain in one Java file. Each block stores some data (for example a
transaction), the hash of the previous block, and its own SHA-256 hash. A small
proof-of-work step — the hash must start with two zeroes — means creating a
block takes a little computing effort, and because every block points at the
previous block's hash, secretly editing any old block breaks the chain. The
built-in validator detects that tampering.

## What it does

- Starts with a mined **genesis block** (block #0).
- **Add a block** — type any data; the block is mined by trying nonce values
  until its SHA-256 hash starts with `00`.
- **View the chain** — prints every block's data, nonce, previous hash and hash,
  so you can see how each block links to the one before it.
- **Validate the chain** — recomputes every hash, checks every previous-hash
  link, and checks the proof of work on every block.
- **Tamper demo** — secretly edits a block's data without recomputing its hash
  (like an attacker would), so you can watch validation fail afterwards.

## Concepts used

- SHA-256 hashing with `MessageDigest` and hex encoding
- Proof of work: nonce search against a difficulty target
- Hash linking between blocks (previous-hash pointers)
- Nested classes, `ArrayList`, encapsulation
- `Scanner` menu loop with switch expressions and input validation

## How to run

```bash
javac BlockchainLedger.java
java BlockchainLedger
```

## Sample run

Hashes and nonce counts differ on every run because each block includes its
creation timestamp.

```text
=== Blockchain Ledger ===
Genesis block mined. Difficulty: hash must start with 00

1) Add a block
2) View the chain
3) Validate the chain
4) Tamper demo (edit a block without re-hashing)
5) Exit
Choose an option: 1
Enter block data (e.g. a transaction): Thakur pays 50 coins to Ravi
Block #1 mined after 113 nonce attempts.
Hash: 00709edc1b9a25e6564576cedf93697da2beb7b8b6dbbe8eaf9165cefae90ae8

Choose an option: 1
Enter block data (e.g. a transaction): Ravi pays 20 coins to Sana
Block #2 mined after 117 nonce attempts.
Hash: 00fa4b9ca1a78e2b5534e8b65352a7ef12a409fefd8eefbbc3fb2de71bb90a6a

Choose an option: 2
Block #0
  data         : Genesis block
  nonce        : 447
  previous hash: 0
  hash         : 0018defd8cf59d783277adcbc36ba709c407f4661e5ae14a85f9e66c7a3714a8

Block #1
  data         : Thakur pays 50 coins to Ravi
  nonce        : 113
  previous hash: 0018defd8cf59d783277adcbc36ba709c407f4661e5ae14a8
  hash         : 00709edc1b9a25e6564576cedf93697da2beb7b8b6dbbe8eaf9165cefae90ae8

Block #2
  data         : Ravi pays 20 coins to Sana
  nonce        : 117
  previous hash: 00709edc1b9a25e6564576cedf93697da2beb7b8b6dbbe8eaf9165cefae90ae8
  hash         : 00fa4b9ca1a78e2b5534e8b65352a7ef12a409fefd8eefbbc3fb2de71bb90a6a

Choose an option: 3
Chain is VALID: every hash, link and proof of work checks out.

Choose an option: 4
Which block index to tamper with (1-2)? 1
New (fake) data for block #1: Thakur pays 5000 coins to Ravi
Block #1 edited secretly. Now choose option 3 to validate.

Choose an option: 3
Chain is INVALID: a block was changed after it was mined!

Choose an option: 5
Goodbye.
```
