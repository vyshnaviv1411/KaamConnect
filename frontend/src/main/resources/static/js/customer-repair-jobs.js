/* =========================================================
   KAAMCONNECT - CUSTOMER REPAIR JOB WORKSPACE
========================================================= */

document.addEventListener("DOMContentLoaded", () => {

    const messageBox = document.getElementById("repairJobMessage");

    function showMessage(message, isError = false) {

        if (!messageBox) return;

        messageBox.hidden = false;
        messageBox.textContent = message;

        messageBox.classList.toggle("error", isError);
        messageBox.classList.toggle("success", !isError);

        messageBox.scrollIntoView({
            behavior: "smooth",
            block: "center"
        });
    }

    function getCsrfHeaders() {

        const token = document.querySelector('meta[name="_csrf"]')?.content;
        const header = document.querySelector('meta[name="_csrf_header"]')?.content;

        const headers = {
            "Content-Type": "application/json"
        };

        if (token && header) {
            headers[header] = token;
        }

        return headers;
    }

    async function sendRequest(url, body = {}) {

        const response = await fetch(url, {
            method: "POST",
            headers: getCsrfHeaders(),
            credentials: "same-origin",
            body: JSON.stringify(body)
        });

        const responseText = await response.text();

        let data = {};

        try {
            data = responseText ? JSON.parse(responseText) : {};
        } catch {
            data = { message: responseText };
        }

        if (!response.ok) {
            throw new Error(
                data.message || "The requested action could not be completed."
            );
        }

        return data;
    }

    function setButtonLoading(button, loading) {

        if (!button) return;

        button.disabled = loading;

        if (loading) {
            button.dataset.originalText = button.innerHTML;
            button.innerHTML =
                '<span class="spinner-border spinner-border-sm"></span> Please wait...';
        } else if (button.dataset.originalText) {
            button.innerHTML = button.dataset.originalText;
        }
    }

    function refreshPageAfterSuccess(message) {

        showMessage(message);

        window.setTimeout(() => {
            window.location.reload();
        }, 900);
    }

    // -----------------------------------------------------
    // ACCEPT WORK
    // -----------------------------------------------------

    document.querySelectorAll('[data-repair-action="accept-work"]')
        .forEach(button => {

            button.addEventListener("click", async () => {

                const jobId = button.dataset.jobId;

                const confirmed = window.confirm(
                    "Have you checked the repair and are you satisfied with the completed work?"
                );

                if (!confirmed) return;

                setButtonLoading(button, true);

                try {

                    await sendRequest(
                        `/customer/repair-jobs/${jobId}/work-decision`,
                        {
                            decision: "ACCEPT"
                        }
                    );

                    refreshPageAfterSuccess(
                        "You accepted the completed repair work."
                    );

                } catch (error) {

                    showMessage(error.message, true);
                    setButtonLoading(button, false);
                }
            });
        });

    // -----------------------------------------------------
    // REPORT ISSUE
    // -----------------------------------------------------

    document.querySelectorAll('[data-repair-form="report-issue"]')
        .forEach(form => {

            form.addEventListener("submit", async event => {

                event.preventDefault();

                const jobId = form.dataset.jobId;
                const issueDescription =
                    form.querySelector('[name="issueDescription"]').value.trim();

                if (!issueDescription) {
                    showMessage("Please describe the issue.", true);
                    return;
                }

                if (!window.confirm(
                    "Submit this issue and return the repair job to the worker for rework?"
                )) {
                    return;
                }

                const button = form.querySelector('button[type="submit"]');
                setButtonLoading(button, true);

                try {

                    await sendRequest(
                        `/customer/repair-jobs/${jobId}/work-decision`,
                        {
                            decision: "REPORT_ISSUE",
                            issueDescription: issueDescription
                        }
                    );

                    refreshPageAfterSuccess(
                        "Your issue has been reported. The repair job has been sent back for rework."
                    );

                } catch (error) {

                    showMessage(error.message, true);
                    setButtonLoading(button, false);
                }
            });
        });

    // -----------------------------------------------------
    // CUSTOMER PAYMENT CONFIRMATION
    // -----------------------------------------------------

    document.querySelectorAll('[data-repair-form="customer-payment"]')
        .forEach(form => {

            form.addEventListener("submit", async event => {

                event.preventDefault();

                const jobId = form.dataset.jobId;

                const paymentMethod =
                    form.querySelector('[name="paymentMethod"]').value;

                const amountValue =
                    form.querySelector('[name="amount"]').value;

                const amount = Number(amountValue);

                if (!paymentMethod || !Number.isFinite(amount) || amount <= 0) {
                    showMessage("Enter a valid payment method and amount.", true);
                    return;
                }

                if (!window.confirm(
                    "Confirm that you have actually sent this payment directly to the worker?"
                )) {
                    return;
                }

                const button = form.querySelector('button[type="submit"]');
                setButtonLoading(button, true);

                try {

                    await sendRequest(
                        `/customer/repair-jobs/${jobId}/payment-confirmation`,
                        {
                            paymentMethod,
                            amount
                        }
                    );

                    refreshPageAfterSuccess(
                        "Your payment confirmation has been recorded."
                    );

                } catch (error) {

                    showMessage(error.message, true);
                    setButtonLoading(button, false);
                }
            });
        });

    // -----------------------------------------------------
    // GENERATE COMPLETION OTP
    // -----------------------------------------------------

    document.querySelectorAll('[data-repair-action="generate-otp"]')
        .forEach(button => {

            button.addEventListener("click", async () => {

                const jobId = button.dataset.jobId;

                if (!window.confirm(
                    "Generate a completion OTP? Share it with the worker only after you are satisfied with the repair and payment."
                )) {
                    return;
                }

                setButtonLoading(button, true);

                try {

                    const data = await sendRequest(
                        `/customer/repair-jobs/${jobId}/generate-otp`
                    );

                    const result = document.getElementById("repairOtpResult");
                    const otpValue = document.getElementById("repairOtpValue");
                    const expiry = document.getElementById("repairOtpExpiry");

                    if (!data.otp) {
                        throw new Error(
                            data.message || "The OTP was not returned by the server."
                        );
                    }

                    otpValue.textContent = data.otp;
                    expiry.textContent =
                        data.expiresAt
                            ? `Expires at: ${data.expiresAt}`
                            : "This OTP is time-limited.";

                    result.hidden = false;

                    showMessage(
                        "Your completion OTP was generated. Share it directly with your worker."
                    );

                    button.disabled = true;
                    button.textContent = "OTP generated";

                } catch (error) {

                    showMessage(error.message, true);
                    setButtonLoading(button, false);
                }
            });
        });

    // -----------------------------------------------------
    // CUSTOMER FINAL COMPLETION
    // -----------------------------------------------------

    document.querySelectorAll('[data-repair-action="confirm-completion"]')
        .forEach(button => {

            button.addEventListener("click", async () => {

                const jobId = button.dataset.jobId;

                if (!window.confirm(
                    "Has the worker successfully verified your OTP? Confirm final job completion?"
                )) {
                    return;
                }

                setButtonLoading(button, true);

                try {

                    await sendRequest(
                        `/customer/repair-jobs/${jobId}/confirm-completion`
                    );

                    refreshPageAfterSuccess(
                        "Your repair job has been marked as completed."
                    );

                } catch (error) {

                    showMessage(error.message, true);
                    setButtonLoading(button, false);
                }
            });
        });

    // -----------------------------------------------------
    // CUSTOMER REVIEW
    // -----------------------------------------------------

    document.querySelectorAll('[data-repair-form="review"]')
        .forEach(form => {

            form.addEventListener("submit", async event => {

                event.preventDefault();

                const jobId = form.dataset.jobId;

                const rating = Number(
                    form.querySelector('[name="rating"]').value
                );

                const comment =
                    form.querySelector('[name="comment"]').value.trim();

                if (!Number.isInteger(rating) || rating < 1 || rating > 5) {
                    showMessage("Please select a rating from 1 to 5.", true);
                    return;
                }

                const button = form.querySelector('button[type="submit"]');
                setButtonLoading(button, true);

                try {

                    await sendRequest(
                        `/customer/repair-jobs/${jobId}/review`,
                        {
                            rating,
                            comment
                        }
                    );

                    refreshPageAfterSuccess(
                        "Thank you! Your review has been submitted."
                    );

                } catch (error) {

                    showMessage(error.message, true);
                    setButtonLoading(button, false);
                }
            });
        });

    // -----------------------------------------------------
    // CUSTOMER COMPLAINT
    // -----------------------------------------------------

    document.querySelectorAll('[data-repair-form="complaint"]')
        .forEach(form => {

            form.addEventListener("submit", async event => {

                event.preventDefault();

                const jobId = form.dataset.jobId;
                const subject =
                    form.querySelector('[name="subject"]').value.trim();
                const description =
                    form.querySelector('[name="description"]').value.trim();

                if (!subject || subject.length > 150
                        || !description || description.length > 2000) {
                    showMessage(
                        "Enter a subject up to 150 characters and a description up to 2000 characters.",
                        true
                    );
                    return;
                }

                if (!window.confirm(
                    "Submit this complaint for review? You can track its status from your complaints page."
                )) {
                    return;
                }

                const button = form.querySelector('button[type="submit"]');
                setButtonLoading(button, true);

                try {
                    await sendRequest(
                        `/customer/api/complaints/jobs/${jobId}`,
                        { subject, description }
                    );

                    refreshPageAfterSuccess(
                        "Your complaint has been submitted."
                    );
                } catch (error) {
                    showMessage(error.message, true);
                    setButtonLoading(button, false);
                }
            });
        });

});