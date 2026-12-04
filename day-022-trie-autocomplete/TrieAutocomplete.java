import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

/**
 * Day 22: Trie Autocomplete
 *
 * A Trie (prefix tree) built from scratch in Java. Each node holds one
 * character, and words that share a prefix share the same path from the
 * root. That makes prefix search fast: typing "app" can instantly suggest
 * "apple", "application", and "apply" — exactly how search-box
 * autocomplete works.
 */
public class TrieAutocomplete {

    private static class TrieNode {
        Map<Character, TrieNode> children = new HashMap<>();
        boolean isEndOfWord;
    }

    private final TrieNode root = new TrieNode();
    private int wordCount;

    // ---------------- Helpers ----------------

    private String normalize(String word) {
        if (word == null) {
            return null;
        }
        String cleaned = word.trim().toLowerCase();
        if (cleaned.isEmpty()) {
            return null;
        }
        for (int i = 0; i < cleaned.length(); i++) {
            char c = cleaned.charAt(i);
            if (c < 'a' || c > 'z') {
                return null;
            }
        }
        return cleaned;
    }

    private TrieNode findNode(String prefix) {
        TrieNode node = root;
        for (int i = 0; i < prefix.length(); i++) {
            node = node.children.get(prefix.charAt(i));
            if (node == null) {
                return null;
            }
        }
        return node;
    }

    private void collectWords(TrieNode node, StringBuilder current, List<String> results) {
        if (node.isEndOfWord) {
            results.add(current.toString());
        }
        for (Map.Entry<Character, TrieNode> entry : node.children.entrySet()) {
            current.append(entry.getKey());
            collectWords(entry.getValue(), current, results);
            current.deleteCharAt(current.length() - 1);
        }
    }

    // ---------------- Insert ----------------

    public boolean insert(String word) {
        String cleaned = normalize(word);
        if (cleaned == null || search(cleaned)) {
            return false;
        }
        TrieNode node = root;
        for (int i = 0; i < cleaned.length(); i++) {
            node = node.children.computeIfAbsent(cleaned.charAt(i), c -> new TrieNode());
        }
        node.isEndOfWord = true;
        wordCount++;
        return true;
    }

    // ---------------- Search ----------------

    public boolean search(String word) {
        String cleaned = normalize(word);
        if (cleaned == null) {
            return false;
        }
        TrieNode node = findNode(cleaned);
        return node != null && node.isEndOfWord;
    }

    public boolean startsWith(String prefix) {
        String cleaned = normalize(prefix);
        if (cleaned == null) {
            return false;
        }
        return findNode(cleaned) != null;
    }

    // ---------------- Autocomplete ----------------

    public List<String> autocomplete(String prefix) {
        String cleaned = normalize(prefix);
        List<String> results = new ArrayList<>();
        if (cleaned == null) {
            return results;
        }
        TrieNode node = findNode(cleaned);
        if (node == null) {
            return results;
        }
        collectWords(node, new StringBuilder(cleaned), results);
        Collections.sort(results);
        return results;
    }

    public List<String> getAllWords() {
        List<String> results = new ArrayList<>();
        collectWords(root, new StringBuilder(), results);
        Collections.sort(results);
        return results;
    }

    public int countWordsWithPrefix(String prefix) {
        return autocomplete(prefix).size();
    }

    // ---------------- Delete ----------------

    public boolean delete(String word) {
        String cleaned = normalize(word);
        if (cleaned == null || !search(cleaned)) {
            return false;
        }
        delete(root, cleaned, 0);
        wordCount--;
        return true;
    }

    private boolean delete(TrieNode node, String word, int index) {
        if (index == word.length()) {
            node.isEndOfWord = false;
            return node.children.isEmpty();
        }
        char c = word.charAt(index);
        TrieNode child = node.children.get(c);
        if (child == null) {
            return false;
        }
        boolean shouldDeleteChild = delete(child, word, index + 1);
        if (shouldDeleteChild) {
            node.children.remove(c);
            return !node.isEndOfWord && node.children.isEmpty();
        }
        return false;
    }

    // ---------------- Info ----------------

    public int size() {
        return wordCount;
    }

    public boolean isEmpty() {
        return wordCount == 0;
    }

    // ---------------- Demo ----------------

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        TrieAutocomplete trie = new TrieAutocomplete();

        // Start with a few words so the trie is ready to explore.
        String[] starter = {"apple", "app", "application", "apply", "banana", "band",
                "cat", "car", "card", "care", "java", "javascript"};
        for (String word : starter) {
            trie.insert(word);
        }

        System.out.println("=== Trie Autocomplete ===");
        System.out.println("Started with 12 words: apple, app, application, apply, banana, band, cat, car, card, care, java, javascript");
        System.out.println("----------------------------------------");

        boolean running = true;
        while (running) {
            System.out.println("1. Insert a word");
            System.out.println("2. Search for a word");
            System.out.println("3. Delete a word");
            System.out.println("4. Autocomplete (suggestions for a prefix)");
            System.out.println("5. List all words");
            System.out.println("6. Show info (total words)");
            System.out.println("7. Exit");
            System.out.print("Enter your choice: ");

            String choice = sc.nextLine().trim();
            switch (choice) {
                case "1" -> {
                    String word = readWord(sc, "Enter word to insert: ");
                    if (word != null) {
                        if (trie.search(word)) {
                            System.out.println("\"" + word + "\" is already in the trie (duplicates are ignored).");
                        } else if (trie.insert(word)) {
                            System.out.println("Inserted \"" + word + "\".");
                        } else {
                            System.out.println("Please enter a word using letters only (a-z).");
                        }
                    }
                }
                case "2" -> {
                    String word = readWord(sc, "Enter word to search: ");
                    if (word != null) {
                        System.out.println(trie.search(word)
                                ? "\"" + word + "\" found in the trie."
                                : "\"" + word + "\" not found in the trie.");
                    }
                }
                case "3" -> {
                    String word = readWord(sc, "Enter word to delete: ");
                    if (word != null) {
                        System.out.println(trie.delete(word)
                                ? "Deleted \"" + word + "\"."
                                : "\"" + word + "\" was not in the trie, nothing deleted.");
                    }
                }
                case "4" -> {
                    String prefix = readWord(sc, "Enter prefix: ");
                    if (prefix != null) {
                        List<String> suggestions = trie.autocomplete(prefix);
                        if (suggestions.isEmpty()) {
                            System.out.println("No suggestions for \"" + prefix + "\".");
                        } else {
                            System.out.println("Suggestions for \"" + prefix + "\" (" + suggestions.size() + "): "
                                    + String.join(", ", suggestions));
                        }
                    }
                }
                case "5" -> {
                    if (trie.isEmpty()) {
                        System.out.println("The trie is empty.");
                    } else {
                        System.out.println("All words (" + trie.size() + "): "
                                + String.join(", ", trie.getAllWords()));
                    }
                }
                case "6" -> System.out.println("Total words: " + trie.size());
                case "7" -> {
                    running = false;
                    System.out.println("Goodbye!");
                }
                default -> System.out.println("Invalid choice. Please enter 1 to 7.");
            }
        }
        sc.close();
    }

    private static String readWord(Scanner sc, String prompt) {
        System.out.print(prompt);
        String line = sc.nextLine().trim().toLowerCase();
        if (line.isEmpty()) {
            System.out.println("Please enter a word.");
            return null;
        }
        return line;
    }
}
