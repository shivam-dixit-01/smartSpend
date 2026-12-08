// SmartSpend Transactions UI interactions (Delete confirmation)

document.addEventListener("DOMContentLoaded", () => {
  document.querySelectorAll(".delete-tx-form").forEach((form) => {
    form.addEventListener("submit", (event) => {
      const confirmed = window.confirm("Are you sure you want to delete this transaction?");
      if (!confirmed) {
        event.preventDefault();
      }
    });
  });
});
