package com.financeapp.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Button;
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
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * DashboardActivity — updated version with AI Prediction button.
 * Replace your existing DashboardActivity.java with this file.
 */
public class DashboardActivity extends AppCompatActivity {

    private TextView tvWelcome, tvTotalBalance, tvMonthIncome, tvMonthExpense;
    private RecyclerView rvRecentTransactions;
    private FloatingActionButton fabAdd;
    private Button btnAIPrediction;   // ← NEW: AI prediction button

    private AppDatabase db;
    private SessionManager session;
    private TransactionAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard_v2); // uses updated layout

        db      = AppDatabase.getInstance(this);
        session = new SessionManager(this);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        tvWelcome            = findViewById(R.id.tvWelcome);
        tvTotalBalance       = findViewById(R.id.tvTotalBalance);
        tvMonthIncome        = findViewById(R.id.tvMonthIncome);
        tvMonthExpense       = findViewById(R.id.tvMonthExpense);
        rvRecentTransactions = findViewById(R.id.rvRecentTransactions);
        fabAdd               = findViewById(R.id.fabAdd);
        btnAIPrediction      = findViewById(R.id.btnAIPrediction); // ← NEW

        BottomNavigationView bottomNav = findViewById(R.id.bottomNav);
        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if      (id == R.id.nav_accounts)     startActivity(new Intent(this, AccountsActivity.class));
            else if (id == R.id.nav_transactions) startActivity(new Intent(this, TransactionsActivity.class));
            else if (id == R.id.nav_stats)        startActivity(new Intent(this, StatsActivity.class));
            return true;
        });

        fabAdd.setOnClickListener(v ->
                startActivity(new Intent(this, AddTransactionActivity.class)));

        // ← NEW: launch AI Prediction screen
        btnAIPrediction.setOnClickListener(v ->
                startActivity(new Intent(this, AIPredictionActivity.class)));

        setupRecyclerView();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadDashboardData();
    }

    private void setupRecyclerView() {
        rvRecentTransactions.setLayoutManager(new LinearLayoutManager(this));
        adapter = new TransactionAdapter(this);
        rvRecentTransactions.setAdapter(adapter);
    }

    private void loadDashboardData() {
        int    userId   = session.getUserId();
        String username = session.getUsername();
        String profile  = session.getProfile();

        tvWelcome.setText("Hello, " + username + " 👋\n" + profile);

        double total = db.accountDao().getTotalBalanceByUser(userId);
        tvTotalBalance.setText(String.format(Locale.getDefault(), "₹ %.2f", total));

        String currentMonth = new SimpleDateFormat("yyyy-MM", Locale.getDefault()).format(new Date());
        double income  = db.transactionDao().getTotalIncome(userId, currentMonth);
        double expense = db.transactionDao().getTotalExpense(userId, currentMonth);

        tvMonthIncome.setText(String.format(Locale.getDefault(),  "₹ %.2f", income));
        tvMonthExpense.setText(String.format(Locale.getDefault(), "₹ %.2f", expense));

        List<Transaction> recent = db.transactionDao().getRecentTransactions(userId);
        adapter.setTransactions(recent);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_dashboard, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.action_settings) {
            startActivity(new Intent(this, SettingsActivity.class));
            return true;
        } else if (item.getItemId() == R.id.action_logout) {
            session.clearSession();
            startActivity(new Intent(this, LoginActivity.class));
            finishAffinity();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
