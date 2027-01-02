import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Day 51: Edit Distance (Levenshtein) with Alignment
 *
 * The edit distance between two strings is the minimum number of
 * single-character edits - insert, delete, or substitute - needed to
 * turn one string into the other. It powers spell checkers ("did you
 * mean...?"), fuzzy search, and DNA sequence comparison.
 *
 * Dynamic programming: dp[i][j] is the distance between the first i
 * characters of {@code a} and the first j characters of {@code b}.
 * Each cell takes the cheapest of delete (dp[i-1][j] + 1), insert
 * (dp[i][j-1] + 1), and substitute-or-match (dp[i-1][j-1] + cost).
 * Walking the table backwards from the bottom-right corner recovers
 * one optimal sequence of edits (the alignment).
 */
public class EditDistance {

    /** One step of an optimal edit script. */
    public record Edit(String operation, char from, char to) {
        @Override
        public String toString() {
            return switch (operation) {
                case "match" -> "keep '" + from + "'";
                case "substitute" -> "substitute '" + from + "' -> '" + to + "'";
                case "delete" -> "delete '" + from + "'";
                case "insert" -> "insert '" + to + "'";
                default -> operation;
            };
        }
    }

    /** Builds the full DP table for {@code a} (rows) and {@code b} (columns). */
    public static int[][] table(String a, String b) {
        Objects.requireNonNull(a, "a");
        Objects.requireNonNull(b, "b");
        int[][] dp = new int[a.length() + 1][b.length() + 1];
        for (int i = 0; i <= a.length(); i++) {
            dp[i][0] = i; // delete everything
        }
        for (int j = 0; j <= b.length(); j++) {
            dp[0][j] = j; // insert everything
        }
        for (int i = 1; i <= a.length(); i++) {
            for (int j = 1; j <= b.length(); j++) {
                int cost = a.charAt(i - 1) == b.charAt(j - 1) ? 0 : 1;
                dp[i][j] = Math.min(
                        Math.min(dp[i - 1][j] + 1,      // delete a[i-1]
                                 dp[i][j - 1] + 1),     // insert b[j-1]
                        dp[i - 1][j - 1] + cost);      // match / substitute
            }
        }
        return dp;
    }

    /** Minimum number of insert/delete/substitute edits from {@code a} to {@code b}. */
    public static int distance(String a, String b) {
        int[][] dp = table(a, b);
        return dp[a.length()][b.length()];
    }

    /** One optimal edit script, recovered by backtracking through the DP table. */
    public static List<Edit> alignment(String a, String b) {
        int[][] dp = table(a, b);
        List<Edit> edits = new ArrayList<>();
        int i = a.length();
        int j = b.length();
        while (i > 0 || j > 0) {
            if (i > 0 && j > 0) {
                int cost = a.charAt(i - 1) == b.charAt(j - 1) ? 0 : 1;
                if (dp[i][j] == dp[i - 1][j - 1] + cost) {
                    edits.add(cost == 0
                            ? new Edit("match", a.charAt(i - 1), b.charAt(j - 1))
                            : new Edit("substitute", a.charAt(i - 1), b.charAt(j - 1)));
                    i--;
                    j--;
                    continue;
                }
            }
            if (i > 0 && dp[i][j] == dp[i - 1][j] + 1) {
                edits.add(new Edit("delete", a.charAt(i - 1), '-'));
                i--;
            } else { // insert b[j-1]
                edits.add(new Edit("insert", '-', b.charAt(j - 1)));
                j--;
            }
        }
        // Backtracking collects edits in reverse; flip them into reading order.
        List<Edit> ordered = new ArrayList<>(edits.size());
        for (int k = edits.size() - 1; k >= 0; k--) {
            ordered.add(edits.get(k));
        }
        return ordered;
    }

    /** Similarity in [0, 1]: 1 for identical strings, lower as edits grow. */
    public static double similarity(String a, String b) {
        int longest = Math.max(a.length(), b.length());
        if (longest == 0) {
            return 1.0;
        }
        return 1.0 - (double) distance(a, b) / longest;
    }

    /** The dictionary word closest to {@code word} (smallest edit distance). */
    public static String closest(String word, List<String> dictionary) {
        if (dictionary.isEmpty()) {
            throw new IllegalArgumentException("dictionary must not be empty");
        }
        String best = null;
        int bestDistance = Integer.MAX_VALUE;
        for (String candidate : dictionary) {
            int d = distance(word, candidate);
            if (d < bestDistance) {
                bestDistance = d;
                best = candidate;
            }
        }
        return best;
    }

    private static void check(boolean condition, String label) {
        if (!condition) {
            throw new AssertionError("self-check failed: " + label);
        }
    }

    private static void selfChecks() {
        check(distance("kitten", "sitting") == 3, "kitten -> sitting is 3");
        check(distance("flaw", "lawn") == 2, "flaw -> lawn is 2");
        check(distance("", "abc") == 3, "empty -> abc is 3 inserts");
        check(distance("abc", "") == 3, "abc -> empty is 3 deletes");
        check(distance("same", "same") == 0, "identical strings are 0");
        check(distance("intention", "execution") == 5, "intention -> execution is 5");
        // The alignment must use exactly `distance` non-match edits.
        for (String[] pair : new String[][]{
                {"kitten", "sitting"}, {"flaw", "lawn"},
                {"", "abc"}, {"abc", ""}, {"sunday", "saturday"}}) {
            long edits = alignment(pair[0], pair[1]).stream()
                    .filter(e -> !e.operation().equals("match"))
                    .count();
            check(edits == distance(pair[0], pair[1]),
                    "alignment edit count for " + pair[0] + " -> " + pair[1]);
        }
        check(similarity("same", "same") == 1.0, "identical similarity is 1");
        check(closest("receve", List.of("receive", "recipe", "relieve"))
                .equals("receive"), "spell-check picks receive");
    }

    public static void main(String[] args) {
        selfChecks();

        String a = args.length == 2 ? args[0] : "kitten";
        String b = args.length == 2 ? args[1] : "sitting";

        System.out.println("Edit distance: \"" + a + "\" -> \"" + b + "\"");
        System.out.println("Distance   : " + distance(a, b) + " edits");
        System.out.printf("Similarity : %.1f%%%n", similarity(a, b) * 100);
        System.out.println("One optimal edit script:");
        for (Edit edit : alignment(a, b)) {
            System.out.println("  " + edit);
        }

        System.out.println();
        List<String> dictionary = List.of(
                "believe", "receive", "recipe", "relieve", "achieve", "deceive");
        for (String typo : List.of("receve", "beleive", "acheive")) {
            System.out.println("Did you mean \"" + closest(typo, dictionary)
                    + "\" for \"" + typo + "\"?");
        }

        System.out.println();
        System.out.println("All self-checks passed.");
    }
}
