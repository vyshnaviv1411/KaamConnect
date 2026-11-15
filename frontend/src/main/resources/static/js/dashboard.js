
/* =========================================================
   KAAMCONNECT - DASHBOARD INTERACTIONS
   ========================================================= */
   /* =========================================================
      KAAMCONNECT - SHARED LIGHT / DARK THEME
      ========================================================= */

   document.addEventListener("DOMContentLoaded", function () {

       const themeButton = document.getElementById("kcThemeToggle");
       const themeIcon = document.getElementById("kcThemeIcon");
       const themeLabel = document.getElementById("kcThemeLabel");

       const storageKey = "kaamconnect-dashboard-theme";

       function getPreferredTheme() {
           const savedTheme = localStorage.getItem(storageKey);

           if (savedTheme === "light" || savedTheme === "dark") {
               return savedTheme;
           }

           return window.matchMedia &&
                  window.matchMedia("(prefers-color-scheme: dark)").matches
               ? "dark"
               : "light";
       }

       function applyTheme(theme) {

           document.documentElement.setAttribute("data-kc-theme", theme);

           if (themeButton && themeIcon && themeLabel) {

               const isDark = theme === "dark";

               themeIcon.className = isDark
                   ? "bi bi-sun-fill"
                   : "bi bi-moon-stars-fill";

               const label = isDark
                   ? "Switch to light mode"
                   : "Switch to dark mode";

               themeButton.setAttribute("aria-label", label);
               themeButton.setAttribute("title", label);
               themeLabel.textContent = label;
           }
       }

       applyTheme(getPreferredTheme());

       if (themeButton) {
           themeButton.addEventListener("click", function () {

               const currentTheme =
                   document.documentElement.getAttribute("data-kc-theme");

               const nextTheme =
                   currentTheme === "dark" ? "light" : "dark";

               localStorage.setItem(storageKey, nextTheme);
               applyTheme(nextTheme);
           });
       }

   });
document.addEventListener("DOMContentLoaded", function () {

    const sidebar = document.getElementById("kcDashboardSidebar");
    const openButton = document.getElementById("kcSidebarToggle");
    const closeButton = document.getElementById("kcSidebarClose");
    const overlay = document.getElementById("kcDashboardOverlay");

    if (!sidebar) {
        return;
    }

    function openSidebar() {

        sidebar.classList.add("is-open");

        if (overlay) {
            overlay.classList.add("is-visible");
        }

        if (openButton) {
            openButton.setAttribute("aria-expanded", "true");
        }

        document.body.style.overflow = "hidden";
    }

    function closeSidebar() {

        sidebar.classList.remove("is-open");

        if (overlay) {
            overlay.classList.remove("is-visible");
        }

        if (openButton) {
            openButton.setAttribute("aria-expanded", "false");
        }

        document.body.style.overflow = "";
    }

    if (openButton) {
        openButton.addEventListener("click", openSidebar);
    }

    if (closeButton) {
        closeButton.addEventListener("click", closeSidebar);
    }

    if (overlay) {
        overlay.addEventListener("click", closeSidebar);
    }

    // Close sidebar after selecting a navigation item on mobile.
    sidebar.querySelectorAll(".kc-sidebar-link").forEach(function (link) {

        link.addEventListener("click", function () {

            if (window.innerWidth <= 850) {
                closeSidebar();
            }

        });

    });

    // Escape key closes the mobile sidebar.
    document.addEventListener("keydown", function (event) {

        if (event.key === "Escape") {
            closeSidebar();

            document.querySelectorAll(".kc-profile-menu[open]")
                .forEach(function (menu) {
                    menu.removeAttribute("open");
                });
        }

    });

    // Close profile menu when clicking outside it.
    document.addEventListener("click", function (event) {

        document.querySelectorAll(".kc-profile-menu[open]")
            .forEach(function (menu) {

                if (!menu.contains(event.target)) {
                    menu.removeAttribute("open");
                }

            });

    });

    // Reset mobile navigation when returning to desktop.
    window.addEventListener("resize", function () {

        if (window.innerWidth > 850) {
            closeSidebar();
        }

    });

});
