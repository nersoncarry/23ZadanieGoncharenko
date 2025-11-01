package com.example.zadanie23;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

import com.example.zadanie23.R;

public class MainActivity extends AppCompatActivity {

    private TextView tvExpression, tvResult;
    private String currentNumber = "0";
    private String currentOperator = "";
    private String firstNumber = "";
    private boolean lastInputWasOperator = false;
    private boolean hasDecimal = false;
    private boolean calculated = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        initializeViews();
        setupNumberButtons();
        setupOperatorButtons();
        setupFunctionButtons();
    }

    private void initializeViews() {
        tvExpression = findViewById(R.id.tvExpression);
        tvResult = findViewById(R.id.tvResult);
    }

    private void setupNumberButtons() {
        int[] numberButtonIds = {
                R.id.btnZero, R.id.btnOne, R.id.btnTwo, R.id.btnThree, R.id.btnFour,
                R.id.btnFive, R.id.btnSix, R.id.btnSeven, R.id.btnEight, R.id.btnNine
        };

        for (int id : numberButtonIds) {
            Button button = findViewById(id);
            button.setOnClickListener(v -> {
                Button btn = (Button) v;
                appendNumber(btn.getText().toString());
            });
        }
    }

    private void setupOperatorButtons() {
        findViewById(R.id.btnAdd).setOnClickListener(v -> setOperator("+"));
        findViewById(R.id.btnSubtract).setOnClickListener(v -> setOperator("-"));
        findViewById(R.id.btnMultiply).setOnClickListener(v -> setOperator("×"));
        findViewById(R.id.btnDivide).setOnClickListener(v -> setOperator("÷"));
        findViewById(R.id.btnEquals).setOnClickListener(v -> calculateResult());
    }

    private void setupFunctionButtons() {
        // Clear button
        findViewById(R.id.btnClear).setOnClickListener(v -> clearAll());

        // Decimal button
        findViewById(R.id.btnDecimal).setOnClickListener(v -> addDecimalPoint());

        // Percent button
        findViewById(R.id.btnPercent).setOnClickListener(v -> calculatePercent());

        // Plus/Minus button
        findViewById(R.id.btnPlusMinus).setOnClickListener(v -> toggleSign());
    }

    private void appendNumber(String number) {
        if (calculated) {
            clearAll();
            calculated = false;
        }

        if (currentNumber.equals("0") || lastInputWasOperator) {
            currentNumber = number;
            lastInputWasOperator = false;
        } else {
            if (currentNumber.length() < 15) {
                currentNumber += number;
            }
        }

        updateDisplay();
    }

    private void setOperator(String operator) {
        if (!currentNumber.isEmpty() && !currentNumber.equals("0")) {
            // Если уже есть оператор, сначала вычисляем
            if (!currentOperator.isEmpty() && !lastInputWasOperator) {
                calculateResult();
            }

            firstNumber = currentNumber;
            currentOperator = operator;
            lastInputWasOperator = true;
            hasDecimal = false;
            calculated = false;

            updateDisplay();
        }
    }

    private void addDecimalPoint() {
        if (!hasDecimal) {
            if (lastInputWasOperator || currentNumber.isEmpty() || currentNumber.equals("0")) {
                currentNumber = "0.";
            } else {
                currentNumber += ".";
            }
            hasDecimal = true;
            lastInputWasOperator = false;
            calculated = false;
            updateDisplay();
        }
    }

    private void calculateResult() {
        if (!currentOperator.isEmpty() && !firstNumber.isEmpty() && !lastInputWasOperator) {
            try {
                double firstNum = Double.parseDouble(firstNumber);
                double secondNum = Double.parseDouble(currentNumber);
                double result = 0;

                switch (currentOperator) {
                    case "+":
                        result = firstNum + secondNum;
                        break;
                    case "-":
                        result = firstNum - secondNum;
                        break;
                    case "×":
                        result = firstNum * secondNum;
                        break;
                    case "÷":
                        if (secondNum != 0) {
                            result = firstNum / secondNum;
                        } else {
                            tvResult.setText("Не делится на 0");
                            return;
                        }
                        break;
                }

                // Сохраняем выражение для отображения
                String expression = firstNumber + " " + currentOperator + " " + currentNumber + " =";
                tvExpression.setText(expression);

                // Форматируем результат
                currentNumber = formatResult(result);
                tvResult.setText(currentNumber);

                // Сбрасываем оператор, но сохраняем результат как первое число для следующих операций
                firstNumber = currentNumber;
                currentOperator = "";
                lastInputWasOperator = true;
                hasDecimal = currentNumber.contains(".");
                calculated = true;

            } catch (Exception e) {
                tvResult.setText("Ошибка");
            }
        }
    }

    private String formatResult(double result) {
        if (Double.isNaN(result) || Double.isInfinite(result)) {
            return "Ошибка";
        }

        // Для целых чисел убираем .0
        if (result == (long) result) {
            return String.valueOf((long) result);
        } else {
            // Ограничиваем количество знаков после запятой и убираем лишние нули
            String formatted = String.format("%.10f", result);
            formatted = formatted.replaceAll("0*$", "").replaceAll("\\.$", "");
            return formatted;
        }
    }

    private void clearAll() {
        currentNumber = "0";
        currentOperator = "";
        firstNumber = "";
        lastInputWasOperator = false;
        hasDecimal = false;
        calculated = false;
        updateDisplay();
    }

    private void calculatePercent() {
        if (!currentNumber.isEmpty()) {
            try {
                double number = Double.parseDouble(currentNumber);
                double percent = number / 100;
                currentNumber = formatResult(percent);
                updateDisplay();
            } catch (Exception e) {
                tvResult.setText("Ошибка");
            }
        }
    }

    private void toggleSign() {
        if (!currentNumber.isEmpty() && !currentNumber.equals("0")) {
            if (currentNumber.startsWith("-")) {
                currentNumber = currentNumber.substring(1);
            } else {
                currentNumber = "-" + currentNumber;
            }
            updateDisplay();
        }
    }

    private void updateDisplay() {
        // Обновляем выражение в верхней строке
        if (!firstNumber.isEmpty() && !currentOperator.isEmpty()) {
            tvExpression.setText(firstNumber + " " + currentOperator);
        } else {
            tvExpression.setText("");
        }

        // Обновляем текущее число в основной строке
        tvResult.setText(currentNumber);

        // Автоматическое масштабирование текста для больших чисел
        if (currentNumber.length() > 8) {
            tvResult.setTextSize(36f);
        } else if (currentNumber.length() > 12) {
            tvResult.setTextSize(24f);
        } else {
            tvResult.setTextSize(48f);
        }
    }
}