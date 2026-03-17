package com.financeapp.utils;

import com.financeapp.database.AppDatabase;

/**
 * SmartPredictionRouter
 *
 * Decides at runtime whether to use:
 *  → AIPredictionEngine  (Claude API — internet + API key required)
 *  → OfflinePredictionEngine (statistical model — always works offline)
 *
 * HOW TO SWITCH:
 *  Set USE_AI_ENGINE = true and put your API key in AIPredictionEngine.java
 *  Set USE_AI_ENGINE = false to always use the offline statistical model
 */
public class SmartPredictionRouter {

    /**
     * Set to TRUE once you have added your Anthropic API key
     * in AIPredictionEngine.java and internet permission is granted.
     */
    public static final boolean USE_AI_ENGINE = false; // ← flip to true after adding API key

    public static AIPredictionEngine.PredictionResult getPrediction(
            AppDatabase db, int userId, String profile, String spendingJson) {

        if (USE_AI_ENGINE && spendingJson != null && !spendingJson.isEmpty()) {
            // Try AI first, fall back to offline on failure
            try {
                AIPredictionEngine engine = new AIPredictionEngine();
                AIPredictionEngine.PredictionResult result = engine.predict(spendingJson, profile);
                if (result.success) return result;
            } catch (Exception ignored) {
                // Network error, API limit, etc. → fall through to offline
            }
        }

        // Offline statistical fallback (always reliable)
        return OfflinePredictionEngine.predict(db, userId, profile);
    }
}
