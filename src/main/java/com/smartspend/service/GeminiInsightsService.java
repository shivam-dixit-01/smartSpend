package com.smartspend.service;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonSyntaxException;
import com.smartspend.model.AnalyticsSummary;

import java.io.IOException;
import java.math.BigDecimal;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Map;

/**
 * Generates concise educational spending insights using the official Gemini API.
 * Reads GEMINI_API_KEY exclusively from server environment variables.
 */
public class GeminiInsightsService {

    private static final String DEFAULT_MODEL = "gemini-2.5-flash";
    private static final String API_BASE = "https://generativelanguage.googleapis.com/v1beta/models/";
    private static final Duration TIMEOUT = Duration.ofSeconds(12);

    private static final HttpClient HTTP_CLIENT = HttpClient.newBuilder()
        .connectTimeout(Duration.ofSeconds(8))
        .build();

    public static class InsightsResult {
        private final boolean configured;
        private final boolean success;
        private final String insightsText;
        private final String statusMessage;
        private final String disclaimer =
            "Informational summary only. Not professional financial, tax, or investment advice.";

        public InsightsResult(boolean configured, boolean success, String insightsText, String statusMessage) {
            this.configured = configured;
            this.success = success;
            this.insightsText = insightsText;
            this.statusMessage = statusMessage;
        }

        public boolean isConfigured() {
            return configured;
        }

        public boolean isSuccess() {
            return success;
        }

        public String getInsightsText() {
            return insightsText;
        }

        public String getStatusMessage() {
            return statusMessage;
        }

        public String getDisclaimer() {
            return disclaimer;
        }
    }

    public InsightsResult generateInsights(AnalyticsSummary summary) {
        String apiKey = System.getenv("GEMINI_API_KEY");
        if (apiKey == null || apiKey.trim().isEmpty()) {
            return new InsightsResult(
                false,
                false,
                "",
                "AI Insights unavailable: GEMINI_API_KEY environment variable is not set on the server. All analytics and CRUD features remain active."
            );
        }

        if (summary.getTotalIncome().compareTo(BigDecimal.ZERO) == 0
                && summary.getTotalExpense().compareTo(BigDecimal.ZERO) == 0) {
            return new InsightsResult(
                true,
                true,
                "Insufficient data for this period: no income or expense records found. Add a few transactions and click Generate Insights again.",
                "No transactions in selected period."
            );
        }

        String model = System.getenv("GEMINI_MODEL");
        if (model == null || model.trim().isEmpty()) {
            model = DEFAULT_MODEL;
        } else {
            model = model.trim().replaceAll("[^A-Za-z0-9._-]", "");
        }

        String prompt = buildPrivacySafePrompt(summary);
        JsonObject payload = buildRequestPayload(prompt);

        HttpRequest request = HttpRequest.newBuilder()
            .uri(URI.create(API_BASE + model + ":generateContent"))
            .timeout(TIMEOUT)
            .header("Content-Type", "application/json")
            .header("x-goog-api-key", apiKey.trim())
            .POST(HttpRequest.BodyPublishers.ofString(payload.toString()))
            .build();

        try {
            HttpResponse<String> response = HTTP_CLIENT.send(request, HttpResponse.BodyHandlers.ofString());
            int status = response.statusCode();

            if (status == 429) {
                return new InsightsResult(true, false, "", "AI service rate limit reached. Please wait a moment and try again.");
            }
            if (status == 401 || status == 403) {
                return new InsightsResult(true, false, "", "AI service rejected the server API key configuration.");
            }
            if (status < 200 || status >= 300) {
                return new InsightsResult(true, false, "", "AI service is temporarily unavailable (HTTP " + status + ").");
            }

            String text = extractTextFromResponse(response.body());
            if (text == null || text.trim().isEmpty()) {
                return new InsightsResult(true, false, "", "AI service returned an empty or unreadable response.");
            }

            return new InsightsResult(true, true, text.trim(), "Insights generated from your saved summary.");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return new InsightsResult(true, false, "", "AI request was interrupted. Please try again.");
        } catch (IOException e) {
            return new InsightsResult(true, false, "", "Could not reach Gemini AI service right now. Please try again later.");
        }
    }

