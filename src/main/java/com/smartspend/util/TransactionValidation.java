package com.smartspend.util;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

import java.math.BigDecimal;
import java.sql.Date;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

/**
 * Shared server-side validation helpers for transaction forms and session checks.
 */
public final class TransactionValidation {

    public static final BigDecimal MAX_AMOUNT = new BigDecimal("999999999.99");
    public static final List<String> EXPENSE_CATEGORIES = List.of(
        "Food", "Shopping", "Bills", "Travel", "Entertainment",
        "Transport", "Education", "Health", "Rent", "Other"
    );
    public static final List<String> INCOME_CATEGORIES = List.of(
        "Salary", "Freelance", "Business", "Investment", "Gift", "Bonus", "Other"
    );

    private TransactionValidation() {
    }

    public static Integer getAuthenticatedUserId(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        if (session == null) {
            return null;
        }
        Object attr = session.getAttribute("userId");
        return (attr instanceof Integer) ? (Integer) attr : null;
    }

    public static BigDecimal parsePositiveAmount(String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            return null;
        }
        try {
            BigDecimal amount = new BigDecimal(raw.trim());
            if (amount.compareTo(BigDecimal.ZERO) <= 0 || amount.compareTo(MAX_AMOUNT) > 0) {
                return null;
            }
            return amount;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    public static Date parseSqlDate(String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            return null;
        }
        try {
            LocalDate localDate = LocalDate.parse(raw.trim());
            return Date.valueOf(localDate);
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    public static String normalizeCategory(String raw, String type) {
        if (raw == null) {
            return null;
        }
        String trimmed = raw.trim();
        if (trimmed.length() < 2 || trimmed.length() > 60) {
            return null;
        }
        if ("EXPENSE".equals(type) && !EXPENSE_CATEGORIES.contains(trimmed)) {
            return null;
        }
        return trimmed;
    }

    public static String normalizeDescription(String raw) {
        if (raw == null) {
            return null;
        }
        String trimmed = raw.trim();
        if (trimmed.isEmpty()) {
            return null;
        }
        return trimmed.length() > 255 ? trimmed.substring(0, 255) : trimmed;
    }

    public static Integer parsePositiveId(String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            return null;
        }
        try {
            int id = Integer.parseInt(raw.trim());
            return id > 0 ? id : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
