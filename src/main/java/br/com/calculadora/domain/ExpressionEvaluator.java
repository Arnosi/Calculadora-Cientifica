package br.com.calculadora.domain;

import java.util.Locale;

public final class ExpressionEvaluator {
    public double evaluate(String expression, AngleUnit angleUnit) {
        if (expression == null || expression.isBlank()) {
            throw new IllegalArgumentException("Digite uma expressão.");
        }
        if (angleUnit == null) {
            throw new IllegalArgumentException("A unidade angular não foi definida.");
        }

        Parser parser = new Parser(expression, angleUnit);
        double result = parser.parse();
        if (!Double.isFinite(result)) {
            throw new IllegalArgumentException("O resultado não é um número válido.");
        }
        return result;
    }

    private static final class Parser {
        private final String input;
        private final AngleUnit angleUnit;
        private int position;

        private Parser(String input, AngleUnit angleUnit) {
            this.input = input;
            this.angleUnit = angleUnit;
        }

        private double parse() {
            double result = parseExpression();
            skipWhitespace();
            if (position < input.length()) {
                throw error("Caractere inesperado: '" + input.charAt(position) + "'.");
            }
            return result;
        }

        private double parseExpression() {
            double result = parseTerm();
            while (true) {
                if (consume('+')) {
                    result += parseTerm();
                } else if (consume('-')) {
                    result -= parseTerm();
                } else {
                    return result;
                }
            }
        }

        private double parseTerm() {
            double result = parseUnary();
            while (true) {
                if (consume('*')) {
                    result *= parseUnary();
                } else if (consume('/')) {
                    double divisor = parseUnary();
                    if (divisor == 0.0) {
                        throw error("Não é possível dividir por zero.");
                    }
                    result /= divisor;
                } else if (consume('%')) {
                    double divisor = parseUnary();
                    if (divisor == 0.0) {
                        throw error("Não é possível calcular o resto da divisão por zero.");
                    }
                    result %= divisor;
                } else {
                    return result;
                }
            }
        }

        private double parseUnary() {
            if (consume('+')) {
                return parseUnary();
            }
            if (consume('-')) {
                return -parseUnary();
            }
            return parsePower();
        }

        private double parsePower() {
            double base = parsePostfix();
            if (consume('^')) {
                return Math.pow(base, parseUnary());
            }
            return base;
        }

        private double parsePostfix() {
            double value = parsePrimary();
            while (consume('!')) {
                value = factorial(value);
            }
            return value;
        }

        private double parsePrimary() {
            skipWhitespace();
            if (consume('(')) {
                double value = parseExpression();
                if (!consume(')')) {
                    throw error("Faltou fechar os parênteses.");
                }
                return value;
            }

            if (position < input.length()
                    && (Character.isDigit(input.charAt(position)) || input.charAt(position) == '.')) {
                return parseNumber();
            }

            if (position < input.length() && Character.isLetter(input.charAt(position))) {
                return parseIdentifier();
            }

            throw error("Era esperado um número, uma função ou um parêntese.");
        }

        private double parseNumber() {
            int start = position;
            boolean hasDigit = false;
            while (position < input.length() && Character.isDigit(input.charAt(position))) {
                hasDigit = true;
                position++;
            }
            if (position < input.length() && input.charAt(position) == '.') {
                position++;
                while (position < input.length() && Character.isDigit(input.charAt(position))) {
                    hasDigit = true;
                    position++;
                }
            }
            if (!hasDigit) {
                throw error("Número inválido.");
            }
            if (position < input.length()
                    && (input.charAt(position) == 'e' || input.charAt(position) == 'E')) {
                position++;
                if (position < input.length()
                        && (input.charAt(position) == '+' || input.charAt(position) == '-')) {
                    position++;
                }
                int exponentStart = position;
                while (position < input.length() && Character.isDigit(input.charAt(position))) {
                    position++;
                }
                if (position == exponentStart) {
                    throw error("Expoente inválido.");
                }
            }
            try {
                return Double.parseDouble(input.substring(start, position));
            } catch (NumberFormatException exception) {
                throw error("Número inválido.");
            }
        }

        private double parseIdentifier() {
            int start = position;
            while (position < input.length() && Character.isLetter(input.charAt(position))) {
                position++;
            }
            String name = input.substring(start, position).toLowerCase(Locale.ROOT);
            if (name.equals("pi")) {
                return Math.PI;
            }
            if (name.equals("e")) {
                return Math.E;
            }

            if (!consume('(')) {
                throw error("A função " + name + " precisa de um argumento entre parênteses.");
            }
            double argument = parseExpression();
            if (!consume(')')) {
                throw error("Faltou fechar os parênteses da função " + name + ".");
            }
            return switch (name) {
                case "sin" -> Math.sin(toRadians(argument));
                case "cos" -> Math.cos(toRadians(argument));
                case "tan" -> Math.tan(toRadians(argument));
                case "sqrt" -> Math.sqrt(argument);
                case "ln" -> Math.log(argument);
                case "log" -> Math.log10(argument);
                case "abs" -> Math.abs(argument);
                default -> throw error("Função desconhecida: " + name + ".");
            };
        }

        private double factorial(double value) {
            if (value < 0 || value != Math.floor(value)) {
                throw error("O fatorial só aceita números inteiros não negativos.");
            }
            if (value > 170) {
                throw error("O resultado do fatorial é grande demais.");
            }
            double result = 1;
            for (int factor = 2; factor <= (int) value; factor++) {
                result *= factor;
            }
            return result;
        }

        private double toRadians(double value) {
            return angleUnit == AngleUnit.DEGREES ? Math.toRadians(value) : value;
        }

        private boolean consume(char expected) {
            skipWhitespace();
            if (position < input.length() && input.charAt(position) == expected) {
                position++;
                return true;
            }
            return false;
        }

        private void skipWhitespace() {
            while (position < input.length() && Character.isWhitespace(input.charAt(position))) {
                position++;
            }
        }

        private IllegalArgumentException error(String message) {
            return new IllegalArgumentException(message);
        }
    }
}
