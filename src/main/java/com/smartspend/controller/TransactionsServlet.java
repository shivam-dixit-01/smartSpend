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
import java.sql.Date;
import java.sql.SQLException;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Retrieves and filters the logged-in user's combined transaction history.
 */
@WebServlet("/transactions")
public class TransactionsServlet extends HttpServlet {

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

        String search = req.getParameter("search") != null ? req.getParameter("search").trim() : "";
        String category = req.getParameter("category") != null ? req.getParameter("category").trim() : "All";
        String type = req.getParameter("type") != null ? req.getParameter("type").trim() : "All";
        String rawFrom = req.getParameter("fromDate");
        String rawTo = req.getParameter("toDate");

        Date fromDate = TransactionValidation.parseSqlDate(rawFrom);
        Date toDate = TransactionValidation.parseSqlDate(rawTo);

        if ((rawFrom != null && !rawFrom.trim().isEmpty() && fromDate == null)
                || (rawTo != null && !rawTo.trim().isEmpty() && toDate == null)) {
            req.setAttribute("errorMessage", "Invalid date filter ignored.");
            fromDate = null;
            toDate = null;
            rawFrom = "";
            rawTo = "";
        } else if (fromDate != null && toDate != null && fromDate.after(toDate)) {
            req.setAttribute("errorMessage", "'From Date' cannot be after 'To Date'.");
            fromDate = null;
            toDate = null;
        }

        if (!"INCOME".equalsIgnoreCase(type) && !"EXPENSE".equalsIgnoreCase(type)) {
            type = "All";
        }

        try {
            List<Transaction> transactions = transactionDAO.listFilteredByUser(
                userId, search, category, type, fromDate, toDate
            );
            req.setAttribute("transactions", transactions);
        } catch (SQLException e) {
            log("Transactions list error: SQLState=" + e.getSQLState());
            req.setAttribute("transactions", Collections.emptyList());
            req.setAttribute("errorMessage", "Unable to load transactions right now.");
        }

        Set<String> categoryOptions = new LinkedHashSet<>();
        categoryOptions.addAll(TransactionValidation.EXPENSE_CATEGORIES);
        categoryOptions.addAll(TransactionValidation.INCOME_CATEGORIES);

        req.setAttribute("categoryOptions", categoryOptions);
        req.setAttribute("filterSearch", search);
        req.setAttribute("filterCategory", category);
        req.setAttribute("filterType", type);
        req.setAttribute("filterFromDate", rawFrom != null ? rawFrom.trim() : "");
        req.setAttribute("filterToDate", rawTo != null ? rawTo.trim() : "");

        req.getRequestDispatcher("/transactions.jsp").forward(req, resp);
    }
}
