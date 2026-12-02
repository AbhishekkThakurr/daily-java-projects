# Day 20: Event Countdown & Reminder

A console-based Java program to add events with dates and see how many days are left for each one. It uses the modern `java.time` API to parse, format, sort, and compare dates, and shows upcoming events within a chosen number of days.

## What it does

- Adds a new event with a name and a date (`yyyy-MM-dd`), with validation for empty names and wrong date formats
- Lists all events sorted by date, with a friendly countdown ("Today!", "Tomorrow", "X days left", or "X days ago (passed)")
- Shows only the events coming up within the next N days
- Deletes an event by name (case-insensitive)
- Prints today's date in a readable format at startup

## Concepts used

- Classes and objects (static nested `Event` class, encapsulation with getters)
- `java.time.LocalDate` and `LocalDate.now()` for working with dates
- `DateTimeFormatter` for parsing (`yyyy-MM-dd`) and display (`EEE, dd MMM yyyy`) formats
- `DateTimeParseException` handling for invalid date input
- `ChronoUnit.DAYS.between()` to calculate days remaining
- `Period.between()` to break a longer gap into years, months, and days
- `ArrayList` and the `List` interface
- `Comparator.comparing()` to sort events by date
- `removeIf()` with a lambda to delete an event by name
- `Scanner` input with `try-catch` validation, `switch` expressions, and `printf()` for aligned output

## How to run

```bash
javac EventCountdown.java
java EventCountdown
```

## Sample run

```text
=== Event Countdown & Reminder ===
Today is: Wed, 02 Dec 2026
----------------------------------------
1. Add a new event
2. List all events (sorted by date)
3. Show upcoming events within N days
4. Delete an event by name
5. Exit
Enter your choice: 1
Enter event name: Christmas
Enter event date (yyyy-MM-dd): 2026-12-25
Event added: Christmas on Fri, 25 Dec 2026
Enter your choice: 1
Enter event name: New Year
Enter event date (yyyy-MM-dd): 2027-01-01
Event added: New Year on Fri, 01 Jan 2027
Enter your choice: 1
Enter event name: Project Deadline
Enter event date (yyyy-MM-dd): 2026-12-10
Event added: Project Deadline on Thu, 10 Dec 2026
Enter your choice: 2
--- All Events (3) ---
Project Deadline          | Thu, 10 Dec 2026 | 8 days left
Christmas                 | Fri, 25 Dec 2026 | 23 days left
New Year                  | Fri, 01 Jan 2027 | 30 days left
Enter your choice: 3
Show events within how many days? 30
--- Upcoming within 30 days (3) ---
Project Deadline          | Thu, 10 Dec 2026 | 8 days left
Christmas                 | Fri, 25 Dec 2026 | 23 days left
New Year                  | Fri, 01 Jan 2027 | 30 days left
Enter your choice: 5
Goodbye! Stay on time.
```
