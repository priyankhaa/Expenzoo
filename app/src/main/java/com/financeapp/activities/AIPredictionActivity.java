package com.financeapp.activities;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.cardview.widget.CardView;

import com.financeapp.R;
import com.financeapp.dao.TransactionDao;
import com.financeapp.database.AppDatabase;
import com.financeapp.utils.AIPredictionEngine;
import com.financeapp.utils.SessionManager;

import org.json.JSONArray;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class AIPredictionActivity extends AppCompatActivity {

    // ── UI references ──────────────────────────────────────────────────────────
    private Button btnPredict;
    private ProgressBar progressBar;
    private LinearLayout layoutResult;
    private CardView cardPrediction, cardInsights, cardTips;
    private TextView tvPredictedExpense, tvConfidence, tvDataSummary;
    private TextView tvInsights, tvTips, tvCategoryBreakdown, tvMonthLabel;
    private TextView tvNoDataMsg;

    // ── Dependencies ───────────────────────────────────────────────────────────
    private AppDatabase db;
    private SessionManager session;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler mainHandler  = new Handler(Looper.getMainLooper());

    // ── Lifecycle ──────────────────────────────────────────────────────────────
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ai_prediction);

        db      = AppDatabase.getInstance(this);
        session = new SessionManager(this);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("🤖 AI Expense Prediction");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        bindViews();

        // Show which month is being predicted
        Calendar next = Calendar.getInstance();
        next.add(Calendar.MONTH, 1);
        String nextMonthName = new SimpleDateFormat("MMMM yyyy", Locale.getDefault())
                .format(next.getTime());
        tvMonthLabel.setText("Predicting expenses for: " + nextMonthName);

        btnPredict.setOnClickListener(v -> runPrediction());
    }

    private void bindViews() {
        btnPredict          = findViewById(R.id.btnPredict);
        progressBar         = findViewById(R.id.progressBar);
        layoutResult        = findViewById(R.id.layoutResult);
        cardPrediction      = findViewById(R.id.cardPrediction);
        cardInsights        = findViewById(R.id.cardInsights);
        cardTips            = findViewById(R.id.cardTips);
        tvPredictedExpense  = findViewById(R.id.tvPredictedExpense);
        tvConfidence        = findViewById(R.id.tvConfidence);
        tvDataSummary       = findViewById(R.id.tvDataSummary);
        tvInsights          = findViewById(R.id.tvInsights);
        tvTips              = findViewById(R.id.tvTips);
        tvCategoryBreakdown = findViewById(R.id.tvCategoryBreakdown);
        tvMonthLabel        = findViewById(R.id.tvMonthLabel);
        tvNoDataMsg         = findViewById(R.id.tvNoDataMsg);
    }

    // ── Core prediction flow ───────────────────────────────────────────────────
    private void runPrediction() {
        setLoadingState(true);

        executor.execute(() -> {
            try {
                // 1. Gather spending history (last 3 months)
                int userId = session.getUserId();
                String spendingJson = buildSpendingJson(userId);

                if (spendingJson == null) {
                    mainHandler.post(() -> {
                        setLoadingState(false);
                        tvNoDataMsg.setVisibility(View.VISIBLE);
                        layoutResult.setVisibility(View.GONE);
                    });
                    return;
                }

                // 2. Call Claude AI via AIPredictionEngine
                String profile = session.getProfile();
                AIPredictionEngine engine = new AIPredictionEngine();
                AIPredictionEngine.PredictionResult result =
                        engine.predict(spendingJson, profile);

                // 3. Update UI on main thread
                mainHandler.post(() -> displayResult(result));

            } catch (Exception e) {
                mainHandler.post(() -> {
                    setLoadingState(false);
                    Toast.makeText(this,
                            "Prediction failed: " + e.getMessage(),
                            Toast.LENGTH_LONG).show();
                });
            }
        });
    }

    /**
     * Aggregates the last 3 months of category-wise expense data into JSON
     * that will be sent to the AI model.
     */
    private String buildSpendingJson(int userId) {
        try {
            SimpleDateFormat keyFmt = new SimpleDateFormat("yyyy-MM", Locale.getDefault());
            Calendar cal = Calendar.getInstance();

            JSONArray monthsArray = new JSONArray();
            int totalMonths = 0;

            for (int i = 1; i <= 3; i++) {           // last 3 months
                cal = Calendar.getInstance();
                cal.add(Calendar.MONTH, -i);
                String monthKey = keyFmt.format(cal.getTime());
                String monthLabel = new SimpleDateFormat("MMMM yyyy", Locale.getDefault())
                        .format(cal.getTime());

                double income  = db.transactionDao().getTotalIncome(userId, monthKey);
                double expense = db.transactionDao().getTotalExpense(userId, monthKey);

                if (expense == 0 && income == 0) continue;  // skip empty months
                totalMonths++;

                List<TransactionDao.CategoryTotal> cats =
                        db.transactionDao().getCategoryBreakdown(userId, monthKey);

                JSONObject monthObj = new JSONObject();
                monthObj.put("month",   monthLabel);
                monthObj.put("income",  income);
                monthObj.put("expense", expense);

                JSONArray catArray = new JSONArray();
                for (TransactionDao.CategoryTotal ct : cats) {
                    JSONObject catObj = new JSONObject();
                    catObj.put("category", ct.category);
                    catObj.put("amount",   ct.total);
                    catArray.put(catObj);
                }
                monthObj.put("categories", catArray);
                monthsArray.put(monthObj);
            }

            if (totalMonths == 0) return null;  // no data at all

            JSONObject root = new JSONObject();
            root.put("profile",       session.getProfile());
            root.put("monthsAnalyzed", totalMonths);
            root.put("history",       monthsArray);
            return root.toString(2);

        } catch (Exception e) {
            return null;
        }
    }

    // ── UI helpers ─────────────────────────────────────────────────────────────
    private void displayResult(AIPredictionEngine.PredictionResult result) {
        setLoadingState(false);

        if (!result.success) {
            Toast.makeText(this, "AI Error: " + result.errorMessage, Toast.LENGTH_LONG).show();
            return;
        }

        tvNoDataMsg.setVisibility(View.GONE);
        layoutResult.setVisibility(View.VISIBLE);
        cardPrediction.setVisibility(View.VISIBLE);
        cardInsights.setVisibility(View.VISIBLE);
        cardTips.setVisibility(View.VISIBLE);

        tvPredictedExpense.setText(String.format(Locale.getDefault(),
                "₹ %.2f", result.predictedExpense));
        tvConfidence.setText("Confidence: " + result.confidence);
        tvDataSummary.setText(result.dataSummary);
        tvInsights.setText(result.insights);
        tvTips.setText(result.savingTips);
        tvCategoryBreakdown.setText(result.categoryBreakdown);
    }

    private void setLoadingState(boolean loading) {
        btnPredict.setEnabled(!loading);
        progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
        if (loading) {
            layoutResult.setVisibility(View.GONE);
            tvNoDataMsg.setVisibility(View.GONE);
            btnPredict.setText("Analyzing...");
        } else {
            btnPredict.setText("🔮 Predict Next Month");
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdown();
    }

    @Override
    public boolean onSupportNavigateUp() { finish(); return true; }
}
