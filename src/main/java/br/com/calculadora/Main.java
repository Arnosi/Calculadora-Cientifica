package br.com.calculadora;

import br.com.calculadora.presentation.CalculatorWindow;

import java.awt.EventQueue;

public final class Main {
    private Main() {
    }

    public static void main(String[] args) {
        EventQueue.invokeLater(() -> new CalculatorWindow().show());
    }
}
