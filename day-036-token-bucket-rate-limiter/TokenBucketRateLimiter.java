import java.util.Scanner;

/**
 * Day 36: Token Bucket Rate Limiter
 *
 * Simulates how an API gateway limits requests with the token bucket
 * algorithm. The bucket holds up to a fixed capacity of tokens and
 * refills at a steady rate. Every request needs one token: if a token
 * is available the request is allowed, otherwise it is rejected (the
 * real-world equivalent of an HTTP 429 "Too Many Requests" response).
 *
 * A short burst is allowed while tokens last, but the long-term rate
 * can never exceed the refill rate.
 */
public class TokenBucketRateLimiter {

    /** A token bucket whose refill is driven by a supplied clock value. */
    static class TokenBucket {
        private final double capacity;
        private final double refillTokensPerSecond;
        private double tokens;
        private long lastRefillMillis;

        TokenBucket(double capacity, double refillTokensPerSecond) {
            if (capacity <= 0) {
                throw new IllegalArgumentException("Capacity must be positive.");
            }
            if (refillTokensPerSecond <= 0) {
                throw new IllegalArgumentException("Refill rate must be positive.");
            }
            this.capacity = capacity;
            this.refillTokensPerSecond = refillTokensPerSecond;
            this.tokens = capacity; // a new bucket starts full
            this.lastRefillMillis = 0;
        }

        /** Adds the tokens earned since the last refill, capped at capacity. */
        private void refill(long nowMillis) {
            long elapsedMillis = nowMillis - lastRefillMillis;
            if (elapsedMillis <= 0) {
                return;
            }
            double earned = elapsedMillis / 1000.0 * refillTokensPerSecond;
            tokens = Math.min(capacity, tokens + earned);
            lastRefillMillis = nowMillis;
        }

        /**
         * Tries to take one token for a request arriving at nowMillis.
         *
         * @return true if the request is allowed, false if it is rate limited
         */
        boolean tryAcquire(long nowMillis) {
            refill(nowMillis);
            if (tokens >= 1.0) {
                tokens -= 1.0;
                return true;
            }
            return false;
        }

        double availableTokens(long nowMillis) {
            refill(nowMillis);
            return tokens;
        }
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        System.out.println("=== Token Bucket Rate Limiter ===");

        boolean running = true;
        while (running) {
            System.out.println();
            System.out.println("1. Run demo simulation");
            System.out.println("2. Run custom simulation");
            System.out.println("3. Exit");
            System.out.print("Choose an option: ");

            int choice = readInt(scanner, "Please enter 1, 2 or 3: ");
            switch (choice) {
                case 1 -> simulate(5, 1.0, 12, 400);
                case 2 -> runCustomSimulation(scanner);
                case 3 -> running = false;
                default -> System.out.println("Invalid option. Please choose 1, 2 or 3.");
            }
        }
        System.out.println("Goodbye!");
        scanner.close();
    }

    private static void runCustomSimulation(Scanner scanner) {
        System.out.print("Bucket capacity (max burst size): ");
        int capacity = readPositiveInt(scanner);
        System.out.print("Refill rate (tokens per second): ");
        double refillRate = readPositiveDouble(scanner);
        System.out.print("Total requests to simulate: ");
        int totalRequests = readPositiveInt(scanner);
        System.out.print("Gap between requests (milliseconds): ");
        int gapMillis = readNonNegativeInt(scanner);

        simulate(capacity, refillRate, totalRequests, gapMillis);
    }

    /**
     * Sends totalRequests requests, one every gapMillis, and reports
     * which ones the limiter allows and which ones it rejects.
     */
    private static void simulate(double capacity, double refillRate,
                                 int totalRequests, long gapMillis) {
        TokenBucket bucket = new TokenBucket(capacity, refillRate);
        int allowed = 0;
        int rejected = 0;

        System.out.printf("%nSimulating %d requests | capacity %.0f | refill %.2f tokens/sec | gap %d ms%n",
                totalRequests, capacity, refillRate, gapMillis);
        System.out.println("------------------------------------------------------------");

        for (int request = 1; request <= totalRequests; request++) {
            long arrivalMillis = (request - 1) * gapMillis;
            boolean isAllowed = bucket.tryAcquire(arrivalMillis);
            if (isAllowed) {
                allowed++;
            } else {
                rejected++;
            }
            System.out.printf("t=%5d ms  request #%2d  %-8s  tokens left: %.2f%n",
                    arrivalMillis, request,
                    isAllowed ? "ALLOWED" : "REJECTED",
                    bucket.availableTokens(arrivalMillis));
        }

        System.out.println("------------------------------------------------------------");
        System.out.printf("Allowed: %d | Rejected (429): %d%n", allowed, rejected);
    }

    private static int readInt(Scanner scanner, String retryPrompt) {
        while (!scanner.hasNextInt()) {
            scanner.next();
            System.out.print(retryPrompt);
        }
        return scanner.nextInt();
    }

    private static int readPositiveInt(Scanner scanner) {
        int value = readInt(scanner, "Please enter a whole number: ");
        while (value <= 0) {
            System.out.print("Value must be greater than 0. Try again: ");
            value = readInt(scanner, "Please enter a whole number: ");
        }
        return value;
    }

    private static int readNonNegativeInt(Scanner scanner) {
        int value = readInt(scanner, "Please enter a whole number: ");
        while (value < 0) {
            System.out.print("Value cannot be negative. Try again: ");
            value = readInt(scanner, "Please enter a whole number: ");
        }
        return value;
    }

    private static double readPositiveDouble(Scanner scanner) {
        while (!scanner.hasNextDouble()) {
            scanner.next();
            System.out.print("Please enter a number: ");
        }
        double value = scanner.nextDouble();
        while (value <= 0) {
            System.out.print("Value must be greater than 0. Try again: ");
            while (!scanner.hasNextDouble()) {
                scanner.next();
                System.out.print("Please enter a number: ");
            }
            value = scanner.nextDouble();
        }
        return value;
    }
}
