<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8" />
  <meta name="viewport" content="width=device-width, initial-scale=1.0" />
  <title>Register – SmartSpend</title>
  <link rel="icon" type="image/svg+xml" href="data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 24 24' fill='%2310b981'%3E%3Crect width='24' height='24' rx='6'/%3E%3Ctext x='12' y='17' font-size='14' text-anchor='middle' fill='white' font-family='Arial'%3E%E2%82%B9%3C/text%3E%3C/svg%3E" />
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css?v=5" />
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/auth.css?v=5" />
</head>
<body>
  <main class="auth-page">
    <section class="auth-card" aria-label="Registration Form">
      <div class="auth-brand">
        <span class="brand-logo" aria-hidden="true">
          <svg xmlns="http://www.w3.org/2000/svg" width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
            <path d="M19 7V4a1 1 0 0 0-1-1H5a2 2 0 0 0 0 4h15a1 1 0 0 1 1 1v4h-3a2 2 0 0 0 0 4h3a1 1 0 0 0 1-1v-2a1 1 0 0 0-1-1" />
            <path d="M3 5v14a2 2 0 0 0 2 2h15a1 1 0 0 0 1-1v-4" />
          </svg>
        </span>
        <span class="brand-name">SmartSpend</span>
      </div>

      <h1 class="auth-heading">Create Account</h1>
      <p class="auth-subheading">Start organizing your income and expenses</p>

      <c:choose>
        <c:when test="${not empty errorMessage}">
          <div id="formFeedback" class="notice-banner is-visible notice-error" role="status" aria-live="polite">
            <c:out value="${errorMessage}" />
          </div>
        </c:when>
        <c:otherwise>
          <div id="formFeedback" class="notice-banner" role="status" aria-live="polite"></div>
        </c:otherwise>
      </c:choose>

      <form id="registerForm" class="form-grid" action="${pageContext.request.contextPath}/register" method="post" novalidate>
        <div class="form-group">
          <label for="regName" class="form-label">Full Name</label>
          <input
            type="text"
            id="regName"
            name="fullName"
            class="form-control"
            placeholder="Enter your full name"
            value="<c:out value='${formFullName}' />"
            required
          />
        </div>

        <div class="form-group">
          <label for="regEmail" class="form-label">Email Address</label>
          <input
            type="email"
            id="regEmail"
            name="email"
            class="form-control"
            placeholder="you@example.com"
            value="<c:out value='${formEmail}' />"
            required
          />
        </div>

        <div class="form-group">
          <label for="regPassword" class="form-label">Password</label>
          <div class="password-wrapper">
            <input
              type="password"
              id="regPassword"
              name="password"
              class="form-control"
              placeholder="6 to 72 characters"
              required
            />
            <button
              type="button"
              class="password-toggle"
              data-toggle-password="regPassword"
              aria-label="Show password"
            >
              Show
            </button>
          </div>
        </div>

        <div class="form-group">
          <label for="regConfirmPassword" class="form-label">Confirm Password</label>
          <div class="password-wrapper">
            <input
              type="password"
              id="regConfirmPassword"
              name="confirmPassword"
              class="form-control"
              placeholder="Re-enter your password"
              required
            />
            <button
              type="button"
              class="password-toggle"
              data-toggle-password="regConfirmPassword"
              aria-label="Show confirm password"
            >
              Show
            </button>
          </div>
        </div>

        <label class="checkbox-label">
          <input type="checkbox" id="acceptTerms" name="acceptTerms" required />
          <span>I agree to the Terms and Conditions</span>
        </label>

        <button type="submit" class="btn btn-primary btn-block">Create Account</button>
      </form>

      <div class="auth-footer">
        <p>Already have an account? <a href="${pageContext.request.contextPath}/login.jsp" class="auth-link">Login</a></p>
      </div>
    </section>
  </main>

  <script src="${pageContext.request.contextPath}/js/forms.js?v=5"></script>
</body>
</html>
