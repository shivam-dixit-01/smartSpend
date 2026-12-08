// SmartSpend Dashboard Charts (Chart.js with sample/demo data)

document.addEventListener("DOMContentLoaded", () => {
  if (typeof Chart === "undefined") {
    return;
  }

  const formatRupees = (value) => `₹${Number(value).toLocaleString("en-IN")}`;

  // Stage 6: Monthly Overview Bar Chart (July - December demo expenses)
  const monthlyCanvas = document.getElementById("monthlyOverviewChart");
  if (monthlyCanvas) {
    new Chart(monthlyCanvas, {
      type: "bar",
      data: {
        labels: ["July", "August", "September", "October", "November", "December"],
        datasets: [
          {
            label: "Monthly Expenses (Demo ₹)",
            data: [4000, 5500, 3800, 6000, 4500, 5200],
            backgroundColor: "#10b981",
            hoverBackgroundColor: "#059669",
            borderRadius: 6,
            maxBarThickness: 42
          }
        ]
      },
      options: {
        responsive: true,
        maintainAspectRatio: false,
        plugins: {
          legend: {
            display: false
          },
          tooltip: {
            callbacks: {
              label: (ctx) => `Expenses: ${formatRupees(ctx.parsed.y)}`
            }
          }
        },
        scales: {
          y: {
            beginAtZero: true,
            ticks: {
              callback: (value) => formatRupees(value)
            },
            grid: {
              color: "#e2e8f0"
            }
          },
          x: {
            grid: {
              display: false
            }
          }
        }
      }
    });
  }

  // Stage 7: Expense Breakdown Doughnut Chart (Total = ₹8,800)
  const breakdownCanvas = document.getElementById("expenseBreakdownChart");
  if (breakdownCanvas) {
    const categories = ["Food", "Shopping", "Bills", "Travel", "Entertainment"];
    const amounts = [3000, 2500, 1500, 1000, 800];

    new Chart(breakdownCanvas, {
      type: "doughnut",
      data: {
        labels: categories.map((name, index) => `${name} (${formatRupees(amounts[index])})`),
        datasets: [
          {
            data: amounts,
            backgroundColor: [
              "#10b981",
              "#0b132b",
              "#3b82f6",
              "#f59e0b",
              "#ef4444"
            ],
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
            labels: {
              boxWidth: 12,
              padding: 12,
              color: "#334155"
            }
          },
          tooltip: {
            callbacks: {
              label: (ctx) => `${categories[ctx.dataIndex]}: ${formatRupees(ctx.parsed)}`
            }
          }
        }
      }
    });
  }
});
