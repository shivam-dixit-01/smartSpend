package com.smartspend.controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.smartspend.model.AnalyticsSummary;
import com.smartspend.service.AnalyticsService;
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
 * Authenticated JSON endpoint returning user-scoped analytics and Chart.js data.
 */
@WebServlet("/api/analytics")
public class AnalyticsServlet extends HttpServlet {

    private final AnalyticsService analyticsService = new AnalyticsService();
    private final Gson gson = new Gson();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");

        Integer userId = TransactionValidation.getAuthenticatedUserId(req);
        if (userId == null) {
            writeError(resp, HttpServletResponse.SC_UNAUTHORIZED, "Authentication required.");
            return;
        }

        String period = req.getParameter("period");
        LocalDate customStart = null;
        LocalDate customEnd = null;

        if ("custom".equalsIgnoreCase(period)) {
            String rawFrom = req.getParameter("fromDate");
            String rawTo = req.getParameter("toDate");
            if (rawFrom == null || rawTo == null || rawFrom.trim().isEmpty() || rawTo.trim().isEmpty()) {
                writeError(resp, HttpServletResponse.SC_BAD_REQUEST, "Please select both Start Date and End Date.");
                return;
            }
            try {
                customStart = LocalDate.parse(rawFrom.trim());
                customEnd = LocalDate.parse(rawTo.trim());
            } catch (DateTimeParseException e) {
                writeError(resp, HttpServletResponse.SC_BAD_REQUEST, "Invalid date format. Use YYYY-MM-DD.");
                return;
            }
            if (customStart.isAfter(customEnd)) {
                writeError(resp, HttpServletResponse.SC_BAD_REQUEST, "Start Date cannot be after End Date.");
                return;
            }
        }

        try {
            AnalyticsSummary summary = analyticsService.getSummary(userId, period, customStart, customEnd);
            resp.setStatus(HttpServletResponse.SC_OK);
            resp.getWriter().write(gson.toJson(summary));
        } catch (SQLException e) {
            log("Analytics error: SQLState=" + e.getSQLState());
            writeError(resp, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Unable to calculate analytics right now.");
        }
    }

    private void writeError(HttpServletResponse resp, int status, String message) throws IOException {
        resp.setStatus(status);
        JsonObject err = new JsonObject();
        err.addProperty("error", message);
        resp.getWriter().write(err.toString());
    }
}
