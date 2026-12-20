# Day 38 — JSON Parser

A small recursive-descent parser that reads JSON text and converts it into plain Java values, then pretty-prints it back as indented JSON. Invalid input is rejected with the exact position of the problem.

## What it does

- Parses every JSON type: objects, arrays, strings (including `\"`, `\\`, `\n`, `\uXXXX` escapes), numbers (whole numbers become `Long`, decimals/exponents become `Double`), `true`/`false`, and `null`
- Objects become a `LinkedHashMap<String, Object>`, so keys keep the order they were written in; arrays become an `ArrayList<Object>`
- Pretty-prints the parsed value with two-space indentation
- Menu-driven demo: parse the built-in sample, or type your own one-line JSON

## Concepts used

- Recursive descent parsing (one method per grammar rule: value, object, array, string, number, literal)
- Recursion for nested objects and arrays
- `LinkedHashMap`, `ArrayList`, and `Map.Entry` iteration
- Custom checked exception (`JsonParseException`) carrying the error position
- Switch expressions, pattern matching for `instanceof`, `StringBuilder`
- Character-by-character scanning with a position index

## How to run

```bash
javac JsonParser.java
java JsonParser
```

## Sample run

```text
=== JSON Parser ===
1. Parse the built-in sample
2. Parse your own JSON (one line)
3. Exit
Choose an option: 1
Input: {"name":"Thakur","semester":3,"skills":["Java","DevOps"],"cgpa":8.5,"active":true,"mentor":null}
Parsed OK - top level: object with 6 key(s): [name, semester, skills, cgpa, active, mentor]
Pretty printed:
{
  "name": "Thakur",
  "semester": 3,
  "skills": [
    "Java",
    "DevOps"
  ],
  "cgpa": 8.5,
  "active": true,
  "mentor": null
}

=== JSON Parser ===
1. Parse the built-in sample
2. Parse your own JSON (one line)
3. Exit
Choose an option: 2
Enter JSON: {"broken": }
Invalid JSON: Unexpected character '}' (at position 11)

=== JSON Parser ===
1. Parse the built-in sample
2. Parse your own JSON (one line)
3. Exit
Choose an option: 3
Bye!
```
