import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Scanner;

/**
 * Day 40: Arithmetic Expression Evaluator
 *
 * Evaluates infix expressions such as "3 + 4 * (2 - 1) ^ 2" using the
 * shunting-yard algorithm: the expression is first converted to postfix
 * (Reverse Polish) notation, which is then evaluated with a stack.
 *
 * Supported: + - * / % ^ (power), parentheses, decimal numbers and
 * unary plus/minus (for example "-5", "2 * -3", "2 ^ -2").
 */
public class ExpressionEvaluator {

    /** Thrown when an expression is malformed or cannot be evaluated. */
    static class ExpressionException extends Exception {
        ExpressionException(String message) {
            super(message);
        }
    }

    private enum TokenType { NUMBER, OPERATOR, LEFT_PAREN, RIGHT_PAREN }

    private record Token(TokenType type, String text, double value) {
        static Token number(double value, String text) {
            return new Token(TokenType.NUMBER, text, value);
        }

        static Token operator(String text) {
            return new Token(TokenType.OPERATOR, text, 0);
        }

        static Token paren(TokenType type, String text) {
            return new Token(type, text, 0);
        }

        boolean isUnary() {
            return text.equals("u-") || text.equals("u+");
        }
    }

    // ------------------------------------------------------------------
    // Step 1: split the raw text into tokens
    // ------------------------------------------------------------------
    static List<Token> tokenize(String input) throws ExpressionException {
        List<Token> tokens = new ArrayList<>();
        int i = 0;
        while (i < input.length()) {
            char c = input.charAt(i);

            if (Character.isWhitespace(c)) {
                i++;
                continue;
            }

            if (Character.isDigit(c) || c == '.') {
                int start = i;
                boolean dotSeen = false;
                while (i < input.length()
                        && (Character.isDigit(input.charAt(i)) || input.charAt(i) == '.')) {
                    if (input.charAt(i) == '.') {
                        if (dotSeen) {
                            throw new ExpressionException(
                                    "Invalid number near position " + (i + 1));
                        }
                        dotSeen = true;
                    }
                    i++;
                }
                String text = input.substring(start, i);
                try {
                    tokens.add(Token.number(Double.parseDouble(text), text));
                } catch (NumberFormatException e) {
                    throw new ExpressionException("Invalid number: " + text);
                }
                continue;
            }

            if (c == '(') {
                tokens.add(Token.paren(TokenType.LEFT_PAREN, "("));
                i++;
                continue;
            }
            if (c == ')') {
                tokens.add(Token.paren(TokenType.RIGHT_PAREN, ")"));
                i++;
                continue;
            }

            if ("+-*/%^".indexOf(c) >= 0) {
                // A + or - is unary when it starts the expression or follows
                // another operator or an opening parenthesis.
                boolean unaryContext = tokens.isEmpty()
                        || tokens.get(tokens.size() - 1).type() == TokenType.OPERATOR
                        || tokens.get(tokens.size() - 1).type() == TokenType.LEFT_PAREN;
                if ((c == '+' || c == '-') && unaryContext) {
                    tokens.add(Token.operator(c == '-' ? "u-" : "u+"));
                } else {
                    tokens.add(Token.operator(String.valueOf(c)));
                }
                i++;
                continue;
            }

            throw new ExpressionException(
                    "Unexpected character '" + c + "' at position " + (i + 1));
        }
        if (tokens.isEmpty()) {
            throw new ExpressionException("Expression is empty");
        }
        return tokens;
    }

    // ------------------------------------------------------------------
    // Step 2: check the token order makes sense (catches "2 3", "2 +", ...)
    // ------------------------------------------------------------------
    static void validate(List<Token> tokens) throws ExpressionException {
        for (int i = 0; i < tokens.size(); i++) {
            Token current = tokens.get(i);
            Token next = (i + 1 < tokens.size()) ? tokens.get(i + 1) : null;

            if (current.type() == TokenType.NUMBER && next != null
                    && (next.type() == TokenType.NUMBER
                        || next.type() == TokenType.LEFT_PAREN)) {
                throw new ExpressionException(
                        "Missing operator after '" + current.text() + "'");
            }
            if (current.type() == TokenType.RIGHT_PAREN && next != null
                    && (next.type() == TokenType.NUMBER
                        || next.type() == TokenType.LEFT_PAREN)) {
                throw new ExpressionException("Missing operator after ')'");
            }
            if (current.type() == TokenType.LEFT_PAREN && next != null
                    && next.type() == TokenType.RIGHT_PAREN) {
                throw new ExpressionException("Empty parentheses '()'");
            }
            if (next == null && (current.type() == TokenType.OPERATOR
                    || current.type() == TokenType.LEFT_PAREN)) {
                throw new ExpressionException(
                        "Expression cannot end with '" + current.text() + "'");
            }
            if (i == 0 && current.type() == TokenType.OPERATOR && !current.isUnary()) {
                throw new ExpressionException(
                        "Expression cannot start with '" + current.text() + "'");
            }
        }
    }

    private static int precedence(Token operator) {
        return switch (operator.text()) {
            case "u-", "u+" -> 3;
            case "^" -> 4;
            case "*", "/", "%" -> 2;
            case "+", "-" -> 1;
            default -> 0;
        };
    }

    private static boolean isRightAssociative(Token operator) {
        return operator.text().equals("^") || operator.isUnary();
    }

