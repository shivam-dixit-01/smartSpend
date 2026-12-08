package com.smartspend.controller;

import com.smartspend.dao.UserDAO;
import com.smartspend.model.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.mindrot.jbcrypt.BCrypt;

import java.io.IOException;
import java.sql.SQLException;

/**
 * Authenticates users with BCrypt and creates a server-side HttpSession.
 */
@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    private static final int SESSION_TIMEOUT_SECONDS = 30 * 60;
    private static final String INVALID_LOGIN_MSG = "Invalid email or password.";

    private final UserDAO userDAO = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        if (session != null && session.getAttribute("userId") != null) {
            resp.sendRedirect(req.getContextPath() + "/index.jsp");
            return;
        }
        req.getRequestDispatcher("/login.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        req.setCharacterEncoding("UTF-8");

        String email = req.getParameter("email") != null ? req.getParameter("email").trim().toLowerCase() : "";
        String password = req.getParameter("password");

        if (email.isEmpty() || password == null || password.isEmpty()) {
            forwardWithError(req, resp, "Please enter both email and password.", email);
            return;
        }

        try {
            User user = userDAO.findByEmail(email);

            if (user == null || !BCrypt.checkpw(password, user.getPasswordHash())) {
                forwardWithError(req, resp, INVALID_LOGIN_MSG, email);
                return;
            }

            // Create/reuse session and rotate session ID to mitigate session fixation
            HttpSession session = req.getSession(true);
            req.changeSessionId();
            session.setMaxInactiveInterval(SESSION_TIMEOUT_SECONDS);

            // Store only safe user display attributes (never password hash)
            session.setAttribute("userId", user.getId());
            session.setAttribute("userName", user.getFullName());

            resp.sendRedirect(req.getContextPath() + "/index.jsp");
        } catch (SQLException e) {
            log("Login error: SQLState=" + e.getSQLState());
            forwardWithError(req, resp, "Unable to sign in right now. Please try again later.", email);
        }
    }

    private void forwardWithError(HttpServletRequest req, HttpServletResponse resp,
                                  String message, String email)
            throws ServletException, IOException {
        req.setAttribute("errorMessage", message);
        req.setAttribute("formEmail", email);
        req.getRequestDispatcher("/login.jsp").forward(req, resp);
    }
}
