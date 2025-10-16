import java.util.*;

/**
 * Calculator engine that handles mathematical operations and expression evaluation
 * Supports basic arithmetic, scientific functions, and complex expressions
 */
public class CalculatorEngine {
    private Stack<Double> operandStack;
    private Stack<String> operatorStack;
    private double memory;
    
    // Operator precedence mapping
    private Map<String, Integer> precedence;
    
    public CalculatorEngine() {
        operandStack = new Stack<>();
        operatorStack = new Stack<>();
        memory = 0.0;
        initializePrecedence();
    }
    
    private void initializePrecedence() {
        precedence = new HashMap<>();
        precedence.put("(", 0);
        precedence.put(")", 0);
        precedence.put("+", 1);
        precedence.put("-", 1);
        precedence.put("*", 2);
        precedence.put("/", 2);
        precedence.put("mod", 2);
        precedence.put("x^", 3);
    }
    
    public void clear() {
        operandStack.clear();
        operatorStack.clear();
    }
    
    /**
     * Evaluates a mathematical expression string
     */
    public double evaluate(String expression) {
        clear();
        
        // Handle special cases
        if (expression.isEmpty()) return 0;
        
        try {
            // Tokenize the expression
            List<String> tokens = tokenize(expression);
            
            // Convert to postfix notation and evaluate
            return evaluatePostfix(infixToPostfix(tokens));
        } catch (Exception e) {
            throw new RuntimeException("Invalid expression: " + e.getMessage());
        }
    }
    
    /**
     * Applies a scientific function to a value
     */
    public double applyFunction(String function, double value) {
        switch (function) {
            case "sin":
                return Math.sin(Math.toRadians(value));
            case "cos":
                return Math.cos(Math.toRadians(value));
            case "tan":
                return Math.tan(Math.toRadians(value));
            case "log":
                return Math.log10(value);
            case "ln":
                return Math.log(value);
            case "√":
                return Math.sqrt(value);
            case "x²":
                return Math.pow(value, 2);
            case "1/x":
                if (value == 0) throw new ArithmeticException("Division by zero");
                return 1.0 / value;
            case "!":
                return factorial(value);
            default:
                throw new IllegalArgumentException("Unknown function: " + function);
        }
    }
    
    private double factorial(double n) {
        if (n < 0 || n != (int) n) {
            throw new IllegalArgumentException("Factorial requires non-negative integer");
        }
        
        int num = (int) n;
        if (num > 20) throw new ArithmeticException("Factorial too large");
        
        double result = 1;
        for (int i = 2; i <= num; i++) {
            result *= i;
        }
        return result;
    }
    
    private List<String> tokenize(String expression) {
        List<String> tokens = new ArrayList<>();
        StringBuilder currentToken = new StringBuilder();
        
        for (int i = 0; i < expression.length(); i++) {
            char c = expression.charAt(i);
            
            if (Character.isWhitespace(c)) {
                continue;
            }
            
            if (Character.isDigit(c) || c == '.') {
                currentToken.append(c);
            } else if (c == 'E' && currentToken.length() > 0) {
                // Handle scientific notation
                currentToken.append(c);
                if (i + 1 < expression.length() && 
                    (expression.charAt(i + 1) == '+' || expression.charAt(i + 1) == '-')) {
                    currentToken.append(expression.charAt(++i));
                }
            } else {
                if (currentToken.length() > 0) {
                    tokens.add(currentToken.toString());
                    currentToken.setLength(0);
                }
                
                // Handle multi-character operators
                if (i + 2 < expression.length() && expression.substring(i, i + 3).equals("mod")) {
                    tokens.add("mod");
                    i += 2;
                } else if (c == 'x' && i + 1 < expression.length() && expression.charAt(i + 1) == '^') {
                    tokens.add("x^");
                    i++;
                } else {
                    tokens.add(String.valueOf(c));
                }
            }
        }
        
        if (currentToken.length() > 0) {
            tokens.add(currentToken.toString());
        }
        
        return tokens;
    }
    
    private List<String> infixToPostfix(List<String> tokens) {
        List<String> output = new ArrayList<>();
        Stack<String> operators = new Stack<>();
        
        for (String token : tokens) {
            if (isNumber(token)) {
                output.add(token);
            } else if (token.equals("(")) {
                operators.push(token);
            } else if (token.equals(")")) {
                while (!operators.isEmpty() && !operators.peek().equals("(")) {
                    output.add(operators.pop());
                }
                if (!operators.isEmpty()) {
                    operators.pop(); // Remove the '('
                }
            } else if (isOperator(token)) {
                while (!operators.isEmpty() && 
                       !operators.peek().equals("(") &&
                       precedence.get(operators.peek()) >= precedence.get(token)) {
                    output.add(operators.pop());
                }
                operators.push(token);
            }
        }
        
        while (!operators.isEmpty()) {
            output.add(operators.pop());
        }
        
        return output;
    }
    
    private double evaluatePostfix(List<String> postfix) {
        Stack<Double> stack = new Stack<>();
        
        for (String token : postfix) {
            if (isNumber(token)) {
                stack.push(Double.parseDouble(token));
            } else if (isOperator(token)) {
                if (stack.size() < 2) {
                    throw new RuntimeException("Invalid expression");
                }
                
                double b = stack.pop();
                double a = stack.pop();
                double result = performOperation(a, b, token);
                stack.push(result);
            }
        }
        
        if (stack.size() != 1) {
            throw new RuntimeException("Invalid expression");
        }
        
        return stack.pop();
    }
    
    private double performOperation(double a, double b, String operator) {
        switch (operator) {
            case "+":
                return a + b;
            case "-":
                return a - b;
            case "*":
                return a * b;
            case "/":
                if (b == 0) throw new ArithmeticException("Division by zero");
                return a / b;
            case "mod":
                if (b == 0) throw new ArithmeticException("Division by zero");
                return a % b;
            case "x^":
                return Math.pow(a, b);
            default:
                throw new IllegalArgumentException("Unknown operator: " + operator);
        }
    }
    
    private boolean isNumber(String token) {
        try {
            Double.parseDouble(token);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }
    
    private boolean isOperator(String token) {
        return precedence.containsKey(token);
    }

    // Memory functions
    public void memoryClear() {
        memory = 0.0;
    }

    public void memoryAdd(double value) {
        memory += value;
    }

    public void memorySubtract(double value) {
        memory -= value;
    }

    public double getMemory() {
        return memory;
    }
}