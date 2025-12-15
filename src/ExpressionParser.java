import java.util.*;

public class ExpressionParser {
    private boolean degreeMode;
    private static final Map<String, FunctionHandler> FUNCTIONS = new HashMap<>();
    private static final Map<String, Integer> PRECEDENCE = new HashMap<>();
    private static final List<String> FUNCTION_NAMES = new ArrayList<>();

    static {
        // Setup precedence
        PRECEDENCE.put("+", 1);
        PRECEDENCE.put("-", 1);
        PRECEDENCE.put("*", 2);
        PRECEDENCE.put("/", 2);
        PRECEDENCE.put("%", 2);
        PRECEDENCE.put("^", 3);
        PRECEDENCE.put("~", 4);
        PRECEDENCE.put("sq", 4);
        PRECEDENCE.put("inv", 4);

        // Setup function handlers
        FUNCTIONS.put("sin", ExpressionParser::handleSin);
        FUNCTIONS.put("cos", ExpressionParser::handleCos);
        FUNCTIONS.put("tan", ExpressionParser::handleTan);
        FUNCTIONS.put("asin", ExpressionParser::handleAsin);
        FUNCTIONS.put("acos", ExpressionParser::handleAcos);
        FUNCTIONS.put("atan", ExpressionParser::handleAtan);
        FUNCTIONS.put("sinh", (p, args) -> Math.sinh(args[0]));
        FUNCTIONS.put("cosh", (p, args) -> Math.cosh(args[0]));
        FUNCTIONS.put("tanh", (p, args) -> Math.tanh(args[0]));
        FUNCTIONS.put("asinh", (p, args) -> Math.log(args[0] + Math.sqrt(args[0] * args[0] + 1)));
        FUNCTIONS.put("acosh", ExpressionParser::handleAcosh);
        FUNCTIONS.put("atanh", ExpressionParser::handleAtanh);
        FUNCTIONS.put("sqrt", ExpressionParser::handleSqrt);
        FUNCTIONS.put("cbrt", (p, args) -> Math.cbrt(args[0]));
        FUNCTIONS.put("yroot", (p, args) -> Math.pow(args[1], 1.0 / args[0]));
        FUNCTIONS.put("abs", (p, args) -> Math.abs(args[0]));
        FUNCTIONS.put("logE", ExpressionParser::handleLogE);
        FUNCTIONS.put("log10", ExpressionParser::handleLog10);
        FUNCTIONS.put("exp", (p, args) -> Math.exp(args[0]));
        FUNCTIONS.put("sq", (p, args) -> args[0] * args[0]);
        FUNCTIONS.put("inv", ExpressionParser::handleInv);
        FUNCTIONS.put("pow2", (p, args) -> Math.pow(2, args[0]));
        FUNCTIONS.put("fact", ExpressionParser::handleFact);
        FUNCTIONS.put("pow", (p, args) -> Math.pow(args[0], args[1]));

        FUNCTION_NAMES.addAll(FUNCTIONS.keySet());
        // Sort by descending length so longer names (e.g. "atanh") are matched before
        // shorter ones (e.g. "atan")
        FUNCTION_NAMES.sort((a, b) -> Integer.compare(b.length(), a.length()));
    }

    @FunctionalInterface
    private interface FunctionHandler {
        double apply(ExpressionParser self, double... args) throws ArithmeticException;
    }

    public ExpressionParser() {
        this(true);
    }

    public ExpressionParser(boolean degreeMode) {
        this.degreeMode = degreeMode;
    }

    public String evaluate(String expression) throws ArithmeticException {
        try {
            expression = preprocessExpression(expression);
            List<String> tokens = tokenize(expression);
            List<String> rpn = shuntingYard(tokens);
            double result = evaluateRPN(rpn);
            result = roundIfCloseToInteger(result);
            return formatResult(result);
        } catch (EmptyStackException e) {
            throw new ArithmeticException("Invalid expression: mismatched parentheses");
        } catch (Exception e) {
            throw new ArithmeticException("Invalid expression: " + e.getMessage());
        }
    }

    // Preprocessing
    private String preprocessExpression(String expression) {
        if (expression == null || expression.isEmpty())
            return "";

        return expression
                .replaceAll("\\s+", "")
                .replace("−", "-").replace("×", "*").replace("÷", "/")
                .replace("π", String.valueOf(Math.PI))
                .replace("exp", "___EXP___").replace("logE", "___LOGE___").replace("log10", "___LOG10___")
                .replace("e", String.valueOf(Math.E))
                .replace("___EXP___", "exp").replace("___LOGE___", "logE").replace("___LOG10___", "log10")
                .replace("log", "log10").replace("ln", "logE").replace("**", "^");
    }

