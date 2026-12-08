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

/**
 * Loads and updates a single transaction strictly owned by the logged-in user.
 */
@WebServlet("/transactions/edit")
public class EditTransactionServlet extends HttpServlet {

    private final TransactionDAO transactionDAO = new TransactionDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        Integer userId = TransactionValidation.getAuthenticatedUserId(req);
        if (userId == null) {
            resp.sendRedirect(req.getContextPath() + "/login.jsp");
            return;
        }

        Integer txId = TransactionValidation.parsePositiveId(req.getParameter("id"));
        if (txId == null) {
            resp.sendRedirect(req.getContextPath() + "/transactions?error=notfound");
            return;
        }

        try {
            Transaction tx = transactionDAO.findByIdAndUser(txId, userId);
            if (tx == null) {
                resp.sendRedirect(req.getContextPath() + "/transactions?error=notfound");
                return;
            }

            CsrfUtil.getOrCreateToken(req.getSession(false));
            req.setAttribute("transaction", tx);
            req.setAttribute("expenseCategories", TransactionValidation.EXPENSE_CATEGORIES);
            req.getRequestDispatcher("/edit-transaction.jsp").forward(req, resp);
        } catch (SQLException e) {
            log("Load transaction for edit error: SQLState=" + e.getSQLState());
            resp.sendRedirect(req.getContextPath() + "/transactions?error=failed");
        }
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

        Integer txId = TransactionValidation.parsePositiveId(req.getParameter("id"));
        if (txId == null) {
            resp.sendRedirect(req.getContextPath() + "/transactions?error=notfound");
            return;
        }

        String rawType = req.getParameter("type");
        String type = ("INCOME".equals(rawType) || "EXPENSE".equals(rawType)) ? rawType : null;
        BigDecimal amount = TransactionValidation.parsePositiveAmount(req.getParameter("amount"));
        String category = type != null ? TransactionValidation.normalizeCategory(req.getParameter("category"), type) : null;
        Date txDate = TransactionValidation.parseSqlDate(req.getParameter("transactionDate"));
        String description = TransactionValidation.normalizeDescription(req.getParameter("description"));

        if (type == null || amount == null || category == null || txDate == null) {
            try {
                Transaction existing = transactionDAO.findByIdAndUser(txId, userId);
                if (existing == null) {
                    resp.sendRedirect(req.getContextPath() + "/transactions?error=notfound");
                    return;
                }
                req.setAttribute("transaction", existing);
                req.setAttribute("expenseCategories", TransactionValidation.EXPENSE_CATEGORIES);
                req.setAttribute("errorMessage", "Please enter valid type, positive amount, category, and date.");
                req.getRequestDispatcher("/edit-transaction.jsp").forward(req, resp);
            } catch (SQLException e) {
                resp.sendRedirect(req.getContextPath() + "/transactions?error=failed");
            }
            return;
        }

        Transaction updated = new Transaction();
        updated.setId(txId);
        updated.setUserId(userId);
        updated.setType(type);
        updated.setAmount(amount);
        updated.setCategory(category);
        updated.setTransactionDate(txDate);
        updated.setDescription(description);

        try {
            boolean success = transactionDAO.updateByIdAndUser(updated);
            if (!success) {
                resp.sendRedirect(req.getContextPath() + "/transactions?error=notfound");
                return;
            }
            resp.sendRedirect(req.getContextPath() + "/transactions?updated=1");
        } catch (SQLException e) {
            log("Update transaction error: SQLState=" + e.getSQLState());
            resp.sendRedirect(req.getContextPath() + "/transactions?error=failed");
        }
    }
}
