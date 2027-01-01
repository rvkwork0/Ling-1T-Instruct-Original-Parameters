package com.example.calculator;

import android.app.Activity;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

public class MainActivity extends Activity {

    private TextView display;
    private StringBuilder current = new StringBuilder();
    private Double firstOperand = null;
    private Character pendingOp = null;
    private boolean justEvaluated = false;
    private boolean hasSecond = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        display = findViewById(R.id.display);

        int[] numberIds = {R.id.btn_0,R.id.btn_1,R.id.btn_2,R.id.btn_3,R.id.btn_4,R.id.btn_5,R.id.btn_6,R.id.btn_7,R.id.btn_8,R.id.btn_9};
        for (int id : numberIds) {
            Button b = findViewById(id);
            b.setOnClickListener(v -> onDigit(((Button)v).getText().toString()));
        }
        findViewById(R.id.btn_dot).setOnClickListener(v -> onDot());
        findViewById(R.id.btn_clear).setOnClickListener(v -> onClear());
        findViewById(R.id.btn_back).setOnClickListener(v -> onBack());
        findViewById(R.id.btn_percent).setOnClickListener(v -> onPercent());
        findViewById(R.id.btn_divide).setOnClickListener(v -> onOperator('÷'));
        findViewById(R.id.btn_multiply).setOnClickListener(v -> onOperator('×'));
        findViewById(R.id.btn_subtract).setOnClickListener(v -> onOperator('−'));
        findViewById(R.id.btn_add).setOnClickListener(v -> onOperator('+'));
        findViewById(R.id.btn_equals).setOnClickListener(v -> onEquals());
    }

    private void onDigit(String d) {
        if (justEvaluated) {
            current.setLength(0);
            firstOperand = null;
            pendingOp = null;
            hasSecond = false;
            justEvaluated = false;
        }
        if (current.length() == 1 && current.charAt(0) == '0') {
            current.setLength(0);
        }
        current.append(d);
        updateDisplay();
    }

    private void onDot() {
        if (justEvaluated) {
            current.setLength(0);
            firstOperand = null;
            pendingOp = null;
            hasSecond = false;
            justEvaluated = false;
        }
        if (current.indexOf(".") < 0) {
            if (current.length() == 0) current.append("0");
            current.append(".");
        }
        updateDisplay();
    }

    private void onClear() {
        current.setLength(0);
        firstOperand = null;
        pendingOp = null;
        hasSecond = false;
        justEvaluated = false;
        display.setText("0");
    }

    private void onBack() {
        if (justEvaluated) {
            onClear();
            return;
        }
        if (current.length() > 0) {
            current.deleteCharAt(current.length() - 1);
        }
        updateDisplay();
    }

    private void onPercent() {
        if (current.length() == 0) return;
        try {
            double v = Double.parseDouble(current.toString()) / 100.0;
            current.setLength(0);
            current.append(trim(v));
            updateDisplay();
        } catch (NumberFormatException ignored) {}
    }

    private void onOperator(char op) {
        if (current.length() == 0 && firstOperand == null) return;
        if (current.length() == 0) {
            // change pending op
            pendingOp = op;
            return;
        }
        double value = parseCurrent();
        if (firstOperand == null) {
            firstOperand = value;
        } else if (pendingOp != null) {
            firstOperand = apply(pendingOp, firstOperand, value);
            updateDisplayValue(firstOperand);
        }
        pendingOp = op;
        current.setLength(0);
        hasSecond = true;
        justEvaluated = false;
        updateDisplay();
    }

    private void onEquals() {
        if (pendingOp == null || firstOperand == null) {
            // nothing to do
            if (current.length() > 0) {
                justEvaluated = true;
            }
            return;
        }
        double second = current.length() > 0 ? parseCurrent() : firstOperand;
        double result = apply(pendingOp, firstOperand, second);
        current.setLength(0);
        current.append(trim(result));
        firstOperand = result;
        pendingOp = null;
        hasSecond = false;
        justEvaluated = true;
        updateDisplay();
    }

    private double parseCurrent() {
        try {
            return Double.parseDouble(current.toString());
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private double apply(char op, double a, double b) {
        switch (op) {
            case '+': return a + b;
            case '−': return a - b;
            case '×': return a * b;
            case '÷': return b == 0 ? 0 : a / b;
            default: return b;
        }
    }

    private String trim(double v) {
        if (v == (long) v && Math.abs(v) < 1e15) {
            return String.valueOf((long) v);
        }
        String s = String.valueOf(v);
        // remove trailing zeros
        if (s.contains(".")) {
            s = s.replaceAll("0+$", "").replaceAll("\\.$", "");
        }
        return s;
    }

    private void updateDisplay() {
        display.setText(current.length() == 0 ? (firstOperand == null ? "0" : trim(firstOperand)) : current.toString());
    }

    private void updateDisplayValue(double v) {
        display.setText(trim(v));
    }
}