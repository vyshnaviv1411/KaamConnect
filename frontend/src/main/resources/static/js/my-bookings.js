
document.addEventListener("DOMContentLoaded", function () {
    "use strict";

    const root = document.querySelector(".kc-bookings-page");
    if (!root) return;

    const PAGE_SIZE = 10;

    const elements = {
        list: document.getElementById("kcBookingsList"),
        loading: document.getElementById("kcBookingsLoading"),
        empty: document.getElementById("kcBookingsEmpty"),
        emptyTitle: document.getElementById("kcBookingsEmptyTitle"),
        emptyText: document.getElementById("kcBookingsEmptyText"),
        alert: document.getElementById("kcBookingsAlert"),
        resultCount: document.getElementById("kcBookingResultCount"),
        search: document.getElementById("kcBookingSearch"),
        filter: document.getElementById("kcBookingStatusFilter"),
        refresh: document.getElementById("kcBookingRefresh"),
        pagination: document.getElementById("kcBookingsPagination"),
        previous: document.getElementById("kcBookingPrevious"),
        next: document.getElementById("kcBookingNext"),
        pageInfo: document.getElementById("kcBookingPageInfo"),
        
        cancelModal: document.getElementById("kcBookingCancelModal"),
        cancelReason: document.getElementById("kcBookingCancelReason"),
        cancelConfirm: document.getElementById("kcBookingConfirmCancel"),
        cancelError: document.getElementById("kcBookingCancelError")
    };

    let currentPage = 0;
    let totalPages = 0;
    let totalElements = 0;
    let bookings = [];
    let selectedCancelBookingId = null;
    let isLoading = false;

    function csrfHeaders() {
        const token = document.querySelector('meta[name="_csrf"]')?.content;
        const header = document.querySelector('meta[name="_csrf_header"]')?.content;

        return token && header ? { [header]: token } : {};
    }

    function escapeHtml(value) {
        return String(value ?? "").replace(/[&<>"']/g, function (char) {
            return {
                "&": "&amp;",
                "<": "&lt;",
                ">": "&gt;",
                '"': "&quot;",
                "'": "&#039;"
            }[char];
        });
    }

    function money(value, currency) {
        const amount = Number(value);
        if (!Number.isFinite(amount)) return "—";

        return new Intl.NumberFormat("en-IN", {
            style: "currency",
            currency: currency || "INR",
            maximumFractionDigits: 2
        }).format(amount);
    }

    function dateTime(value) {
        if (!value) return "Not available";

        const date = new Date(value);
        if (Number.isNaN(date.getTime())) return "Not available";

        return new Intl.DateTimeFormat("en-IN", {
            day: "2-digit",
            month: "short",
            year: "numeric",
            hour: "2-digit",
            minute: "2-digit",
            hour12: true
        }).format(date);
    }

    function dateOnly(value) {
        if (!value) return "Not available";

        const date = new Date(value);
        if (Number.isNaN(date.getTime())) return "Not available";

        return new Intl.DateTimeFormat("en-IN", {
            day: "2-digit",
            month: "long",
            year: "numeric"
        }).format(date);
    }

	function statusLabel(status) {
	    const labels = {
	        REQUESTED: "Awaiting confirmation",
	        ACCEPTED: "Confirmed",
	        REJECTED: "Not accepted",
	        CANCELLED: "Cancelled",
	        COMPLETED: "Completed",
	        EXPIRED: "Request expired",
	        INSPECTION_SCHEDULED: "Inspection scheduled",
	        INSPECTION_IN_PROGRESS: "Inspection in progress",
	        INSPECTION_COMPLETED: "Inspection completed",
	        INSPECTION_CANCELLED: "Inspection cancelled",
	        REPAIR_PENDING: "Repair job approved",
	        REPAIR_CANCELLED: "Repair job cancelled",
	        JOB_NOT_STARTED: "Repair job not started",
	        QUOTATION_REJECTED: "Quotation declined",
	        QUOTATION_EXPIRED: "Quotation expired",
	        NOT_STARTED: "Repair job not started",
	        IN_PROGRESS: "Repair in progress",
	        COMPLETION_PENDING: "Awaiting completion confirmation"
	    };

	    return labels[status] || "Status unavailable";
	}

	function statusClass(status) {
	    const classes = {
	        REQUESTED: "requested",
	        ACCEPTED: "accepted",
	        REJECTED: "rejected",
	        CANCELLED: "cancelled",
	        COMPLETED: "completed",
	        EXPIRED: "expired",
	        INSPECTION_SCHEDULED: "accepted",
	        INSPECTION_IN_PROGRESS: "accepted",
	        INSPECTION_COMPLETED: "accepted",
	        INSPECTION_CANCELLED: "cancelled",
	        REPAIR_PENDING: "accepted",
	        REPAIR_CANCELLED: "cancelled",
	        JOB_NOT_STARTED: "accepted",
	        QUOTATION_REJECTED: "cancelled",
	        QUOTATION_EXPIRED: "expired",
	        NOT_STARTED: "accepted",
	        IN_PROGRESS: "accepted",
	        COMPLETION_PENDING: "accepted"
	    };

	    return classes[status] || "unknown";
	}
    function showAlert(message, type) {
        elements.alert.textContent = message;
        elements.alert.className = "kc-bookings-alert " + (type || "error");
        elements.alert.hidden = false;
    }

    function clearAlert() {
        elements.alert.hidden = true;
        elements.alert.textContent = "";
    }

    function setLoading(loading) {
        isLoading = loading;
        elements.loading.hidden = !loading;
        elements.refresh.disabled = loading;
        elements.list.setAttribute("aria-busy", String(loading));
    }

    async function readResponse(response) {
        const data = await response.json().catch(() => ({}));

        if (!response.ok) {
            throw new Error(data.message || "Something went wrong. Please try again.");
        }

        return data;
    }

    async function loadBookings(page = currentPage) {
        if (isLoading) return;

        currentPage = page;
        clearAlert();
        setLoading(true);
        elements.empty.hidden = true;
        elements.list.innerHTML = "";
        elements.pagination.hidden = true;

        try {
            const response = await fetch(
                `/customer/api/bookings?page=${currentPage}&size=${PAGE_SIZE}`,
                {
                    method: "GET",
                    headers: { "Accept": "application/json" },
                    credentials: "same-origin"
                }
            );

            const data = await readResponse(response);

            bookings = Array.isArray(data.content) ? data.content : [];
            totalElements = Number(data.totalElements || 0);
            totalPages = Number(data.totalPages || 0);

            updateSummary();
            renderBookings();
            renderPagination();

        } catch (error) {
            showAlert(error.message || "Unable to load your bookings.");
            elements.resultCount.textContent = "Bookings could not be loaded";
        } finally {
            setLoading(false);
        }
    }

	function updateSummary() {

	    const counts = {
	        REQUESTED: 0,
	        ACCEPTED: 0,
	        COMPLETED: 0
	    };

	    bookings.forEach(function (booking) {

	        const status = booking.bookingStatus;

	        if (Object.prototype.hasOwnProperty.call(counts, status)) {
	            counts[status]++;
	        }
	    });

	    document.getElementById("kcBookingTotal").textContent =
	        totalElements;

	    document.getElementById("kcBookingRequested").textContent =
	        counts.REQUESTED;

	    document.getElementById("kcBookingAccepted").textContent =
	        counts.ACCEPTED;

	    document.getElementById("kcBookingCompleted").textContent =
	        counts.COMPLETED;
	}

    function getFilteredBookings() {
        const searchTerm = elements.search.value.trim().toLowerCase();
        const selectedStatus = elements.filter.value;

        return bookings.filter(function (booking) {
            const matchesStatus =
                selectedStatus === "ALL" ||
                booking.bookingStatus === selectedStatus;

            const searchable = [
                booking.bookingId,
                booking.categoryName,
                booking.specialisationName,
                booking.workerName,
                booking.workerProfession,
                booking.workerLocality,
                booking.city
            ].join(" ").toLowerCase();

            return matchesStatus && searchable.includes(searchTerm);
        });
    }

    function renderBookings() {
        const filtered = getFilteredBookings();

        elements.list.innerHTML = "";

        elements.resultCount.textContent =
            `${filtered.length} shown · ${totalElements} total bookings`;

			if (filtered.length === 0) {

			    elements.empty.hidden = false;

			    const selectedStatus = elements.filter.value;

			    if (bookings.length === 0) {

			        elements.emptyTitle.textContent = "No bookings yet";

			        elements.emptyText.textContent =
			            "Your service bookings will appear here once you book a professional.";

			    } else if (selectedStatus === "EXPIRED") {

			        elements.emptyTitle.textContent = "No expired requests";

			        elements.emptyText.textContent =
			            "You don't have any expired booking requests on this page.";

			    } else {

			        elements.emptyTitle.textContent = "No matching bookings";

			        elements.emptyText.textContent =
			            "Try changing your search or status filter.";
			    }

			    return;
			}

        elements.empty.hidden = true;

        filtered.forEach(function (booking) {
            elements.list.insertAdjacentHTML(
                "beforeend",
                createBookingCard(booking)
            );
        });
    }

    function createBookingCard(booking) {
        const status = booking.bookingStatus || "";
        const effectiveStatus = booking.effectiveServiceStatus || status;
        const initials = (booking.workerName || "Professional")
            .trim()
            .split(/\s+/)
            .slice(0, 2)
            .map(part => part.charAt(0))
            .join("")
            .toUpperCase();

			const appointmentTime = booking.appointmentStartDateTime
			    ? new Date(booking.appointmentStartDateTime).getTime()
			    : NaN;

			const eligibleStatus = ["REQUESTED", "ACCEPTED"].includes(status);

			const appointmentStarted =
			    !Number.isFinite(appointmentTime) ||
			    appointmentTime <= Date.now();

			const canCancel = eligibleStatus
                && !appointmentStarted
                && booking.appointmentManagementOpen === true;

        return `
            <article class="kc-booking-card">
                <div class="kc-booking-card-top">
                    <div class="kc-booking-service">
                        <div class="kc-booking-service-icon">
                            <i class="bi bi-tools"></i>
                        </div>
                        <div>
                            <span class="kc-booking-id">BOOKING #${escapeHtml(booking.bookingId)}</span>
                            <h3>${escapeHtml(booking.specialisationName || booking.categoryName || "Service booking")}</h3>
                            <p>${escapeHtml(booking.categoryName || "Service")}</p>
                        </div>
                    </div>

					<div class="kc-booking-status-group">
					    <span class="kc-booking-status ${statusClass(status)}">
					        ${escapeHtml(statusLabel(effectiveStatus))}
					    </span>

					    ${booking.rescheduleStatus === "PENDING" ? `
					        <span class="kc-booking-reschedule-pending">
					            <i class="bi bi-calendar2-range"></i>
					            Reschedule pending
					        </span>
					    ` : ""}

					    ${booking.rescheduleStatus === "APPROVED" ? `
					        <span class="kc-booking-reschedule-approved">
					            <i class="bi bi-check-circle"></i>
					            Reschedule approved
					        </span>
					    ` : ""}

					    ${booking.rescheduleStatus === "REJECTED" ? `
					        <span class="kc-booking-reschedule-rejected">
					            <i class="bi bi-x-circle"></i>
					            Reschedule rejected
					        </span>
					    ` : ""}
					</div>
                </div>

                <div class="kc-booking-card-middle">
                    <div class="kc-booking-professional">
                        <div class="kc-booking-avatar">
                            ${escapeHtml(initials || "P")}
                        </div>
                        <div>
                            <span class="kc-booking-meta-label">YOUR PROFESSIONAL</span>
                            <strong>${escapeHtml(booking.workerName || "Professional details unavailable")}</strong>
                            <small>${escapeHtml(booking.workerProfession || "Service professional")}
                                ${booking.workerExperienceYears != null
                                    ? " · " + escapeHtml(booking.workerExperienceYears) + " years experience"
                                    : ""}
                            </small>
                        </div>
                    </div>

                    <div class="kc-booking-appointment">
                        <span class="kc-booking-meta-label">APPOINTMENT</span>
                        <strong>${escapeHtml(dateOnly(booking.appointmentStartDateTime))}</strong>
                        <small>${escapeHtml(dateTime(booking.appointmentStartDateTime))}</small>
                    </div>

                    <div class="kc-booking-fee">
                        <span class="kc-booking-meta-label">INSPECTION FEE</span>
                        <strong>${escapeHtml(money(booking.inspectionFee, booking.currencyCode))}</strong>
                        <small>${booking.inspectionFeeAccepted ? "Fee accepted" : "Awaiting fee acceptance"}</small>
                    </div>
                </div>

                <div class="kc-booking-card-bottom">
                    <span class="kc-booking-location">
                        <i class="bi bi-geo-alt"></i>
                        ${escapeHtml([booking.locality, booking.city].filter(Boolean).join(", ") || "Address available in details")}
                    </span>

                    <div class="kc-booking-actions">
					<a class="kc-booking-view-btn"
					   href="/customer/bookings/${encodeURIComponent(booking.bookingId)}">
					    View details <i class="bi bi-arrow-right"></i>
					</a>
						${canCancel ? `
						<button type="button"
						        class="kc-booking-cancel-link"
						        data-booking-cancel="${escapeHtml(booking.bookingId)}">
						    <i class="bi bi-x-circle"></i> Cancel booking
						</button>` : ""}
                    </div>
                </div>
            </article>
        `;
    }

    function renderPagination() {
        if (totalPages <= 1) {
            elements.pagination.hidden = true;
            return;
        }

        elements.pagination.hidden = false;
        elements.previous.disabled = currentPage <= 0;
        elements.next.disabled = currentPage >= totalPages - 1;
        elements.pageInfo.textContent =
            `Page ${currentPage + 1} of ${totalPages}`;
    }

    

    
    

    function openCancelModal(bookingId) {
        selectedCancelBookingId = bookingId;
        elements.cancelReason.value = "";
        elements.cancelError.hidden = true;
        elements.cancelConfirm.disabled = false;
        elements.cancelModal.hidden = false;
        document.body.classList.add("kc-booking-modal-open");
        elements.cancelReason.focus();
    }

	function closeModal(modal) {
	    modal.hidden = true;

	    if (elements.cancelModal.hidden) {
	        document.body.classList.remove("kc-booking-modal-open");
	    }
	}

    async function cancelBooking() {
        const reason = elements.cancelReason.value.trim();

        if (!reason) {
            elements.cancelError.textContent = "Please enter a cancellation reason.";
            elements.cancelError.hidden = false;
            elements.cancelReason.focus();
            return;
        }

        if (!selectedCancelBookingId) return;

        elements.cancelConfirm.disabled = true;
        elements.cancelConfirm.textContent = "Cancelling...";

        try {
            const response = await fetch(
                `/customer/api/bookings/${encodeURIComponent(selectedCancelBookingId)}/cancel`,
                {
                    method: "PATCH",
                    credentials: "same-origin",
                    headers: {
                        "Content-Type": "application/json",
                        "Accept": "application/json",
                        ...csrfHeaders()
                    },
                    body: JSON.stringify({
                        cancellationReason: reason
                    })
                }
            );

            await readResponse(response);

            closeModal(elements.cancelModal);
            selectedCancelBookingId = null;
            showAlert("Your cancellation request was submitted successfully.", "success");

            await loadBookings(currentPage);

        } catch (error) {
			elements.cancelError.textContent =
			error.message || "Cancellation could not be completed. Please try again.";
            elements.cancelError.hidden = false;
        } finally {
            elements.cancelConfirm.disabled = false;
            elements.cancelConfirm.textContent = "Cancel booking";
        }
    }

    elements.search.addEventListener("input", renderBookings);
    elements.filter.addEventListener("change", renderBookings);
    elements.refresh.addEventListener("click", () => loadBookings(currentPage));
    elements.previous.addEventListener("click", () => {
        if (currentPage > 0) loadBookings(currentPage - 1);
    });
    elements.next.addEventListener("click", () => {
        if (currentPage < totalPages - 1) loadBookings(currentPage + 1);
    });
    elements.cancelConfirm.addEventListener("click", cancelBooking);

	elements.list.addEventListener("click", function (event) {
	    const cancelButton = event.target.closest("[data-booking-cancel]");

	    if (cancelButton) {
	        openCancelModal(cancelButton.dataset.bookingCancel);
	    }
	});

   

    document.querySelectorAll("[data-cancel-close]").forEach(button => {
        button.addEventListener("click", () => closeModal(elements.cancelModal));
    });

	document.addEventListener("keydown", function (event) {

	    if (event.key === "Escape" && !elements.cancelModal.hidden) {
	        closeModal(elements.cancelModal);
	    }

	});
    loadBookings(0);
});
