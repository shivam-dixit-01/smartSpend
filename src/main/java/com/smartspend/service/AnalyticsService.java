package com.smartspend.service;

import com.smartspend.dao.TransactionDAO;
import com.smartspend.model.AnalyticsSummary;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Date;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Computes user-scoped financial analytics from MySQL aggregations using BigDecimal.
 */
public class AnalyticsService {

    private static final DateTimeFormatter YM_KEY = DateTimeFormatter.ofPattern("yyyy-MM");
    private static final DateTimeFormatter YM_LABEL = DateTimeFormatter.ofPattern("MMM yyyy", Locale.ENGLISH);

    private final TransactionDAO transactionDAO = new TransactionDAO();

    public AnalyticsSummary getSummary(int userId, String periodParam, LocalDate customStart, LocalDate customEnd)
            throws SQLException {

        LocalDate today = LocalDate.now();
        String period = normalizePeriod(periodParam);

        LocalDate startDate;
        LocalDate endDate;

        switch (period) {
            case "this_month":
                startDate = today.withDayOfMonth(1);
                endDate = today.withDayOfMonth(today.lengthOfMonth());
                break;
            case "last_month":
                LocalDate prevMonth = today.minusMonths(1);
                startDate = prevMonth.withDayOfMonth(1);
                endDate = prevMonth.withDayOfMonth(prevMonth.lengthOfMonth());
                break;
            case "all_time":
                startDate = LocalDate.of(2000, 1, 1);
                endDate = today.plusYears(1);
                break;
            case "custom":
                startDate = customStart;
                endDate = customEnd;
                break;
            case "last_6_months":
            default:
                period = "last_6_months";
                startDate = today.minusMonths(5).withDayOfMonth(1);
                endDate = today.withDayOfMonth(today.lengthOfMonth());
                break;
        }

        Date sqlStart = Date.valueOf(startDate);
        Date sqlEnd = Date.valueOf(endDate);

        BigDecimal totalIncome = transactionDAO.getTotalByUserTypeAndRange(userId, "INCOME", sqlStart, sqlEnd);
        BigDecimal totalExpense = transactionDAO.getTotalByUserTypeAndRange(userId, "EXPENSE", sqlStart, sqlEnd);
        BigDecimal netBalance = totalIncome.subtract(totalExpense);

        String savingsRate = "0.0";
        if (totalIncome.compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal pct = netBalance.multiply(new BigDecimal("100"))
                .divide(totalIncome, 1, RoundingMode.HALF_UP);
            savingsRate = pct.toPlainString();
        }

        Map<String, BigDecimal> categoryBreakdown =
            transactionDAO.getCategoryTotalsByUserAndRange(userId, "EXPENSE", sqlStart, sqlEnd);

        String topCategory = categoryBreakdown.isEmpty()
            ? "None"
            : categoryBreakdown.keySet().iterator().next();

        // Monthly trend: always show a chronological 6-month window (or custom range months capped at 12)
        YearMonth trendEndYm = "custom".equals(period) ? YearMonth.from(endDate) : YearMonth.from(today);
        YearMonth trendStartYm = "custom".equals(period)
            ? YearMonth.from(startDate)
            : trendEndYm.minusMonths(5);

        if (trendStartYm.isBefore(trendEndYm.minusMonths(11))) {
            trendStartYm = trendEndYm.minusMonths(11);
        }

        Date trendSqlStart = Date.valueOf(trendStartYm.atDay(1));
        Date trendSqlEnd = Date.valueOf(trendEndYm.atEndOfMonth());
        Map<String, Map<String, BigDecimal>> rawTrend =
            transactionDAO.getMonthlyTrendByUser(userId, trendSqlStart, trendSqlEnd);

        List<String> monthlyLabels = new ArrayList<>();
        List<BigDecimal> monthlyIncome = new ArrayList<>();
        List<BigDecimal> monthlyExpense = new ArrayList<>();

        YearMonth cursor = trendStartYm;
        while (!cursor.isAfter(trendEndYm)) {
            String key = cursor.format(YM_KEY);
            Map<String, BigDecimal> monthMap = rawTrend.getOrDefault(key, Collections.emptyMap());
            monthlyLabels.add(cursor.format(YM_LABEL));
            monthlyIncome.add(monthMap.getOrDefault("INCOME", BigDecimal.ZERO));
            monthlyExpense.add(monthMap.getOrDefault("EXPENSE", BigDecimal.ZERO));
            cursor = cursor.plusMonths(1);
        }

        // Previous month comparison for monthly context
        YearMonth prevYm = YearMonth.from(today).minusMonths(1);
        BigDecimal prevMonthExp = transactionDAO.getTotalByUserTypeAndRange(
            userId, "EXPENSE", Date.valueOf(prevYm.atDay(1)), Date.valueOf(prevYm.atEndOfMonth())
        );

        String changeNote = buildComparisonNote(period, totalExpense, prevMonthExp);

        AnalyticsSummary summary = new AnalyticsSummary();
        summary.setPeriod(period);
        summary.setPeriodStart(startDate.toString());
        summary.setPeriodEnd(endDate.toString());
        summary.setTotalIncome(totalIncome);
        summary.setTotalExpense(totalExpense);
        summary.setNetBalance(netBalance);
        summary.setSavingsRate(savingsRate);
        summary.setTopExpenseCategory(topCategory);
        summary.setPreviousMonthExpense(prevMonthExp);
        summary.setExpenseChangeNote(changeNote);
        summary.setCategoryBreakdown(categoryBreakdown);
        summary.setMonthlyLabels(monthlyLabels);
        summary.setMonthlyIncome(monthlyIncome);
        summary.setMonthlyExpense(monthlyExpense);
        return summary;
    }

    private String normalizePeriod(String raw) {
        if (raw == null) return "last_6_months";
        switch (raw.trim().toLowerCase(Locale.ROOT)) {
            case "this_month":
            case "last_month":
            case "last_6_months":
            case "all_time":
            case "custom":
                return raw.trim().toLowerCase(Locale.ROOT);
            default:
                return "last_6_months";
        }
    }

    private String buildComparisonNote(String period, BigDecimal currentExp, BigDecimal prevMonthExp) {
        if (!"this_month".equals(period)) {
            return "";
        }
        if (prevMonthExp.compareTo(BigDecimal.ZERO) == 0) {
            return currentExp.compareTo(BigDecimal.ZERO) > 0
                ? "No expenses recorded in the previous month for comparison."
                : "No expenses recorded this month or last month.";
        }
        BigDecimal diff = currentExp.subtract(prevMonthExp);
        BigDecimal pct = diff.abs().multiply(new BigDecimal("100"))
            .divide(prevMonthExp, 1, RoundingMode.HALF_UP);
        if (diff.compareTo(BigDecimal.ZERO) > 0) {
            return "Spending is " + pct.toPlainString() + "% higher than last month.";
        }
        if (diff.compareTo(BigDecimal.ZERO) < 0) {
            return "Spending is " + pct.toPlainString() + "% lower than last month.";
        }
        return "Spending matches last month's total.";
    }
}
