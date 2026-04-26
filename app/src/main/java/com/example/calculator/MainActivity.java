package com.example.calculator;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private TextView displayText;
    private TextView expressionText;

    private String currentInput = "";
    private String operator = "";
    private double firstOperand = 0;
    private boolean isOperatorPressed = false;
    private boolean isResultShown = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        displayText = findViewById(R.id.displayText);
        expressionText = findViewById(R.id.expressionText);

        // Number buttons
        int[] numberIds = {
            R.id.btn0, R.id.btn1, R.id.btn2, R.id.btn3,
            R.id.btn4, R.id.btn5, R.id.btn6, R.id.btn7,
            R.id.btn8, R.id.btn9
        };
        for (int id : numberIds) {
            findViewById(id).setOnClickListener(v -> onNumberClick(((Button) v).getText().toString()));
        }

        // Operator buttons
        findViewById(R.id.btnAdd).setOnClickListener(v -> onOperatorClick("+"));
        findViewById(R.id.btnSubtract).setOnClickListener(v -> onOperatorClick("−"));
        findViewById(R.id.btnMultiply).setOnClickListener(v -> onOperatorClick("×"));
        findViewById(R.id.btnDivide).setOnClickListener(v -> onOperatorClick("÷"));

        // Special buttons
        findViewById(R.id.btnEquals).setOnClickListener(v -> onEqualsClick());
        findViewById(R.id.btnClear).setOnClickListener(v -> onClearClick());
        findViewById(R.id.btnDecimal).setOnClickListener(v -> onDecimalClick());
        findViewById(R.id.btnToggleSign).setOnClickListener(v -> onToggleSign());
        findViewById(R.id.btnPercent).setOnClickListener(v -> onPercentClick());
        findViewById(R.id.btnBackspace).setOnClickListener(v -> onBackspaceClick());
    }

    private void onNumberClick(String number) {
        if (isResultShown) {
            currentInput = "";
            expressionText.setText("");
            isResultShown = false;
        }
        if (isOperatorPressed) {
            currentInput = "";
            isOperatorPressed = false;
        }
        if (currentInput.equals("0")) {
            currentInput = number;
        } else {
            currentInput += number;
        }
        displayText.setText(currentInput);
        adjustTextSize(currentInput);
    }

    private void onOperatorClick(String op) {
        if (!currentInput.isEmpty()) {
            if (!operator.isEmpty() && !isOperatorPressed) {
                calculate();
            } else {
                firstOperand = currentInput.isEmpty() ? firstOperand : Double.parseDouble(currentInput);
            }
        }
        operator = op;
        isOperatorPressed = true;
        isResultShown = false;
        expressionText.setText(formatNumber(firstOperand) + " " + op);
    }

    private void onEqualsClick() {
        if (!operator.isEmpty() && !currentInput.isEmpty() && !isOperatorPressed) {
            String expression = formatNumber(firstOperand) + " " + operator + " " + currentInput + " =";
            expressionText.setText(expression);
            calculate();
            operator = "";
            isResultShown = true;
        }
    }

    private void calculate() {
        double secondOperand = Double.parseDouble(currentInput);
        double result = 0;
        boolean error = false;

        switch (operator) {
            case "+": result = firstOperand + secondOperand; break;
            case "−": result = firstOperand - secondOperand; break;
            case "×": result = firstOperand * secondOperand; break;
            case "÷":
                if (secondOperand == 0) {
                    displayText.setText("Error");
                    currentInput = "";
                    firstOperand = 0;
                    operator = "";
                    expressionText.setText("Cannot divide by zero");
                    error = true;
                } else {
                    result = firstOperand / secondOperand;
                }
                break;
        }

        if (!error) {
            firstOperand = result;
            currentInput = formatNumber(result);
            displayText.setText(currentInput);
            adjustTextSize(currentInput);
        }
    }

    private void onClearClick() {
        currentInput = "";
        operator = "";
        firstOperand = 0;
        isOperatorPressed = false;
        isResultShown = false;
        displayText.setText("0");
        displayText.setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, 64);
        expressionText.setText("");
    }

    private void onDecimalClick() {
        if (isOperatorPressed) {
            currentInput = "0";
            isOperatorPressed = false;
        }
        if (currentInput.isEmpty()) {
            currentInput = "0";
        }
        if (!currentInput.contains(".")) {
            currentInput += ".";
            displayText.setText(currentInput);
        }
    }

    private void onToggleSign() {
        if (!currentInput.isEmpty() && !currentInput.equals("0")) {
            if (currentInput.startsWith("-")) {
                currentInput = currentInput.substring(1);
            } else {
                currentInput = "-" + currentInput;
            }
            displayText.setText(currentInput);
        }
    }

    private void onPercentClick() {
        if (!currentInput.isEmpty()) {
            double value = Double.parseDouble(currentInput) / 100;
            currentInput = formatNumber(value);
            displayText.setText(currentInput);
        }
    }

    private void onBackspaceClick() {
        if (!currentInput.isEmpty() && !isResultShown) {
            currentInput = currentInput.substring(0, currentInput.length() - 1);
            displayText.setText(currentInput.isEmpty() ? "0" : currentInput);
            adjustTextSize(currentInput.isEmpty() ? "0" : currentInput);
        }
    }

    private String formatNumber(double value) {
        if (value == (long) value) {
            return String.valueOf((long) value);
        } else {
            // Limit decimal places to 8
            String formatted = String.format("%.8f", value).replaceAll("0+$", "").replaceAll("\\.$", "");
            return formatted;
        }
    }

    private void adjustTextSize(String text) {
        if (text.length() > 12) {
            displayText.setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, 36);
        } else if (text.length() > 8) {
            displayText.setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, 48);
        } else {
            displayText.setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, 64);
        }
    }
}
