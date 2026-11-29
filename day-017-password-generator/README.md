# Day 17 — Password Generator

A console program that generates strong random passwords. The user
chooses the length (8–64) and which character sets to include —
uppercase, lowercase, digits and symbols. The program guarantees at
least one character from every chosen set, fills the remaining
positions randomly, shuffles the result so the guaranteed characters
are not always at the front, and prints a simple strength rating.
A separate menu option checks the strength of a password the user
types in, and another generates several passwords in one go.

## Concepts used

- **SecureRandom** — `java.security.SecureRandom` picks each
  character; it is designed for security-sensitive randomness,
  unlike the plain `Random` used in earlier games
- **StringBuilder** — the combined character pool and the final
  password are built with `StringBuilder.append(...)` instead of
  repeated `+` concatenation in a loop
- **ArrayList and Collections.shuffle** — the password characters
  are collected in an `ArrayList<Character>` and shuffled with
  `Collections.shuffle(list, RANDOM)` so their order is random
- **Constants** — the four character sets (`UPPERCASE`, `LOWERCASE`,
  `DIGITS`, `SYMBOLS`) are `static final` fields shared by every
  method
- **Methods** — generation, strength scoring and input reading are
  split into small methods (`generatePassword`, `strengthLabel`,
  `readInt`, `readYesNo`) instead of one long `main`
- **Streams on a String** — `password.chars().anyMatch(...)` checks
  whether the password contains an uppercase letter, a digit, and
  so on, when scoring its strength
- **Input validation** — length must be 8–64, yes/no answers accept
  only `y`/`yes`/`n`/`no`, and choosing no character set at all is
  rejected with a message instead of crashing

## How to run

```bash
javac PasswordGenerator.java
java PasswordGenerator
```

## Sample run

Generated one 16-character password using all four character sets,
then checked the strength of `MyPass123!xyz`, then exited. The
generated password is random, so yours will differ.

```
=== Password Generator ===

1. Generate a password
2. Generate multiple passwords
3. Check password strength
4. Exit
Choose an option: Password length (8-64): Include uppercase letters? (y/n): Include lowercase letters? (y/n): Include digits? (y/n): Include symbols? (y/n): Generated password: Pzn*r-s7R<t?P1gN
Strength: Very Strong

1. Generate a password
2. Generate multiple passwords
3. Check password strength
4. Exit
Choose an option: Enter a password to check: Length: 13
Strength: Very Strong

1. Generate a password
2. Generate multiple passwords
3. Check password strength
4. Exit
Choose an option: Goodbye!
```
