
document.addEventListener("DOMContentLoaded", function () {
    "use strict";

    const panel = document.getElementById("kcReschedulePanel");
    if (!panel) return;

    const bookingId = panel.dataset.bookingId;
    const bookingStatus = panel.dataset.bookingStatus || "";
    const appointmentManagementOpen =
        panel.dataset.appointmentManagementOpen === "true";
    const appointmentStart = panel.dataset.appointmentStart || "";
    const rescheduleStatus = panel.dataset.rescheduleStatus || "";
    const requestedBy = panel.dataset.requestedBy || "";
    const proposedStart = panel.dataset.proposedStart || "";
    const proposedEnd = panel.dataset.proposedEnd || "";
    const rescheduleReason = panel.dataset.rescheduleReason || "";

    const elements = {
        confirmedTime: document.getElementById("kcRescheduleConfirmedTime"),
        proposalInfo: document.getElementById("kcRescheduleProposalInfo"),
        proposalTitle: document.getElementById("kcRescheduleProposalTitle"),
        proposalSubtitle: document.getElementById("kcRescheduleProposalSubtitle"),
        proposedTime: document.getElementById("kcRescheduleProposedTime"),
        proposalReason: document.getElementById("kcRescheduleProposalReason"),
        decisionActions: document.getElementById("kcRescheduleDecisionActions"),
        approve: document.getElementById("kcRescheduleApprove"),
        reject: document.getElementById("kcRescheduleReject"),
        outcome: document.getElementById("kcRescheduleOutcome"),
        requestArea: document.getElementById("kcRescheduleRequestArea"),
        form: document.getElementById("kcRescheduleForm"),
        start: document.getElementById("kcRescheduleStart"),
        end: document.getElementById("kcRescheduleEnd"),
        reason: document.getElementById("kcRescheduleReason"),
        submit: document.getElementById("kcRescheduleSubmit"),
        formError: document.getElementById("kcRescheduleFormError"),
        generalMessage: document.getElementById("kcRescheduleGeneralMessage")
    };

    function csrfHeaders() {
        const token = document.querySelector('meta[name="_csrf"]')?.content;
        const header = document.querySelector('meta[name="_csrf_header"]')?.content;

        return token && header ? { [header]: token } : {};
    }

    function parseDate(value) {
        if (!value) return null;

        // LocalDateTime values from the backend have no timezone suffix.
        // Treat them as local browser time, matching the appointment UI.
        const normalized = String(value).replace(" ", "T");
        const date = new Date(normalized);

        return Number.isNaN(date.getTime()) ? null : date;
    }

    function formatDateTime(value) {
        const date = parseDate(value);
        if (!date) return "Not available";

        return new Intl.DateTimeFormat("en-IN", {
            day: "2-digit",
            month: "long",
            year: "numeric",
            hour: "2-digit",
            minute: "2-digit",
            hour12: true
        }).format(date);
    }

    function showMessage(element, message) {
        element.textContent = message;
        element.hidden = false;
    }

    function hideMessage(element) {
        element.textContent = "";
        element.hidden = true;
    }

    function setBusy(button, busy, busyText, normalText) {
        button.disabled = busy;
        button.dataset.normalText = normalText;

        if (busy) {
            button.textContent = busyText;
        } else {
            button.textContent = normalText;
        }
    }

    async function readResponse(response) {
        const data = await response.json().catch(() => ({}));

        if (!response.ok) {
            throw new Error(
                data.message ||
                data.error ||
                "The request could not be completed. Please try again."
            );
        }

        return data;
    }

    function isFutureAppointment(value) {
        const date = parseDate(value);
        return date !== null && date.getTime() > Date.now();
    }

    function localDateTimeValue(value) {
        const date = parseDate(value);
        if (!date) return "";

        const pad = number => String(number).padStart(2, "0");

        return date.getFullYear() + "-" +
            pad(date.getMonth() + 1) + "-" +
            pad(date.getDate()) + "T" +
            pad(date.getHours()) + ":" +
            pad(date.getMinutes());
    }

    function toBackendDateTime(value) {
        return value.length === 16 ? value + ":00" : value;
    }

    function initialize() {
        elements.confirmedTime.textContent =
            formatDateTime(appointmentStart);

        const isAccepted = bookingStatus === "ACCEPTED";
        const originalAppointmentIsFuture =
            isFutureAppointment(appointmentStart);

        const hasPendingProposal =
            rescheduleStatus === "PENDING";

        const isWorkerProposal =
            hasPendingProposal && requestedBy === "WORKER";

        const isCustomerProposal =
            hasPendingProposal && requestedBy === "CUSTOMER";

        if (hasPendingProposal) {
            elements.proposalInfo.hidden = false;

            elements.proposalTitle.textContent =
                isWorkerProposal
                    ? "Your professional proposed a new time"
                    : "Your rescheduling request is awaiting a response";

            elements.proposalSubtitle.textContent =
                isWorkerProposal
                    ? "Please review and respond to this proposal."
                    : "The confirmed appointment remains unchanged until your professional responds.";

            elements.proposedTime.textContent =
                formatDateTime(proposedStart) +
                " – " +
                formatDateTime(proposedEnd);

            elements.proposalReason.textContent =
                rescheduleReason || "No reason was provided.";

            // Only the customer can respond to a worker's proposal.
            elements.decisionActions.hidden =
                !isWorkerProposal || !appointmentManagementOpen;

            // Do not allow another request while a proposal is pending.
            elements.requestArea.hidden = true;

            return;
        }

        if (rescheduleStatus === "APPROVED") {
            showMessage(
                elements.outcome,
                "The rescheduling proposal was approved. The confirmed appointment now reflects the agreed time."
            );
            elements.outcome.hidden = false;
        } else if (rescheduleStatus === "REJECTED") {
            showMessage(
                elements.outcome,
                "The rescheduling proposal was rejected. Your original confirmed appointment remains unchanged."
            );
            elements.outcome.hidden = false;
        }

        // Only accepted bookings with future appointments can be proposed.
        elements.requestArea.hidden =
            !(isAccepted && originalAppointmentIsFuture
                && appointmentManagementOpen);
    }

    async function submitProposal(event) {
        event.preventDefault();

        hideMessage(elements.formError);

        const startValue = elements.start.value;
        const endValue = elements.end.value;
        const reason = elements.reason.value.trim();

        if (!startValue || !endValue || !reason) {
            showMessage(
                elements.formError,
                "Please complete both date/time fields and provide a reason."
            );
            return;
        }

        const startDate = new Date(startValue);
        const endDate = new Date(endValue);
        const now = new Date();

        if (Number.isNaN(startDate.getTime()) ||
            Number.isNaN(endDate.getTime())) {
            showMessage(
                elements.formError,
                "Please enter valid appointment dates and times."
            );
            return;
        }

        if (startDate.getTime() <= now.getTime()) {
            showMessage(
                elements.formError,
                "The proposed appointment must be in the future."
            );
            return;
        }

        if (endDate.getTime() <= startDate.getTime()) {
            showMessage(
                elements.formError,
                "The proposed end time must be after the proposed start time."
            );
            return;
        }

        if (reason.length > 1000) {
            showMessage(
                elements.formError,
                "Your reason cannot exceed 1000 characters."
            );
            return;
        }

        elements.submit.disabled = true;
        elements.submit.innerHTML =
            '<i class="bi bi-hourglass-split"></i> Sending request...';

        try {
            const response = await fetch(
                `/customer/api/bookings/${encodeURIComponent(bookingId)}/reschedule`,
                {
                    method: "POST",
                    credentials: "same-origin",
                    headers: {
                        "Content-Type": "application/json",
                        "Accept": "application/json",
                        ...csrfHeaders()
                    },
                    body: JSON.stringify({
                        proposedStartDateTime:
                            toBackendDateTime(startValue),
                        proposedEndDateTime:
                            toBackendDateTime(endValue),
                        reason: reason
                    })
                }
            );

            await readResponse(response);

            showMessage(
                elements.generalMessage,
                "Your rescheduling proposal has been sent to your professional."
            );

            window.location.reload();

        } catch (error) {
            showMessage(
                elements.formError,
                error.message || "Unable to send your rescheduling request."
            );
        } finally {
            elements.submit.disabled = false;
            elements.submit.innerHTML =
                '<i class="bi bi-calendar2-plus"></i> Send rescheduling request';
        }
    }

    async function respondToProposal(approved) {
        hideMessage(elements.generalMessage);

        const button = approved ? elements.approve : elements.reject;
        const originalText = approved
            ? "Approve new time"
            : "Reject proposal";

        button.disabled = true;
        elements.approve.disabled = true;
        elements.reject.disabled = true;

        button.textContent = approved
            ? "Approving..."
            : "Rejecting...";

        try {
            const response = await fetch(
                `/customer/api/bookings/${encodeURIComponent(bookingId)}/reschedule/respond`,
                {
                    method: "PATCH",
                    credentials: "same-origin",
                    headers: {
                        "Content-Type": "application/json",
                        "Accept": "application/json",
                        ...csrfHeaders()
                    },
                    body: JSON.stringify({
                        approved: approved,
                        responseReason: approved
                            ? "Customer approved the proposed appointment."
                            : "Customer rejected the proposed appointment."
                    })
                }
            );

            await readResponse(response);

            showMessage(
                elements.generalMessage,
                approved
                    ? "You approved the new appointment time."
                    : "You rejected the proposed appointment time."
            );

            window.location.reload();

        } catch (error) {
            showMessage(
                elements.generalMessage,
                error.message || "Your response could not be submitted."
            );

            elements.approve.disabled = false;
            elements.reject.disabled = false;
            button.textContent = originalText;
        }
    }

    elements.form.addEventListener("submit", submitProposal);

    elements.approve.addEventListener("click", function () {
        respondToProposal(true);
    });

    elements.reject.addEventListener("click", function () {
        respondToProposal(false);
    });

    // Prevent selecting a proposed start time in the past.
    function updateMinimumStart() {
        const now = new Date();
        const pad = number => String(number).padStart(2, "0");

        elements.start.min =
            now.getFullYear() + "-" +
            pad(now.getMonth() + 1) + "-" +
            pad(now.getDate()) + "T" +
            pad(now.getHours()) + ":" +
            pad(now.getMinutes());
    }

    updateMinimumStart();

    elements.start.addEventListener("change", function () {
        elements.end.min = elements.start.value;
    });

    initialize();
});
