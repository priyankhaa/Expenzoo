package com.financeapp.activities;

import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.financeapp.R;
import com.financeapp.adapters.TransactionAdapter;
import com.financeapp.database.AppDatabase;
import com.financeapp.models.Transaction;
import com.financeapp.utils.SessionManager;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class TransactionsActivity extends AppCompatActivity {

    private Spinner spinnerMonth;
    private TextView tvTotalIncome, tvTotalExpense, tvNetBalance;
    private RecyclerView rvTransactions;
    private TransactionAdapter adapter;

    private AppDatabase db;
    private SessionManager session;
    private List<String> monthKeys = new ArrayList<>(); // "yyyy-MM"
    private List<String> monthLabels = new ArrayList<>(); // "January 2026"

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_transactions);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Transactions");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        db = AppDatabase.getInstance(this);
        session = new SessionManager(this);

        spinnerMonth   = findViewById(R.id.spinnerMonth);
        tvTotalIncome  = findViewById(R.id.tvTotalIncome);
        tvTotalExpense = findViewById(R.id.tvTotalExpense);
        tvNetBalance   = findViewById(R.id.tvNetBalance);
        rvTransactions = findViewById(R.id.rvTransactions);

        rvTransactions.setLayoutManager(new LinearLayoutManager(this));
        adapter = new TransactionAdapter(this);
        rvTransactions.setAdapter(adapter);

        buildMonthList();

        ArrayAdapter<String> monthAdapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, monthLabels);
        monthAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerMonth.setAdapter(monthAdapter);

        spinnerMonth.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                loadTransactionsForMonth(monthKeys.get(position));
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        // Select current month by default
        spinnerMonth.setSelection(0);
    }

    private void buildMonthList() {
        // Build last 12 months
        Calendar cal = Calendar.getInstance();
        SimpleDateFormat keyFmt   = new SimpleDateFormat("yyyy-MM", Locale.getDefault());
        SimpleDateFormat labelFmt = new SimpleDateFormat("MMMM yyyy", Locale.getDefault());

        for (int i = 0; i < 12; i++) {
            monthKeys.add(keyFmt.format(cal.getTime()));
            monthLabels.add(labelFmt.format(cal.getTime()));
            cal.add(Calendar.MONTH, -1);
        }
    }

    private void loadTransactionsForMonth(String monthKey) {
        int userId = session.getUserId();

        List<Transaction> transactions = db.transactionDao().getTransactionsByMonth(userId, monthKey);
        adapter.setTransactions(transactions);

        double income  = db.transactionDao().getTotalIncome(userId, monthKey);
        double expense = db.transactionDao().getTotalExpense(userId, monthKey);
        double net     = income - expense;

        tvTotalIncome.setText(String.format(Locale.getDefault(), "Income: ₹%.2f", income));
        tvTotalExpense.setText(String.format(Locale.getDefault(), "Expense: ₹%.2f", expense));
        tvNetBalance.setText(String.format(Locale.getDefault(), "Net: ₹%.2f", net));
        tvNetBalance.setTextColor(net >= 0 ?
                getColor(android.R.color.holo_green_dark) :
                getColor(android.R.color.holo_red_dark));
    }

    @Override
    public boolean onSupportNavigateUp() { finish(); return true; }
}
