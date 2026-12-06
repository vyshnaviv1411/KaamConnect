(function () {
    "use strict";

    document.addEventListener("DOMContentLoaded", function () {
        const forms = document.querySelectorAll(
            ".kc-admin-dashboard form[method='post']");

        forms.forEach(function (form) {
            form.addEventListener("submit", function (event) {
                if (form.dataset.submitting === "true") {
                    event.preventDefault();
                    return;
                }

                const message = form.dataset.confirm;
                if (message && !window.confirm(message)) {
                    event.preventDefault();
                    return;
                }

                form.dataset.submitting = "true";
                form.querySelectorAll("button[type='submit']").forEach(
                    function (button) {
                        button.disabled = true;
                        button.setAttribute("aria-busy", "true");
                    });
            });
        });

        const overview = document.querySelector(
            ".kc-admin-dashboard .kc-admin-overview");
        if (!overview) {
            return;
        }

        const reducedMotion = window.matchMedia(
            "(prefers-reduced-motion: reduce)").matches;
        const numberFormatter = new Intl.NumberFormat(undefined, {
            maximumFractionDigits: 0
        });

        overview.querySelectorAll("[data-count-up]").forEach(function (element) {
            const rawTarget = element.dataset.countUp;
            if (!rawTarget || rawTarget.trim() === "") {
                return;
            }

            const target = Number(rawTarget);
            if (!Number.isFinite(target) || target < 0) {
                return;
            }

            if (reducedMotion) {
                element.textContent = numberFormatter.format(target);
                return;
            }

            const startTime = performance.now();
            const duration = 650;
            function updateCount(now) {
                const progress = Math.min((now - startTime) / duration, 1);
                const easedProgress = 1 - Math.pow(1 - progress, 3);
                element.textContent = numberFormatter.format(
                    Math.round(target * easedProgress));
                if (progress < 1) {
                    window.requestAnimationFrame(updateCount);
                }
            }
            window.requestAnimationFrame(updateCount);
        });

        overview.querySelectorAll(".kc-admin-bar-chart").forEach(
            function (chart) {
                const rows = Array.from(
                    chart.querySelectorAll("[data-admin-bar-row]"));
                const values = rows.map(function (row) {
                    return Number(row.dataset.value);
                }).filter(function (value) {
                    return Number.isFinite(value) && value >= 0;
                });
                const maximum = Math.max.apply(null, values);
                if (maximum <= 0) {
                    return;
                }

                rows.forEach(function (row) {
                    const value = Number(row.dataset.value);
                    const fill = row.querySelector(".kc-admin-bar-track i");
                    if (!fill || !Number.isFinite(value) || value < 0) {
                        return;
                    }

                    const width = (value / maximum) * 100;
                    fill.style.width = reducedMotion ? width + "%" : "0%";
                    if (!reducedMotion) {
                        window.requestAnimationFrame(function () {
                            fill.style.width = width + "%";
                        });
                    }
                });
            });
    });
})();
