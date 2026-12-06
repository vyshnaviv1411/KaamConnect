
/* =========================================================
   KAAMCONNECT - DASHBOARD INTERACTIONS
   ========================================================= */

document.addEventListener("DOMContentLoaded", function () {
    document.querySelectorAll(".kc-profile-avatar-image").forEach(function (image) {
        const fallback = image.parentElement
            ? image.parentElement.querySelector(".kc-profile-avatar-fallback")
            : null;

        image.addEventListener("load", function () {
            if (fallback) {
                fallback.hidden = true;
            }
        }, { once: true });

        image.addEventListener("error", function () {
            image.hidden = true;
            if (fallback) {
                fallback.hidden = false;
            }
        }, { once: true });

        if (image.complete) {
            if (image.naturalWidth > 0) {
                if (fallback) {
                    fallback.hidden = true;
                }
            } else {
                image.dispatchEvent(new Event("error"));
            }
        }
    });

    const toggle = document.getElementById("kcNotificationToggle");
        const panel = document.getElementById("kcNotificationPanel");
        const count = document.getElementById("kcNotificationCount");
        const unread = document.getElementById("kcNotificationUnread");
        const items = document.getElementById("kcNotificationItems");
        const markAll = document.getElementById("kcNotificationMarkAll");
        if (!toggle || !panel || !count || !unread || !items || !markAll) {
            return;
        }

        function safeText(value) {
            return typeof value === "string" ? value : "";
        }

        function csrfHeaders() {
            const topbar = document.querySelector(".kc-dashboard-topbar");
            const token = topbar?.dataset.csrfToken;
            const header = topbar?.dataset.csrfHeader;
            return token && header ? { [header]: token } : {};
        }

        function destination(item) {
            const role = document.querySelector(".kc-profile-details small")?.textContent
                ?.trim().toUpperCase();
            const id = encodeURIComponent(item.relatedId ?? "");
            if (item.relatedType === "SUPPORT_REQUEST") {
                return role === "ADMIN"
                    ? "/admin/assistance"
                    : `/${role.toLowerCase()}/assistance`;
            }
            switch (item.type) {
                case "BOOKING":
                    return role === "CUSTOMER"
                        ? `/customer/bookings/${id}`
                        : "/worker/dashboard?tab=requests";
                case "INSPECTION":
                    return role === "CUSTOMER"
                        ? `/customer/inspections/${id}`
                        : "/worker/dashboard?tab=inspections";
                case "QUOTATION":
                    return role === "CUSTOMER"
                        ? `/customer/quotations/${id}`
                        : "/worker/dashboard?tab=quotations";
                case "JOB":
                    return role === "CUSTOMER"
                        ? `/customer/repair-jobs/${id}`
                        : "/worker/dashboard?tab=active-jobs";
                case "OPPORTUNITY":
                    return role === "CUSTOMER"
                        ? `/customer/jobs/${id}`
                        : "/worker/dashboard?tab=opportunities";
                case "TRAVEL_ORIGIN":
                    return role === "ADMIN"
                        ? "/admin/dashboard?tab=travel-origin"
                        : "/worker/dashboard?tab=travel";
                case "VERIFICATION":
                    return role === "ADMIN"
                        ? "/admin/dashboard?tab=identity"
                        : "/worker/dashboard?tab=verification";
                case "COMPLAINT":
                    return role === "ADMIN"
                        ? "/admin/dashboard?tab=complaints"
                        : role === "WORKER"
                            ? "/worker/dashboard?tab=reviews"
                            : "/customer/dashboard?tab=complaints";
                default:
                    return `/${role.toLowerCase()}/dashboard`;
            }
        }

        function render(data) {
            const unreadCount = Number(data.unreadCount) || 0;
            count.textContent = unreadCount > 99 ? "99+" : String(unreadCount);
            count.hidden = unreadCount === 0;
            unread.textContent = unreadCount === 1
                ? "1 unread"
                : `${unreadCount} unread`;

            const rows = Array.isArray(data.items) ? data.items : [];
            if (rows.length === 0) {
                items.innerHTML =
                    '<p class="kc-notification-message">You have no notifications yet.</p>';
                return;
            }

            items.replaceChildren(...rows.map((item) => {
                const link = document.createElement("a");
                link.className = `kc-notification-item${item.read ? "" : " is-unread"}`;
                link.href = destination(item);
                link.dataset.notificationId = String(item.notificationId);
                const title = document.createElement("strong");
                title.textContent = safeText(item.title);
                const message = document.createElement("span");
                message.textContent = safeText(item.message);
                const time = document.createElement("time");
                time.textContent = safeText(item.createdAt);
                link.append(title, message, time);
                return link;
            }));
        }

        async function refresh() {
            items.innerHTML =
                '<p class="kc-notification-message">Loading notifications…</p>';
            try {
                const response = await fetch("/dashboard/notifications/api", {
                    headers: { Accept: "application/json" },
                    credentials: "same-origin"
                });
                if (!response.ok) {
                    throw new Error("Unable to load notifications.");
                }
                render(await response.json());
            } catch (_error) {
                items.innerHTML =
                    '<p class="kc-notification-message">Notifications could not be loaded. Try again later.</p>';
                unread.textContent = "Unavailable";
            }
        }

        toggle.addEventListener("click", async () => {
            const open = panel.hidden;
            panel.hidden = !open;
            toggle.setAttribute("aria-expanded", String(open));
            if (open) {
                await refresh();
            }
        });

        items.addEventListener("click", async (event) => {
            const link = event.target.closest("[data-notification-id]");
            if (link && link.classList.contains("is-unread")) {
                event.preventDefault();
                try {
                    const response = await fetch(
                        `/dashboard/notifications/${encodeURIComponent(link.dataset.notificationId)}/read`,
                        {
                            method: "POST",
                            credentials: "same-origin",
                            headers: csrfHeaders()
                        }
                    );
                    if (!response.ok) {
                        throw new Error("Unable to mark the notification as read.");
                    }
                    window.location.assign(link.href);
                } catch (_error) {
                    unread.textContent = "Could not update notification";
                }
            }
        });

        markAll.addEventListener("click", async () => {
            try {
                const response = await fetch("/dashboard/notifications/read-all", {
                    method: "POST",
                    credentials: "same-origin",
                    headers: csrfHeaders()
                });
                if (!response.ok) {
                    throw new Error("Unable to mark notifications as read.");
                }
                await refresh();
            } catch (_error) {
                unread.textContent = "Could not update notifications";
            }
        });

        const historyMarkAll =
            document.getElementById("kcNotificationHistoryMarkAll");
        if (historyMarkAll) {
            historyMarkAll.addEventListener("click", async () => {
                try {
                    const response = await fetch(
                        "/dashboard/notifications/read-all",
                        {
                            method: "POST",
                            credentials: "same-origin",
                            headers: csrfHeaders()
                        }
                    );
                    if (!response.ok) {
                        throw new Error("Unable to mark notifications as read.");
                    }
                    window.location.reload();
                } catch (_error) {
                    historyMarkAll.textContent =
                        "Could not update notifications";
                }
            });
        }

        document.querySelectorAll(".kc-notification-history-read")
            .forEach((button) => {
                button.addEventListener("click", async () => {
                    const id = button.dataset.notificationId;
                    try {
                        const response = await fetch(
                            `/dashboard/notifications/${encodeURIComponent(id)}/read`,
                            {
                                method: "POST",
                                credentials: "same-origin",
                                headers: csrfHeaders()
                            }
                        );
                        if (!response.ok) {
                            throw new Error("Unable to update notification.");
                        }
                        window.location.reload();
                    } catch (_error) {
                        button.textContent = "Could not update";
                    }
                });
    });
});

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
