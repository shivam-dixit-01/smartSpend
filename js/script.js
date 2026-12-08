// SmartSpend shared frontend script (sidebar toggle + placeholder notices)

document.addEventListener("DOMContentLoaded", () => {
  const sidebar = document.getElementById("sidebar");
  const sidebarToggle = document.getElementById("sidebarToggle");
  const sidebarOverlay = document.getElementById("sidebarOverlay");

  function setSidebarOpen(isOpen) {
    if (!sidebar || !sidebarToggle || !sidebarOverlay) return;
    sidebar.classList.toggle("is-open", isOpen);
    sidebarOverlay.classList.toggle("is-visible", isOpen);
    sidebarToggle.setAttribute("aria-expanded", String(isOpen));
  }

  if (sidebar && sidebarToggle && sidebarOverlay) {
    sidebarToggle.addEventListener("click", () => {
      const isOpen = !sidebar.classList.contains("is-open");
      setSidebarOpen(isOpen);
    });

    sidebarOverlay.addEventListener("click", () => {
      setSidebarOpen(false);
    });

    document.addEventListener("keydown", (event) => {
      if (event.key === "Escape" && sidebar.classList.contains("is-open")) {
        setSidebarOpen(false);
      }
    });
  }

  // Show a clear message for placeholder sidebar items (Reports, AI Insights, Settings)
  const placeholderLinks = document.querySelectorAll("[data-placeholder]");
  const pageNotice = document.getElementById("pageNotice");

  placeholderLinks.forEach((link) => {
    link.addEventListener("click", (event) => {
      event.preventDefault();
      const featureName = link.getAttribute("data-placeholder") || "This feature";
      setSidebarOpen(false);

      if (pageNotice) {
        pageNotice.textContent = `${featureName} is planned for an upcoming stage (frontend prototype only).`;
        pageNotice.className = "notice-banner notice-info is-visible";
        pageNotice.scrollIntoView({ behavior: "smooth", block: "nearest" });
      }
    });
  });
});
