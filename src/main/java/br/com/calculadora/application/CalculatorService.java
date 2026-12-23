package br.com.calculadora.application;

import br.com.calculadora.domain.AngleUnit;
import br.com.calculadora.domain.ExpressionEvaluator;

public final class CalculatorService {
    private final ExpressionEvaluator evaluator = new ExpressionEvaluator();

    public double calculate(String expression, AngleUnit angleUnit) {
        return evaluator.evaluate(expression, angleUnit);
    }
}
