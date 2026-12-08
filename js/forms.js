// SmartSpend Frontend Form Validation & Password Toggle (Demo-only; no persistence)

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
        "Forgot Password is a visual placeholder until the Java backend is connected.",
        "info"
      );
    });
  }

  // Stage 9: Login Form (frontend-only demo)
  const loginForm = document.getElementById("loginForm");
  if (loginForm) {
    loginForm.addEventListener("submit", (event) => {
      event.preventDefault();
      const email = document.getElementById("loginEmail").value.trim();
      const password = document.getElementById("loginPassword").value;

      if (!email || !password) {
        showFeedback("Please enter both email and password.", "error");
        return;
      }

      if (!isValidEmail(email)) {
        showFeedback("Please enter a valid email address.", "error");
        return;
      }

      showFeedback(
        "Demo validation passed! Real login authentication will be added in the backend stage.",
        "success"
      );
    });
  }

  // Stage 10: Registration Form Validation (frontend-only demo)
  const registerForm = document.getElementById("registerForm");
  if (registerForm) {
    registerForm.addEventListener("submit", (event) => {
      event.preventDefault();
      const fullName = document.getElementById("regName").value.trim();
      const email = document.getElementById("regEmail").value.trim();
      const password = document.getElementById("regPassword").value;
      const confirmPassword = document.getElementById("regConfirmPassword").value;
      const acceptTerms = document.getElementById("acceptTerms").checked;

      if (!fullName || !email || !password || !confirmPassword) {
        showFeedback("Please fill in all required fields.", "error");
        return;
      }

      if (!isValidEmail(email)) {
        showFeedback("Please enter a valid email address.", "error");
        return;
      }

      if (password.length < 6) {
        showFeedback("Password must be at least 6 characters long.", "error");
        return;
      }

      if (password !== confirmPassword) {
        showFeedback("Passwords do not match.", "error");
        return;
      }

      if (!acceptTerms) {
        showFeedback("Please accept the Terms and Conditions to continue.", "error");
        return;
      }

      showFeedback(
        "Demo registration validated! Account data is not saved yet (backend will be connected later).",
        "success"
      );
      registerForm.reset();
    });
  }

  // Stage 13: Add Income Form (frontend-only demo)
  const incomeForm = document.getElementById("incomeForm");
  if (incomeForm) {
    incomeForm.addEventListener("submit", (event) => {
      event.preventDefault();
      const amount = Number(document.getElementById("incomeAmount").value);
      const source = document.getElementById("incomeSource").value.trim();
      const date = document.getElementById("incomeDate").value;

      if (!amount || amount <= 0 || !source || !date) {
        showFeedback("Please enter a valid amount, source, and date.", "error");
        return;
      }

      showFeedback(
        `Demo income of ₹${amount.toLocaleString("en-IN")} (${source}) validated! Data is not saved permanently yet.`,
        "success"
      );
      incomeForm.reset();
    });
  }

  // Stage 14: Add Expense Form (frontend-only demo)
  const expenseForm = document.getElementById("expenseForm");
  if (expenseForm) {
    expenseForm.addEventListener("submit", (event) => {
      event.preventDefault();
      const amount = Number(document.getElementById("expenseAmount").value);
      const category = document.getElementById("expenseCategory").value;
      const date = document.getElementById("expenseDate").value;

      if (!amount || amount <= 0 || !category || !date) {
        showFeedback("Please enter a valid amount, category, and date.", "error");
        return;
      }

      showFeedback(
        `Demo expense of ₹${amount.toLocaleString("en-IN")} (${category}) validated! Data is not saved permanently yet.`,
        "success"
      );
      expenseForm.reset();
    });
  }
});
