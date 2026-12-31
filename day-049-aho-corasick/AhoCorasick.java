import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Queue;

/**
 * Day 49: Aho-Corasick Multi-Pattern Search
 *
 * Finds every occurrence of many patterns in a text in a single left-to-right
 * scan. The patterns are stored in a trie; each node also has a "failure link"
 * to the longest proper suffix of the string spelled so far that is still a
 * prefix of some pattern (the same idea as KMP's prefix function, generalised
 * from one pattern to a whole trie). Failure links are built breadth-first,
 * and each node inherits the outputs of its failure target, so overlapping and
 * nested matches (e.g. "he" inside "she") are all reported.
 *
 * Running time: O(total pattern length + text length + number of matches).
 */
public class AhoCorasick {

    /** One match: which pattern, and where it starts/ends (end exclusive). */
    public record Match(String pattern, int start, int end) {
        @Override
        public String toString() {
            return "\"" + pattern + "\" at [" + start + ", " + end + ")";
        }
    }

    private static final class Node {
        final Map<Character, Node> children = new HashMap<>();
        Node failure;
        /** Patterns that end at this node or at any node on its failure chain. */
        final List<String> outputs = new ArrayList<>();
    }

    private final Node root = new Node();
    private int patternCount;

    public AhoCorasick(List<String> patterns) {
        Objects.requireNonNull(patterns, "patterns");
        for (String pattern : patterns) {
            addPattern(pattern);
        }
        buildFailureLinks();
    }

    private void addPattern(String pattern) {
        Objects.requireNonNull(pattern, "pattern");
        if (pattern.isEmpty()) {
            throw new IllegalArgumentException("pattern must not be empty");
        }
        Node node = root;
        for (int i = 0; i < pattern.length(); i++) {
            node = node.children.computeIfAbsent(pattern.charAt(i), c -> new Node());
        }
        if (!node.outputs.contains(pattern)) {
            node.outputs.add(pattern);
            patternCount++;
        }
    }

    private void buildFailureLinks() {
        Queue<Node> queue = new ArrayDeque<>();
        root.failure = root;
        for (Node child : root.children.values()) {
            child.failure = root;
            queue.add(child);
        }
        while (!queue.isEmpty()) {
            Node node = queue.remove();
            // Inherit matches from the failure target: any pattern that is a
            // suffix of this node's string also ends here.
            for (String out : node.failure.outputs) {
                if (!node.outputs.contains(out)) {
                    node.outputs.add(out);
                }
            }
            for (Map.Entry<Character, Node> entry : node.children.entrySet()) {
                char c = entry.getKey();
                Node child = entry.getValue();
                Node fallback = node.failure;
                while (fallback != root && !fallback.children.containsKey(c)) {
                    fallback = fallback.failure;
                }
                Node target = fallback.children.get(c);
                child.failure = (target == null || target == child) ? root : target;
                queue.add(child);
            }
        }
    }

    /** Returns every (possibly overlapping) match, in order of end position. */
    public List<Match> search(String text) {
        Objects.requireNonNull(text, "text");
        List<Match> matches = new ArrayList<>();
        Node node = root;
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            while (node != root && !node.children.containsKey(c)) {
                node = node.failure;
            }
            Node next = node.children.get(c);
            node = (next == null) ? root : next;
            for (String pattern : node.outputs) {
                matches.add(new Match(pattern, i - pattern.length() + 1, i + 1));
            }
        }
        return matches;
    }

    public int patternCount() {
        return patternCount;
    }

    public static void main(String[] args) {
        // Classic example: "he" hides inside "she", and "hers" overlaps both.
        List<String> patterns = List.of("he", "she", "his", "hers");
        String text = "ushers";
        AhoCorasick automaton = new AhoCorasick(patterns);

        System.out.println("Patterns: " + patterns);
        System.out.println("Text:     \"" + text + "\"");
        List<Match> matches = automaton.search(text);
        System.out.println("Matches (" + matches.size() + "):");
        for (Match match : matches) {
            System.out.println("  " + match);
        }

        // A longer text with repeated and overlapping hits.
        List<String> keywords = List.of("java", "ava", "code", "cod", "daily");
        String log = "daily java code: javacode daily";
        AhoCorasick keywordSearch = new AhoCorasick(keywords);
        System.out.println();
        System.out.println("Patterns: " + keywords);
        System.out.println("Text:     \"" + log + "\"");
        List<Match> hits = keywordSearch.search(log);
        System.out.println("Matches (" + hits.size() + "):");
        for (Match hit : hits) {
            System.out.println("  " + hit);
        }

        // Self-checks: fail loudly if the automaton ever regresses.
        check(matches.size() == 3, "ushers should have 3 matches");
        check(matches.contains(new Match("she", 1, 4)), "she at [1, 4)");
        check(matches.contains(new Match("he", 2, 4)), "he at [2, 4)");
        check(matches.contains(new Match("hers", 2, 6)), "hers at [2, 6)");
        check(hits.contains(new Match("ava", 7, 10)), "ava nested inside java");
        check(keywordSearch.search("nothing here").isEmpty(), "no false positives");
        check(new AhoCorasick(List.of("a", "aa", "aaa")).search("aaa").size() == 6,
                "a/aa/aaa in aaa = 6 overlapping matches");
        System.out.println();
        System.out.println("All self-checks passed.");
    }

    private static void check(boolean condition, String label) {
        if (!condition) {
            throw new AssertionError("Self-check failed: " + label);
        }
    }
}
