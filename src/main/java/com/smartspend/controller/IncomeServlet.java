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
 * Handles viewing recent income entries and adding new INCOME records.
 */
@WebServlet("/income")
public class IncomeServlet extends HttpServlet {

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
        loadIncomeList(req, userId);
        req.getRequestDispatcher("/income.jsp").forward(req, resp);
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
        String rawSource = req.getParameter("source");
        String rawDate = req.getParameter("transactionDate");
        String rawDescription = req.getParameter("description");

        BigDecimal amount = TransactionValidation.parsePositiveAmount(rawAmount);
        String source = TransactionValidation.normalizeCategory(rawSource, "INCOME");
        Date txDate = TransactionValidation.parseSqlDate(rawDate);
        String description = TransactionValidation.normalizeDescription(rawDescription);

        if (amount == null || source == null || txDate == null) {
            req.setAttribute("errorMessage", "Please enter a valid positive amount, source (2-60 chars), and date.");
            req.setAttribute("formAmount", rawAmount);
            req.setAttribute("formSource", rawSource);
            req.setAttribute("formDate", rawDate);
            req.setAttribute("formDescription", rawDescription);
            loadIncomeList(req, userId);
            req.getRequestDispatcher("/income.jsp").forward(req, resp);
            return;
        }

        Transaction tx = new Transaction();
        tx.setUserId(userId);
        tx.setType("INCOME");
        tx.setAmount(amount);
        tx.setCategory(source);
        tx.setTransactionDate(txDate);
        tx.setDescription(description);

        try {
            transactionDAO.addTransaction(tx);
            resp.sendRedirect(req.getContextPath() + "/income?added=1");
        } catch (SQLException e) {
            log("Add income error: SQLState=" + e.getSQLState());
            req.setAttribute("errorMessage", "Unable to save income right now. Please try again.");
            loadIncomeList(req, userId);
            req.getRequestDispatcher("/income.jsp").forward(req, resp);
        }
    }

    private void loadIncomeList(HttpServletRequest req, int userId) {
        try {
            List<Transaction> list = transactionDAO.listByUserAndType(userId, "INCOME", 20);
            req.setAttribute("incomeList", list);
        } catch (SQLException e) {
            log("Load income list error: SQLState=" + e.getSQLState());
            req.setAttribute("incomeList", Collections.emptyList());
            req.setAttribute("errorMessage", "Could not load saved income records.");
        }
    }
}
