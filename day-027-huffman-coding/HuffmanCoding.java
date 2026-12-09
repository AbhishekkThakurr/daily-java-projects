import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Scanner;

/**
 * Day 27: Huffman Coding
 *
 * Builds a Huffman tree from the character frequencies of a piece of text,
 * gives frequent characters shorter binary codes, then encodes the text
 * and decodes it back to prove nothing was lost.
 */
public class HuffmanCoding {

    /** One node of the Huffman tree: a leaf holds a character. */
    private static final class Node {
        final char ch;          // meaningful only for leaves
        final int frequency;
        final int sequence;     // tie-breaker so results are deterministic
        final Node left;
        final Node right;

        Node(char ch, int frequency, int sequence) {
            this.ch = ch;
            this.frequency = frequency;
            this.sequence = sequence;
            this.left = null;
            this.right = null;
        }

        Node(Node left, Node right, int sequence) {
            this.ch = '\0';
            this.frequency = left.frequency + right.frequency;
            this.sequence = sequence;
            this.left = left;
            this.right = right;
        }

        boolean isLeaf() {
            return left == null && right == null;
        }
    }

    /** Count how often each character appears, keeping first-seen order. */
    static Map<Character, Integer> countFrequencies(String text) {
        Map<Character, Integer> frequencies = new HashMap<>();
        for (char c : text.toCharArray()) {
            frequencies.merge(c, 1, Integer::sum);
        }
        return frequencies;
    }

    /**
     * Greedy tree building: repeatedly merge the two least frequent nodes
     * until only the root remains. A PriorityQueue (min-heap) always hands
     * back the smallest-frequency node first.
     */
    static Node buildTree(Map<Character, Integer> frequencies) {
        PriorityQueue<Node> heap = new PriorityQueue<>(
                Comparator.comparingInt((Node n) -> n.frequency)
                        .thenComparingInt(n -> n.sequence));

        int sequence = 0;
        // Sort leaves by character first so equal frequencies are stable.
        List<Map.Entry<Character, Integer>> entries = new ArrayList<>(frequencies.entrySet());
        entries.sort(Map.Entry.comparingByKey());
        for (Map.Entry<Character, Integer> entry : entries) {
            heap.add(new Node(entry.getKey(), entry.getValue(), sequence++));
        }

        if (heap.size() == 1) {
            // Single distinct character: the leaf is the whole tree and
            // buildCodes gives it the one-bit code "0".
            return heap.poll();
        }

        while (heap.size() > 1) {
            Node first = heap.poll();
            Node second = heap.poll();
            heap.add(new Node(first, second, sequence++));
        }
        return heap.poll();
    }

    /** Walk the tree: left edge adds '0', right edge adds '1'. */
    static void buildCodes(Node node, String prefix, Map<Character, String> codes) {
        if (node.isLeaf()) {
            codes.put(node.ch, prefix.isEmpty() ? "0" : prefix);
            return;
        }
        buildCodes(node.left, prefix + "0", codes);
        buildCodes(node.right, prefix + "1", codes);
    }

    static String encode(String text, Map<Character, String> codes) {
        StringBuilder encoded = new StringBuilder();
        for (char c : text.toCharArray()) {
            encoded.append(codes.get(c));
        }
        return encoded.toString();
    }

    /** Walk the tree bit by bit; reaching a leaf emits one character. */
    static String decode(String bits, Node root) {
        if (root.isLeaf()) {
            // One distinct character: every bit stands for that character.
            return String.valueOf(root.ch).repeat(bits.length());
        }
        StringBuilder decoded = new StringBuilder();
        Node current = root;
        for (char bit : bits.toCharArray()) {
            current = (bit == '0') ? current.left : current.right;
            if (current.isLeaf()) {
                decoded.append(current.ch);
                current = root;
            }
        }
        return decoded.toString();
    }

    private static String displayChar(char c) {
        return c == ' ' ? "' ' (space)" : "'" + c + "'";
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        System.out.println("=== Huffman Coding ===");
        System.out.print("Enter text to compress: ");
        String text = scanner.nextLine();

        if (text.isEmpty()) {
            System.out.println("Nothing to compress: the text is empty.");
            return;
        }

        Map<Character, Integer> frequencies = countFrequencies(text);
        Node root = buildTree(frequencies);
        Map<Character, String> codes = new HashMap<>();
        buildCodes(root, "", codes);

        System.out.println();
        System.out.println("Character codes (frequent characters get shorter codes):");
        List<Character> characters = new ArrayList<>(codes.keySet());
        characters.sort(Comparator
                .comparingInt((Character c) -> frequencies.get(c)).reversed()
                .thenComparingInt(c -> c));
        for (char c : characters) {
            System.out.printf("  %-12s freq %-3d code %s%n",
                    displayChar(c), frequencies.get(c), codes.get(c));
        }

        String encoded = encode(text, codes);
        String decoded = decode(encoded, root);

        int originalBits = text.length() * 8;
        int encodedBits = encoded.length();
        double saving = 100.0 * (originalBits - encodedBits) / originalBits;

        System.out.println();
        System.out.println("Encoded bits : " + encoded);
        System.out.println("Decoded text : " + decoded);
        System.out.println("Round trip OK: " + decoded.equals(text));
        System.out.printf("Size: %d bits (plain 8-bit chars) -> %d bits (Huffman), %.1f%% smaller%n",
                originalBits, encodedBits, saving);
    }
}
