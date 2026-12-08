package com.smartspend.controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.smartspend.model.AnalyticsSummary;
import com.smartspend.service.AnalyticsService;
import com.smartspend.service.GeminiInsightsService;
import com.smartspend.util.CsrfUtil;
import com.smartspend.util.TransactionValidation;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

/**
 * Authenticated POST endpoint generating AI insights via Gemini API on the server.
 */
@WebServlet("/api/insights")
public class InsightsServlet extends HttpServlet {

    private final AnalyticsService analyticsService = new AnalyticsService();
    private final GeminiInsightsService geminiService = new GeminiInsightsService();
    private final Gson gson = new Gson();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");

        Integer userId = TransactionValidation.getAuthenticatedUserId(req);
        if (userId == null) {
            writeError(resp, HttpServletResponse.SC_UNAUTHORIZED, "Authentication required.");
            return;
        }

        if (!CsrfUtil.isValid(req.getSession(false), req.getParameter("csrfToken"))) {
            writeError(resp, HttpServletResponse.SC_FORBIDDEN, "Invalid security token. Please refresh the page.");
            return;
        }

        String period = req.getParameter("period");
        LocalDate customStart = null;
        LocalDate customEnd = null;

        if ("custom".equalsIgnoreCase(period)) {
            String rawFrom = req.getParameter("fromDate");
            String rawTo = req.getParameter("toDate");
            try {
                if (rawFrom == null || rawTo == null) {
                    writeError(resp, HttpServletResponse.SC_BAD_REQUEST, "Start Date and End Date are required.");
                    return;
                }
                customStart = LocalDate.parse(rawFrom.trim());
                customEnd = LocalDate.parse(rawTo.trim());
                if (customStart.isAfter(customEnd)) {
                    writeError(resp, HttpServletResponse.SC_BAD_REQUEST, "Start Date cannot be after End Date.");
                    return;
                }
            } catch (DateTimeParseException e) {
                writeError(resp, HttpServletResponse.SC_BAD_REQUEST, "Invalid date format.");
                return;
            }
        }

        try {
            AnalyticsSummary summary = analyticsService.getSummary(userId, period, customStart, customEnd);
            GeminiInsightsService.InsightsResult result = geminiService.generateInsights(summary);
            resp.setStatus(HttpServletResponse.SC_OK);
            resp.getWriter().write(gson.toJson(result));
        } catch (SQLException e) {
            log("Insights analytics load error: SQLState=" + e.getSQLState());
            writeError(resp, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Unable to load financial summary for insights.");
        }
    }

    private void writeError(HttpServletResponse resp, int status, String message) throws IOException {
        resp.setStatus(status);
        JsonObject err = new JsonObject();
        err.addProperty("error", message);
        resp.getWriter().write(err.toString());
    }
}
