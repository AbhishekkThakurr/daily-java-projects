import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.List;

/**
 * Day 43: Merkle Tree
 *
 * Builds a Merkle (hash) tree over a list of transactions, prints each
 * level, generates an inclusion proof for one transaction, verifies that
 * proof against the root, and shows that tampering with the transaction
 * makes verification fail.
 */
public class MerkleTree {

    /** One step of an inclusion proof: a sibling hash and which side it is on. */
    private record ProofStep(String siblingHash, boolean siblingIsLeft) {}

    private final List<String> leaves;
    private final List<List<String>> levels; // levels.get(0) = leaf hashes, last = [root]

    public MerkleTree(List<String> transactions) {
        if (transactions == null || transactions.isEmpty()) {
            throw new IllegalArgumentException("At least one transaction is required.");
        }
        this.leaves = List.copyOf(transactions);
        this.levels = new ArrayList<>();

        List<String> current = new ArrayList<>();
        for (String tx : transactions) {
            current.add(sha256(tx));
        }
        levels.add(current);

        while (current.size() > 1) {
            List<String> next = new ArrayList<>();
            for (int i = 0; i < current.size(); i += 2) {
                String left = current.get(i);
                // Duplicate the last hash when a level has an odd count.
                String right = (i + 1 < current.size()) ? current.get(i + 1) : left;
                next.add(sha256(left + right));
            }
            levels.add(next);
            current = next;
        }
    }

    public String root() {
        List<String> top = levels.get(levels.size() - 1);
        return top.get(0);
    }

    /** Sibling hashes needed to recompute the root from the leaf at {@code index}. */
    public List<ProofStep> proofFor(int index) {
        if (index < 0 || index >= leaves.size()) {
            throw new IndexOutOfBoundsException("No transaction at index " + index);
        }
        List<ProofStep> proof = new ArrayList<>();
        int position = index;
        for (int level = 0; level < levels.size() - 1; level++) {
            List<String> hashes = levels.get(level);
            boolean isRightChild = (position % 2 == 1);
            int siblingIndex = isRightChild ? position - 1 : position + 1;
            if (siblingIndex < hashes.size()) {
                proof.add(new ProofStep(hashes.get(siblingIndex), isRightChild));
            } else {
                // Odd last node was paired with itself.
                proof.add(new ProofStep(hashes.get(position), false));
            }
            position /= 2;
        }
        return proof;
    }

    /** Recomputes the root from a transaction and its proof; compares with the real root. */
    public static boolean verify(String transaction, List<ProofStep> proof, String expectedRoot) {
        String hash = sha256(transaction);
        for (ProofStep step : proof) {
            hash = step.siblingIsLeft()
                    ? sha256(step.siblingHash() + hash)
                    : sha256(hash + step.siblingHash());
        }
        return hash.equals(expectedRoot);
    }

    public void printLevels() {
        for (int level = 0; level < levels.size(); level++) {
            String label = (level == 0) ? "Leaves"
                    : (level == levels.size() - 1) ? "Root  "
                    : "Level " + level;
            System.out.println(label + ":");
            for (String hash : levels.get(level)) {
                System.out.println("  " + shorten(hash));
            }
        }
    }

    private static String shorten(String hash) {
        return hash.substring(0, 16) + "...";
    }

    private static String sha256(String input) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] bytes = digest.digest(input.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder(bytes.length * 2);
            for (byte b : bytes) {
                hex.append(String.format("%02x", b));
            }
            return hex.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 is not available", e);
        }
    }

    public static void main(String[] args) {
        List<String> transactions = List.of(
                "Asha pays Ravi 500",
                "Ravi pays Meena 200",
                "Meena pays Kabir 150",
                "Kabir pays Asha 75",
                "Asha pays Meena 300");

        System.out.println("Transactions:");
        for (int i = 0; i < transactions.size(); i++) {
            System.out.println("  " + i + ": " + transactions.get(i));
        }
        System.out.println();

        MerkleTree tree = new MerkleTree(transactions);
        tree.printLevels();
        System.out.println();
        System.out.println("Merkle root: " + tree.root());
        System.out.println();

        int index = 2;
        List<ProofStep> proof = tree.proofFor(index);
        System.out.println("Inclusion proof for transaction " + index
                + " (\"" + transactions.get(index) + "\"):");
        for (ProofStep step : proof) {
            System.out.println("  sibling " + shorten(step.siblingHash())
                    + (step.siblingIsLeft() ? " (left)" : " (right)"));
        }
        System.out.println("Proof verifies against root: "
                + verify(transactions.get(index), proof, tree.root()));

        String tampered = "Meena pays Kabir 1500";
        System.out.println("Tampered transaction (\"" + tampered + "\") verifies: "
                + verify(tampered, proof, tree.root()));
    }
}
