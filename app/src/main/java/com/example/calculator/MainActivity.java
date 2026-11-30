
package com.example.calculator;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.math.BigDecimal;

public class MainActivity extends AppCompatActivity {

    private TextView tvDisplay;

    private String currentInput = "";
    private boolean justCalculated = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tvDisplay = findViewById(R.id.tvDisplay);

        setNumberButton(R.id.btn0, "0");
        setNumberButton(R.id.btn1, "1");
        setNumberButton(R.id.btn2, "2");
        setNumberButton(R.id.btn3, "3");
        setNumberButton(R.id.btn4, "4");
        setNumberButton(R.id.btn5, "5");
        setNumberButton(R.id.btn6, "6");
        setNumberButton(R.id.btn7, "7");
        setNumberButton(R.id.btn8, "8");
        setNumberButton(R.id.btn9, "9");

        setOperatorButton(R.id.btnPlus, "+");
        setOperatorButton(R.id.btnMinus, "-");
        setOperatorButton(R.id.btnMultiply, "x");
        setOperatorButton(R.id.btnDivide, "÷");

        Button btnDot = findViewById(R.id.btnDot);
        btnDot.setOnClickListener(v -> addDecimal());


        Button btnEquals = findViewById(R.id.btnEquals);
        btnEquals.setOnClickListener(v -> calculateResult());

        Button btnBackspace = findViewById(R.id.btnbackspace);
        btnBackspace.setOnClickListener(v -> deleteLast());


        Button btnDelete = findViewById(R.id.btnDelete);
        btnDelete.setOnClickListener(v -> clearAll());

        tvDisplay.setText("0");
    }

    private void setNumberButton(int id, String number) {
        Button button = findViewById(id);

        button.setOnClickListener(v -> {
            if (justCalculated) {
                currentInput = "";
                justCalculated = false;
            }

            currentInput += number;
            updateDisplay();
        });
    }
    private void setOperatorButton(int id, String operator) {
        Button button = findViewById(id);

        button.setOnClickListener(v -> addOperator(operator));
    }
    private void addOperator(String operator) {

        justCalculated = false;

        if (currentInput.isEmpty()) {
            if (operator.equals("-")) {
                currentInput = "-";
                updateDisplay();
            }
            return;
        }

        char lastChar = currentInput.charAt(currentInput.length() - 1);

        if (isOperator(lastChar)) {

            if (operator.equals("-") && lastChar != '-') {
                currentInput += operator;
            } else {
                currentInput = currentInput.substring(
                        0, currentInput.length() - 1
                ) + operator;
            }

        } else {
            currentInput += operator;
        }

        updateDisplay();
    }
    private void addDecimal() {

        if (justCalculated) {
            currentInput = "";
            justCalculated = false;
        }
        if (currentInput.isEmpty()
                || isOperator(currentInput.charAt(
                currentInput.length() - 1))) {

            currentInput += "0.";
            updateDisplay();
            return;
        }
        int lastOperator = -1;

        for (int i = currentInput.length() - 1; i >= 0; i--) {
            if (isOperator(currentInput.charAt(i))) {

                if (currentInput.charAt(i) == '-'
                        && (i == 0
                        || isOperator(currentInput.charAt(i - 1)))) {
                    continue;
                }

                lastOperator = i;
                break;
            }
        }

        String lastNumber = currentInput.substring(lastOperator + 1);

        if (!lastNumber.contains(".")) {
            currentInput += ".";
            updateDisplay();
        }
    }

    private void deleteLast() {

        if (!currentInput.isEmpty()) {
            currentInput = currentInput.substring(
                    0, currentInput.length() - 1
            );
        }

        justCalculated = false;
        updateDisplay();
    }
    private void clearAll() {

        currentInput = "";
        justCalculated = false;

        tvDisplay.setText("0");
    }

    private void updateDisplay() {

        if (currentInput.isEmpty()) {
            tvDisplay.setText("0");
        } else {
            tvDisplay.setText(currentInput);
        }
    }
    private boolean isOperator(char c) {
        return c == '+' || c == '-' || c == 'x' || c == '÷';
    }

    private void calculateResult() {

        if (currentInput.isEmpty()) {
            return;
        }

        try {

            ExpressionParser parser =
                    new ExpressionParser(currentInput);

            double result = parser.parse();

            if (!Double.isFinite(result)) {
                throw new ArithmeticException();
            }

            currentInput = BigDecimal.valueOf(result)
                    .stripTrailingZeros()
                    .toPlainString();

            tvDisplay.setText(currentInput);

            justCalculated = true;

        } catch (Exception e) {

            tvDisplay.setText("Error");

            currentInput = "";
            justCalculated = false;
        }
    }

    private static class ExpressionParser {

        private final String expression;
        private int position = 0;

        ExpressionParser(String expression) {
            this.expression = expression;
        }

        double parse() {

            double result = parseExpression();

            if (position < expression.length()) {
                throw new IllegalArgumentException();
            }

            return result;
        }

        private double parseExpression() {

            double result = parseTerm();

            while (position < expression.length()) {

                char operator = expression.charAt(position);

                if (operator == '+') {
                    position++;
                    result += parseTerm();

                } else if (operator == '-') {
                    position++;
                    result -= parseTerm();

                } else {
                    break;
                }
            }

            return result;
        }

        private double parseTerm() {

            double result = parseFactor();

            while (position < expression.length()) {

                char operator = expression.charAt(position);

                if (operator == 'x') {
                    position++;
                    result *= parseFactor();

                } else if (operator == '÷') {
                    position++;

                    double divisor = parseFactor();

                    if (divisor == 0) {
                        throw new ArithmeticException();
                    }

                    result /= divisor;

                } else {
                    break;
                }
            }
            return result;
        }

        private double parseFactor() {

            if (position < expression.length()
                    && expression.charAt(position) == '-') {

                position++;
                return -parseFactor();
            }

            if (position < expression.length()
                    && expression.charAt(position) == '+') {

                position++;
                return parseFactor();
            }
            return parseNumber();
        }
        private double parseNumber() {

            int start = position;

            while (position < expression.length()) {

                char c = expression.charAt(position);

                if (Character.isDigit(c) || c == '.') {
                    position++;
                } else {
                    break;
                }
            }

            if (start == position) {
                throw new IllegalArgumentException();
            }

            String number = expression.substring(start, position);

            if (number.chars().filter(c -> c == '.').count() > 1) {
                throw new IllegalArgumentException();
            }
            return Double.parseDouble(number);
        }
    }
}
