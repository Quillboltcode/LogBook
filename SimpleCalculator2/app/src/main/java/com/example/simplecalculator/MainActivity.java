package com.example.simplecalculator;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.CompoundButton;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity; // <-- Add this line
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity implements View.OnClickListener {

    private TextView textViewResult;
    private TextView textViewExpression; // Added for the expression display
    private String currentNumber = "";
    private String leftOperand = "";
    private String rightOperand = "";
    private char currentOperator = ' ';
    private double result = 0.0;
    private boolean isNewCalculation = true; // Track if we should clear the expression

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        textViewResult = findViewById(R.id.textViewResult);
        textViewExpression = findViewById(R.id.textViewExpression); // Initialize new TextView

        initializeButtons();
        initializeThemeSwitch();
    }

    private void initializeButtons() {
        int[] buttonIds = {
                R.id.button0, R.id.button1, R.id.button2, R.id.button3, R.id.button4,
                R.id.button5, R.id.button6, R.id.button7, R.id.button8, R.id.button9,
                R.id.buttonAdd, R.id.buttonSubtract, R.id.buttonMultiply, R.id.buttonDivide,
                R.id.buttonEquals, R.id.buttonDelete, R.id.buttonClear, R.id.buttonDot,
                R.id.button00, R.id.buttonPercent // Add new button IDs
        };

        for (int id : buttonIds) {
            findViewById(id).setOnClickListener(this);
        }
    }

    private void initializeThemeSwitch() {
        Switch themeSwitch = findViewById(R.id.theme_switch);
        // Set initial state based on current theme
        int currentNightMode = getResources().getConfiguration().uiMode & android.content.res.Configuration.UI_MODE_NIGHT_MASK;
        themeSwitch.setChecked(currentNightMode == android.content.res.Configuration.UI_MODE_NIGHT_YES);

        themeSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
            } else {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
            }
        });
    }


    @Override
    public void onClick(View v) {
        int viewId = v.getId();
        if (viewId == R.id.buttonEquals) {
            onEqualsClick();
        } else if (viewId == R.id.buttonAdd || viewId == R.id.buttonSubtract || viewId == R.id.buttonMultiply || viewId == R.id.buttonDivide) {
            onOperatorClick(((Button) v).getText().charAt(0));
        } else if (viewId == R.id.buttonDelete) {
            onDeleteClick();
        } else if (viewId == R.id.buttonClear) {
            onClearClick();
        } else if (viewId == R.id.buttonDot) {
            onDotClick();
        } else if (viewId == R.id.buttonPercent) {
            onPercentClick();
        } else if (viewId == R.id.button00) {
            onNumberClick(((Button) v).getText().toString());
        } else { // Number buttons
            onNumberClick(((Button) v).getText().toString());
        }
    }

    private void onNumberClick(String number) {
        if (isNewCalculation) {
            textViewExpression.setText(""); // Clear expression for new calculation
            isNewCalculation = false;
        }

        if (currentNumber.equals("0") && number.equals("0")) return; // Prevent multiple leading zeros
        if (currentNumber.equals("0") && !number.equals("00")) {
            currentNumber = ""; // Overwrite the initial 0
        }

        currentNumber += number;
        updateResultDisplay(currentNumber);
    }

    private void onDotClick() {
        if (!currentNumber.contains(".")) {
            if (currentNumber.isEmpty()) {
                currentNumber = "0.";
            } else {
                currentNumber += ".";
            }
            updateResultDisplay(currentNumber);
        }
    }

    private void onOperatorClick(char operator) {
        isNewCalculation = false;
        if (currentNumber.isEmpty() && currentOperator != ' ') {
            // User wants to change the operator
            currentOperator = operator;
            updateExpressionDisplay();
            return;
        }

        if (leftOperand.isEmpty()) {
            leftOperand = currentNumber.isEmpty() ? "0" : currentNumber;
        } else if (!currentNumber.isEmpty()) {
            // An operation is pending, calculate it before applying the new operator
            onEqualsClick();
            leftOperand = String.valueOf(result); // Use the previous result as the new left operand
            isNewCalculation = false; // Continue the calculation chain
        }

        currentNumber = "";
        currentOperator = operator;
        updateExpressionDisplay();
    }


    private void onPercentClick() {
        if (currentNumber.isEmpty() && leftOperand.isEmpty()) return;

        double value = Double.parseDouble(currentNumber.isEmpty() ? leftOperand : currentNumber);
        double percentResult = value / 100.0;
        currentNumber = String.valueOf(percentResult);

        // Format and display
        if (percentResult == (long) percentResult) {
            updateResultDisplay(String.format("%d", (long) percentResult));
        } else {
            updateResultDisplay(String.valueOf(percentResult));
        }
    }


    private void onEqualsClick() {
        if (leftOperand.isEmpty() || currentNumber.isEmpty() || currentOperator == ' ') {
            return; // Not enough info to calculate
        }

        rightOperand = currentNumber;
        double leftNum = Double.parseDouble(leftOperand);
        double rightNum = Double.parseDouble(rightOperand);

        updateExpressionDisplay(); // Show the full expression before calculating

        switch (currentOperator) {
            case '+':
                result = leftNum + rightNum;
                break;
            case '-':
                result = leftNum - rightNum;
                break;
            case '×': // Use the actual multiplication symbol
                result = leftNum * rightNum;
                break;
            case '÷': // Use the actual division symbol
                if (rightNum == 0) {
                    textViewResult.setText("Infinity");
                    return;
                }
                result = leftNum / rightNum;
                break;
        }

        // Format result to remove trailing .0 for whole numbers
        if (result == (long) result) {
            updateResultDisplay(String.format("%d", (long) result));
            currentNumber = String.format("%d", (long) result);
        } else {
            updateResultDisplay(String.format("%.4f", result)); // Format to 4 decimal places
            currentNumber = String.valueOf(result);
        }

        // Reset for next calculation, but keep the result for chained operations
        leftOperand = "";
        rightOperand = "";
        currentOperator = ' ';
        isNewCalculation = true; // The next number click will start a new calculation
    }

    private void onDeleteClick() {
        if (!currentNumber.isEmpty()) {
            currentNumber = currentNumber.substring(0, currentNumber.length() - 1);
            updateResultDisplay(currentNumber);
        }
    }

    private void onClearClick() {
        currentNumber = "";
        leftOperand = "";
        rightOperand = "";
        currentOperator = ' ';
        result = 0.0;
        isNewCalculation = true;
        updateResultDisplay("0");
        textViewExpression.setText("");
    }

    private void updateResultDisplay(String text) {
        if (text.isEmpty()) {
            textViewResult.setText("0");
        } else {
            textViewResult.setText(text);
        }
    }

    private void updateExpressionDisplay() {
        String expression = leftOperand + " " + currentOperator + " " + (rightOperand.isEmpty() ? "" : rightOperand);
        textViewExpression.setText(expression.trim());
    }
}
