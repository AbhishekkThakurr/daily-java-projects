# Day 27: Huffman Coding

A small Java program that compresses text with Huffman coding: characters
that appear often get short binary codes, rare characters get longer ones,
so the encoded text uses far fewer bits than plain 8-bit characters.

## What it does

- Counts how often each character appears in the input text.
- Builds a Huffman tree by repeatedly merging the two least frequent nodes.
- Assigns each character a prefix code (`0` for a left edge, `1` for right).
- Encodes the text, decodes it back, and checks the round trip is exact.
- Reports the size saving against plain 8-bit characters.
- Handles the edge cases of empty input and a single distinct character.

## Concepts used

- Greedy algorithm (always merge the two smallest frequencies)
- `PriorityQueue` as a min-heap, with a sequence tie-breaker for stable results
- Binary tree nodes with recursion for code building
- `HashMap` for character frequencies and codes, `Map.merge` for counting
- `Comparator` chaining (`comparingInt`, `thenComparingInt`, `reversed`)
- `StringBuilder` for building the encoded and decoded text

## How to run

```bash
javac HuffmanCoding.java
java HuffmanCoding
```

## Sample run

```text
=== Huffman Coding ===
Enter text to compress: banana bandana

Character codes (frequent characters get shorter codes):
  'a'          freq 6   code 0
  'n'          freq 4   code 10
  'b'          freq 2   code 110
  ' ' (space)  freq 1   code 1110
  'd'          freq 1   code 1111

Encoded bits : 1100100100111011001011110100
Decoded text : banana bandana
Round trip OK: true
Size: 112 bits (plain 8-bit chars) -> 28 bits (Huffman), 75.0% smaller
```
