package com.financeapp.utils;

/**
 * Simple expression evaluator for the built-in calculator.
 * Supports: +, -, *, / with proper operator precedence.
 * Example: "2000 + 500 - 300" → 2200.0
 */
public class CalculatorUtil {

    private String expression;
    private int pos;

    public CalculatorUtil(String expression) {
        this.expression = expression.replaceAll("\\s+", ""); // remove spaces
        this.pos = 0;
    }

    /**
     * Evaluate expression string and return result.
     * Returns Double.NaN if expression is invalid.
     */
    public static double evaluate(String expr) {
        if (expr == null || expr.trim().isEmpty()) return 0;
        try {
            return new CalculatorUtil(expr.trim()).parseExpression();
        } catch (Exception e) {
            return Double.NaN;
        }
    }

    /**
     * Returns formatted result string for display.
     */
    public static String evaluateForDisplay(String expr) {
        double result = evaluate(expr);
        if (Double.isNaN(result)) return "Invalid";
        if (result == (long) result) return String.valueOf((long) result);
        return String.format("%.2f", result);
    }

    // Parses + and - (lowest precedence)
    private double parseExpression() {
        double result = parseTerm();
        while (pos < expression.length()) {
            char op = expression.charAt(pos);
            if (op == '+') {
                pos++;
                result += parseTerm();
            } else if (op == '-') {
                pos++;
                result -= parseTerm();
            } else {
                break;
            }
        }
        return result;
    }

    // Parses * and / (higher precedence)
    private double parseTerm() {
        double result = parseFactor();
        while (pos < expression.length()) {
            char op = expression.charAt(pos);
            if (op == '*') {
                pos++;
                result *= parseFactor();
            } else if (op == '/') {
                pos++;
                double divisor = parseFactor();
                if (divisor == 0) throw new ArithmeticException("Division by zero");
                result /= divisor;
            } else {
                break;
            }
        }
        return result;
    }

    // Parses a number or parenthesized expression
    private double parseFactor() {
        if (pos < expression.length() && expression.charAt(pos) == '(') {
            pos++; // skip '('
            double result = parseExpression();
            if (pos < expression.length() && expression.charAt(pos) == ')') {
                pos++; // skip ')'
            }
            return result;
        }

        // Handle negative numbers
        boolean negative = false;
        if (pos < expression.length() && expression.charAt(pos) == '-') {
            negative = true;
            pos++;
        }

        int start = pos;
        while (pos < expression.length() &&
               (Character.isDigit(expression.charAt(pos)) || expression.charAt(pos) == '.')) {
            pos++;
        }

        if (start == pos) throw new NumberFormatException("No number at position " + pos);

        double value = Double.parseDouble(expression.substring(start, pos));
        return negative ? -value : value;
    }
}
