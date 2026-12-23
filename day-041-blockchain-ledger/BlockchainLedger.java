import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * Day 41: Blockchain Ledger
 *
 * A tiny blockchain: each block stores some data, the hash of the previous
 * block, and its own SHA-256 hash. A small proof-of-work step (the hash must
 * start with a fixed number of zeroes) makes creating a block take a little
 * work, and because every block points at the previous block's hash, changing
 * any old block breaks the chain — which the validator detects.
 */
public class BlockchainLedger {

    /** Number of leading zeroes a valid block hash must have. */
    private static final int DIFFICULTY = 2;

    /** One block in the chain. */
    static final class Block {
        private final int index;
        private final long timestamp;
        private String data;
        private final String previousHash;
        private String hash;
        private int nonce;

        Block(int index, String data, String previousHash) {
            this.index = index;
            this.timestamp = System.currentTimeMillis();
            this.data = data;
            this.previousHash = previousHash;
            this.nonce = 0;
            this.hash = calculateHash();
        }

        /** SHA-256 of everything that defines this block, as lowercase hex. */
        String calculateHash() {
            String input = index + "|" + timestamp + "|" + data + "|" + previousHash + "|" + nonce;
            try {
                MessageDigest digest = MessageDigest.getInstance("SHA-256");
                byte[] bytes = digest.digest(input.getBytes(StandardCharsets.UTF_8));
                StringBuilder hex = new StringBuilder(bytes.length * 2);
                for (byte b : bytes) {
                    hex.append(Character.forDigit((b >> 4) & 0xF, 16));
                    hex.append(Character.forDigit(b & 0xF, 16));
                }
                return hex.toString();
            } catch (NoSuchAlgorithmException e) {
                // SHA-256 is guaranteed to exist on every Java platform.
                throw new IllegalStateException("SHA-256 not available", e);
            }
        }

        /** Proof of work: keep changing the nonce until the hash is hard enough. */
        void mine() {
            String target = "0".repeat(DIFFICULTY);
            while (!hash.startsWith(target)) {
                nonce++;
                hash = calculateHash();
            }
        }

        boolean hasValidProofOfWork() {
            return hash.startsWith("0".repeat(DIFFICULTY));
        }

        /** Demo only: change the data WITHOUT recomputing the hash (an attack). */
        void tamperData(String newData) {
            this.data = newData;
        }

        int index() {
            return index;
        }

        String data() {
            return data;
        }

        String previousHash() {
            return previousHash;
        }

        String hash() {
            return hash;
        }

        int nonce() {
            return nonce;
        }

        @Override
        public String toString() {
            return "Block #" + index + System.lineSeparator()
                    + "  data         : " + data + System.lineSeparator()
                    + "  nonce        : " + nonce + System.lineSeparator()
                    + "  previous hash: " + previousHash + System.lineSeparator()
                    + "  hash         : " + hash;
        }
    }

    /** The chain itself: an ordered list of blocks, genesis first. */
    static final class Blockchain {
        private final List<Block> blocks = new ArrayList<>();

        Blockchain() {
            Block genesis = new Block(0, "Genesis block", "0");
            genesis.mine();
            blocks.add(genesis);
        }

        Block addBlock(String data) {
            Block previous = blocks.get(blocks.size() - 1);
            Block block = new Block(blocks.size(), data, previous.hash());
            block.mine();
            blocks.add(block);
            return block;
        }

        /**
         * A chain is valid when every block's stored hash still matches its
         * contents, every block points at the previous block's hash, and
         * every hash satisfies the proof-of-work difficulty.
         */
        boolean isValid() {
            for (int i = 0; i < blocks.size(); i++) {
                Block current = blocks.get(i);
                if (!current.hash().equals(current.calculateHash())) {
                    return false;
                }
                if (!current.hasValidProofOfWork()) {
                    return false;
                }
                if (i > 0 && !current.previousHash().equals(blocks.get(i - 1).hash())) {
                    return false;
                }
            }
            return true;
        }

        List<Block> blocks() {
            return blocks;
        }

        int size() {
            return blocks.size();
        }
    }

    public static void main(String[] args) {
        Blockchain chain = new Blockchain();
        Scanner scanner = new Scanner(System.in);

        System.out.println("=== Blockchain Ledger ===");
        System.out.println("Genesis block mined. Difficulty: hash must start with "
                + "0".repeat(DIFFICULTY));

        boolean running = true;
        while (running) {
            System.out.println();
            System.out.println("1) Add a block");
            System.out.println("2) View the chain");
            System.out.println("3) Validate the chain");
            System.out.println("4) Tamper demo (edit a block without re-hashing)");
            System.out.println("5) Exit");
            System.out.print("Choose an option: ");

            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1" -> {
                    System.out.print("Enter block data (e.g. a transaction): ");
                    String data = scanner.nextLine().trim();
                    if (data.isEmpty()) {
                        System.out.println("Data cannot be empty; block not added.");
                    } else {
                        Block block = chain.addBlock(data);
                        System.out.println("Block #" + block.index() + " mined after "
                                + block.nonce() + " nonce attempts.");
                        System.out.println("Hash: " + block.hash());
                    }
                }
                case "2" -> {
                    for (Block block : chain.blocks()) {
                        System.out.println(block);
                        System.out.println();
                    }
                }
                case "3" -> System.out.println(chain.isValid()
                        ? "Chain is VALID: every hash, link and proof of work checks out."
                        : "Chain is INVALID: a block was changed after it was mined!");
                case "4" -> {
                    if (chain.size() < 2) {
                        System.out.println("Add at least one block first, then tamper with it.");
                    } else {
                        System.out.print("Which block index to tamper with (1-"
                                + (chain.size() - 1) + ")? ");
                        String input = scanner.nextLine().trim();
                        try {
                            int index = Integer.parseInt(input);
                            if (index < 1 || index >= chain.size()) {
                                System.out.println("Index out of range; nothing changed.");
                            } else {
                                System.out.print("New (fake) data for block #" + index + ": ");
                                String fake = scanner.nextLine().trim();
                                chain.blocks().get(index).tamperData(fake);
                                System.out.println("Block #" + index
                                        + " edited secretly. Now choose option 3 to validate.");
                            }
                        } catch (NumberFormatException e) {
                            System.out.println("Please enter a whole number.");
                        }
                    }
                }
                case "5" -> running = false;
                default -> System.out.println("Unknown option; please choose 1-5.");
            }
        }

        System.out.println("Goodbye.");
        scanner.close();
    }
}
