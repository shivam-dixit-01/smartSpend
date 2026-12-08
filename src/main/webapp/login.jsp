<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8" />
  <meta name="viewport" content="width=device-width, initial-scale=1.0" />
  <title>Login – SmartSpend</title>
  <link rel="icon" type="image/svg+xml" href="data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 24 24' fill='%2310b981'%3E%3Crect width='24' height='24' rx='6'/%3E%3Ctext x='12' y='17' font-size='14' text-anchor='middle' fill='white' font-family='Arial'%3E%E2%82%B9%3C/text%3E%3C/svg%3E" />
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css?v=5" />
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/auth.css?v=5" />
</head>
<body>
  <main class="auth-page">
    <section class="auth-card" aria-label="Login Form">
      <div class="auth-brand">
        <span class="brand-logo" aria-hidden="true">
          <svg xmlns="http://www.w3.org/2000/svg" width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
            <path d="M19 7V4a1 1 0 0 0-1-1H5a2 2 0 0 0 0 4h15a1 1 0 0 1 1 1v4h-3a2 2 0 0 0 0 4h3a1 1 0 0 0 1-1v-2a1 1 0 0 0-1-1" />
            <path d="M3 5v14a2 2 0 0 0 2 2h15a1 1 0 0 0 1-1v-4" />
          </svg>
        </span>
        <span class="brand-name">SmartSpend</span>
      </div>

      <h1 class="auth-heading">Sign In</h1>
      <p class="auth-subheading">Access your personal finance dashboard</p>

      <c:choose>
        <c:when test="${not empty errorMessage}">
          <div id="formFeedback" class="notice-banner is-visible notice-error" role="status" aria-live="polite">
            <c:out value="${errorMessage}" />
          </div>
        </c:when>
        <c:when test="${param.registered eq '1'}">
          <div id="formFeedback" class="notice-banner is-visible notice-success" role="status" aria-live="polite">
            Account created successfully! Please sign in.
          </div>
        </c:when>
        <c:when test="${param.loggedOut eq '1'}">
          <div id="formFeedback" class="notice-banner is-visible notice-info" role="status" aria-live="polite">
            You have been signed out safely.
          </div>
        </c:when>
        <c:otherwise>
          <div id="formFeedback" class="notice-banner" role="status" aria-live="polite"></div>
        </c:otherwise>
      </c:choose>

      <form id="loginForm" class="form-grid" action="${pageContext.request.contextPath}/login" method="post" novalidate>
        <div class="form-group">
          <label for="loginEmail" class="form-label">Email Address</label>
          <input
            type="email"
            id="loginEmail"
            name="email"
            class="form-control"
            placeholder="you@example.com"
            value="<c:out value='${formEmail}' />"
            required
          />
        </div>

        <div class="form-group">
          <label for="loginPassword" class="form-label">Password</label>
          <div class="password-wrapper">
            <input
              type="password"
              id="loginPassword"
              name="password"
              class="form-control"
              placeholder="Enter your password"
              required
            />
            <button
              type="button"
              class="password-toggle"
              data-toggle-password="loginPassword"
              aria-label="Show password"
            >
              Show
            </button>
          </div>
        </div>

        <div class="auth-options">
          <label class="checkbox-label">
            <input type="checkbox" id="rememberMe" name="rememberMe" />
            <span>Remember Me</span>
          </label>
          <a href="#" class="auth-link" id="forgotPasswordLink">Forgot Password?</a>
        </div>

        <button type="submit" class="btn btn-primary btn-block">Login</button>
      </form>

      <div class="auth-footer">
        <p>Don't have an account? <a href="${pageContext.request.contextPath}/register.jsp" class="auth-link">Create Account</a></p>
      </div>
    </section>
  </main>

  <script src="${pageContext.request.contextPath}/js/forms.js?v=5"></script>
</body>
</html>
