# Day 18 — Inventory Manager

A console program to manage a small shop inventory. It starts with
three sample products, and from a menu you can add products, view
everything in a sorted table, search by ID or name, add or remove
stock, see which products are running low, check the total value of
the inventory, and save or load the whole inventory from a CSV file
so the data survives between runs.

## Concepts used

- **Classes and objects** — a `Product` class holds the ID, name,
  category, price and quantity, with methods like `addStock`,
  `removeStock`, `totalValue` and `isLowStock`; `removeStock`
  refuses to take the quantity below zero
- **HashMap** — products are stored in a `HashMap<String, Product>`
  keyed by product ID (upper-cased), so search, update and remove by
  ID are direct lookups with `get`, `containsKey` and `remove`
- **ArrayList and Comparator** — the "view all" screen copies the map
  values into an `ArrayList` and sorts by name with
  `Comparator.comparing(...)`; the low-stock report sorts by quantity
  with `Comparator.comparingInt(...)`
- **File handling** — `BufferedWriter`/`FileWriter` save one product
  per line as CSV, and `BufferedReader`/`FileReader` load it back;
  both use try-with-resources, and bad lines are skipped with a
  message instead of crashing (split with a limit, `NumberFormatException`)
- **String methods** — `equalsIgnoreCase`, `toLowerCase().contains(...)`
  for name search, `isBlank`, `trim`, and `String.format` /
  `printf` for the aligned table
- **Input validation** — helper methods `readInt`, `readDouble` and
  `readNonEmpty` keep asking until the input is usable, and negative
  prices or quantities are rejected

## How to run

```bash
javac InventoryManager.java
java InventoryManager
```

## Sample run

Viewed the sample inventory, added a USB Cable, checked the
low-stock report and total value, searched for `P102`, restocked it
by 10, saved to file, loaded it back, viewed again, then exited.

```
=== Inventory Manager ===
1. Add product
2. View all products
3. Search product
4. Update stock
5. Remove product
6. Low-stock report
7. Total inventory value
8. Save to file
9. Load from file
10. Exit
Choose an option: ID     Name                    Category        Price      Qty   Value
---------------------------------------------------------------------
P102   Notebook A5             Stationery        120.00     3    360.00
P103   Steel Water Bottle      Home              499.00    20   9980.00
P101   Wireless Mouse          Electronics       799.00    12   9588.00

Choose an option: Product ID: Product name: Category: Price: Quantity: Product added: USB Cable (P104)

Choose an option: Low-stock products (below 5 units):
- Notebook A5 (P102): 3 left

Choose an option: Total inventory value: 22320.00 (4 products, 43 units)

Choose an option: Enter product ID or name: Found: P102 | Notebook A5 | Stationery | Price: 120.00 | Qty: 3 | Value: 360.00

Choose an option: Product ID: Current stock of Notebook A5: 3
Change in stock (+ to add, - to remove): Stock updated. New quantity: 13

Choose an option: Saved 4 products to inventory.csv

Choose an option: Loaded 4 products from inventory.csv

Choose an option: ID     Name                    Category        Price      Qty   Value
---------------------------------------------------------------------
P102   Notebook A5             Stationery        120.00    13   1560.00
P103   Steel Water Bottle      Home              499.00    20   9980.00
P104   USB Cable               Electronics       299.00     8   2392.00
P101   Wireless Mouse          Electronics       799.00    12   9588.00

Choose an option: Goodbye!
```
