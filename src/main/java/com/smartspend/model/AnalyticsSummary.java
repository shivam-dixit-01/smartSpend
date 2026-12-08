package com.smartspend.model;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * Aggregated analytics DTO returned to the Dashboard and AI Insights service.
 */
public class AnalyticsSummary {

    private String period;
    private String periodStart;
    private String periodEnd;
    private BigDecimal totalIncome;
    private BigDecimal totalExpense;
    private BigDecimal netBalance;
    private String savingsRate;
    private String topExpenseCategory;
    private BigDecimal previousMonthExpense;
    private String expenseChangeNote;
    private Map<String, BigDecimal> categoryBreakdown;
    private List<String> monthlyLabels;
    private List<BigDecimal> monthlyIncome;
    private List<BigDecimal> monthlyExpense;

    public String getPeriod() {
        return period;
    }

    public void setPeriod(String period) {
        this.period = period;
    }

    public String getPeriodStart() {
        return periodStart;
    }

    public void setPeriodStart(String periodStart) {
        this.periodStart = periodStart;
    }

    public String getPeriodEnd() {
        return periodEnd;
    }

    public void setPeriodEnd(String periodEnd) {
        this.periodEnd = periodEnd;
    }

    public BigDecimal getTotalIncome() {
        return totalIncome;
    }

    public void setTotalIncome(BigDecimal totalIncome) {
        this.totalIncome = totalIncome;
    }

    public BigDecimal getTotalExpense() {
        return totalExpense;
    }

    public void setTotalExpense(BigDecimal totalExpense) {
        this.totalExpense = totalExpense;
    }

    public BigDecimal getNetBalance() {
        return netBalance;
    }

    public void setNetBalance(BigDecimal netBalance) {
        this.netBalance = netBalance;
    }

    public String getSavingsRate() {
        return savingsRate;
    }

    public void setSavingsRate(String savingsRate) {
        this.savingsRate = savingsRate;
    }

    public String getTopExpenseCategory() {
        return topExpenseCategory;
    }

    public void setTopExpenseCategory(String topExpenseCategory) {
        this.topExpenseCategory = topExpenseCategory;
    }

    public BigDecimal getPreviousMonthExpense() {
        return previousMonthExpense;
    }

    public void setPreviousMonthExpense(BigDecimal previousMonthExpense) {
        this.previousMonthExpense = previousMonthExpense;
    }

    public String getExpenseChangeNote() {
        return expenseChangeNote;
    }

    public void setExpenseChangeNote(String expenseChangeNote) {
        this.expenseChangeNote = expenseChangeNote;
    }

    public Map<String, BigDecimal> getCategoryBreakdown() {
        return categoryBreakdown;
    }

    public void setCategoryBreakdown(Map<String, BigDecimal> categoryBreakdown) {
        this.categoryBreakdown = categoryBreakdown;
    }

    public List<String> getMonthlyLabels() {
        return monthlyLabels;
    }

    public void setMonthlyLabels(List<String> monthlyLabels) {
        this.monthlyLabels = monthlyLabels;
    }

    public List<BigDecimal> getMonthlyIncome() {
        return monthlyIncome;
    }

    public void setMonthlyIncome(List<BigDecimal> monthlyIncome) {
        this.monthlyIncome = monthlyIncome;
    }

    public List<BigDecimal> getMonthlyExpense() {
        return monthlyExpense;
    }

    public void setMonthlyExpense(List<BigDecimal> monthlyExpense) {
        this.monthlyExpense = monthlyExpense;
    }
}
