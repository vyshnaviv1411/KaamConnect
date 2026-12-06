document.addEventListener("DOMContentLoaded", function () {
    document.querySelectorAll(".kc-worker-dashboard form").forEach(function (form) {
        form.addEventListener("submit", function (event) {
            const submitter = event.submitter;
            const confirmMessage = form.dataset.confirm
                || (submitter && submitter.dataset.confirm);
            if (confirmMessage) {
                const language = document.documentElement.lang;
                const localizedMessage = form.getAttribute(
                    "data-confirm-" + language)
                    || (submitter && submitter.getAttribute(
                        "data-confirm-" + language));
                if (!window.confirm(
                    localizedMessage || confirmMessage)) {
                    event.preventDefault();
                    return;
                }
            }

            form.querySelectorAll('button[type="submit"]')
                .forEach(button => button.disabled = true);
        });
    });

    document.querySelectorAll("[data-charge-item-add]").forEach(function (button) {
        button.addEventListener("click", function () {
            const form = button.closest("form");
            const row = form && form.querySelector("[data-charge-item-row]");
            if (!row) return;

            const copy = row.cloneNode(true);
            copy.querySelectorAll("input").forEach(input => input.value = "");
            row.parentNode.insertBefore(copy, button);
        });
    });
});
