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
import java.sql.Date;
import java.sql.SQLException;
import java.util.Collections;
import java.util.List;

/**
 * Handles viewing recent expense entries and adding new EXPENSE records.
 */
@WebServlet("/expenses")
public class ExpenseServlet extends HttpServlet {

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
        loadExpenseList(req, userId);
        req.getRequestDispatcher("/expenses.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");

        Integer userId = TransactionValidation.getAuthenticatedUserId(req);
        if (userId == null) {
            resp.sendRedirect(req.getContextPath() + "/login.jsp");
            return;
        }

        if (!CsrfUtil.isValid(req.getSession(false), req.getParameter("csrfToken"))) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN, "Invalid request token.");
            return;
        }

        String rawAmount = req.getParameter("amount");
        String rawCategory = req.getParameter("category");
        String rawDate = req.getParameter("transactionDate");
        String rawDescription = req.getParameter("description");

        BigDecimal amount = TransactionValidation.parsePositiveAmount(rawAmount);
        String category = TransactionValidation.normalizeCategory(rawCategory, "EXPENSE");
        Date txDate = TransactionValidation.parseSqlDate(rawDate);
        String description = TransactionValidation.normalizeDescription(rawDescription);

        if (amount == null || category == null || txDate == null) {
            req.setAttribute("errorMessage", "Please enter a valid positive amount, category, and date.");
            req.setAttribute("formAmount", rawAmount);
            req.setAttribute("formCategory", rawCategory);
            req.setAttribute("formDate", rawDate);
            req.setAttribute("formDescription", rawDescription);
            loadExpenseList(req, userId);
            req.getRequestDispatcher("/expenses.jsp").forward(req, resp);
            return;
        }

        Transaction tx = new Transaction();
        tx.setUserId(userId);
        tx.setType("EXPENSE");
        tx.setAmount(amount);
        tx.setCategory(category);
        tx.setTransactionDate(txDate);
        tx.setDescription(description);

        try {
            transactionDAO.addTransaction(tx);
            resp.sendRedirect(req.getContextPath() + "/expenses?added=1");
        } catch (SQLException e) {
            log("Add expense error: SQLState=" + e.getSQLState());
            req.setAttribute("errorMessage", "Unable to save expense right now. Please try again.");
            loadExpenseList(req, userId);
            req.getRequestDispatcher("/expenses.jsp").forward(req, resp);
        }
    }

    private void loadExpenseList(HttpServletRequest req, int userId) {
        try {
            List<Transaction> list = transactionDAO.listByUserAndType(userId, "EXPENSE", 20);
            req.setAttribute("expenseList", list);
        } catch (SQLException e) {
            log("Load expense list error: SQLState=" + e.getSQLState());
            req.setAttribute("expenseList", Collections.emptyList());
            req.setAttribute("errorMessage", "Could not load saved expense records.");
        }
    }
}
