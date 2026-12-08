<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:if test="${empty transaction}">
  <c:redirect url="/transactions" />
</c:if>
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8" />
  <meta name="viewport" content="width=device-width, initial-scale=1.0" />
  <title>Edit Transaction – SmartSpend</title>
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
            <a href="${pageContext.request.contextPath}/transactions" class="nav-link active" aria-current="page">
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
            <a href="${pageContext.request.contextPath}/expenses" class="nav-link">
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

    <!-- Main Edit Transaction Content -->
    <main class="main-content">
      <div id="pageNotice" class="notice-banner" role="status" aria-live="polite"></div>

      <header class="page-header">
        <div>
          <h1 class="page-title">Edit Transaction</h1>
          <p class="page-subtitle">Update your saved transaction details.</p>
        </div>
        <div class="header-actions">
          <a href="${pageContext.request.contextPath}/transactions" class="btn btn-secondary">← Back to Transactions</a>
        </div>
      </header>

      <section class="card form-card" aria-label="Edit Transaction Form">
        <c:if test="${not empty errorMessage}">
          <div id="formFeedback" class="notice-banner is-visible notice-error" role="status" aria-live="polite">
            <c:out value="${errorMessage}" />
          </div>
        </c:if>

        <form class="form-grid" action="${pageContext.request.contextPath}/transactions/edit" method="post">
          <input type="hidden" name="csrfToken" value="<c:out value='${sessionScope.csrfToken}' />" />
          <input type="hidden" name="id" value="${transaction.id}" />

          <div class="form-group">
            <label for="editType" class="form-label">Type</label>
            <select id="editType" name="type" class="form-control" required>
              <option value="INCOME" ${transaction.type eq 'INCOME' ? 'selected' : ''}>Income</option>
              <option value="EXPENSE" ${transaction.type eq 'EXPENSE' ? 'selected' : ''}>Expense</option>
            </select>
          </div>

          <div class="form-group">
            <label for="editAmount" class="form-label">Amount (₹)</label>
            <input
              type="number"
              id="editAmount"
              name="amount"
              class="form-control"
              min="0.01"
              step="0.01"
              value="<c:out value='${transaction.amount}' />"
              required
            />
          </div>

          <div class="form-group">
            <label for="editCategory" class="form-label">Category / Source</label>
            <input
              type="text"
              id="editCategory"
              name="category"
              list="editCategoryList"
              class="form-control"
              value="<c:out value='${transaction.category}' />"
              required
            />
            <datalist id="editCategoryList">
              <c:forEach var="cat" items="${expenseCategories}">
                <option value="<c:out value='${cat}' />"></option>
              </c:forEach>
              <option value="Salary"></option>
              <option value="Freelance"></option>
              <option value="Business"></option>
              <option value="Investment"></option>
              <option value="Gift"></option>
              <option value="Bonus"></option>
            </datalist>
          </div>

          <div class="form-group">
            <label for="editDate" class="form-label">Date</label>
            <input
              type="date"
              id="editDate"
              name="transactionDate"
              class="form-control"
              value="<c:out value='${transaction.transactionDate}' />"
              required
            />
          </div>

          <div class="form-group">
            <label for="editDescription" class="form-label">Description (Optional)</label>
            <textarea
              id="editDescription"
              name="description"
              class="form-control"
              rows="3"
              maxlength="255"
            ><c:out value="${transaction.description}" /></textarea>
          </div>

          <div class="form-actions">
            <button type="submit" class="btn btn-primary">Save Changes</button>
            <a href="${pageContext.request.contextPath}/transactions" class="btn btn-secondary">Cancel</a>
          </div>
        </form>
      </section>
    </main>
  </div>

  <script src="${pageContext.request.contextPath}/js/script.js?v=5"></script>
</body>
</html>
