package edu.java.hw7;

import android.os.Bundle;
import android.widget.TextView;
import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {

    private static final String KEY_CURRENT_INPUT = "current_input";
    private TextView calcDisplay;
    private StringBuilder currentInput;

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
    calcDisplay = findViewById(R.id.calcDisplay);
    currentInput = new StringBuilder();

    if (savedInstanceState != null) {
        String savedInput = savedInstanceState.getString(KEY_CURRENT_INPUT, "");
        currentInput.append(savedInput);
        calcDisplay.setText(savedInput.isEmpty() ? "0" : savedInput);
    } else {
        calcDisplay.setText("0");
    }

    setupButtonListeners();
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString(KEY_CURRENT_INPUT, currentInput.toString());
    }
    private void setupButtonListeners() {

        setClickListener(R.id.buttonZero, "0");
        setClickListener(R.id.buttonOne, "1");
        setClickListener(R.id.buttonTwo, "2");
        setClickListener(R.id.buttonThree, "3");
        setClickListener(R.id.buttonFour, "4");
        setClickListener(R.id.buttonFive, "5");
        setClickListener(R.id.buttonSix, "6");
        setClickListener(R.id.buttonSeven, "7");
        setClickListener(R.id.buttonEight, "8");
        setClickListener(R.id.buttonNine, "9");
        setClickListener(R.id.buttonDot, ".");

        setClickListener(R.id.buttonPlus, "+");
        setClickListener(R.id.buttonMinus, "-");
        setClickListener(R.id.buttonX, "×");
        setClickListener(R.id.buttonDivide, "÷");

        findViewById(R.id.buttonClear).setOnClickListener(v -> {
            currentInput.setLength(0);
            calcDisplay.setText("0");
        });

        findViewById(R.id.buttonSubmit).setOnClickListener(v -> {
            String result = evaluateExpression(currentInput.toString());
            calcDisplay.setText(result);
            currentInput.setLength(0);
            currentInput.append(result);
        });
    }

    private void setClickListener(int buttonId, String value) {
        findViewById(buttonId).setOnClickListener(v -> {
            if (calcDisplay.getText().toString().equals("0") && !value.equals(".")) {
                currentInput.setLength(0);
            }
            currentInput.append(value);
            calcDisplay.setText(currentInput.toString());
        });
    }

    private String evaluateExpression(String expression) {
        if (expression == null || expression.isEmpty()) return "0";

        // чтобы функция нас поняла, надо заменить символы.
        // конечно, будет более оптимизированно использовать сразу нужные символы, но на дисплее красивее смотрятся символы × и ÷
        expression = expression.replace('×', '*').replace('÷', '/');

        try {
            double result = new net.objecthunter.exp4j.ExpressionBuilder(expression)
                    .build()
                    .evaluate();

            // если ответ целое число - убираем дробную часть
            if (result == (long) result) {
                return String.valueOf((long) result);
            } else {
                return String.valueOf(result);
            }
        } catch (Exception e) {
            return "Ошибка вычислений, попробуйте снова";
        }
    }


}