import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Scanner;

/**
 * Day 17 — Password Generator
 *
 * A console program that generates strong random passwords. The user
 * chooses the length and which character sets to include (uppercase,
 * lowercase, digits, symbols). The program guarantees at least one
 * character from every chosen set, fills the rest randomly, shuffles
 * the result, and reports a simple strength rating. A separate menu
 * option checks the strength of a password the user types in.
 */
public class PasswordGenerator {

    private static final String UPPERCASE = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
    private static final String LOWERCASE = "abcdefghijklmnopqrstuvwxyz";
    private static final String DIGITS = "0123456789";
    private static final String SYMBOLS = "!@#$%^&*()-_=+[]{}<>?";

    private static final SecureRandom RANDOM = new SecureRandom();

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        System.out.println("=== Password Generator ===");

        boolean running = true;
        while (running) {
            System.out.println();
            System.out.println("1. Generate a password");
            System.out.println("2. Generate multiple passwords");
            System.out.println("3. Check password strength");
            System.out.println("4. Exit");
            System.out.print("Choose an option: ");

            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1" -> generateAndShow(scanner, 1);
                case "2" -> {
                    int count = readInt(scanner, "How many passwords? ", 1, 20);
                    generateAndShow(scanner, count);
                }
                case "3" -> checkStrength(scanner);
                case "4" -> running = false;
                default -> System.out.println("Please enter a number from 1 to 4.");
            }
        }

        System.out.println("Goodbye!");
        scanner.close();
    }

    private static void generateAndShow(Scanner scanner, int count) {
        int length = readInt(scanner, "Password length (8-64): ", 8, 64);
        boolean useUpper = readYesNo(scanner, "Include uppercase letters? (y/n): ");
        boolean useLower = readYesNo(scanner, "Include lowercase letters? (y/n): ");
        boolean useDigits = readYesNo(scanner, "Include digits? (y/n): ");
        boolean useSymbols = readYesNo(scanner, "Include symbols? (y/n): ");

        if (!useUpper && !useLower && !useDigits && !useSymbols) {
            System.out.println("You must choose at least one character set.");
            return;
        }

        for (int i = 0; i < count; i++) {
            String password = generatePassword(length, useUpper, useLower, useDigits, useSymbols);
            System.out.println("Generated password: " + password);
            System.out.println("Strength: " + strengthLabel(password));
        }
    }

    private static String generatePassword(int length, boolean useUpper, boolean useLower,
                                           boolean useDigits, boolean useSymbols) {
        List<String> chosenSets = new ArrayList<>();
        if (useUpper) chosenSets.add(UPPERCASE);
        if (useLower) chosenSets.add(LOWERCASE);
        if (useDigits) chosenSets.add(DIGITS);
        if (useSymbols) chosenSets.add(SYMBOLS);

        StringBuilder allChars = new StringBuilder();
        for (String set : chosenSets) {
            allChars.append(set);
        }

        List<Character> passwordChars = new ArrayList<>();

        // Guarantee at least one character from every chosen set.
        for (String set : chosenSets) {
            passwordChars.add(set.charAt(RANDOM.nextInt(set.length())));
        }

        // Fill the remaining positions from the combined pool.
        while (passwordChars.size() < length) {
            passwordChars.add(allChars.charAt(RANDOM.nextInt(allChars.length())));
        }

        Collections.shuffle(passwordChars, RANDOM);

        StringBuilder password = new StringBuilder();
        for (char c : passwordChars) {
            password.append(c);
        }
        return password.toString();
    }

    private static void checkStrength(Scanner scanner) {
        System.out.print("Enter a password to check: ");
        String password = scanner.nextLine();
        if (password.isEmpty()) {
            System.out.println("Password cannot be empty.");
            return;
        }
        System.out.println("Length: " + password.length());
        System.out.println("Strength: " + strengthLabel(password));
    }

    private static String strengthLabel(String password) {
        int score = 0;
        if (password.length() >= 8) score++;
        if (password.length() >= 12) score++;
        if (password.length() >= 16) score++;
        if (password.chars().anyMatch(Character::isUpperCase)) score++;
        if (password.chars().anyMatch(Character::isLowerCase)) score++;
        if (password.chars().anyMatch(Character::isDigit)) score++;
        if (password.chars().anyMatch(c -> !Character.isLetterOrDigit(c))) score++;

        if (score <= 2) return "Weak";
        if (score <= 4) return "Medium";
        if (score <= 5) return "Strong";
        return "Very Strong";
    }

    private static int readInt(Scanner scanner, String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine().trim();
            try {
                int value = Integer.parseInt(line);
                if (value >= min && value <= max) {
                    return value;
                }
                System.out.println("Please enter a number between " + min + " and " + max + ".");
            } catch (NumberFormatException e) {
                System.out.println("Please enter a whole number.");
            }
        }
    }

    private static boolean readYesNo(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine().trim().toLowerCase();
            if (line.equals("y") || line.equals("yes")) {
                return true;
            }
            if (line.equals("n") || line.equals("no")) {
                return false;
            }
            System.out.println("Please answer y or n.");
        }
    }
}
