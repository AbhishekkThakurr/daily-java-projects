import java.time.LocalDate;
import java.time.Period;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Scanner;

public class EventCountdown {

    static class Event {
        private final String name;
        private final LocalDate date;

        Event(String name, LocalDate date) {
            this.name = name;
            this.date = date;
        }

        String getName() {
            return name;
        }

        LocalDate getDate() {
            return date;
        }

        long daysFrom(LocalDate today) {
            return ChronoUnit.DAYS.between(today, date);
        }

        String countdownText(LocalDate today) {
            long days = daysFrom(today);
            if (days == 0) {
                return "Today!";
            } else if (days == 1) {
                return "Tomorrow (1 day left)";
            } else if (days > 1) {
                Period period = Period.between(today, date);
                StringBuilder sb = new StringBuilder();
                sb.append(days).append(" days left");
                if (period.getMonths() > 0 || period.getYears() > 0) {
                    sb.append(" (");
                    if (period.getYears() > 0) {
                        sb.append(period.getYears()).append(" yr ");
                    }
                    if (period.getMonths() > 0) {
                        sb.append(period.getMonths()).append(" mo ");
                    }
                    sb.append(period.getDays()).append(" days)");
                }
                return sb.toString();
            } else {
                return Math.abs(days) + " days ago (passed)";
            }
        }
    }

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter DISPLAY_FORMAT = DateTimeFormatter.ofPattern("EEE, dd MMM yyyy");

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        List<Event> events = new ArrayList<>();
        LocalDate today = LocalDate.now();

        System.out.println("=== Event Countdown & Reminder ===");
        System.out.println("Today is: " + today.format(DISPLAY_FORMAT));
        System.out.println("----------------------------------------");

        boolean running = true;
        while (running) {
            printMenu();
            System.out.print("Enter your choice: ");
            String choiceInput = scanner.nextLine().trim();
            int choice;
            try {
                choice = Integer.parseInt(choiceInput);
            } catch (NumberFormatException e) {
                System.out.println("Invalid choice. Please enter a number from 1 to 5.");
                continue;
            }

            switch (choice) {
                case 1 -> addEvent(scanner, events);
                case 2 -> listEvents(events, today);
                case 3 -> showUpcoming(scanner, events, today);
                case 4 -> deleteEvent(scanner, events);
                case 5 -> {
                    System.out.println("Goodbye! Stay on time.");
                    running = false;
                }
                default -> System.out.println("Invalid choice. Please enter a number from 1 to 5.");
            }
        }
        scanner.close();
    }

    private static void printMenu() {
        System.out.println("1. Add a new event");
        System.out.println("2. List all events (sorted by date)");
        System.out.println("3. Show upcoming events within N days");
        System.out.println("4. Delete an event by name");
        System.out.println("5. Exit");
    }

    private static void addEvent(Scanner scanner, List<Event> events) {
        System.out.print("Enter event name: ");
        String name = scanner.nextLine().trim();
        if (name.isEmpty()) {
            System.out.println("Event name cannot be empty.");
            return;
        }

        System.out.print("Enter event date (yyyy-MM-dd): ");
        String dateInput = scanner.nextLine().trim();
        try {
            LocalDate date = LocalDate.parse(dateInput, DATE_FORMAT);
            events.add(new Event(name, date));
            System.out.println("Event added: " + name + " on " + date.format(DISPLAY_FORMAT));
        } catch (DateTimeParseException e) {
            System.out.println("Invalid date format. Please use yyyy-MM-dd (e.g. 2026-12-25).");
        }
    }

    private static void listEvents(List<Event> events, LocalDate today) {
        if (events.isEmpty()) {
            System.out.println("No events added yet.");
            return;
        }
        List<Event> sorted = new ArrayList<>(events);
        sorted.sort(Comparator.comparing(Event::getDate));

        System.out.println("--- All Events (" + sorted.size() + ") ---");
        for (Event event : sorted) {
            System.out.printf("%-25s | %s | %s%n",
                    event.getName(),
                    event.getDate().format(DISPLAY_FORMAT),
                    event.countdownText(today));
        }
    }

    private static void showUpcoming(Scanner scanner, List<Event> events, LocalDate today) {
        if (events.isEmpty()) {
            System.out.println("No events added yet.");
            return;
        }
        System.out.print("Show events within how many days? ");
        String input = scanner.nextLine().trim();
        int withinDays;
        try {
            withinDays = Integer.parseInt(input);
            if (withinDays < 0) {
                System.out.println("Days cannot be negative.");
                return;
            }
        } catch (NumberFormatException e) {
            System.out.println("Invalid number. Please enter a whole number.");
            return;
        }

        List<Event> upcoming = new ArrayList<>();
        for (Event event : events) {
            long days = event.daysFrom(today);
            if (days >= 0 && days <= withinDays) {
                upcoming.add(event);
            }
        }
        upcoming.sort(Comparator.comparing(Event::getDate));

        if (upcoming.isEmpty()) {
            System.out.println("No upcoming events within " + withinDays + " days.");
            return;
        }
        System.out.println("--- Upcoming within " + withinDays + " days (" + upcoming.size() + ") ---");
        for (Event event : upcoming) {
            System.out.printf("%-25s | %s | %s%n",
                    event.getName(),
                    event.getDate().format(DISPLAY_FORMAT),
                    event.countdownText(today));
        }
    }

    private static void deleteEvent(Scanner scanner, List<Event> events) {
        if (events.isEmpty()) {
            System.out.println("No events to delete.");
            return;
        }
        System.out.print("Enter event name to delete: ");
        String name = scanner.nextLine().trim();
        boolean removed = events.removeIf(e -> e.getName().equalsIgnoreCase(name));
        if (removed) {
            System.out.println("Event deleted: " + name);
        } else {
            System.out.println("No event found with name: " + name);
        }
    }
}
