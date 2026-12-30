import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Day 48: Suffix Array with Kasai LCP
 *
 * A suffix array lists every suffix of a string in sorted order, stored
 * only as starting indices. Once built, pattern search becomes a binary
 * search over the suffixes, and the LCP (longest common prefix) array
 * between neighbouring suffixes answers questions like "longest repeated
 * substring" and "how many distinct substrings are there?".
 */
public class SuffixArray {

    private final String text;
    private final int[] suffixArray;
    private final int[] lcp; // lcp[i] = common prefix of suffixes at ranks i and i-1; lcp[0] = 0

    public SuffixArray(String text) {
        if (text == null || text.isEmpty()) {
            throw new IllegalArgumentException("text must not be null or empty");
        }
        this.text = text;
        this.suffixArray = buildSuffixArray(text);
        this.lcp = buildLcp(text, suffixArray);
    }

    /**
     * Doubling construction: sort by the first k characters, then by 2k,
     * reusing ranks from the previous round. O(n log^2 n) with Arrays.sort.
     */
    private static int[] buildSuffixArray(String s) {
        int n = s.length();
        Integer[] sa = new Integer[n];
        int[] rank = new int[n];
        int[] tmp = new int[n];
        for (int i = 0; i < n; i++) {
            sa[i] = i;
            rank[i] = s.charAt(i);
        }
        for (int k = 1; k < n; k <<= 1) {
            final int shift = k;
            Arrays.sort(sa, (a, b) -> {
                if (rank[a] != rank[b]) {
                    return Integer.compare(rank[a], rank[b]);
                }
                int ra = a + shift < n ? rank[a + shift] : -1;
                int rb = b + shift < n ? rank[b + shift] : -1;
                return Integer.compare(ra, rb);
            });
            tmp[sa[0]] = 0;
            for (int i = 1; i < n; i++) {
                int prev = sa[i - 1];
                int curr = sa[i];
                boolean same = rank[prev] == rank[curr]
                        && (prev + shift < n ? rank[prev + shift] : -1)
                                == (curr + shift < n ? rank[curr + shift] : -1);
                tmp[curr] = tmp[prev] + (same ? 0 : 1);
            }
            System.arraycopy(tmp, 0, rank, 0, n);
            if (rank[sa[n - 1]] == n - 1) {
                break; // every suffix has a unique rank
            }
        }
        int[] result = new int[n];
        for (int i = 0; i < n; i++) {
            result[i] = sa[i];
        }
        return result;
    }

    /** Kasai's algorithm: all LCP values in O(n) total character comparisons. */
    private static int[] buildLcp(String s, int[] sa) {
        int n = s.length();
        int[] rankOf = new int[n];
        for (int i = 0; i < n; i++) {
            rankOf[sa[i]] = i;
        }
        int[] lcp = new int[n];
        int h = 0;
        for (int i = 0; i < n; i++) {
            int r = rankOf[i];
            if (r == 0) {
                continue;
            }
            int j = sa[r - 1];
            while (i + h < n && j + h < n && s.charAt(i + h) == s.charAt(j + h)) {
                h++;
            }
            lcp[r] = h;
            if (h > 0) {
                h--;
            }
        }
        return lcp;
    }

    /** All start indices where pattern occurs, found by binary search. */
    public List<Integer> findAll(String pattern) {
        if (pattern == null || pattern.isEmpty()) {
            throw new IllegalArgumentException("pattern must not be null or empty");
        }
        int lo = lowerBound(pattern);
        int hi = upperBound(pattern);
        List<Integer> positions = new ArrayList<>();
        for (int i = lo; i < hi; i++) {
            positions.add(suffixArray[i]);
        }
        positions.sort(null);
        return positions;
    }

    private int lowerBound(String pattern) {
        int lo = 0;
        int hi = text.length();
        while (lo < hi) {
            int mid = (lo + hi) / 2;
            if (compareSuffixToPattern(suffixArray[mid], pattern) < 0) {
                lo = mid + 1;
            } else {
                hi = mid;
            }
        }
        return lo;
    }

    private int upperBound(String pattern) {
        int lo = 0;
        int hi = text.length();
        while (lo < hi) {
            int mid = (lo + hi) / 2;
            if (compareSuffixToPattern(suffixArray[mid], pattern) <= 0) {
                lo = mid + 1;
            } else {
                hi = mid;
            }
        }
        return lo;
    }

    /** Compares the suffix at start with pattern, using only pattern-length characters. */
    private int compareSuffixToPattern(int start, String pattern) {
        int limit = Math.min(pattern.length(), text.length() - start);
        for (int i = 0; i < limit; i++) {
            int diff = text.charAt(start + i) - pattern.charAt(i);
            if (diff != 0) {
                return diff;
            }
        }
        // Suffix ran out first -> it is smaller; otherwise it has pattern as a prefix.
        return (text.length() - start) < pattern.length() ? -1 : 0;
    }

    /** The longest substring occurring at least twice (empty if none). */
    public String longestRepeatedSubstring() {
        int bestRank = -1;
        int bestLength = 0;
        for (int i = 1; i < lcp.length; i++) {
            if (lcp[i] > bestLength) {
                bestLength = lcp[i];
                bestRank = i;
            }
        }
        if (bestRank < 0) {
            return "";
        }
        int start = suffixArray[bestRank];
        return text.substring(start, start + bestLength);
    }

    /** Distinct substrings = all substrings minus those shared with the previous suffix. */
    public long countDistinctSubstrings() {
        long n = text.length();
        long total = n * (n + 1) / 2;
        for (int value : lcp) {
            total -= value;
        }
        return total;
    }

    public int[] suffixArray() {
        return suffixArray.clone();
    }

    public int[] lcp() {
        return lcp.clone();
    }

    public static void main(String[] args) {
        String text = "mississippi";
        SuffixArray index = new SuffixArray(text);

        System.out.println("Text: " + text);
        System.out.println("Suffix array: " + Arrays.toString(index.suffixArray()));
        System.out.println("LCP array:    " + Arrays.toString(index.lcp()));
        System.out.println();
        System.out.println("Sorted suffixes:");
        for (int start : index.suffixArray()) {
            System.out.println("  " + start + ": " + text.substring(start));
        }
        System.out.println();
        System.out.println("Occurrences of \"issi\": " + index.findAll("issi"));
        System.out.println("Occurrences of \"ss\":   " + index.findAll("ss"));
        System.out.println("Occurrences of \"xyz\":  " + index.findAll("xyz"));
        System.out.println("Longest repeated substring: \"" + index.longestRepeatedSubstring() + "\"");
        System.out.println("Distinct substrings: " + index.countDistinctSubstrings());

        // Cross-check against naive suffix sorting and brute-force search.
        Integer[] naive = new Integer[text.length()];
        for (int i = 0; i < naive.length; i++) {
            naive[i] = i;
        }
        Arrays.sort(naive, (a, b) -> text.substring(a).compareTo(text.substring(b)));
        boolean ok = true;
        for (int i = 0; i < naive.length; i++) {
            ok &= naive[i] == index.suffixArray()[i];
        }
        List<Integer> brute = new ArrayList<>();
        for (int i = text.indexOf("issi"); i >= 0; i = text.indexOf("issi", i + 1)) {
            brute.add(i);
        }
        ok &= brute.equals(index.findAll("issi"));
        System.out.println();
        System.out.println("Naive cross-check: " + ok);
    }
}
