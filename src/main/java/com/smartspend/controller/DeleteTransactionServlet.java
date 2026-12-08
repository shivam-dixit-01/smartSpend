package com.smartspend.controller;

import com.smartspend.dao.TransactionDAO;
import com.smartspend.util.CsrfUtil;
import com.smartspend.util.TransactionValidation;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;

/**
 * Deletes a transaction via POST only after verifying user ownership and CSRF token.
 */
@WebServlet("/transactions/delete")
public class DeleteTransactionServlet extends HttpServlet {

    private final TransactionDAO transactionDAO = new TransactionDAO();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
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

        String redirectTarget = "/transactions";
        String returnTo = req.getParameter("returnTo");
        if ("income".equals(returnTo)) {
            redirectTarget = "/income";
        } else if ("expenses".equals(returnTo)) {
            redirectTarget = "/expenses";
        }

        try {
            boolean deleted = transactionDAO.deleteByIdAndUser(txId, userId);
            if (!deleted) {
                resp.sendRedirect(req.getContextPath() + redirectTarget + "?error=notfound");
                return;
            }
            resp.sendRedirect(req.getContextPath() + redirectTarget + "?deleted=1");
        } catch (SQLException e) {
            log("Delete transaction error: SQLState=" + e.getSQLState());
            resp.sendRedirect(req.getContextPath() + redirectTarget + "?error=failed");
        }
    }
}
