import java.util.*;
import java.util.stream.*;

/**
 * Day 19: Employee Salary Manager
 * A console app to manage employees and analyse salaries using the Stream API.
 */
public class EmployeeSalaryManager {

    static class Employee {
        private final String name;
        private final String department;
        private double salary;
        private final int experienceYears;

        Employee(String name, String department, double salary, int experienceYears) {
            this.name = name;
            this.department = department;
            this.salary = salary;
            this.experienceYears = experienceYears;
        }

        String getName() { return name; }
        String getDepartment() { return department; }
        double getSalary() { return salary; }
        int getExperienceYears() { return experienceYears; }
        void setSalary(double salary) { this.salary = salary; }

        @Override
        public String toString() {
            return String.format("%-18s | %-14s | Rs %10.2f | %2d yrs exp",
                    name, department, salary, experienceYears);
        }
    }

    private final List<Employee> employees = new ArrayList<>();
    private final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        EmployeeSalaryManager manager = new EmployeeSalaryManager();
        manager.loadSampleData();
        manager.run();
    }

    private void loadSampleData() {
        employees.add(new Employee("Aarav Sharma", "Engineering", 85000, 4));
        employees.add(new Employee("Ishita Verma", "Engineering", 92000, 6));
        employees.add(new Employee("Rahul Singh", "Sales", 55000, 2));
        employees.add(new Employee("Priya Nair", "HR", 60000, 3));
        employees.add(new Employee("Karan Mehta", "Engineering", 78000, 3));
        employees.add(new Employee("Sneha Gupta", "Sales", 64000, 5));
        employees.add(new Employee("Vikram Yadav", "HR", 58000, 1));
    }

    private void run() {
        System.out.println("=== Employee Salary Manager ===");
        System.out.println("Sample data loaded: " + employees.size() + " employees");

        boolean running = true;
        while (running) {
            printMenu();
            int choice = readInt("Enter your choice: ");
            switch (choice) {
                case 1 -> listAll();
                case 2 -> addEmployee();
                case 3 -> filterByDepartment();
                case 4 -> showHighestPaid();
                case 5 -> showAverageSalary();
                case 6 -> sortBySalary();
                case 7 -> giveHikeToExperienced();
                case 8 -> {
                    running = false;
                    System.out.println("Thank you for using Employee Salary Manager. Goodbye!");
                }
                default -> System.out.println("Invalid choice. Please enter a number between 1 and 8.");
            }
            System.out.println();
        }
    }

    private void printMenu() {
        System.out.println("----------------------------------------");
        System.out.println("1. List all employees");
        System.out.println("2. Add a new employee");
        System.out.println("3. Filter employees by department");
        System.out.println("4. Show highest paid employee");
        System.out.println("5. Show average salary");
        System.out.println("6. List employees sorted by salary (high to low)");
        System.out.println("7. Give 10% hike to employees with 3+ years experience");
        System.out.println("8. Exit");
    }

    private void listAll() {
        if (employees.isEmpty()) {
            System.out.println("No employees found.");
            return;
        }
        System.out.println("--- All Employees (" + employees.size() + ") ---");
        employees.forEach(System.out::println);
    }

    private void addEmployee() {
        System.out.print("Enter employee name: ");
        String name = scanner.nextLine().trim();
        if (name.isEmpty()) {
            System.out.println("Name cannot be empty.");
            return;
        }
        System.out.print("Enter department: ");
        String department = scanner.nextLine().trim();
        if (department.isEmpty()) {
            System.out.println("Department cannot be empty.");
            return;
        }
        double salary = readDouble("Enter monthly salary (Rs): ");
        if (salary <= 0) {
            System.out.println("Salary must be greater than 0.");
            return;
        }
        int experience = readInt("Enter experience in years: ");
        if (experience < 0) {
            System.out.println("Experience cannot be negative.");
            return;
        }
        employees.add(new Employee(name, department, salary, experience));
        System.out.println("Employee added successfully: " + name);
    }

    private void filterByDepartment() {
        System.out.print("Enter department to filter (e.g. Engineering, Sales, HR): ");
        String dept = scanner.nextLine().trim();

        List<Employee> filtered = employees.stream()
                .filter(e -> e.getDepartment().equalsIgnoreCase(dept))
                .collect(Collectors.toList());

        if (filtered.isEmpty()) {
            System.out.println("No employees found in department: " + dept);
            return;
        }
        System.out.println("--- Employees in " + dept + " (" + filtered.size() + ") ---");
        filtered.forEach(System.out::println);

        double deptAverage = filtered.stream()
                .mapToDouble(Employee::getSalary)
                .average()
                .orElse(0.0);
        System.out.printf("Average salary in %s: Rs %.2f%n", dept, deptAverage);
    }

    private void showHighestPaid() {
        Optional<Employee> highest = employees.stream()
                .max(Comparator.comparingDouble(Employee::getSalary));

        if (highest.isPresent()) {
            System.out.println("Highest paid employee:");
            System.out.println(highest.get());
        } else {
            System.out.println("No employees found.");
        }
    }

    private void showAverageSalary() {
        OptionalDouble average = employees.stream()
                .mapToDouble(Employee::getSalary)
                .average();

        if (average.isPresent()) {
            System.out.printf("Average salary of %d employees: Rs %.2f%n",
                    employees.size(), average.getAsDouble());

            double total = employees.stream()
                    .mapToDouble(Employee::getSalary)
                    .sum();
            System.out.printf("Total monthly salary payout: Rs %.2f%n", total);
        } else {
            System.out.println("No employees found.");
        }
    }

    private void sortBySalary() {
        if (employees.isEmpty()) {
            System.out.println("No employees found.");
            return;
        }
        System.out.println("--- Employees sorted by salary (high to low) ---");
        employees.stream()
                .sorted(Comparator.comparingDouble(Employee::getSalary).reversed())
                .forEach(System.out::println);
    }

    private void giveHikeToExperienced() {
        long eligibleCount = employees.stream()
                .filter(e -> e.getExperienceYears() >= 3)
                .count();

        if (eligibleCount == 0) {
            System.out.println("No employees with 3+ years experience found.");
            return;
        }

        System.out.println("Giving 10% hike to " + eligibleCount + " employee(s) with 3+ years experience...");
        employees.stream()
                .filter(e -> e.getExperienceYears() >= 3)
                .forEach(e -> {
                    double oldSalary = e.getSalary();
                    double newSalary = oldSalary * 1.10;
                    e.setSalary(newSalary);
                    System.out.printf("%-18s : Rs %.2f -> Rs %.2f%n", e.getName(), oldSalary, newSalary);
                });
        System.out.println("Hike applied successfully.");
    }

    private int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException ex) {
                System.out.println("Please enter a valid whole number.");
            }
        }
    }

    private double readDouble(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                return Double.parseDouble(input);
            } catch (NumberFormatException ex) {
                System.out.println("Please enter a valid number.");
            }
        }
    }
}
