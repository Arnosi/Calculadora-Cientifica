package br.com.calculadora.presentation;

import br.com.calculadora.application.CalculatorService;
import br.com.calculadora.domain.AngleUnit;

import java.awt.BorderLayout;
import java.awt.Button;
import java.awt.Color;
import java.awt.Font;
import java.awt.Frame;
import java.awt.GridLayout;
import java.awt.Panel;
import java.awt.TextField;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

public final class CalculatorWindow {
    private static final String[][] BUTTONS = {
            {"7", "8", "9", "/", "AC", "DEL"},
            {"4", "5", "6", "*", "sqrt(", "^"},
            {"1", "2", "3", "-", "sin(", "cos("},
            {"0", ".", "pi", "+", "tan(", "log("},
            {"(", ")", "%", "!", "ln(", "abs("},
            {"DEG", "RAD", "e", "", "=", ""}
    };

    private final CalculatorService calculator = new CalculatorService();
    private final Frame frame = new Frame("Calculadora Científica");
    private final TextField display = new TextField("0");
    private AngleUnit angleUnit = AngleUnit.DEGREES;
    private boolean resultDisplayed;

    public CalculatorWindow() {
        buildWindow();
    }

    public void show() {
        frame.setVisible(true);
    }

    private void buildWindow() {
        frame.setLayout(new BorderLayout(10, 10));
        frame.setBackground(new Color(238, 241, 245));
        frame.setSize(480, 430);
        frame.setResizable(false);
        frame.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent event) {
                frame.dispose();
            }
        });

        display.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 26));
        display.setText("0");
        display.addActionListener(event -> calculate());
        frame.add(display, BorderLayout.NORTH);

        Panel keypad = new Panel(new GridLayout(BUTTONS.length, BUTTONS[0].length, 6, 6));
        keypad.setBackground(new Color(238, 241, 245));
        for (String[] row : BUTTONS) {
            for (String label : row) {
                if (label.isEmpty()) {
                    keypad.add(new Panel());
                    continue;
                }
                Button button = new Button(label);
                button.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 17));
                button.addActionListener(event -> handle(label));
                keypad.add(button);
            }
        }
        frame.add(keypad, BorderLayout.CENTER);
    }

    private void handle(String action) {
        switch (action) {
            case "AC" -> clear();
            case "DEL" -> deleteLastCharacter();
            case "=" -> calculate();
            case "DEG" -> setAngleUnit(AngleUnit.DEGREES);
            case "RAD" -> setAngleUnit(AngleUnit.RADIANS);
            default -> append(action);
        }
    }

    private void append(String value) {
        String current = display.getText();
        if (resultDisplayed) {
            if (!isOperator(value)) {
                current = "";
            }
            resultDisplayed = false;
        }
        if (current.startsWith("Erro:")) {
            current = "";
        }
        if (current.equals("0") && (Character.isDigit(value.charAt(0))
                || value.equals(".") || value.equals("(") || value.equals("pi") || value.equals("e")
                || value.endsWith("("))) {
            current = "";
        }
        display.setText(current + value);
    }

    private void deleteLastCharacter() {
        if (resultDisplayed) {
            clear();
            return;
        }
        String current = display.getText();
        display.setText(current.length() <= 1 ? "0" : current.substring(0, current.length() - 1));
    }

    private void calculate() {
        try {
            double result = calculator.calculate(display.getText(), angleUnit);
            display.setText(formatResult(result));
        } catch (IllegalArgumentException exception) {
            display.setText("Erro: " + exception.getMessage());
        }
        resultDisplayed = true;
    }

    private void clear() {
        display.setText("0");
        resultDisplayed = false;
    }

    private void setAngleUnit(AngleUnit unit) {
        angleUnit = unit;
        frame.setTitle("Calculadora Científica - " + (unit == AngleUnit.DEGREES ? "DEG" : "RAD"));
    }

    private boolean isOperator(String value) {
        return value.length() == 1 && "+-*/%^".contains(value);
    }

    private String formatResult(double result) {
        String formatted = Double.toString(result);
        return formatted.endsWith(".0")
                ? formatted.substring(0, formatted.length() - 2)
                : formatted;
    }
}
