// SmartSpend All Transactions Search & Filter (Demo-only browser sample data)

document.addEventListener("DOMContentLoaded", () => {
  const searchInput = document.getElementById("searchTransactions");
  const categorySelect = document.getElementById("filterCategory");
  const typeSelect = document.getElementById("filterType");
  const tableBody = document.getElementById("transactionsTableBody");
  const emptyState = document.getElementById("emptyTransactionsState");
  const resultCount = document.getElementById("transactionCount");

  if (!searchInput || !categorySelect || !typeSelect || !tableBody) {
    return;
  }

  const rows = Array.from(tableBody.querySelectorAll("tr"));

  function applyFilters() {
    const query = searchInput.value.trim().toLowerCase();
    const selectedCategory = categorySelect.value;
    const selectedType = typeSelect.value;

    let visibleCount = 0;

    rows.forEach((row) => {
      const name = (row.dataset.name || "").toLowerCase();
      const category = row.dataset.category || "";
      const type = row.dataset.type || "";
      const dateText = (row.dataset.date || "").toLowerCase();

      const matchesSearch =
        !query ||
        name.includes(query) ||
        category.toLowerCase().includes(query) ||
        dateText.includes(query);

      const matchesCategory =
        selectedCategory === "All" || category === selectedCategory;

      const matchesType = selectedType === "All" || type === selectedType;

      const isVisible = matchesSearch && matchesCategory && matchesType;
      row.style.display = isVisible ? "" : "none";

      if (isVisible) {
        visibleCount += 1;
      }
    });

    if (emptyState) {
      emptyState.style.display = visibleCount === 0 ? "block" : "none";
    }

    if (resultCount) {
      resultCount.textContent = `Showing ${visibleCount} of ${rows.length} sample transactions`;
    }
  }

  searchInput.addEventListener("input", applyFilters);
  categorySelect.addEventListener("change", applyFilters);
  typeSelect.addEventListener("change", applyFilters);

  applyFilters();
});
