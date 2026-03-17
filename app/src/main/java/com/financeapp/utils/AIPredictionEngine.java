package com.financeapp.utils;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

/**
 * AIPredictionEngine — calls the Anthropic Claude API to predict next month's
 * expenses based on 3-month spending history.
 *
 * HOW IT WORKS:
 *  1. Receives spending JSON (built by AIPredictionActivity)
 *  2. Constructs a structured prompt with economic context
 *  3. Calls claude-sonnet-4-5-20250929 via /v1/messages
 *  4. Parses the XML-tagged response into PredictionResult
 *
 * SETUP:
 *  Replace API_KEY below with your actual Anthropic API key from:
 *  https://console.anthropic.com/settings/keys
 */
public class AIPredictionEngine {

    // ── CONFIG — replace with your actual key ─────────────────────────────────
    private static final String API_KEY = "YOUR_ANTHROPIC_API_KEY_HERE";
    private static final String API_URL = "https://api.anthropic.com/v1/messages";
    private static final String MODEL   = "claude-sonnet-4-5-20250929";

    // ── Result container ───────────────────────────────────────────────────────
    public static class PredictionResult {
        public boolean success        = false;
        public double  predictedExpense = 0;
        public String  confidence     = "Medium";
        public String  dataSummary    = "";
        public String  insights       = "";
        public String  savingTips     = "";
        public String  categoryBreakdown = "";
        public String  errorMessage   = "";
    }

    // ── Main prediction method ─────────────────────────────────────────────────
    public PredictionResult predict(String spendingJson, String userProfile) {
        PredictionResult result = new PredictionResult();
        try {
            String prompt = buildPrompt(spendingJson, userProfile);
            String rawResponse = callClaudeAPI(prompt);
            parseResponse(rawResponse, result);
            result.success = true;
        } catch (Exception e) {
            result.success      = false;
            result.errorMessage = e.getMessage();
        }
        return result;
    }

    // ── Prompt construction ────────────────────────────────────────────────────
    private String buildPrompt(String spendingJson, String profile) {
        return "You are a personal finance AI assistant embedded in a mobile app. " +
               "A user with profile type \"" + profile + "\" has provided their last few months " +
               "of expense data (in Indian Rupees). Based on this data AND current general " +
               "economic trends in India (inflation in food, fuel, housing), predict their " +
               "total expense for NEXT MONTH.\n\n" +

               "SPENDING HISTORY (JSON):\n" + spendingJson + "\n\n" +

               "INSTRUCTIONS:\n" +
               "1. Analyze spending patterns and category trends.\n" +
               "2. Factor in typical Indian economic conditions: food inflation ~6-8%, " +
               "   fuel prices, seasonal spending patterns.\n" +
               "3. Consider the user's profile (" + profile + ") for relevant category weights.\n" +
               "4. Provide a specific numeric prediction (not a range).\n\n" +

               "Respond ONLY in this exact XML format — no extra text before or after:\n\n" +
               "<prediction>\n" +
               "  <predicted_amount>NUMERIC_VALUE_ONLY_NO_SYMBOL</predicted_amount>\n" +
               "  <confidence>High / Medium / Low</confidence>\n" +
               "  <data_summary>1-2 sentence summary of past spending trend</data_summary>\n" +
               "  <insights>2-3 key insights about the user's spending pattern and what may increase next month (use bullet points with •)</insights>\n" +
               "  <category_breakdown>Predicted category-wise expenses (use format: Category: ₹Amount per line)</category_breakdown>\n" +
               "  <saving_tips>3 specific, actionable saving tips tailored to this user's profile and spending pattern (use bullet points with •)</saving_tips>\n" +
               "</prediction>";
    }

    // ── HTTP call to Anthropic API ─────────────────────────────────────────────
    private String callClaudeAPI(String prompt) throws Exception {
        URL url = new URL(API_URL);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();

        conn.setRequestMethod("POST");
        conn.setRequestProperty("Content-Type", "application/json");
        conn.setRequestProperty("x-api-key", API_KEY);
        conn.setRequestProperty("anthropic-version", "2023-06-01");
        conn.setDoOutput(true);
        conn.setConnectTimeout(30_000);
        conn.setReadTimeout(60_000);

        // Build request body
        JSONObject body = new JSONObject();
        body.put("model", MODEL);
        body.put("max_tokens", 1024);

        JSONArray messages = new JSONArray();
        JSONObject userMsg = new JSONObject();
        userMsg.put("role", "user");
        userMsg.put("content", prompt);
        messages.put(userMsg);
        body.put("messages", messages);

        // Send
        try (OutputStream os = conn.getOutputStream()) {
            os.write(body.toString().getBytes(StandardCharsets.UTF_8));
        }

        // Read response
        int responseCode = conn.getResponseCode();
        StringBuilder response = new StringBuilder();
        try (BufferedReader br = new BufferedReader(new InputStreamReader(
                responseCode == 200
                        ? conn.getInputStream()
                        : conn.getErrorStream(),
                StandardCharsets.UTF_8))) {
            String line;
            while ((line = br.readLine()) != null) response.append(line);
        }

        if (responseCode != 200) {
            throw new Exception("API error " + responseCode + ": " + response);
        }

        // Extract text from response JSON
        JSONObject responseJson = new JSONObject(response.toString());
        JSONArray content = responseJson.getJSONArray("content");
        if (content.length() == 0) throw new Exception("Empty response from AI");

        return content.getJSONObject(0).getString("text").trim();
    }

    // ── Parse Claude's XML response ────────────────────────────────────────────
    private void parseResponse(String xml, PredictionResult result) throws Exception {
        result.predictedExpense  = extractDouble(xml, "predicted_amount");
        result.confidence        = extractTag(xml, "confidence");
        result.dataSummary       = extractTag(xml, "data_summary");
        result.insights          = extractTag(xml, "insights");
        result.categoryBreakdown = extractTag(xml, "category_breakdown");
        result.savingTips        = extractTag(xml, "saving_tips");
    }

    // ── XML tag helpers ────────────────────────────────────────────────────────
    private String extractTag(String xml, String tag) {
        String open  = "<" + tag + ">";
        String close = "</" + tag + ">";
        int start = xml.indexOf(open);
        int end   = xml.indexOf(close);
        if (start == -1 || end == -1) return "";
        return xml.substring(start + open.length(), end).trim();
    }

    private double extractDouble(String xml, String tag) {
        String raw = extractTag(xml, tag)
                .replaceAll("[^0-9.]", ""); // strip ₹, commas, etc.
        try {
            return Double.parseDouble(raw);
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}
