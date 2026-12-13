import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * Day 31: KMP Pattern Matcher
 *
 * Finds every occurrence of a pattern inside a text using the
 * Knuth-Morris-Pratt (KMP) algorithm. Unlike the naive search, KMP
 * never moves backwards in the text: a precomputed prefix function
 * (the "LPS" table) tells it how much of the pattern is already
 * matched after a mismatch, so the whole search runs in O(n + m) time.
 */
public class KmpPatternMatcher {

    /**
     * Builds the prefix function for the pattern.
     * lps[i] = length of the longest proper prefix of pattern[0..i]
     * that is also a suffix of pattern[0..i].
     */
    static int[] buildPrefixFunction(String pattern) {
        int[] lps = new int[pattern.length()];
        int len = 0; // length of the current longest prefix-suffix
        int i = 1;
        while (i < pattern.length()) {
            if (pattern.charAt(i) == pattern.charAt(len)) {
                len++;
                lps[i] = len;
                i++;
            } else if (len > 0) {
                // Fall back to the next shorter prefix-suffix and retry.
                len = lps[len - 1];
            } else {
                lps[i] = 0;
                i++;
            }
        }
        return lps;
    }

    /** Returns the start index of every (possibly overlapping) match. */
    static List<Integer> search(String text, String pattern) {
        List<Integer> matches = new ArrayList<>();
        if (pattern.isEmpty() || pattern.length() > text.length()) {
            return matches;
        }
        int[] lps = buildPrefixFunction(pattern);
        int j = 0; // characters of the pattern matched so far
        for (int i = 0; i < text.length(); i++) {
            while (j > 0 && text.charAt(i) != pattern.charAt(j)) {
                j = lps[j - 1];
            }
            if (text.charAt(i) == pattern.charAt(j)) {
                j++;
            }
            if (j == pattern.length()) {
                matches.add(i - j + 1);
                // Allow overlapping matches, e.g. "aa" inside "aaa".
                j = lps[j - 1];
            }
        }
        return matches;
    }

    private static String readNonEmpty(Scanner scanner, String prompt) {
        String line;
        do {
            System.out.print(prompt);
            line = scanner.nextLine().trim();
            if (line.isEmpty()) {
                System.out.println("Please enter something (empty input is not allowed).");
            }
        } while (line.isEmpty());
        return line;
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        System.out.println("=== KMP Pattern Matcher ===");

        String text = readNonEmpty(scanner, "Enter the text: ");
        String pattern = readNonEmpty(scanner, "Enter the pattern to search for: ");

        int[] lps = buildPrefixFunction(pattern);
        System.out.print("Prefix function (LPS) for \"" + pattern + "\": ");
        for (int i = 0; i < lps.length; i++) {
            System.out.print(lps[i] + (i < lps.length - 1 ? " " : ""));
        }
        System.out.println();

        List<Integer> matches = search(text, pattern);
        if (matches.isEmpty()) {
            System.out.println("Pattern \"" + pattern + "\" was not found in the text.");
        } else {
            System.out.println("Pattern \"" + pattern + "\" found " + matches.size()
                    + " time(s) at index: " + matches);
            for (int start : matches) {
                System.out.println("  index " + start + ": \""
                        + text.substring(start, start + pattern.length()) + "\"");
            }
        }
        scanner.close();
    }
}