    // ------------------------------------------------------------------
    // Step 3: shunting-yard - infix tokens to postfix tokens
    // ------------------------------------------------------------------
    static List<Token> toPostfix(List<Token> tokens) throws ExpressionException {
        List<Token> output = new ArrayList<>();
        Deque<Token> operators = new ArrayDeque<>();

        for (Token token : tokens) {
            switch (token.type()) {
                case NUMBER -> output.add(token);
                case LEFT_PAREN -> operators.push(token);
                case RIGHT_PAREN -> {
                    boolean matched = false;
                    while (!operators.isEmpty()) {
                        Token top = operators.pop();
                        if (top.type() == TokenType.LEFT_PAREN) {
                            matched = true;
                            break;
                        }
                        output.add(top);
                    }
                    if (!matched) {
                        throw new ExpressionException("Mismatched ')' - no matching '('");
                    }
                }
                case OPERATOR -> {
                    // Unary +/- are prefix operators: they bind to what
                    // follows, so they are pushed without popping first.
                    if (!token.isUnary()) {
                        while (!operators.isEmpty()
                                && operators.peek().type() == TokenType.OPERATOR
                                && (precedence(operators.peek()) > precedence(token)
                                    || (precedence(operators.peek()) == precedence(token)
                                        && !isRightAssociative(token)))) {
                            output.add(operators.pop());
                        }
                    }
                    operators.push(token);
                }
            }
        }

        while (!operators.isEmpty()) {
            Token top = operators.pop();
            if (top.type() == TokenType.LEFT_PAREN) {
                throw new ExpressionException("Mismatched '(' - no matching ')'");
            }
            output.add(top);
        }
        return output;
    }

    // ------------------------------------------------------------------
    // Step 4: evaluate the postfix form with a stack
    // ------------------------------------------------------------------
    static double evaluatePostfix(List<Token> postfix) throws ExpressionException {
        Deque<Double> stack = new ArrayDeque<>();

        for (Token token : postfix) {
            if (token.type() == TokenType.NUMBER) {
                stack.push(token.value());
                continue;
            }
            if (token.isUnary()) {
                if (stack.isEmpty()) {
                    throw new ExpressionException("Missing value for unary operator");
                }
                double value = stack.pop();
                stack.push(token.text().equals("u-") ? -value : value);
                continue;
            }
            if (stack.size() < 2) {
                throw new ExpressionException(
                        "Missing operand for '" + token.text() + "'");
            }
            double right = stack.pop();
            double left = stack.pop();
            double result = switch (token.text()) {
                case "+" -> left + right;
                case "-" -> left - right;
                case "*" -> left * right;
                case "/" -> {
                    if (right == 0) {
                        throw new ExpressionException("Division by zero");
                    }
                    yield left / right;
                }
                case "%" -> {
                    if (right == 0) {
                        throw new ExpressionException("Modulo by zero");
                    }
                    yield left % right;
                }
                case "^" -> Math.pow(left, right);
                default -> throw new ExpressionException(
                        "Unknown operator '" + token.text() + "'");
            };
            if (Double.isNaN(result) || Double.isInfinite(result)) {
                throw new ExpressionException("Result is not a finite number");
            }
            stack.push(result);
        }

        if (stack.size() != 1) {
            throw new ExpressionException("Invalid expression");
        }
        return stack.pop();
    }

    /** Full pipeline: text -> tokens -> postfix -> value. */
    static double evaluate(String expression) throws ExpressionException {
        List<Token> tokens = tokenize(expression);
        validate(tokens);
        return evaluatePostfix(toPostfix(tokens));
    }

    /** Postfix form as readable text, e.g. "3 4 2 * +". */
    static String postfixText(String expression) throws ExpressionException {
        List<Token> tokens = tokenize(expression);
        validate(tokens);
        StringBuilder sb = new StringBuilder();
        for (Token token : toPostfix(tokens)) {
            if (sb.length() > 0) {
                sb.append(' ');
            }
            sb.append(token.isUnary() ? token.text().substring(1) + " (unary)"
                                      : token.text());
        }
        return sb.toString();
    }

    /** Print whole numbers without a trailing ".0". */
    static String format(double value) {
        if (value == Math.rint(value) && Math.abs(value) < 1e15) {
            return String.valueOf((long) value);
        }
        String text = String.format("%.10f", value);
        text = text.replaceAll("0+$", "").replaceAll("\\.$", "");
        return text;
    }

    public static void main(String[] args) {
        // One-shot mode: java ExpressionEvaluator "3 + 4 * 2"
        if (args.length > 0) {
            String expression = String.join(" ", args);
            try {
                System.out.println("Postfix: " + postfixText(expression));
                System.out.println("Result : " + format(evaluate(expression)));
            } catch (ExpressionException e) {
                System.out.println("Error: " + e.getMessage());
            }
            return;
        }

        System.out.println("=== Arithmetic Expression Evaluator ===");
        System.out.println("Operators: +  -  *  /  %  ^   Parentheses and decimals work too.");
        System.out.println("Type an expression, or 'exit' to quit.");

        try (Scanner scanner = new Scanner(System.in)) {
            while (true) {
                System.out.print("\nExpression: ");
                if (!scanner.hasNextLine()) {
                    break;
                }
                String line = scanner.nextLine().trim();
                if (line.equalsIgnoreCase("exit") || line.equalsIgnoreCase("quit")) {
                    System.out.println("Bye!");
                    break;
                }
                if (line.isEmpty()) {
                    continue;
                }
                try {
                    System.out.println("Postfix: " + postfixText(line));
                    System.out.println("Result : " + format(evaluate(line)));
                } catch (ExpressionException e) {
                    System.out.println("Error: " + e.getMessage());
                }
            }
        }
    }
}
