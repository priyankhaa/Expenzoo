package com.financeapp.utils;

import com.financeapp.dao.TransactionDao;
import com.financeapp.database.AppDatabase;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

/**
 * OfflinePredictionEngine — pure statistical prediction (no internet required).
 *
 * Algorithm:
 *  1. Weighted moving average of last 3 months (recent months weigh more)
 *  2. Inflation adjustment (+7% for food, +5% general — Indian averages)
 *  3. Seasonal multiplier (festival months get +10%)
 *  4. Generates human-readable insights from real data
 *
 * Used as fallback when API key is not configured or network is unavailable.
 */
public class OfflinePredictionEngine {

    // Indian inflation constants (approximate)
    private static final double FOOD_INFLATION    = 0.07;  // 7% food CPI
    private static final double GENERAL_INFLATION = 0.05;  // 5% general
    private static final double FESTIVAL_BUMP     = 0.10;  // Oct-Nov festival spending

    public static AIPredictionEngine.PredictionResult predict(
            AppDatabase db, int userId, String profile) {

        AIPredictionEngine.PredictionResult result = new AIPredictionEngine.PredictionResult();

        try {
            SimpleDateFormat keyFmt = new SimpleDateFormat("yyyy-MM", Locale.getDefault());
            Calendar cal = Calendar.getInstance();

            // Gather last 3 months
            double[] expenses  = new double[3];
            double[] incomes   = new double[3];
            String[] labels    = new String[3];
            int validMonths    = 0;

            for (int i = 1; i <= 3; i++) {
                Calendar c = Calendar.getInstance();
                c.add(Calendar.MONTH, -i);
                String key = keyFmt.format(c.getTime());
                labels[i-1]   = new SimpleDateFormat("MMM", Locale.getDefault()).format(c.getTime());
                expenses[i-1] = db.transactionDao().getTotalExpense(userId, key);
                incomes[i-1]  = db.transactionDao().getTotalIncome(userId, key);
                if (expenses[i-1] > 0) validMonths++;
            }

            if (validMonths == 0) {
                result.success = false;
                result.errorMessage = "No expense data found in the last 3 months.";
                return result;
            }

            // Weighted moving average (most recent month = highest weight)
            double weightedSum   = expenses[0] * 0.50 + expenses[1] * 0.30 + expenses[2] * 0.20;
            double weightDivisor = (expenses[0] > 0 ? 0.50 : 0)
                                 + (expenses[1] > 0 ? 0.30 : 0)
                                 + (expenses[2] > 0 ? 0.20 : 0);
            double base = (weightDivisor > 0) ? weightedSum / weightDivisor : expenses[0];

            // Apply inflation
            double predicted = base * (1 + GENERAL_INFLATION);

            // Festival month bump (October = 10, November = 11)
            Calendar nextMonth = Calendar.getInstance();
            nextMonth.add(Calendar.MONTH, 1);
            int nextMonthNum = nextMonth.get(Calendar.MONTH) + 1;
            if (nextMonthNum == 10 || nextMonthNum == 11) {
                predicted *= (1 + FESTIVAL_BUMP);
            }

            // Category breakdown from most recent month
            String latestKey = keyFmt.format(Calendar.getInstance().getTime());
            Calendar prev = Calendar.getInstance();
            prev.add(Calendar.MONTH, -1);
            String prevKey = keyFmt.format(prev.getTime());

            List<TransactionDao.CategoryTotal> cats =
                    db.transactionDao().getCategoryBreakdown(userId, prevKey);

            // Build category breakdown scaled to prediction
            double prevExpense = expenses[0] > 0 ? expenses[0] : 1;
            StringBuilder catSb = new StringBuilder();
            for (TransactionDao.CategoryTotal ct : cats) {
                double scaledAmount = (ct.total / prevExpense) * predicted;
                if (ct.category.toLowerCase().contains("food") ||
                    ct.category.toLowerCase().contains("grocer")) {
                    scaledAmount *= (1 + FOOD_INFLATION); // extra food inflation
                }
                catSb.append(ct.category)
                     .append(": ₹")
                     .append(String.format(Locale.getDefault(), "%.0f", scaledAmount))
                     .append("\n");
            }

            // Trend analysis
            double trend = 0;
            if (expenses[0] > 0 && expenses[1] > 0) {
                trend = ((expenses[0] - expenses[1]) / expenses[1]) * 100;
            }
            String trendStr = trend > 0
                    ? String.format(Locale.getDefault(), "+%.1f%%", trend) + " higher"
                    : String.format(Locale.getDefault(), "%.1f%%", Math.abs(trend)) + " lower";

            // Insights
            StringBuilder insights = new StringBuilder();
            insights.append("• Your ").append(labels[0]).append(" spending was ₹")
                    .append(String.format(Locale.getDefault(), "%.0f", expenses[0]))
                    .append(", which is ").append(trendStr)
                    .append(" than ").append(labels[1]).append(".\n");
            if (nextMonthNum == 10 || nextMonthNum == 11) {
                insights.append("• Festival season ahead — expect higher discretionary spending on shopping, gifts, and celebrations.\n");
            }
            insights.append("• Indian food inflation (~7%) will likely push grocery and dining expenses up.\n");
            insights.append("• Fuel costs typically increase ₹2-5/litre quarterly — budget for higher commute costs.");

            // Saving tips by profile
            String tips = getSavingTips(profile, cats);

            // Confidence based on data quality
            String confidence = validMonths >= 3 ? "High" : (validMonths == 2 ? "Medium" : "Low");

            // Populate result
            result.success           = true;
            result.predictedExpense  = predicted;
            result.confidence        = confidence + " (offline statistical model)";
            result.dataSummary       = String.format(Locale.getDefault(),
                    "Analyzed %d months of data. Average monthly expense: ₹%.0f. Prediction includes %.0f%% inflation adjustment%s.",
                    validMonths, base, GENERAL_INFLATION * 100,
                    (nextMonthNum == 10 || nextMonthNum == 11) ? " + festival bump" : "");
            result.insights          = insights.toString();
            result.categoryBreakdown = catSb.length() > 0
                    ? catSb.toString()
                    : "Add more transactions to see category breakdown.";
            result.savingTips        = tips;

        } catch (Exception e) {
            result.success       = false;
            result.errorMessage  = "Calculation error: " + e.getMessage();
        }
        return result;
    }