    // Tokenization
    private List<String> tokenize(String expression) {
        List<String> tokens = new ArrayList<>();
        StringBuilder numberBuffer = new StringBuilder();

        for (int i = 0; i < expression.length(); i++) {
            char c = expression.charAt(i);

            if (Character.isDigit(c) || c == '.') {
                numberBuffer.append(c);
            } else {
                flushNumberBuffer(numberBuffer, tokens);
                handleNonDigit(expression, i, tokens);
                i = skipFunctionName(expression, i) - 1;
            }
        }
        flushNumberBuffer(numberBuffer, tokens);

        return tokens;
    }

    private void flushNumberBuffer(StringBuilder buffer, List<String> tokens) {
        if (buffer.length() > 0) {
            tokens.add(buffer.toString());
            buffer.setLength(0);
        }
    }

    private void handleNonDigit(String expr, int index, List<String> tokens) {
        char c = expr.charAt(index);

        if (c == '-' && shouldBeUnaryMinus(tokens)) {
            tokens.add("~");
        } else {
            tokens.add(String.valueOf(c));
        }
    }

    private boolean shouldBeUnaryMinus(List<String> tokens) {
        return tokens.isEmpty() ||
                isOperator(tokens.get(tokens.size() - 1)) ||
                tokens.get(tokens.size() - 1).equals("(");
    }

    private int skipFunctionName(String expr, int index) {
        for (String func : FUNCTION_NAMES) {
            if (expr.startsWith(func, index)) {
                return index + func.length();
            }
        }
        return index + 1;
    }

    // Shunting Yard Algorithm
    private List<String> shuntingYard(List<String> tokens) {
        List<String> output = new ArrayList<>();
        Stack<String> operators = new Stack<>();

        for (String token : tokens) {
            if (isNumber(token)) {
                output.add(token);
            } else if (isFunction(token)) {
                operators.push(token);
            } else if (token.equals(",")) {
                handleComma(operators, output);
            } else if (isOperator(token)) {
                handleOperator(token, operators, output);
            } else if (token.equals("(")) {
                operators.push(token);
            } else if (token.equals(")")) {
                handleClosingParenthesis(operators, output);
            }
        }

        flushRemainingOperators(operators, output);
        return output;
    }

    private void handleComma(Stack<String> operators, List<String> output) {
        while (!operators.isEmpty() && !operators.peek().equals("(")) {
            output.add(operators.pop());
        }
        if (operators.isEmpty() || !operators.peek().equals("(")) {
            throw new ArithmeticException("Misplaced comma or mismatched parentheses");
        }
    }

    private void handleOperator(String token, Stack<String> operators, List<String> output) {
        while (!operators.isEmpty() && isOperator(operators.peek()) &&
                PRECEDENCE.get(operators.peek()) >= PRECEDENCE.get(token)) {
            output.add(operators.pop());
        }
        operators.push(token);
    }

    private void handleClosingParenthesis(Stack<String> operators, List<String> output) {
        while (!operators.isEmpty() && !operators.peek().equals("(")) {
            output.add(operators.pop());
        }
        if (operators.isEmpty())
            throw new ArithmeticException("Mismatched parentheses");
        operators.pop(); // Remove "("
        if (!operators.isEmpty() && isFunction(operators.peek())) {
            output.add(operators.pop());
        }
    }

    private void flushRemainingOperators(Stack<String> operators, List<String> output) {
        while (!operators.isEmpty()) {
            if (operators.peek().equals("("))
                throw new ArithmeticException("Mismatched parentheses");
            output.add(operators.pop());
        }
    }

    // RPN Evaluation
    private double evaluateRPN(List<String> rpn) {
        Stack<Double> stack = new Stack<>();

        for (String token : rpn) {
            if (isNumber(token)) {
                stack.push(parseNumber(token));
            } else if (isOperator(token)) {
                evaluateOperator(token, stack);
            } else if (isFunction(token)) {
                evaluateFunction(token, stack);
            }
        }

        if (stack.size() != 1)
            throw new ArithmeticException("Invalid expression");
        return stack.pop();
    }

    private void evaluateOperator(String token, Stack<Double> stack) {
        if (token.equals("~")) {
            if (stack.isEmpty())
                throw new ArithmeticException("Invalid expression");
            stack.push(-stack.pop());
        } else {
            if (stack.size() < 2)
                throw new ArithmeticException("Invalid expression");
            double b = stack.pop();
            double a = stack.pop();
            stack.push(applyOperator(a, b, token));
        }
    }

    private void evaluateFunction(String token, Stack<Double> stack) {
        if (token.equals("pow") || token.equals("yroot")) {
            if (stack.size() < 2)
                throw new ArithmeticException("Invalid expression");
            double b = stack.pop();
            double a = stack.pop();
            stack.push(FUNCTIONS.get(token).apply(this, a, b));
        } else {
            if (stack.isEmpty())
                throw new ArithmeticException("Invalid expression");
            stack.push(FUNCTIONS.get(token).apply(this, stack.pop()));
        }
    }

