package com.smartspend.controller;

import com.smartspend.dao.UserDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.mindrot.jbcrypt.BCrypt;

import java.io.IOException;
import java.sql.SQLException;
import java.util.regex.Pattern;

/**
 * Handles new user registration with server-side validation and BCrypt password hashing.
 */
@WebServlet("/register")
public class RegisterServlet extends HttpServlet {

    private static final Pattern EMAIL_PATTERN =
        Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    private final UserDAO userDAO = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        if (session != null && session.getAttribute("userId") != null) {
            resp.sendRedirect(req.getContextPath() + "/index.jsp");
            return;
        }
        req.getRequestDispatcher("/register.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        req.setCharacterEncoding("UTF-8");

        String fullName = trimOrEmpty(req.getParameter("fullName"));
        String email = trimOrEmpty(req.getParameter("email")).toLowerCase();
        String password = req.getParameter("password");
        String confirmPassword = req.getParameter("confirmPassword");
        String acceptTerms = req.getParameter("acceptTerms");

        String error = validateInput(fullName, email, password, confirmPassword, acceptTerms);
        if (error != null) {
            forwardWithError(req, resp, error, fullName, email);
            return;
        }

        try {
            if (userDAO.emailExists(email)) {
                forwardWithError(req, resp, "An account with this email already exists.", fullName, email);
                return;
            }

            String passwordHash = BCrypt.hashpw(password, BCrypt.gensalt(12));
            boolean created = userDAO.createUser(fullName, email, passwordHash);

            if (!created) {
                forwardWithError(req, resp, "Could not create your account right now. Please try again.", fullName, email);
                return;
            }

            resp.sendRedirect(req.getContextPath() + "/login.jsp?registered=1");
        } catch (SQLException e) {
            // Handle race-condition duplicate email safely without exposing SQL details
            if ("23000".equals(e.getSQLState())) {
                forwardWithError(req, resp, "An account with this email already exists.", fullName, email);
            } else {
                log("Registration error: SQLState=" + e.getSQLState());
                forwardWithError(req, resp, "Unable to complete registration right now. Please try again later.", fullName, email);
            }
        }
    }

    private String validateInput(String fullName, String email, String password,
                                 String confirmPassword, String acceptTerms) {
        if (fullName.isEmpty() || email.isEmpty() || password == null || password.isEmpty()
                || confirmPassword == null || confirmPassword.isEmpty()) {
            return "All required fields must be filled in.";
        }
        if (fullName.length() < 2 || fullName.length() > 100) {
            return "Full name must be between 2 and 100 characters.";
        }
        if (!EMAIL_PATTERN.matcher(email).matches() || email.length() > 150) {
            return "Please enter a valid email address.";
        }
        if (password.length() < 6 || password.length() > 72) {
            return "Password must be between 6 and 72 characters.";
        }
        if (!password.equals(confirmPassword)) {
            return "Passwords do not match.";
        }
        if (!"on".equalsIgnoreCase(acceptTerms) && !"true".equalsIgnoreCase(acceptTerms)) {
            return "Please accept the Terms and Conditions to continue.";
        }
        return null;
    }

    private void forwardWithError(HttpServletRequest req, HttpServletResponse resp,
                                  String message, String fullName, String email)
            throws ServletException, IOException {
        req.setAttribute("errorMessage", message);
        req.setAttribute("formFullName", fullName);
        req.setAttribute("formEmail", email);
        req.getRequestDispatcher("/register.jsp").forward(req, resp);
    }

    private String trimOrEmpty(String value) {
        return value == null ? "" : value.trim();
    }
}