    private static String getSavingTips(String profile,
                                        List<TransactionDao.CategoryTotal> cats) {
        StringBuilder tips = new StringBuilder();
        switch (profile) {
            case "Student":
                tips.append("• Use student discounts on apps, food delivery, and transport — saves 10-20%.\n");
                tips.append("• Cook meals 3-4 days a week instead of ordering out — saves ₹1,500-3,000/month.\n");
                tips.append("• Split streaming and software subscriptions with classmates.");
                break;
            case "IT Professional":
                tips.append("• Review recurring SaaS/cloud subscriptions — many go unused after trial.\n");
                tips.append("• Work from home 2-3 extra days to cut fuel/commute costs by 40%.\n");
                tips.append("• Invest at least 20% of salary in SIPs before spending — automate it.");
                break;
            case "Businessman":
                tips.append("• Buy inventory in bulk before festival season to beat supplier price hikes.\n");
                tips.append("• Switch to digital payments to track every business expense automatically.\n");
                tips.append("• Review utility bills — negotiate commercial electricity rate with provider.");
                break;
            case "Freelancer":
                tips.append("• Set aside 30% of every payment for taxes and irregular months.\n");
                tips.append("• Use co-working spaces only on client meeting days — save on monthly plans.\n");
                tips.append("• Bundle project tools (design, hosting, domains) on annual plans for 20-40% off.");
                break;
            case "Homemaker":
                tips.append("• Buy vegetables and grains in weekly bulk from local mandis — 15-25% cheaper.\n");
                tips.append("• Plan a monthly meal schedule to reduce food waste and impulse buying.\n");
                tips.append("• Use cashback credit cards for all grocery/utility bills to earn 1-3% back.");
                break;
            default:
                // Top spending category tip
                if (!cats.isEmpty()) {
                    String topCat = cats.get(0).category;
                    tips.append("• Your top expense is ").append(topCat)
                        .append(" — look for 1 way to reduce it by 10%.\n");
                }
                tips.append("• Set a monthly budget limit per category and review it weekly.\n");
                tips.append("• Build a 3-month emergency fund before any discretionary spending.");
        }
        return tips.toString();
    }
}
