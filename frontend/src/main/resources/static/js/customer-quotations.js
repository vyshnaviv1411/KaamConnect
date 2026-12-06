document.addEventListener("DOMContentLoaded", () => {

    // -----------------------------------------------------
    // CUSTOMER INSPECTION-FEE OFFLINE CONFIRMATION
    // -----------------------------------------------------

    const inspectionPaymentForm =
        document.getElementById("inspectionFeePaymentForm");

    if (inspectionPaymentForm) {
        inspectionPaymentForm.addEventListener("submit", async event => {
            event.preventDefault();

            const method = inspectionPaymentForm
                .querySelector('[name="paymentMethod"]').value;
            const amount = Number(inspectionPaymentForm.dataset.amount);
            const bookingId = inspectionPaymentForm.dataset.bookingId;
            const message = document.getElementById("inspectionFeePaymentMessage");
            const button = inspectionPaymentForm.querySelector('button[type="submit"]');

            if (!method || !Number.isFinite(amount) || amount <= 0 || !bookingId) {
                if (message) {
                    message.textContent = "The inspection-fee payment details are invalid.";
                    message.classList.add("error");
                }
                return;
            }

            if (!window.confirm(
                "Confirm only if you have actually paid this inspection fee directly to the professional. KaamConnect does not process this payment."
            )) {
                return;
            }

            const csrfToken = document.querySelector('meta[name="_csrf"]')?.content;
            const csrfHeader = document.querySelector('meta[name="_csrf_header"]')?.content;
            const headers = { "Accept": "application/json", "Content-Type": "application/json" };
            if (csrfToken && csrfHeader) {
                headers[csrfHeader] = csrfToken;
            }

            button.disabled = true;
            if (message) {
                message.textContent = "Submitting your confirmation...";
                message.classList.remove("error");
            }

            try {
                const response = await fetch(
                    `/customer/api/bookings/${bookingId}/inspection-fee-payment`,
                    {
                        method: "POST",
                        headers,
                        credentials: "same-origin",
                        body: JSON.stringify({ paymentMethod: method, amount })
                    }
                );
                const responseText = await response.text();
                let data = {};
                try {
                    data = responseText ? JSON.parse(responseText) : {};
                } catch {
                    data = { message: responseText };
                }
                if (!response.ok) {
                    throw new Error(
                        data.message || "Your payment confirmation could not be recorded."
                    );
                }
                if (message) {
                    message.textContent = "Your offline confirmation was recorded. Waiting for the professional's confirmation.";
                }
                window.setTimeout(() => window.location.reload(), 900);
            } catch (error) {
                if (message) {
                    message.textContent = error.message;
                    message.classList.add("error");
                }
                button.disabled = false;
            }
        });
    }

    // -----------------------------------------------------
    // QUOTATION LIST: SEARCH, FILTER AND PAGINATION
    // -----------------------------------------------------

    const searchInput = document.getElementById("quotationSearch");
    const statusFilter = document.getElementById("quotationStatusFilter");
    const quotationList = document.getElementById("quotationList");
    const visibleCount = document.getElementById("quotationVisibleCount");
    const noResults = document.getElementById("quotationNoResults");

    if (quotationList) {

        const cards = Array.from(
            quotationList.querySelectorAll(".kc-quotation-card")
        );

        const pageSize = 6;
        let currentPage = 1;
        let filteredCards = [...cards];

        const pagination = document.getElementById("quotationPagination");
        const pageLabel = document.getElementById("quotationPageLabel");
        const previousButton = document.getElementById("quotationPrevious");
        const nextButton = document.getElementById("quotationNext");

        function renderQuotationList() {

            const searchTerm = searchInput
                ? searchInput.value.trim().toLowerCase()
                : "";

            const selectedStatus = statusFilter
                ? statusFilter.value
                : "ALL";

            filteredCards = cards.filter(card => {

                const cardStatus = card.dataset.status || "";
                const cardSearch = (card.dataset.search || "").toLowerCase();

                const matchesSearch =
                    !searchTerm || cardSearch.includes(searchTerm);

                const matchesStatus =
                    selectedStatus === "ALL" ||
                    cardStatus === selectedStatus;

                return matchesSearch && matchesStatus;
            });

            const totalPages = Math.max(
                1,
                Math.ceil(filteredCards.length / pageSize)
            );

            currentPage = Math.min(currentPage, totalPages);

            cards.forEach(card => {
                card.hidden = true;
            });

            const start = (currentPage - 1) * pageSize;
            const visibleCards = filteredCards.slice(
                start,
                start + pageSize
            );

            visibleCards.forEach(card => {
                card.hidden = false;
            });

            if (visibleCount) {
                visibleCount.textContent = filteredCards.length;
            }

            if (noResults) {
                noResults.hidden = filteredCards.length !== 0;
            }

            if (pagination) {
                pagination.hidden = filteredCards.length <= pageSize;
            }

            if (pageLabel) {
                pageLabel.textContent =
                    `Page ${currentPage} of ${totalPages}`;
            }

            if (previousButton) {
                previousButton.disabled = currentPage <= 1;
            }

            if (nextButton) {
                nextButton.disabled = currentPage >= totalPages;
            }
        }

        if (searchInput) {
            searchInput.addEventListener("input", () => {
                currentPage = 1;
                renderQuotationList();
            });
        }

        if (statusFilter) {
            statusFilter.addEventListener("change", () => {
                currentPage = 1;
                renderQuotationList();
            });
        }

        if (previousButton) {
            previousButton.addEventListener("click", () => {
                if (currentPage > 1) {
                    currentPage--;
                    renderQuotationList();
                }
            });
        }

        if (nextButton) {
            nextButton.addEventListener("click", () => {
                const totalPages = Math.ceil(
                    filteredCards.length / pageSize
                );

                if (currentPage < totalPages) {
                    currentPage++;
                    renderQuotationList();
                }
            });
        }

        renderQuotationList();
    }

    // -----------------------------------------------------
    // CUSTOMER QUOTATION ACTIONS
    // -----------------------------------------------------

    const actionContainer =
        document.querySelector(".kc-quotation-actions");

    if (!actionContainer) {
        return;
    }

    const quotationId = actionContainer.dataset.quotationId;

    const approveButton =
        document.getElementById("approveQuotationButton");

    const rejectButton =
        document.getElementById("rejectQuotationButton");

    const revisionButton =
        document.getElementById("requestRevisionButton");

    const messageBox =
        document.getElementById("quotationActionMessage");

    const csrfToken =
        document.querySelector('meta[name="_csrf"]')?.content;

    const csrfHeader =
        document.querySelector('meta[name="_csrf_header"]')?.content;

    function showMessage(message, isError = false) {

        if (!messageBox) return;

        messageBox.textContent = message;
        messageBox.classList.toggle("error", isError);
    }

    function setButtonsDisabled(disabled) {

        [approveButton, rejectButton, revisionButton]
            .filter(Boolean)
            .forEach(button => {
                button.disabled = disabled;
            });
    }

    async function submitDecision(endpoint, body) {

        setButtonsDisabled(true);
        showMessage("Submitting your decision...");

        try {

            const headers = {
                "Accept": "application/json",
                "Content-Type": "application/json"
            };

            if (csrfToken && csrfHeader) {
                headers[csrfHeader] = csrfToken;
            }

            const response = await fetch(endpoint, {
                method: "POST",
                headers,
                credentials: "same-origin",
                body: body ? JSON.stringify(body) : undefined
            });

            let data = {};

            const responseText = await response.text();

            if (responseText) {
                try {
                    data = JSON.parse(responseText);
                } catch {
                    data = {};
                }
            }

            if (!response.ok) {
                throw new Error(
                    data.message ||
                    "Your decision could not be submitted. Please try again."
                );
            }

            showMessage("Your decision was saved. Refreshing quotation details...");

            window.location.reload();

        } catch (error) {

            showMessage(
                error.message || "Unable to submit your decision.",
                true
            );

            setButtonsDisabled(false);
        }
    }

    if (approveButton) {

        approveButton.addEventListener("click", () => {

            const confirmed = window.confirm(
                "Are you sure you want to approve this quotation?"
            );

            if (!confirmed) return;

            submitDecision(
                `/customer/api/quotations/${quotationId}/approve`,
                null
            );
        });
    }

    if (rejectButton) {

        rejectButton.addEventListener("click", () => {

            const reason = window.prompt(
                "Please provide a reason for rejecting this quotation:"
            );

            if (reason === null) return;

            if (!reason.trim()) {
                showMessage(
                    "A rejection reason is required.",
                    true
                );
                return;
            }

            submitDecision(
                `/customer/api/quotations/${quotationId}/reject`,
                { reason: reason.trim() }
            );
        });
    }

    if (revisionButton) {

        revisionButton.addEventListener("click", () => {

            const reason = window.prompt(
                "Please explain what needs to be changed in the quotation:"
            );

            if (reason === null) return;

            if (!reason.trim()) {
                showMessage(
                    "Please explain what needs to be revised.",
                    true
                );
                return;
            }

            submitDecision(
                `/customer/api/quotations/${quotationId}/request-revision`,
                { reason: reason.trim() }
            );
        });
    }

});