// SmartSpend Dashboard Analytics & Gemini Smart Insights (Part 4)

document.addEventListener("DOMContentLoaded", () => {
  const ctxPath = document.body.getAttribute("data-context-path") || "";

  const periodSelect = document.getElementById("analyticsPeriod");
  const customFromGroup = document.getElementById("customFromGroup");
  const customToGroup = document.getElementById("customToGroup");
  const fromDateInput = document.getElementById("analyticsFromDate");
  const toDateInput = document.getElementById("analyticsToDate");
  const applyPeriodBtn = document.getElementById("applyPeriodBtn");
  const rangeLabel = document.getElementById("analyticsRangeLabel");
  const comparisonNote = document.getElementById("analyticsComparisonNote");
  const pageNotice = document.getElementById("pageNotice");

  const cardBalance = document.getElementById("cardTotalBalance");
  const cardIncome = document.getElementById("cardTotalIncome");
  const cardExpense = document.getElementById("cardTotalExpense");
  const cardTopCategory = document.getElementById("cardTopCategory");
  const cardSavings = document.getElementById("cardSavings");
  const cardSavingsRate = document.getElementById("cardSavingsRate");
  const breakdownTotalText = document.getElementById("breakdownTotalText");

  const monthlyCanvas = document.getElementById("monthlyOverviewChart");
  const monthlyWrapper = document.getElementById("monthlyChartWrapper");
  const monthlyEmpty = document.getElementById("monthlyChartEmpty");

  const categoryCanvas = document.getElementById("expenseBreakdownChart");
  const categoryWrapper = document.getElementById("categoryChartWrapper");
  const categoryEmpty = document.getElementById("categoryChartEmpty");

  const insightsBtn = document.getElementById("generateInsightsBtn");
  const insightsCsrf = document.getElementById("insightsCsrfToken");
  const insightsStatus = document.getElementById("insightsStatus");
  const insightsContent = document.getElementById("insightsContent");
  const insightsDisclaimer = document.getElementById("insightsDisclaimer");

  let monthlyChartInstance = null;
  let categoryChartInstance = null;
  let isGeneratingInsights = false;

  const formatMoney = (val) => {
    const num = Number(val || 0);
    const formatted = Math.abs(num).toLocaleString("en-IN", {
      minimumFractionDigits: 2,
      maximumFractionDigits: 2
    });
    return num < 0 ? `-₹${formatted}` : `₹${formatted}`;
  };

  function showNotice(message, type) {
    if (!pageNotice) return;
    if (!message) {
      pageNotice.className = "notice-banner";
      pageNotice.textContent = "";
      return;
    }
    pageNotice.textContent = message;
    pageNotice.className = `notice-banner is-visible notice-${type}`;
  }

  function toggleCustomDateInputs() {
    if (!periodSelect || !customFromGroup || !customToGroup) return;
    const isCustom = periodSelect.value === "custom";
    customFromGroup.hidden = !isCustom;
    customToGroup.hidden = !isCustom;
  }

  function buildQueryParams() {
    const params = new URLSearchParams();
    const period = periodSelect ? periodSelect.value : "last_6_months";
    params.set("period", period);
    if (period === "custom") {
      params.set("fromDate", fromDateInput ? fromDateInput.value : "");
      params.set("toDate", toDateInput ? toDateInput.value : "");
    }
    return params;
  }

  function updateSummaryCards(data) {
    if (cardIncome) cardIncome.textContent = formatMoney(data.totalIncome);
    if (cardExpense) cardExpense.textContent = formatMoney(data.totalExpense);

    const net = Number(data.netBalance || 0);
    if (cardBalance) {
      cardBalance.textContent = formatMoney(net);
      cardBalance.classList.toggle("text-red", net < 0);
    }
    if (cardSavings) {
      cardSavings.textContent = formatMoney(net);
      cardSavings.classList.toggle("text-red", net < 0);
      cardSavings.classList.toggle("text-green", net >= 0);
    }
    if (cardSavingsRate) {
      cardSavingsRate.textContent = `${data.savingsRate || "0.0"}% of income saved`;
    }
    if (cardTopCategory) {
      cardTopCategory.textContent = data.topExpenseCategory && data.topExpenseCategory !== "None"
        ? `Top category: ${data.topExpenseCategory}`
        : "No expenses in selected period";
    }
    if (breakdownTotalText) {
      breakdownTotalText.textContent = `Total Expenses: ${formatMoney(data.totalExpense)}`;
    }
    if (rangeLabel) {
      rangeLabel.textContent = `Period: ${data.periodStart} to ${data.periodEnd}`;
    }
    if (comparisonNote) {
      comparisonNote.textContent = data.expenseChangeNote ? ` • ${data.expenseChangeNote}` : "";
    }
  }

  function renderMonthlyChart(labels, incomeSeries, expenseSeries) {
    if (typeof Chart === "undefined" || !monthlyCanvas) return;

    const hasAnyData = [...incomeSeries, ...expenseSeries].some((v) => Number(v) > 0);
    if (monthlyEmpty) monthlyEmpty.hidden = hasAnyData;
    if (monthlyWrapper) monthlyWrapper.hidden = !hasAnyData;

    if (monthlyChartInstance) {
      monthlyChartInstance.destroy();
      monthlyChartInstance = null;
    }

    if (!hasAnyData) return;

    monthlyChartInstance = new Chart(monthlyCanvas, {
      type: "bar",
      data: {
        labels,
        datasets: [
          {
            label: "Income (₹)",
            data: incomeSeries.map(Number),
            backgroundColor: "#10b981",
            borderRadius: 6,
            maxBarThickness: 32
          },
          {
            label: "Expenses (₹)",
            data: expenseSeries.map(Number),
            backgroundColor: "#1c2541",
            borderRadius: 6,
            maxBarThickness: 32
          }
        ]
      },
      options: {
        responsive: true,
        maintainAspectRatio: false,
        plugins: {
          legend: { position: "bottom" },
          tooltip: {
            callbacks: {
              label: (ctx) => `${ctx.dataset.label}: ${formatMoney(ctx.parsed.y)}`
            }
          }
        },
        scales: {
          y: {
            beginAtZero: true,
            ticks: { callback: (v) => `₹${Number(v).toLocaleString("en-IN")}` },
            grid: { color: "#e2e8f0" }
          },
          x: { grid: { display: false } }
        }
      }
    });
  }

  function renderCategoryChart(categoryBreakdown) {
    if (typeof Chart === "undefined" || !categoryCanvas) return;

    const entries = Object.entries(categoryBreakdown || {});
    const hasCategories = entries.length > 0;
    if (categoryEmpty) categoryEmpty.hidden = hasCategories;
    if (categoryWrapper) categoryWrapper.hidden = !hasCategories;

    if (categoryChartInstance) {
      categoryChartInstance.destroy();
      categoryChartInstance = null;
    }

    if (!hasCategories) return;

    const labels = entries.map(([k]) => k);
    const values = entries.map(([, v]) => Number(v));
    const palette = [
      "#10b981", "#0b132b", "#3b82f6", "#f59e0b", "#ef4444",
      "#8b5cf6", "#14b8a6", "#f97316", "#64748b", "#ec4899"
    ];

    categoryChartInstance = new Chart(categoryCanvas, {
      type: "doughnut",
      data: {
        labels: labels.map((name, idx) => `${name} (${formatMoney(values[idx])})`),
        datasets: [
          {
            data: values,
            backgroundColor: labels.map((_, idx) => palette[idx % palette.length]),
            borderColor: "#ffffff",
            borderWidth: 2
          }
        ]
      },
      options: {
        responsive: true,
        maintainAspectRatio: false,
        cutout: "62%",
        plugins: {
          legend: {
            position: "bottom",
            labels: { boxWidth: 12, padding: 12, color: "#334155" }
          },
          tooltip: {
            callbacks: {
              label: (ctx) => `${labels[ctx.dataIndex]}: ${formatMoney(ctx.parsed)}`
            }
          }
        }
      }
    });
  }

  async function loadAnalytics() {
    const params = buildQueryParams();
    if (periodSelect && periodSelect.value === "custom") {
      if (!fromDateInput.value || !toDateInput.value) {
        showNotice("Please select both Start Date and End Date for a custom range.", "error");
        return;
      }
    }

    try {
      showNotice("", "info");
      if (rangeLabel) rangeLabel.textContent = "Loading analytics...";

      const resp = await fetch(`${ctxPath}/api/analytics?${params.toString()}`, {
        credentials: "same-origin"
      });
      if (resp.status === 401) {
        window.location.href = `${ctxPath}/login.jsp`;
        return;
      }
      const data = await resp.json();
      if (!resp.ok) {
        showNotice(data.error || "Unable to load analytics.", "error");
        return;
      }

      updateSummaryCards(data);
      renderMonthlyChart(data.monthlyLabels || [], data.monthlyIncome || [], data.monthlyExpense || []);
      renderCategoryChart(data.categoryBreakdown || {});
    } catch (err) {
      showNotice("Network error while loading analytics.", "error");
    }
  }

  async function generateInsights() {
    if (isGeneratingInsights || !insightsBtn) return;

    const params = buildQueryParams();
    params.set("csrfToken", insightsCsrf ? insightsCsrf.value : "");

    isGeneratingInsights = true;
    insightsBtn.disabled = true;
    insightsBtn.textContent = "Generating...";
    if (insightsStatus) {
      insightsStatus.className = "notice-banner is-visible notice-info";
      insightsStatus.textContent = "Analyzing your aggregated summary...";
    }

    try {
      const resp = await fetch(`${ctxPath}/api/insights`, {
        method: "POST",
        headers: { "Content-Type": "application/x-www-form-urlencoded;charset=UTF-8" },
        body: params.toString(),
        credentials: "same-origin"
      });

      if (resp.status === 401) {
        window.location.href = `${ctxPath}/login.jsp`;
        return;
      }

      const data = await resp.json();
      if (!resp.ok) {
        if (insightsStatus) {
          insightsStatus.className = "notice-banner is-visible notice-error";
          insightsStatus.textContent = data.error || "Could not generate insights.";
        }
        return;
      }

      if (insightsDisclaimer && data.disclaimer) {
        insightsDisclaimer.textContent = data.disclaimer;
      }

      if (!data.configured || !data.success) {
        if (insightsStatus) {
          insightsStatus.className = "notice-banner is-visible notice-info";
          insightsStatus.textContent = data.statusMessage || "AI Insights temporarily unavailable.";
        }
        if (insightsContent && !data.configured) {
          insightsContent.textContent =
            "Set the GEMINI_API_KEY environment variable on your Tomcat server and restart Tomcat to enable AI-generated insights.";
        }
        return;
      }

      if (insightsStatus) {
        insightsStatus.className = "notice-banner is-visible notice-success";
        insightsStatus.textContent = data.statusMessage || "Insights ready.";
      }
      if (insightsContent) {
        // Use textContent strictly so AI output is never interpreted as HTML
        insightsContent.textContent = data.insightsText || "";
      }
    } catch (err) {
      if (insightsStatus) {
        insightsStatus.className = "notice-banner is-visible notice-error";
        insightsStatus.textContent = "Network error while contacting Smart Insights service.";
      }
    } finally {
      isGeneratingInsights = false;
      insightsBtn.disabled = false;
      insightsBtn.textContent = "Generate Insights";
    }
  }

  if (periodSelect) {
    periodSelect.addEventListener("change", () => {
      toggleCustomDateInputs();
      if (periodSelect.value !== "custom") {
        loadAnalytics();
      }
    });
  }

  if (applyPeriodBtn) {
    applyPeriodBtn.addEventListener("click", loadAnalytics);
  }

  if (insightsBtn) {
    insightsBtn.addEventListener("click", generateInsights);
  }

  toggleCustomDateInputs();
  loadAnalytics();
});