    private String buildPrivacySafePrompt(AnalyticsSummary s) {
        StringBuilder sb = new StringBuilder();
        sb.append("You are a helpful personal finance assistant for a student budget app. ")
          .append("Analyze ONLY the aggregated INR (₹) numbers below. ")
          .append("Provide:\n")
          .append("1. A 2-sentence plain-language summary of the spending pattern.\n")
          .append("2. Exactly 3 short, practical bullet observations based strictly on the supplied totals.\n")
          .append("Rules:\n")
          .append("- Do NOT invent numbers or assume missing data.\n")
          .append("- State if data is limited.\n")
          .append("- Do NOT give investment, stock, loan, tax, or guaranteed-return advice.\n")
          .append("- Keep total response under 130 words in plain text.\n\n");

        sb.append("Period: ").append(s.getPeriodStart()).append(" to ").append(s.getPeriodEnd()).append("\n");
        sb.append("Total Income: ₹").append(s.getTotalIncome().toPlainString()).append("\n");
        sb.append("Total Expenses: ₹").append(s.getTotalExpense().toPlainString()).append("\n");
        sb.append("Net Balance: ₹").append(s.getNetBalance().toPlainString()).append("\n");
        sb.append("Savings Rate: ").append(s.getSavingsRate()).append("%\n");

        if (s.getExpenseChangeNote() != null && !s.getExpenseChangeNote().isEmpty()) {
            sb.append("Month Comparison: ").append(s.getExpenseChangeNote()).append("\n");
        }

        sb.append("Expense Categories:\n");
        if (s.getCategoryBreakdown() == null || s.getCategoryBreakdown().isEmpty()) {
            sb.append("- None\n");
        } else {
            for (Map.Entry<String, BigDecimal> entry : s.getCategoryBreakdown().entrySet()) {
                sb.append("- ").append(entry.getKey()).append(": ₹").append(entry.getValue().toPlainString()).append("\n");
            }
        }

        sb.append("Monthly Trend (Label | Income | Expense):\n");
        for (int i = 0; i < s.getMonthlyLabels().size(); i++) {
            sb.append("- ").append(s.getMonthlyLabels().get(i))
              .append(" | ₹").append(s.getMonthlyIncome().get(i).toPlainString())
              .append(" | ₹").append(s.getMonthlyExpense().get(i).toPlainString())
              .append("\n");
        }

        return sb.toString();
    }

    private JsonObject buildRequestPayload(String prompt) {
        JsonObject part = new JsonObject();
        part.addProperty("text", prompt);

        JsonArray parts = new JsonArray();
        parts.add(part);

        JsonObject content = new JsonObject();
        content.add("parts", parts);

        JsonArray contents = new JsonArray();
        contents.add(content);

        JsonObject genConfig = new JsonObject();
        genConfig.addProperty("temperature", 0.3);
        genConfig.addProperty("maxOutputTokens", 300);

        JsonObject body = new JsonObject();
        body.add("contents", contents);
        body.add("generationConfig", genConfig);
        return body;
    }

    private String extractTextFromResponse(String jsonBody) {
        try {
            JsonObject root = JsonParser.parseString(jsonBody).getAsJsonObject();
            JsonArray candidates = root.getAsJsonArray("candidates");
            if (candidates == null || candidates.isEmpty()) {
                return null;
            }
            JsonObject first = candidates.get(0).getAsJsonObject();
            JsonObject content = first.getAsJsonObject("content");
            if (content == null) {
                return null;
            }
            JsonArray parts = content.getAsJsonArray("parts");
            if (parts == null || parts.isEmpty()) {
                return null;
            }
            StringBuilder out = new StringBuilder();
            for (int i = 0; i < parts.size(); i++) {
                JsonObject p = parts.get(i).getAsJsonObject();
                if (p.has("text")) {
                    out.append(p.get("text").getAsString());
                }
            }
            return out.toString();
        } catch (JsonSyntaxException | IllegalStateException | ClassCastException e) {
            return null;
        }
    }
}
