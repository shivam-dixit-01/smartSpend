<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:if test="${empty dashboardLoaded}">
  <jsp:forward page="/dashboard" />
</c:if>
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8" />
  <meta name="viewport" content="width=device-width, initial-scale=1.0" />
  <title>SmartSpend – AI Powered Personal Finance Manager</title>
  <link rel="icon" type="image/svg+xml" href="data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 24 24' fill='%2310b981'%3E%3Crect width='24' height='24' rx='6'/%3E%3Ctext x='12' y='17' font-size='14' text-anchor='middle' fill='white' font-family='Arial'%3E%E2%82%B9%3C/text%3E%3C/svg%3E" />
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css?v=5" />
</head>
<body data-context-path="<c:out value='${pageContext.request.contextPath}' />">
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
            <a href="${pageContext.request.contextPath}/dashboard" class="nav-link active" aria-current="page">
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
            <a href="#smartInsightsCard" class="nav-link">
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
          <button type="submit" class="nav-link nav-logout-btn">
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

    <!-- Main Dashboard Content -->
    <main class="main-content">
      <c:choose>
        <c:when test="${not empty errorMessage}">
          <div id="pageNotice" class="notice-banner is-visible notice-error" role="status" aria-live="polite">
            <c:out value="${errorMessage}" />
          </div>
        </c:when>
        <c:otherwise>
          <div id="pageNotice" class="notice-banner" role="status" aria-live="polite"></div>
        </c:otherwise>
      </c:choose>

      <header class="page-header">
        <div>
          <h1 class="page-title">Dashboard</h1>
          <p class="page-subtitle">
            Welcome back, <strong><c:out value="${sessionScope.userName}" default="User" /></strong>!
            Real-time analytics and AI insights from your saved records.
          </p>
        </div>
        <div class="header-actions">
          <a href="${pageContext.request.contextPath}/income" class="btn btn-primary">+ Add Income</a>
          <a href="${pageContext.request.contextPath}/expenses" class="btn btn-secondary">+ Add Expense</a>
        </div>
      </header>

      <!-- Part 4: Analytics Period Selector -->
      <section class="analytics-toolbar" aria-label="Analytics Period Filter">
        <div class="analytics-controls">
          <div class="form-group">
            <label for="analyticsPeriod" class="form-label">Reporting Period</label>
            <select id="analyticsPeriod" class="form-control">
              <option value="last_6_months" selected>Last 6 Months</option>
              <option value="this_month">This Month</option>
              <option value="last_month">Last Month</option>
              <option value="all_time">All Time</option>
              <option value="custom">Custom Range</option>
            </select>
          </div>

          <div class="form-group" id="customFromGroup" hidden>
            <label for="analyticsFromDate" class="form-label">Start Date</label>
            <input type="date" id="analyticsFromDate" class="form-control" />
          </div>

          <div class="form-group" id="customToGroup" hidden>
            <label for="analyticsToDate" class="form-label">End Date</label>
            <input type="date" id="analyticsToDate" class="form-control" />
          </div>

          <button type="button" id="applyPeriodBtn" class="btn btn-secondary">Refresh</button>
        </div>
        <div class="analytics-meta">
          <span id="analyticsRangeLabel">Loading analytics...</span>
          <span id="analyticsComparisonNote"></span>
        </div>
      </section>

      <!-- Real Summary Cards -->
      <section class="summary-grid" aria-label="Financial Summary">
        <article class="summary-card">
          <div class="summary-top">
            <span class="summary-label">Total Balance</span>
            <span class="summary-icon icon-navy" aria-hidden="true">₹</span>
          </div>
          <p id="cardTotalBalance" class="summary-value ${totalBalance lt 0 ? 'text-red' : ''}">
            ₹<fmt:formatNumber value="${totalBalance}" pattern="#,##0.00" />
          </p>
          <p class="summary-note">Income - Expenses (selected period)</p>
        </article>

        <article class="summary-card">
          <div class="summary-top">
            <span class="summary-label">Total Income</span>
            <span class="summary-icon icon-green" aria-hidden="true">↑</span>
          </div>
          <p id="cardTotalIncome" class="summary-value text-green">
            ₹<fmt:formatNumber value="${totalIncome}" pattern="#,##0.00" />
          </p>
          <p class="summary-note">Saved income records</p>
        </article>

        <article class="summary-card">
          <div class="summary-top">
            <span class="summary-label">Total Expenses</span>
            <span class="summary-icon icon-red" aria-hidden="true">↓</span>
          </div>
          <p id="cardTotalExpense" class="summary-value text-red">
            ₹<fmt:formatNumber value="${totalExpenses}" pattern="#,##0.00" />
          </p>
          <p class="summary-note" id="cardTopCategory">Saved expense records</p>
        </article>

        <article class="summary-card">
          <div class="summary-top">
            <span class="summary-label">Savings</span>
            <span class="summary-icon icon-green" aria-hidden="true">★</span>
          </div>
          <p id="cardSavings" class="summary-value ${totalBalance lt 0 ? 'text-red' : 'text-green'}">
            ₹<fmt:formatNumber value="${totalBalance}" pattern="#,##0.00" />
          </p>
          <p id="cardSavingsRate" class="summary-note"><c:out value="${savingsRate}" />% of income saved</p>
        </article>
      </section>

      <!-- Charts -->
      <section class="charts-grid" aria-label="Spending Charts">
        <article class="card">
          <div class="card-header">
            <h2 class="card-title">Monthly Overview</h2>
            <span class="demo-pill">Income vs Expenses</span>
          </div>
          <p id="monthlyChartEmpty" class="empty-state" hidden>No transactions found in this period.</p>
          <div class="chart-container" id="monthlyChartWrapper">
            <canvas id="monthlyOverviewChart" aria-label="Monthly Overview Bar Chart"></canvas>
          </div>
        </article>

        <article class="card">
          <div class="card-header">
            <h2 class="card-title">Expense Breakdown</h2>
            <span class="demo-pill">Expenses Only</span>
          </div>
          <p id="categoryChartEmpty" class="empty-state" hidden>No expense categories recorded in this period.</p>
          <div class="chart-container" id="categoryChartWrapper">
            <canvas id="expenseBreakdownChart" aria-label="Expense Breakdown Doughnut Chart"></canvas>
          </div>
          <p class="chart-summary-total" id="breakdownTotalText">
            Total Expenses: ₹<fmt:formatNumber value="${totalExpenses}" pattern="#,##0.00" />
          </p>
        </article>
      </section>

      <!-- Part 4: Smart Insights (Gemini AI) -->
      <section id="smartInsightsCard" class="card insights-card" aria-label="Smart Insights">
        <div class="card-header">
          <div>
            <h2 class="card-title">Smart Insights</h2>
            <p class="page-subtitle">AI-generated summary of your spending for the selected period</p>
          </div>
          <button type="button" id="generateInsightsBtn" class="btn btn-primary">Generate Insights</button>
        </div>

        <input type="hidden" id="insightsCsrfToken" value="<c:out value='${sessionScope.csrfToken}' />" />

        <div id="insightsStatus" class="notice-banner" role="status" aria-live="polite"></div>
        <div id="insightsContent" class="insights-body">
          Click "Generate Insights" to analyze your saved income and expenses for the selected period.
        </div>
        <p id="insightsDisclaimer" class="insights-disclaimer">
          AI insights are informational and educational only—not professional financial or investment advice.
        </p>
      </section>

      <!-- Recent Transactions -->
      <section class="card" aria-label="Recent Transactions">
        <div class="card-header">
          <h2 class="card-title">Recent Transactions</h2>
          <a href="${pageContext.request.contextPath}/transactions" class="card-link">View All</a>
        </div>

        <c:choose>
          <c:when test="${empty recentTransactions}">
            <p class="empty-state">No transactions recorded yet. Use "+ Add Income" or "+ Add Expense" to get started.</p>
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
                    <th>Type</th>
                  </tr>
                </thead>
                <tbody>
                  <c:forEach var="tx" items="${recentTransactions}">
                    <tr>
                      <td>
                        <c:choose>
                          <c:when test="${not empty tx.description}">
                            <c:out value="${tx.description}" />
                          </c:when>
                          <c:otherwise>
                            <c:out value="${tx.category}" />
                          </c:otherwise>
                        </c:choose>
                      </td>
                      <td><c:out value="${tx.category}" /></td>
                      <td><fmt:formatDate value="${tx.transactionDate}" pattern="dd MMM yyyy" /></td>
                      <td class="${tx.type eq 'INCOME' ? 'amount-income' : 'amount-expense'}">
                        ₹<fmt:formatNumber value="${tx.amount}" pattern="#,##0.00" />
                      </td>
                      <td>
                        <span class="badge ${tx.type eq 'INCOME' ? 'badge-income' : 'badge-expense'}">
                          <c:out value="${tx.type eq 'INCOME' ? 'Income' : 'Expense'}" />
                        </span>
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

  <script src="https://cdn.jsdelivr.net/npm/chart.js"></script>
  <script src="${pageContext.request.contextPath}/js/script.js?v=5"></script>
  <script src="${pageContext.request.contextPath}/js/dashboard.js?v=5"></script>
</body>
</html>
