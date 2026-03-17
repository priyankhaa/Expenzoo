package com.financeapp.activities;

import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.financeapp.R;
import com.financeapp.dao.TransactionDao;
import com.financeapp.database.AppDatabase;
import com.financeapp.utils.SessionManager;
import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.components.Legend;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.formatter.PercentFormatter;
import com.github.mikephil.charting.utils.ColorTemplate;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class StatsActivity extends AppCompatActivity {

    private Spinner spinnerMonth;
    private PieChart pieChartIncomeExpense, pieChartCategories;
    private TextView tvNoData;

    private AppDatabase db;
    private SessionManager session;
    private final List<String> monthKeys   = new ArrayList<>();
    private final List<String> monthLabels = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_stats);

        db      = AppDatabase.getInstance(this);
        session = new SessionManager(this);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Statistics");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        spinnerMonth          = findViewById(R.id.spinnerMonth);
        pieChartIncomeExpense = findViewById(R.id.pieChartIncomeExpense);
        pieChartCategories    = findViewById(R.id.pieChartCategories);
        tvNoData              = findViewById(R.id.tvNoData);

        buildMonthList();

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, monthLabels);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerMonth.setAdapter(adapter);

        spinnerMonth.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int pos, long id) {
                loadStats(monthKeys.get(pos));
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        spinnerMonth.setSelection(0);
    }

    private void buildMonthList() {
        Calendar cal       = Calendar.getInstance();
        SimpleDateFormat keyFmt   = new SimpleDateFormat("yyyy-MM", Locale.getDefault());
        SimpleDateFormat labelFmt = new SimpleDateFormat("MMMM yyyy", Locale.getDefault());
        for (int i = 0; i < 12; i++) {
            monthKeys.add(keyFmt.format(cal.getTime()));
            monthLabels.add(labelFmt.format(cal.getTime()));
            cal.add(Calendar.MONTH, -1);
        }
    }

    private void loadStats(String monthKey) {
        int    userId  = session.getUserId();
        double income  = db.transactionDao().getTotalIncome(userId, monthKey);
        double expense = db.transactionDao().getTotalExpense(userId, monthKey);

        if (income == 0 && expense == 0) {
            tvNoData.setVisibility(View.VISIBLE);
            pieChartIncomeExpense.setVisibility(View.GONE);
            pieChartCategories.setVisibility(View.GONE);
            return;
        }

        tvNoData.setVisibility(View.GONE);
        pieChartIncomeExpense.setVisibility(View.VISIBLE);
        pieChartCategories.setVisibility(View.VISIBLE);

        // ── Chart 1: Income vs Expense ───────────────────────────────────────
        List<PieEntry> incExpEntries = new ArrayList<>();
        if (income  > 0) incExpEntries.add(new PieEntry((float) income,  "Income"));
        if (expense > 0) incExpEntries.add(new PieEntry((float) expense, "Expense"));

        PieDataSet incExpSet = new PieDataSet(incExpEntries, "");
        incExpSet.setColors(Color.parseColor("#4CAF50"), Color.parseColor("#F44336"));
        incExpSet.setValueTextSize(14f);
        incExpSet.setValueTextColor(Color.WHITE);
        incExpSet.setSliceSpace(3f);

        PieData incExpData = new PieData(incExpSet);
        incExpData.setValueFormatter(new PercentFormatter(pieChartIncomeExpense));

        applyChartStyle(pieChartIncomeExpense, "Income vs Expense");
        pieChartIncomeExpense.setData(incExpData);
        pieChartIncomeExpense.invalidate();

        // ── Chart 2: Category Breakdown ──────────────────────────────────────
        List<TransactionDao.CategoryTotal> categories =
                db.transactionDao().getCategoryBreakdown(userId, monthKey);

        if (!categories.isEmpty()) {
            List<PieEntry> catEntries = new ArrayList<>();
            for (TransactionDao.CategoryTotal ct : categories) {
                catEntries.add(new PieEntry((float) ct.total, ct.category));
            }

            PieDataSet catSet = new PieDataSet(catEntries, "");
            catSet.setColors(ColorTemplate.MATERIAL_COLORS);
            catSet.setValueTextSize(12f);
            catSet.setValueTextColor(Color.WHITE);
            catSet.setSliceSpace(3f);

            PieData catData = new PieData(catSet);
            catData.setValueFormatter(new PercentFormatter(pieChartCategories));

            applyChartStyle(pieChartCategories, "Expense by Category");
            pieChartCategories.setData(catData);
            pieChartCategories.invalidate();
        } else {
            pieChartCategories.setVisibility(View.GONE);
        }
    }

    /**
     * Applies consistent styling to a PieChart.
     * Uses only stable MPAndroidChart v3.1.0 API methods.
     */
    private void applyChartStyle(PieChart chart, String centerText) {
        // Basic settings
        chart.setUsePercentValues(true);
        chart.getDescription().setEnabled(false);
        chart.setExtraOffsets(5f, 5f, 5f, 5f);

        // Hole (donut style) — using the correct method name
        chart.setDrawHoleEnabled(true);          // ← FIXED: was setHoleEnabled()
        chart.setHoleRadius(38f);
        chart.setTransparentCircleRadius(43f);
        chart.setTransparentCircleColor(Color.WHITE);
        chart.setTransparentCircleAlpha(110);

        // Center text
        chart.setDrawCenterText(true);
        chart.setCenterText(centerText);
        chart.setCenterTextSize(13f);
        chart.setCenterTextColor(Color.DKGRAY);

        // Entry labels
        chart.setDrawEntryLabels(true);
        chart.setEntryLabelColor(Color.WHITE);
        chart.setEntryLabelTextSize(11f);

        // Legend
        Legend legend = chart.getLegend();
        legend.setEnabled(true);
        legend.setVerticalAlignment(Legend.LegendVerticalAlignment.BOTTOM);
        legend.setHorizontalAlignment(Legend.LegendHorizontalAlignment.CENTER);
        legend.setOrientation(Legend.LegendOrientation.HORIZONTAL);
        legend.setDrawInside(false);
        legend.setTextSize(11f);
        legend.setTextColor(Color.DKGRAY);
        legend.setFormSize(10f);
        legend.setXEntrySpace(7f);
        legend.setYEntrySpace(0f);

        // Animation
        chart.animateY(900);
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
