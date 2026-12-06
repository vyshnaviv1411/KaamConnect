document.addEventListener("DOMContentLoaded", function () {
    document.querySelectorAll(".kc-notification-history-time").forEach(function (time) {
        const value = time.dataset.notificationDate;
        if (typeof value !== "string" || value.trim() === "") {
            time.textContent = "Date unavailable";
            return;
        }

        const date = new Date(value.replace(" ", "T"));
        if (Number.isNaN(date.getTime())) {
            time.textContent = "Date unavailable";
            return;
        }

        time.textContent = new Intl.DateTimeFormat("en-IN", {
            day: "2-digit",
            month: "short",
            year: "numeric",
            hour: "2-digit",
            minute: "2-digit",
            hour12: true
        }).format(date);
    });
});
