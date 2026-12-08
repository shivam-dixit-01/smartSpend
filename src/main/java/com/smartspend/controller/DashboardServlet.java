package com.smartspend.controller;

import com.smartspend.dao.TransactionDAO;
import com.smartspend.model.Transaction;
import com.smartspend.util.CsrfUtil;
import com.smartspend.util.TransactionValidation;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.SQLException;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * Loads user-specific financial totals, recent transactions, and dashboard chart series from MySQL.
 */
@WebServlet("/dashboard")
public class DashboardServlet extends HttpServlet {

    private final TransactionDAO transactionDAO = new TransactionDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        Integer userId = TransactionValidation.getAuthenticatedUserId(req);
        if (userId == null) {
            resp.sendRedirect(req.getContextPath() + "/login.jsp");
            return;
        }

        CsrfUtil.getOrCreateToken(req.getSession(false));

        try {
            BigDecimal totalIncome = transactionDAO.getTotalByUserAndType(userId, "INCOME");
            BigDecimal totalExpenses = transactionDAO.getTotalByUserAndType(userId, "EXPENSE");
            BigDecimal balance = totalIncome.subtract(totalExpenses);

            String savingsRate = "0.0";
            if (totalIncome.compareTo(BigDecimal.ZERO) > 0) {
                BigDecimal pct = balance.multiply(new BigDecimal("100"))
                    .divide(totalIncome, 1, RoundingMode.HALF_UP);
                savingsRate = pct.toPlainString();
            }

            List<Transaction> recentTransactions = transactionDAO.listRecentByUser(userId, 5);
            Map<String, BigDecimal> monthlyExpenses = transactionDAO.getMonthlyExpensesByUser(userId);
            Map<String, BigDecimal> categoryExpenses = transactionDAO.getCategoryTotalsByUser(userId, "EXPENSE");

            req.setAttribute("totalIncome", totalIncome);
            req.setAttribute("totalExpenses", totalExpenses);
            req.setAttribute("totalBalance", balance);
            req.setAttribute("savingsRate", savingsRate);
            req.setAttribute("recentTransactions", recentTransactions);
            req.setAttribute("monthlyExpensesMap", monthlyExpenses);
            req.setAttribute("categoryExpensesMap", categoryExpenses);
            req.setAttribute("dashboardLoaded", Boolean.TRUE);
        } catch (SQLException e) {
            log("Dashboard load error: SQLState=" + e.getSQLState());
            req.setAttribute("totalIncome", BigDecimal.ZERO);
            req.setAttribute("totalExpenses", BigDecimal.ZERO);
            req.setAttribute("totalBalance", BigDecimal.ZERO);
            req.setAttribute("savingsRate", "0.0");
            req.setAttribute("recentTransactions", Collections.emptyList());
            req.setAttribute("monthlyExpensesMap", Collections.emptyMap());
            req.setAttribute("categoryExpensesMap", Collections.emptyMap());
            req.setAttribute("errorMessage", "Could not load dashboard data right now.");
            req.setAttribute("dashboardLoaded", Boolean.TRUE);
        }

        req.getRequestDispatcher("/index.jsp").forward(req, resp);
    }
}
