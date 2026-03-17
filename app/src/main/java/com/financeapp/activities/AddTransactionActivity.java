package com.financeapp.activities;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.financeapp.R;
import com.financeapp.database.AppDatabase;
import com.financeapp.models.Account;
import com.financeapp.models.Transaction;
import com.financeapp.utils.CalculatorUtil;
import com.financeapp.utils.ProfileSetupUtil;
import com.financeapp.utils.SessionManager;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class AddTransactionActivity extends AppCompatActivity {

    private RadioGroup rgType;
    private Spinner spinnerAccount, spinnerCategory;
    private EditText etAmount, etNote;
    private TextView tvCalcResult, tvDate;
    private Button btnSave;

    private AppDatabase db;
    private SessionManager session;
    private List<Account> userAccounts;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_transaction);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Add Transaction");
        }

        db = AppDatabase.getInstance(this);
        session = new SessionManager(this);

        rgType          = findViewById(R.id.rgType);
        spinnerAccount  = findViewById(R.id.spinnerAccount);
        spinnerCategory = findViewById(R.id.spinnerCategory);
        etAmount        = findViewById(R.id.etAmount);
        etNote          = findViewById(R.id.etNote);
        tvCalcResult    = findViewById(R.id.tvCalcResult);
        tvDate          = findViewById(R.id.tvDate);
        btnSave         = findViewById(R.id.btnSave);

        // Show today's date
        String today = new SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(new Date());
        tvDate.setText("Date: " + today);

        loadAccounts();
        loadCategories();

        // 🧮 Built-in Calculator - live evaluation
        etAmount.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int st, int c, int a) {}
            @Override public void onTextChanged(CharSequence s, int st, int b, int c) {}
            @Override
            public void afterTextChanged(Editable s) {
                String expr = s.toString().trim();
                if (expr.isEmpty()) {
                    tvCalcResult.setVisibility(View.GONE);
                    return;
                }
                // Show calc result only if expression has operators
                if (expr.contains("+") || expr.contains("-") ||
                    expr.contains("*") || expr.contains("/")) {
                    String result = CalculatorUtil.evaluateForDisplay(expr);
                    tvCalcResult.setVisibility(View.VISIBLE);
                    tvCalcResult.setText("= " + result);
                } else {
                    tvCalcResult.setVisibility(View.GONE);
                }
            }
        });

        // Change categories when type switches
        rgType.setOnCheckedChangeListener((group, checkedId) -> loadCategories());

        btnSave.setOnClickListener(v -> saveTransaction());
    }

    private void loadAccounts() {
        userAccounts = db.accountDao().getAccountsByUser(session.getUserId());
        List<String> accountNames = new ArrayList<>();
        for (Account acc : userAccounts) {
            accountNames.add(acc.getName() + " (₹" + String.format(Locale.getDefault(), "%.0f", acc.getBalance()) + ")");
        }
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, accountNames);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerAccount.setAdapter(adapter);
    }

    private void loadCategories() {
        boolean isIncome = rgType.getCheckedRadioButtonId() == R.id.rbIncome;
        String[] categories;

        if (isIncome) {
            categories = new String[]{"Salary", "Freelance", "Business", "Investment Return",
                    "Pocket Money", "Gift", "Other Income"};
        } else {
            categories = ProfileSetupUtil.getCategoriesForProfile(session.getProfile());
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, categories);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategory.setAdapter(adapter);
    }

    private void saveTransaction() {
        String amountExpr = etAmount.getText().toString().trim();
        String note       = etNote.getText().toString().trim();

        if (amountExpr.isEmpty()) {
            Toast.makeText(this, "Please enter an amount", Toast.LENGTH_SHORT).show();
            return;
        }
        if (userAccounts.isEmpty()) {
            Toast.makeText(this, "No accounts found. Please add an account first.", Toast.LENGTH_SHORT).show();
            return;
        }

        // Evaluate expression
        double amount = CalculatorUtil.evaluate(amountExpr);
        if (Double.isNaN(amount) || amount <= 0) {
            Toast.makeText(this, "Invalid amount expression", Toast.LENGTH_SHORT).show();
            return;
        }

        String type     = (rgType.getCheckedRadioButtonId() == R.id.rbIncome) ? "Income" : "Expense";
        String category = spinnerCategory.getSelectedItem().toString();
        int accountIdx  = spinnerAccount.getSelectedItemPosition();
        Account account = userAccounts.get(accountIdx);
        String date     = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());

        // Check sufficient balance for expense
        if (type.equals("Expense") && account.getBalance() < amount) {
            Toast.makeText(this, "Insufficient balance in " + account.getName(), Toast.LENGTH_SHORT).show();
            return;
        }

        // Save transaction
        Transaction txn = new Transaction(session.getUserId(), account.getId(),
                type, amount, category, note, date);
        db.transactionDao().insert(txn);

        // Update account balance
        if (type.equals("Income")) {
            db.accountDao().addBalance(account.getId(), amount);
        } else {
            db.accountDao().deductBalance(account.getId(), amount);
        }

        Toast.makeText(this, type + " of ₹" + String.format(Locale.getDefault(), "%.2f", amount) + " saved!", Toast.LENGTH_SHORT).show();
        finish();
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
