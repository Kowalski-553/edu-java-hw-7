package edu.java.hw7;

import android.content.Intent;
import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.GravityCompat;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import android.view.MenuItem;
import com.google.android.material.navigation.NavigationView;
import edu.java.hw7.databinding.ActivityMainBinding;

public class MainActivity extends AppCompatActivity implements NavigationView.OnNavigationItemSelectedListener {

    private static final String KEY_CURRENT_INPUT = "current_input";
    private ActivityMainBinding binding;
    private StringBuilder currentInput;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(binding.main, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        setSupportActionBar(binding.toolbar);

        DrawerLayout drawerLayout = binding.drawerLayout;
        NavigationView navigationView = binding.navView;
        navigationView.setNavigationItemSelectedListener(this);

        // Настройка букргера
        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                this,
                drawerLayout,
                binding.toolbar,
                R.string.navOpen,
                R.string.navClose
        );
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();


    currentInput = new StringBuilder();

    if (savedInstanceState != null) {
        String savedInput = savedInstanceState.getString(KEY_CURRENT_INPUT, "");
        currentInput.append(savedInput);
        binding.calcDisplay.setText(savedInput.isEmpty() ? "0" : savedInput);
    } else {
        binding.calcDisplay.setText("0");
    }

    setupButtonListeners();
    }

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.navHome) {
        } else if (id == R.id.navAbout) {
            Intent intent = new Intent(this, AboutActivity.class);
            startActivity(intent);
        }

        binding.drawerLayout.closeDrawer(GravityCompat.START);
        return true;
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString(KEY_CURRENT_INPUT, currentInput.toString());
    }
    private void setupButtonListeners() {

        binding.buttonZero.setOnClickListener(v -> appendInput("0"));
        binding.buttonOne.setOnClickListener(v -> appendInput("1"));
        binding.buttonTwo.setOnClickListener(v -> appendInput("2"));
        binding.buttonThree.setOnClickListener(v -> appendInput("3"));
        binding.buttonFour.setOnClickListener(v -> appendInput("4"));
        binding.buttonFive.setOnClickListener(v -> appendInput("5"));
        binding.buttonSix.setOnClickListener(v -> appendInput("6"));
        binding.buttonSeven.setOnClickListener(v -> appendInput("7"));
        binding.buttonEight.setOnClickListener(v -> appendInput("8"));
        binding.buttonNine.setOnClickListener(v -> appendInput("9"));
        binding.buttonDot.setOnClickListener(v -> appendInput("."));

        binding.buttonPlus.setOnClickListener(v -> appendInput("+"));
        binding.buttonMinus.setOnClickListener(v -> appendInput("-"));
        binding.buttonX.setOnClickListener(v -> appendInput("×"));
        binding.buttonDivide.setOnClickListener(v -> appendInput("÷"));

        binding.buttonClear.setOnClickListener(v -> {
            currentInput.setLength(0);
            binding.calcDisplay.setText("0");
        });

        binding.buttonSubmit.setOnClickListener(v -> {
            String result = evaluateExpression(currentInput.toString());
            binding.calcDisplay.setText(result);
            currentInput.setLength(0);
            currentInput.append(result);
        });
    }

    private void appendInput(String value) {
        if (binding.calcDisplay.getText().toString().equals("0") && !value.equals(".")) {
            currentInput.setLength(0);
        }
        currentInput.append(value);
        binding.calcDisplay.setText(currentInput.toString());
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