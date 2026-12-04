# Day 22: Trie Autocomplete

A Trie (prefix tree) built from scratch in Java, with a small menu-driven demo. Each node holds one character, and words that share a prefix share the same path from the root. That makes prefix search fast: typing "app" can instantly suggest "apple", "application", and "apply" — exactly how search-box autocomplete works.

## What it does

- Starts with twelve sample words (apple, app, application, apply, banana, band, cat, car, card, care, java, javascript) so the trie is ready to explore
- Inserts a new word (duplicates are detected and ignored, since a trie stores each word once)
- Searches for a whole word and reports whether it was found
- Deletes a word, pruning nodes that are no longer needed while keeping shared prefixes intact
- Autocomplete: given a prefix, lists every stored word starting with it, in alphabetical order
- Lists all words in alphabetical order and shows the total word count
- Normalises input to lowercase and validates it, so empty entries, words with numbers or symbols, and wrong menu choices do not crash the program

## Concepts used

- Trie / prefix tree: one node per character, `isEndOfWord` flag to mark complete words
- `HashMap<Character, TrieNode>` children per node, with `computeIfAbsent` for insert
- Recursion for word collection (autocomplete) and node pruning on delete
- `StringBuilder` backtracking to rebuild words during traversal
- `ArrayList` + `Collections.sort` for alphabetical suggestions
- `String` methods: `trim`, `toLowerCase`, `charAt`, and `String.join` for output
- `Scanner` input with validation and `switch` expressions
- Encapsulation: the root node and word counter stay private, with public methods as the only way in

## How to run

```bash
javac TrieAutocomplete.java
java TrieAutocomplete
```

## Sample run

```text
=== Trie Autocomplete ===
Started with 12 words: apple, app, application, apply, banana, band, cat, car, card, care, java, javascript
----------------------------------------
1. Insert a word
2. Search for a word
3. Delete a word
4. Autocomplete (suggestions for a prefix)
5. List all words
6. Show info (total words)
7. Exit
Enter your choice: All words (12): app, apple, application, apply, banana, band, car, card, care, cat, java, javascript
1. Insert a word
2. Search for a word
3. Delete a word
4. Autocomplete (suggestions for a prefix)
5. List all words
6. Show info (total words)
7. Exit
Enter your choice: Enter prefix: Suggestions for "app" (4): app, apple, application, apply
1. Insert a word
2. Search for a word
3. Delete a word
4. Autocomplete (suggestions for a prefix)
5. List all words
6. Show info (total words)
7. Exit
Enter your choice: Enter word to search: "java" found in the trie.
1. Insert a word
2. Search for a word
3. Delete a word
4. Autocomplete (suggestions for a prefix)
5. List all words
6. Show info (total words)
7. Exit
Enter your choice: Enter word to insert: Inserted "python".
1. Insert a word
2. Search for a word
3. Delete a word
4. Autocomplete (suggestions for a prefix)
5. List all words
6. Show info (total words)
7. Exit
Enter your choice: Enter word to delete: Deleted "band".
1. Insert a word
2. Search for a word
3. Delete a word
4. Autocomplete (suggestions for a prefix)
5. List all words
6. Show info (total words)
7. Exit
Enter your choice: Total words: 12
1. Insert a word
2. Search for a word
3. Delete a word
4. Autocomplete (suggestions for a prefix)
5. List all words
6. Show info (total words)
7. Exit
Enter your choice: Goodbye!
```