    // Core mathematical functions
    private double applyOperator(double a, double b, String operator) {
        switch (operator) {
            case "+":
                return a + b;
            case "-":
                return a - b;
            case "*":
                return a * b;
            case "/":
                if (Math.abs(b) < 1e-15)
                    throw new ArithmeticException("Division by zero");
                return a / b;
            case "^":
                return Math.pow(a, b);
            default:
                throw new ArithmeticException("Unknown operator: " + operator);
        }
    }

    // Individual function handlers
    private double handleSin(double... args) {
        return Math.sin(args[0]);
    }

    private double handleCos(double... args) {
        return Math.cos(args[0]);
    }

    private double handleTan(double... args) {
        double angle = args[0];
        if (Math.abs(Math.cos(angle)) < 1e-10)
            throw new ArithmeticException("Tangent undefined");
        return Math.tan(angle);
    }

    private double handleAsin(double... args) {
        double value = args[0];
        validateRange(value, -1, 1, "Arcsin domain error");
        double result = Math.asin(value);
        return degreeMode ? Math.toDegrees(result) : result;
    }

    private double handleAcos(double... args) {
        double value = args[0];
        validateRange(value, -1, 1, "Arccos domain error");
        double result = Math.acos(value);
        return degreeMode ? Math.toDegrees(result) : result;
    }

    private double handleAtan(double... args) {
        double result = Math.atan(args[0]);
        return degreeMode ? Math.toDegrees(result) : result;
    }

    private double handleAcosh(double... args) {
        double value = args[0];
        if (value < 1)
            throw new ArithmeticException("Arccosh domain error: must be >= 1");
        return Math.log(value + Math.sqrt(value * value - 1));
    }

    private double handleAtanh(double... args) {
        double value = args[0];
        if (value <= -1 || value >= 1)
            throw new ArithmeticException("Arctanh domain error");
        return 0.5 * Math.log((1 + value) / (1 - value));
    }

    private double handleSqrt(double... args) {
        double value = args[0];
        if (value < 0)
            throw new ArithmeticException("Square root of negative number");
        return Math.sqrt(value);
    }

    private double handleLogE(double... args) {
        double value = args[0];
        if (value <= 0)
            throw new ArithmeticException("Natural log of non-positive number");
        return Math.log(value);
    }

    private double handleLog10(double... args) {
        double value = args[0];
        if (value <= 0)
            throw new ArithmeticException("Logarithm of non-positive number");
        return Math.log10(value);
    }

    private double handleInv(double... args) {
        double value = args[0];
        if (Math.abs(value) < 1e-15)
            throw new ArithmeticException("Division by zero (1/x)");
        return 1 / value;
    }

    private double handleFact(double... args) {
        double value = args[0];
        if (value < 0 || value != Math.floor(value)) {
            throw new ArithmeticException("Factorial requires non-negative integer");
        }
        if (value > 170)
            throw new ArithmeticException("Factorial too large (max 170)");
        double result = 1.0;
        for (int i = 2; i <= (int) value; i++)
            result *= i;
        return result;
    }

    // Utility methods
    private void validateRange(double value, double min, double max, String message) {
        if (value < min || value > max)
            throw new ArithmeticException(message);
    }

    private double parseNumber(String token) {
        if (token.equals(String.valueOf(Math.PI)))
            return Math.PI;
        if (token.equals(String.valueOf(Math.E)))
            return Math.E;
        return Double.parseDouble(token);
    }

    private boolean isNumber(String token) {
        return token.matches("-?\\d+(\\.\\d+)?") ||
                token.equals(String.valueOf(Math.PI)) ||
                token.equals(String.valueOf(Math.E));
    }

    private boolean isOperator(String token) {
        return PRECEDENCE.containsKey(token);
    }

    private boolean isFunction(String token) {
        return FUNCTIONS.containsKey(token);
    }

    private double roundIfCloseToInteger(double result) {
        double rounded = Math.round(result);
        return Math.abs(result - rounded) < 1e-10 ? rounded : result;
    }

    private String formatResult(double result) {
        if (Double.isInfinite(result))
            throw new ArithmeticException("Result is infinite");
        if (Double.isNaN(result))
            throw new ArithmeticException("Result is not a number");

        if (Math.abs(result - Math.round(result)) < 1e-10) {
            return String.format("%.0f", result);
        }

        String formatted = String.format("%.10f", result)
                .replaceAll("0+$", "").replaceAll("\\.$", "");

        return formatted.length() > 15 ? String.format("%.6e", result) : formatted;
    }
}