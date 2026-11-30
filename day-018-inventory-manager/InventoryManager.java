import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

/**
 * Day 18 - Inventory Manager
 *
 * A console program to manage a small shop inventory. Products are
 * stored in a HashMap keyed by product ID for fast lookup, and shown
 * in sorted views using ArrayList + Comparator. The inventory can be
 * saved to and loaded from a CSV file so data survives between runs.
 */
public class InventoryManager {

    private static final int LOW_STOCK_LIMIT = 5;
    private static final String FILE_NAME = "inventory.csv";

    private final Map<String, Product> productsById = new HashMap<>();
    private final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        InventoryManager app = new InventoryManager();
        app.loadSampleData();
        app.run();
    }

    private void loadSampleData() {
        addProduct(new Product("P101", "Wireless Mouse", "Electronics", 799.0, 12));
        addProduct(new Product("P102", "Notebook A5", "Stationery", 120.0, 3));
        addProduct(new Product("P103", "Steel Water Bottle", "Home", 499.0, 20));
    }

    private void addProduct(Product product) {
        productsById.put(product.getId().toUpperCase(), product);
    }

    private void run() {
        System.out.println("=== Inventory Manager ===");
        boolean running = true;
        while (running) {
            printMenu();
            int choice = readInt("Choose an option: ");
            switch (choice) {
                case 1 -> addProductFromInput();
                case 2 -> viewAllProducts();
                case 3 -> searchProduct();
                case 4 -> updateStock();
                case 5 -> removeProduct();
                case 6 -> lowStockReport();
                case 7 -> totalInventoryValue();
                case 8 -> saveToFile();
                case 9 -> loadFromFile();
                case 10 -> {
                    System.out.println("Goodbye!");
                    running = false;
                }
                default -> System.out.println("Invalid option. Please choose 1-10.");
            }
            System.out.println();
        }
    }

    private void printMenu() {
        System.out.println("1. Add product");
        System.out.println("2. View all products");
        System.out.println("3. Search product");
        System.out.println("4. Update stock");
        System.out.println("5. Remove product");
        System.out.println("6. Low-stock report");
        System.out.println("7. Total inventory value");
        System.out.println("8. Save to file");
        System.out.println("9. Load from file");
        System.out.println("10. Exit");
    }

    private void addProductFromInput() {
        String id = readNonEmpty("Product ID: ").toUpperCase();
        if (productsById.containsKey(id)) {
            System.out.println("A product with ID " + id + " already exists.");
            return;
        }
        String name = readNonEmpty("Product name: ");
        String category = readNonEmpty("Category: ");
        double price = readDouble("Price: ");
        if (price < 0) {
            System.out.println("Price cannot be negative.");
            return;
        }
        int quantity = readInt("Quantity: ");
        if (quantity < 0) {
            System.out.println("Quantity cannot be negative.");
            return;
        }
        addProduct(new Product(id, name, category, price, quantity));
        System.out.println("Product added: " + name + " (" + id + ")");
    }

    private void viewAllProducts() {
        if (productsById.isEmpty()) {
            System.out.println("Inventory is empty.");
            return;
        }
        List<Product> sorted = new ArrayList<>(productsById.values());
        sorted.sort(Comparator.comparing(Product::getName, String.CASE_INSENSITIVE_ORDER));
        System.out.println("ID     Name                    Category        Price      Qty   Value");
        System.out.println("---------------------------------------------------------------------");
        for (Product p : sorted) {
            System.out.printf("%-6s %-23s %-15s %8.2f %5d %9.2f%n",
                    p.getId(), p.getName(), p.getCategory(), p.getPrice(),
                    p.getQuantity(), p.totalValue());
        }
    }

    private void searchProduct() {
        String query = readNonEmpty("Enter product ID or name: ");
        Product byId = productsById.get(query.toUpperCase());
        if (byId != null) {
            System.out.println("Found: " + byId);
            return;
        }
        boolean found = false;
        for (Product p : productsById.values()) {
            if (p.getName().equalsIgnoreCase(query)
                    || p.getName().toLowerCase().contains(query.toLowerCase())) {
                System.out.println("Found: " + p);
                found = true;
            }
        }
        if (!found) {
            System.out.println("No product matches \"" + query + "\".");
        }
    }

    private void updateStock() {
        String id = readNonEmpty("Product ID: ").toUpperCase();
        Product product = productsById.get(id);
        if (product == null) {
            System.out.println("No product with ID " + id + ".");
            return;
        }
        System.out.println("Current stock of " + product.getName() + ": " + product.getQuantity());
        int change = readInt("Change in stock (+ to add, - to remove): ");
        if (change > 0) {
            product.addStock(change);
            System.out.println("Stock updated. New quantity: " + product.getQuantity());
        } else if (change < 0) {
            if (product.removeStock(-change)) {
                System.out.println("Stock updated. New quantity: " + product.getQuantity());
            } else {
                System.out.println("Not enough stock. Available: " + product.getQuantity());
            }
        } else {
            System.out.println("No change made.");
        }
    }

    private void removeProduct() {
        String id = readNonEmpty("Product ID to remove: ").toUpperCase();
        Product removed = productsById.remove(id);
        if (removed == null) {
            System.out.println("No product with ID " + id + ".");
        } else {
            System.out.println("Removed: " + removed.getName() + " (" + id + ")");
        }
    }

    private void lowStockReport() {
        List<Product> low = new ArrayList<>();
        for (Product p : productsById.values()) {
            if (p.isLowStock(LOW_STOCK_LIMIT)) {
                low.add(p);
            }
        }
        if (low.isEmpty()) {
            System.out.println("No low-stock products (all have " + LOW_STOCK_LIMIT + "+ units).");
            return;
        }
        low.sort(Comparator.comparingInt(Product::getQuantity));
        System.out.println("Low-stock products (below " + LOW_STOCK_LIMIT + " units):");
        for (Product p : low) {
            System.out.println("- " + p.getName() + " (" + p.getId() + "): " + p.getQuantity() + " left");
        }
    }

    private void totalInventoryValue() {
        double total = 0;
        int units = 0;
        for (Product p : productsById.values()) {
            total += p.totalValue();
            units += p.getQuantity();
        }
        System.out.printf("Total inventory value: %.2f (%d products, %d units)%n",
                total, productsById.size(), units);
    }

    private void saveToFile() {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(FILE_NAME))) {
            for (Product p : productsById.values()) {
                writer.write(p.getId() + "," + p.getName() + "," + p.getCategory()
                        + "," + p.getPrice() + "," + p.getQuantity());
                writer.newLine();
            }
            System.out.println("Saved " + productsById.size() + " products to " + FILE_NAME);
        } catch (IOException e) {
            System.out.println("Could not save file: " + e.getMessage());
        }
    }

    private void loadFromFile() {
        try (BufferedReader reader = new BufferedReader(new FileReader(FILE_NAME))) {
            productsById.clear();
            String line;
            int count = 0;
            while ((line = reader.readLine()) != null) {
                if (line.isBlank()) {
                    continue;
                }
                String[] parts = line.split(",", -1);
                if (parts.length != 5) {
                    System.out.println("Skipping bad line: " + line);
                    continue;
                }
                try {
                    String id = parts[0].trim();
                    String name = parts[1].trim();
                    String category = parts[2].trim();
                    double price = Double.parseDouble(parts[3].trim());
                    int quantity = Integer.parseInt(parts[4].trim());
                    addProduct(new Product(id, name, category, price, quantity));
                    count++;
                } catch (NumberFormatException e) {
                    System.out.println("Skipping bad line: " + line);
                }
            }
            System.out.println("Loaded " + count + " products from " + FILE_NAME);
        } catch (IOException e) {
            System.out.println("Could not load file: " + e.getMessage());
        }
    }

    private String readNonEmpty(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            if (!input.isEmpty()) {
                return input;
            }
            System.out.println("Input cannot be empty. Please try again.");
        }
    }

    private int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a whole number.");
            }
        }
    }

    private double readDouble(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                return Double.parseDouble(input);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a number.");
            }
        }
    }
}

class Product {
    private final String id;
    private final String name;
    private final String category;
    private final double price;
    private int quantity;

    Product(String id, String name, String category, double price, int quantity) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.price = price;
        this.quantity = quantity;
    }

    String getId() {
        return id;
    }

    String getName() {
        return name;
    }

    String getCategory() {
        return category;
    }

    double getPrice() {
        return price;
    }

    int getQuantity() {
        return quantity;
    }

    void addStock(int amount) {
        quantity += amount;
    }

    boolean removeStock(int amount) {
        if (amount > quantity) {
            return false;
        }
        quantity -= amount;
        return true;
    }

    double totalValue() {
        return price * quantity;
    }

    boolean isLowStock(int limit) {
        return quantity < limit;
    }

    @Override
    public String toString() {
        return String.format("%s | %s | %s | Price: %.2f | Qty: %d | Value: %.2f",
                id, name, category, price, quantity, totalValue());
    }
}
