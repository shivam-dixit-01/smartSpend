<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:if test="${expenseList == null and empty errorMessage}">
  <jsp:forward page="/expenses" />
</c:if>
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8" />
  <meta name="viewport" content="width=device-width, initial-scale=1.0" />
  <title>Add Expense – SmartSpend</title>
  <link rel="icon" type="image/svg+xml" href="data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 24 24' fill='%2310b981'%3E%3Crect width='24' height='24' rx='6'/%3E%3Ctext x='12' y='17' font-size='14' text-anchor='middle' fill='white' font-family='Arial'%3E%E2%82%B9%3C/text%3E%3C/svg%3E" />
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css?v=5" />
</head>
<body>
  <div class="app-layout">
    <!-- Mobile Top Bar -->
    <header class="mobile-header">
      <div class="brand">
        <span class="brand-logo" aria-hidden="true">
          <svg xmlns="http://www.w3.org/2000/svg" width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
            <path d="M19 7V4a1 1 0 0 0-1-1H5a2 2 0 0 0 0 4h15a1 1 0 0 1 1 1v4h-3a2 2 0 0 0 0 4h3a1 1 0 0 0 1-1v-2a1 1 0 0 0-1-1" />
            <path d="M3 5v14a2 2 0 0 0 2 2h15a1 1 0 0 0 1-1v-4" />
          </svg>
        </span>
        <span class="brand-name">SmartSpend</span>
      </div>
      <button
        type="button"
        id="sidebarToggle"
        class="menu-toggle"
        aria-label="Toggle navigation menu"
        aria-expanded="false"
        aria-controls="sidebar"
      >
        <svg xmlns="http://www.w3.org/2000/svg" width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
          <line x1="4" x2="20" y1="12" y2="12" />
          <line x1="4" x2="20" y1="6" y2="6" />
          <line x1="4" x2="20" y1="18" y2="18" />
        </svg>
      </button>
    </header>

    <div id="sidebarOverlay" class="sidebar-overlay" aria-hidden="true"></div>

    <!-- Left Sidebar Navigation -->
    <aside id="sidebar" class="sidebar" aria-label="Main Navigation">
      <div class="sidebar-header">
        <a href="${pageContext.request.contextPath}/dashboard" class="brand">
          <span class="brand-logo" aria-hidden="true">
            <svg xmlns="http://www.w3.org/2000/svg" width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
              <path d="M19 7V4a1 1 0 0 0-1-1H5a2 2 0 0 0 0 4h15a1 1 0 0 1 1 1v4h-3a2 2 0 0 0 0 4h3a1 1 0 0 0 1-1v-2a1 1 0 0 0-1-1" />
              <path d="M3 5v14a2 2 0 0 0 2 2h15a1 1 0 0 0 1-1v-4" />
            </svg>
          </span>
          <span class="brand-text">
            <span class="brand-name">SmartSpend</span>
            <span class="brand-tagline">AI Finance Manager</span>
          </span>
        </a>
      </div>

      <nav class="sidebar-nav">
        <ul class="nav-list">
          <li class="nav-item">
            <a href="${pageContext.request.contextPath}/dashboard" class="nav-link">
              <svg class="nav-icon" xmlns="http://www.w3.org/2000/svg" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
                <rect width="7" height="9" x="3" y="3" rx="1" />
                <rect width="7" height="5" x="14" y="3" rx="1" />
                <rect width="7" height="9" x="14" y="12" rx="1" />
                <rect width="7" height="5" x="3" y="16" rx="1" />
              </svg>
              <span>Dashboard</span>
            </a>
          </li>

          <li class="nav-item">
            <a href="${pageContext.request.contextPath}/transactions" class="nav-link">
              <svg class="nav-icon" xmlns="http://www.w3.org/2000/svg" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
                <path d="M8 3 4 7l4 4" />
                <path d="M4 7h16" />
                <path d="m16 21 4-4-4-4" />
                <path d="M20 17H4" />
              </svg>
              <span>Transactions</span>
            </a>
          </li>

          <li class="nav-item">
            <a href="${pageContext.request.contextPath}/income" class="nav-link">
              <svg class="nav-icon" xmlns="http://www.w3.org/2000/svg" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
                <polyline points="22 7 13.5 15.5 8.5 10.5 2 17" />
                <polyline points="16 7 22 7 22 13" />
              </svg>
              <span>Income</span>
            </a>
          </li>

          <li class="nav-item">
            <a href="${pageContext.request.contextPath}/expenses" class="nav-link active" aria-current="page">
              <svg class="nav-icon" xmlns="http://www.w3.org/2000/svg" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
                <polyline points="22 17 13.5 8.5 8.5 13.5 2 7" />
                <polyline points="16 17 22 17 22 11" />
              </svg>
              <span>Expenses</span>
            </a>
          </li>

          <li class="nav-item">
            <a href="#" class="nav-link" data-placeholder="Reports">
              <svg class="nav-icon" xmlns="http://www.w3.org/2000/svg" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
                <path d="M3 3v18h18" />
                <path d="M18 17V9" />
                <path d="M13 17V5" />
                <path d="M8 17v-3" />
              </svg>
              <span>Reports</span>
              <span class="nav-badge">Soon</span>
            </a>
          </li>

          <li class="nav-item">
            <a href="${pageContext.request.contextPath}/dashboard#smartInsightsCard" class="nav-link">
              <svg class="nav-icon" xmlns="http://www.w3.org/2000/svg" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
                <path d="m12 3-1.912 5.813a2 2 0 0 1-1.275 1.275L3 12l5.813 1.912a2 2 0 0 1 1.275 1.275L12 21l1.912-5.813a2 2 0 0 1 1.275-1.275L21 12l-5.813-1.912a2 2 0 0 1-1.275-1.275L12 3Z" />
                <path d="M5 3v4" />
                <path d="M19 17v4" />
                <path d="M3 5h4" />
                <path d="M17 19h4" />
              </svg>
              <span>AI Insights</span>
            </a>
          </li>

          <li class="nav-item">
            <a href="#" class="nav-link" data-placeholder="Settings">
              <svg class="nav-icon" xmlns="http://www.w3.org/2000/svg" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
                <path d="M12.22 2h-.44a2 2 0 0 0-2 2v.18a2 2 0 0 1-1 1.73l-.43.25a2 2 0 0 1-2 0l-.15-.08a2 2 0 0 0-2.73.73l-.22.38a2 2 0 0 0 .73 2.73l.15.1a2 2 0 0 1 1 1.72v.51a2 2 0 0 1-1 1.74l-.15.09a2 2 0 0 0-.73 2.73l.22.38a2 2 0 0 0 2.73.73l.15-.08a2 2 0 0 1 2 0l.43.25a2 2 0 0 1 1 1.73V20a2 2 0 0 0 2 2h.44a2 2 0 0 0 2-2v-.18a2 2 0 0 1 1-1.73l.43-.25a2 2 0 0 1 2 0l.15.08a2 2 0 0 0 2.73-.73l.22-.39a2 2 0 0 0-.73-2.73l-.15-.08a2 2 0 0 1-1-1.74v-.5a2 2 0 0 1 1-1.74l.15-.09a2 2 0 0 0 .73-2.73l-.22-.38a2 2 0 0 0-2.73-.73l-.15.08a2 2 0 0 1-2 0l-.43-.25a2 2 0 0 1-1-1.73V4a2 2 0 0 0-2-2z" />
                <circle cx="12" cy="12" r="3" />
              </svg>
              <span>Settings</span>
              <span class="nav-badge">Soon</span>
            </a>
          </li>
        </ul>
      </nav>

      <div class="sidebar-footer">
        <form action="${pageContext.request.contextPath}/logout" method="post" style="margin: 0;">
          <button type="submit" class="nav-link nav-logout-btn" title="Sign out">
            <svg class="nav-icon" xmlns="http://www.w3.org/2000/svg" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
              <path d="M9 21H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h4" />
              <polyline points="16 17 21 12 16 7" />
              <line x1="21" x2="9" y1="12" y2="12" />
            </svg>
            <span>Logout</span>
          </button>
        </form>
      </div>
    </aside>

    <!-- Main Add Expense Content -->
    <main class="main-content">
      <div id="pageNotice" class="notice-banner" role="status" aria-live="polite"></div>

      <header class="page-header">
        <div>
          <h1 class="page-title">Add Expense</h1>
          <p class="page-subtitle">Save a new expense record to your account.</p>
        </div>
        <div class="header-actions">
          <a href="${pageContext.request.contextPath}/dashboard" class="btn btn-secondary">← Back to Dashboard</a>
          <a href="${pageContext.request.contextPath}/transactions" class="btn btn-secondary">View Transactions</a>
        </div>
      </header>

      <section class="card form-card" aria-label="Add Expense Form" style="margin-bottom: 1.5rem;">
        <c:choose>
          <c:when test="${not empty errorMessage}">
            <div id="formFeedback" class="notice-banner is-visible notice-error" role="status" aria-live="polite">
              <c:out value="${errorMessage}" />
            </div>
          </c:when>
          <c:when test="${param.added eq '1'}">
            <div id="formFeedback" class="notice-banner is-visible notice-success" role="status" aria-live="polite">
              Expense record saved successfully!
            </div>
          </c:when>
          <c:when test="${param.deleted eq '1'}">
            <div id="formFeedback" class="notice-banner is-visible notice-success" role="status" aria-live="polite">
              Expense record deleted successfully!
            </div>
          </c:when>
          <c:otherwise>
            <div id="formFeedback" class="notice-banner" role="status" aria-live="polite"></div>
          </c:otherwise>
        </c:choose>

        <form id="expenseForm" class="form-grid" action="${pageContext.request.contextPath}/expenses" method="post" novalidate>
          <input type="hidden" name="csrfToken" value="<c:out value='${sessionScope.csrfToken}' />" />

          <div class="form-group">
            <label for="expenseAmount" class="form-label">Amount (₹)</label>
            <input
              type="number"
              id="expenseAmount"
              name="amount"
              class="form-control"
              min="0.01"
              step="0.01"
              placeholder="e.g. 1200"
              value="<c:out value='${formAmount}' />"
              required
            />
          </div>

          <div class="form-group">
            <label for="expenseCategory" class="form-label">Category</label>
            <select id="expenseCategory" name="category" class="form-control" required>
              <option value="">Select category</option>
              <option value="Food" ${formCategory eq 'Food' ? 'selected' : ''}>Food</option>
              <option value="Shopping" ${formCategory eq 'Shopping' ? 'selected' : ''}>Shopping</option>
              <option value="Bills" ${formCategory eq 'Bills' ? 'selected' : ''}>Bills</option>
              <option value="Travel" ${formCategory eq 'Travel' ? 'selected' : ''}>Travel</option>
              <option value="Entertainment" ${formCategory eq 'Entertainment' ? 'selected' : ''}>Entertainment</option>
              <option value="Transport" ${formCategory eq 'Transport' ? 'selected' : ''}>Transport</option>
              <option value="Education" ${formCategory eq 'Education' ? 'selected' : ''}>Education</option>
              <option value="Health" ${formCategory eq 'Health' ? 'selected' : ''}>Health</option>
              <option value="Rent" ${formCategory eq 'Rent' ? 'selected' : ''}>Rent</option>
              <option value="Other" ${formCategory eq 'Other' ? 'selected' : ''}>Other</option>
            </select>
          </div>

          <div class="form-group">
            <label for="expenseDate" class="form-label">Date</label>
            <input
              type="date"
              id="expenseDate"
              name="transactionDate"
              class="form-control"
              value="<c:out value='${formDate}' />"
              required
            />
          </div>

          <div class="form-group">
            <label for="expenseDescription" class="form-label">Description (Optional)</label>
            <textarea
              id="expenseDescription"
              name="description"
              class="form-control"
              rows="3"
              maxlength="255"
              placeholder="Add short notes about this expense..."
            ><c:out value="${formDescription}" /></textarea>
          </div>

          <div class="form-actions">
            <button type="submit" class="btn btn-primary">Add Expense</button>
            <a href="${pageContext.request.contextPath}/dashboard" class="btn btn-secondary">Cancel</a>
          </div>
        </form>
      </section>

      <!-- Saved Expense Records -->
      <section class="card" aria-label="Saved Expense Records">
        <div class="card-header">
          <h2 class="card-title">Recent Expenses</h2>
          <a href="${pageContext.request.contextPath}/transactions?type=EXPENSE" class="card-link">Filter in All Transactions</a>
        </div>

        <c:choose>
          <c:when test="${empty expenseList}">
            <p class="empty-state">No expense records saved yet.</p>
          </c:when>
          <c:otherwise>
            <div class="table-responsive">
              <table class="data-table">
                <thead>
                  <tr>
                    <th>Description</th>
                    <th>Category</th>
                    <th>Date</th>
                    <th>Amount</th>
                    <th>Actions</th>
                  </tr>
                </thead>
                <tbody>
                  <c:forEach var="tx" items="${expenseList}">
                    <tr>
                      <td>
                        <c:choose>
                          <c:when test="${not empty tx.description}">
                            <c:out value="${tx.description}" />
                          </c:when>
                          <c:otherwise>
                            <span style="color: var(--color-text-muted);">—</span>
                          </c:otherwise>
                        </c:choose>
                      </td>
                      <td><c:out value="${tx.category}" /></td>
                      <td><fmt:formatDate value="${tx.transactionDate}" pattern="dd MMM yyyy" /></td>
                      <td class="amount-expense">
                        ₹<fmt:formatNumber value="${tx.amount}" pattern="#,##0.00" />
                      </td>
                      <td>
                        <div class="action-links">
                          <a href="${pageContext.request.contextPath}/transactions/edit?id=${tx.id}" class="btn-table btn-edit">Edit</a>
                          <form action="${pageContext.request.contextPath}/transactions/delete" method="post" class="delete-tx-form" style="margin: 0;">
                            <input type="hidden" name="csrfToken" value="<c:out value='${sessionScope.csrfToken}' />" />
                            <input type="hidden" name="id" value="${tx.id}" />
                            <input type="hidden" name="returnTo" value="expenses" />
                            <button type="submit" class="btn-table btn-delete">Delete</button>
                          </form>
                        </div>
                      </td>
                    </tr>
                  </c:forEach>
                </tbody>
              </table>
            </div>
          </c:otherwise>
        </c:choose>
      </section>
    </main>
  </div>

  <script src="${pageContext.request.contextPath}/js/script.js?v=5"></script>
  <script src="${pageContext.request.contextPath}/js/forms.js?v=5"></script>
  <script src="${pageContext.request.contextPath}/js/transactions.js?v=5"></script>
</body>
</html>
