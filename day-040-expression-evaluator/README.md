# Day 40: Arithmetic Expression Evaluator

Evaluates infix arithmetic expressions like `3 + 4 * (2 - 1) ^ 2` the way a
calculator or compiler does: the expression is tokenised, converted to
postfix (Reverse Polish) notation with the **shunting-yard algorithm**, and
then evaluated with a stack. The postfix form is printed too, so you can see
exactly how operator precedence was applied.

## What it does

- Supports `+`, `-`, `*`, `/`, `%` and `^` (power), parentheses and decimals
- Correct precedence: `^` binds tightest, then `* / %`, then `+ -`
- `^` is right-associative, so `2 ^ 3 ^ 2` means `2 ^ (3 ^ 2)` = 512
- Unary plus/minus works anywhere: `-5`, `2 * -3`, `2 ^ -2`, `-(2 + 3)`,
  and `-2^2` correctly gives `-4` while `(-2)^2` gives `4`
- Clear error messages instead of crashes: division by zero, mismatched
  parentheses, missing operator (`2 3`), trailing operator (`2 +`), empty
  parentheses, unexpected characters
- Interactive mode (type expressions until `exit`) or one-shot mode from the
  command line

## Concepts used

- Shunting-yard algorithm (infix → postfix conversion)
- Tokenising / lexical scanning of raw text
- `ArrayDeque` used as a stack (operator stack and value stack)
- Operator precedence and associativity tables
- `enum` and `record` for tokens, switch expressions
- Custom checked exception (`ExpressionException`) for clean error reporting
- Input validation before evaluation

## How to run

```bash
javac ExpressionEvaluator.java
java ExpressionEvaluator
```

One-shot mode:

```bash
java ExpressionEvaluator "2 ^ 3 ^ 2"
```

## Sample run

```text
=== Arithmetic Expression Evaluator ===
Operators: +  -  *  /  %  ^   Parentheses and decimals work too.
Type an expression, or 'exit' to quit.

Expression: 3 + 4 * (2 - 1) ^ 2
Postfix: 3 4 2 1 - 2 ^ * +
Result : 7

Expression: -2^2
Postfix: 2 2 ^ - (unary)
Result : -4

Expression: 2^-2
Postfix: 2 2 - (unary) ^
Result : 0.25

Expression: 10 / 0
Postfix: 10 0 /
Error: Division by zero

Expression: exit
Bye!
```
