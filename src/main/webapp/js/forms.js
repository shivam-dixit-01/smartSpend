// SmartSpend Frontend Form Validation & Password Toggle
// Valid forms submit via POST to Jakarta Servlets.

document.addEventListener("DOMContentLoaded", () => {
  const feedbackBox = document.getElementById("formFeedback");

  function showFeedback(message, type) {
    if (!feedbackBox) return;
    feedbackBox.textContent = message;
    feedbackBox.className = `notice-banner is-visible notice-${type}`;
  }

  function isValidEmail(email) {
    return /^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email);
  }

  // Show / Hide Password toggle buttons
  document.querySelectorAll("[data-toggle-password]").forEach((button) => {
    button.addEventListener("click", () => {
      const targetId = button.getAttribute("data-toggle-password");
      const input = document.getElementById(targetId);
      if (!input) return;

      const isHidden = input.type === "password";
      input.type = isHidden ? "text" : "password";
      button.textContent = isHidden ? "Hide" : "Show";
      button.setAttribute("aria-label", isHidden ? "Hide password" : "Show password");
    });
  });

  // Visual placeholder for Forgot Password
  const forgotLink = document.getElementById("forgotPasswordLink");
  if (forgotLink) {
    forgotLink.addEventListener("click", (event) => {
      event.preventDefault();
      showFeedback(
        "Password reset is not implemented in this academic prototype.",
        "info"
      );
    });
  }

  // Login Form validation (submits POST to /login when valid)
  const loginForm = document.getElementById("loginForm");
  if (loginForm) {
    loginForm.addEventListener("submit", (event) => {
      const email = document.getElementById("loginEmail").value.trim();
      const password = document.getElementById("loginPassword").value;

      if (!email || !password) {
        event.preventDefault();
        showFeedback("Please enter both email and password.", "error");
        return;
      }

      if (!isValidEmail(email)) {
        event.preventDefault();
        showFeedback("Please enter a valid email address.", "error");
      }
    });
  }

  // Registration Form validation (submits POST to /register when valid)
  const registerForm = document.getElementById("registerForm");
  if (registerForm) {
    registerForm.addEventListener("submit", (event) => {
      const fullName = document.getElementById("regName").value.trim();
      const email = document.getElementById("regEmail").value.trim();
      const password = document.getElementById("regPassword").value;
      const confirmPassword = document.getElementById("regConfirmPassword").value;
      const acceptTerms = document.getElementById("acceptTerms").checked;

      if (!fullName || !email || !password || !confirmPassword) {
        event.preventDefault();
        showFeedback("Please fill in all required fields.", "error");
        return;
      }

      if (!isValidEmail(email)) {
        event.preventDefault();
        showFeedback("Please enter a valid email address.", "error");
        return;
      }

      if (password.length < 6 || password.length > 72) {
        event.preventDefault();
        showFeedback("Password must be between 6 and 72 characters.", "error");
        return;
      }

      if (password !== confirmPassword) {
        event.preventDefault();
        showFeedback("Passwords do not match.", "error");
        return;
      }

      if (!acceptTerms) {
        event.preventDefault();
        showFeedback("Please accept the Terms and Conditions to continue.", "error");
      }
    });
  }

  // Add Income Form validation (submits POST to /income when valid)
  const incomeForm = document.getElementById("incomeForm");
  if (incomeForm) {
    incomeForm.addEventListener("submit", (event) => {
      const amount = Number(document.getElementById("incomeAmount").value);
      const source = document.getElementById("incomeSource").value.trim();
      const date = document.getElementById("incomeDate").value;

      if (!amount || amount <= 0 || source.length < 2 || !date) {
        event.preventDefault();
        showFeedback("Please enter a valid positive amount, source, and date.", "error");
      }
    });
  }

  // Add Expense Form validation (submits POST to /expenses when valid)
  const expenseForm = document.getElementById("expenseForm");
  if (expenseForm) {
    expenseForm.addEventListener("submit", (event) => {
      const amount = Number(document.getElementById("expenseAmount").value);
      const category = document.getElementById("expenseCategory").value;
      const date = document.getElementById("expenseDate").value;

      if (!amount || amount <= 0 || !category || !date) {
        event.preventDefault();
        showFeedback("Please enter a valid positive amount, category, and date.", "error");
      }
    });
  }
});
