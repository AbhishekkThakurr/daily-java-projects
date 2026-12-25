# Day 43: Merkle Tree

A Merkle (hash) tree built over five sample transactions. Each transaction is hashed with SHA-256 to form a leaf, pairs of hashes are hashed together level by level (duplicating the last hash when a level has an odd count), and the single hash left at the top is the Merkle root — a fingerprint of the whole set.

The program then generates an inclusion proof for one transaction (the sibling hash at each level), verifies that proof against the root, and shows that changing the transaction amount makes verification fail. This is how blockchains and file-sync systems prove one item belongs to a large set without sending the whole set.

## Concepts used

- Merkle tree construction (leaf hashing, pairwise parent hashing, odd-node duplication)
- SHA-256 via `MessageDigest`, hex encoding of hash bytes
- Inclusion proofs: sibling hashes with left/right position
- `record` for a proof step, `List<List<String>>` for tree levels, input validation

## How to run

```bash
javac MerkleTree.java
java MerkleTree
```

## Sample run

```text
Transactions:
  0: Asha pays Ravi 500
  1: Ravi pays Meena 200
  2: Meena pays Kabir 150
  3: Kabir pays Asha 75
  4: Asha pays Meena 300

Leaves:
  54c375feee5e68a1...
  44cd87a936bbc57c...
  ddff1706725c8132...
  4aa24d898cc25810...
  1a2b46902f8b45e2...
Level 1:
  2e70654119388e59...
  06a726ab3e0629bd...
  d7fad0f5b59114d4...
Level 2:
  de90a89524c0cabc...
  13a488412eba1a25...
Root  :
  2cc19721bcfbf1a2...

Merkle root: 2cc19721bcfbf1a2f20761fa12291933f3a33f884f6de5ed3965ff0f27107b34

Inclusion proof for transaction 2 ("Meena pays Kabir 150"):
  sibling 4aa24d898cc25810... (right)
  sibling 2e70654119388e59... (left)
  sibling 13a488412eba1a25... (right)
Proof verifies against root: true
Tampered transaction ("Meena pays Kabir 1500") verifies: false
```
