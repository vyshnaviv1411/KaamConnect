
/* =========================================================
   KAAMCONNECT — PROFESSIONAL DISCOVERY
   File: static/js/professional-discovery.js

   Responsibilities:
   1. Fetch real professionals from the frontend API.
   2. Use the selected service specialisation.
   3. Display real professional information.
   4. Display verification statuses.
   5. Display service-area information.
   6. Display actual appointment slots.
   7. Handle loading, errors and empty results.
   8. Support pagination.

   The JWT remains server-side in the frontend session.
========================================================= */

document.addEventListener("DOMContentLoaded", function () {

    "use strict";

	// ---------------------------------------------------------
	// SPRING SECURITY CSRF TOKEN
	// Required for POST/PUT/PATCH/DELETE AJAX requests.
	// ---------------------------------------------------------

	function getCsrfHeaders() {

	    const csrfToken = document.querySelector(
	        'meta[name="_csrf"]'
	    )?.getAttribute("content");

	    const csrfHeader = document.querySelector(
	        'meta[name="_csrf_header"]'
	    )?.getAttribute("content");

	    if (!csrfToken || !csrfHeader) {
	        console.error("KaamConnect: CSRF token not found.");
	        return {};
	    }

	    return {
	        [csrfHeader]: csrfToken
	    };
	}
	
    const page = document.getElementById(
        "serviceDetailsContent"
    );

    const container = document.getElementById(
        "professionalDiscoveryContainer"
    );

    const dateInput = document.getElementById(
        "professionalDiscoveryDate"
    );

    const refreshButton = document.getElementById(
        "refreshProfessionalsBtn"
    );

    const resultsCount = document.getElementById(
        "professionalResultsCount"
    );

    const pagination = document.getElementById(
        "professionalPagination"
    );

    const previousButton = document.getElementById(
        "professionalPreviousPage"
    );

    const nextButton = document.getElementById(
        "professionalNextPage"
    );

    const pageInfo = document.getElementById(
        "professionalPageInfo"
    );
	
	
	// BOOKING INTERFACE ELEMENTS

	const bookingPanel = document.getElementById(
	    "customerBookingPanel"
	);

	const bookingSuccessPanel = document.getElementById(
	    "bookingSuccessPanel"
	);

	const bookingProfessionalName = document.getElementById(
	    "bookingProfessionalName"
	);

	const bookingProfessionalDetails = document.getElementById(
	    "bookingProfessionalDetails"
	);	
	
	const bookingAppointmentTime = document.getElementById(
	    "bookingAppointmentTime"
	);

	const bookingProblemDescription = document.getElementById(
	    "bookingProblemDescription"
	);

	const bookingRoundTripDistance = document.getElementById(
	    "bookingRoundTripDistance"
	);

	const bookingTravelRate = document.getElementById(
	    "bookingTravelRate"
	);	
	
	const getInspectionFeeBtn = document.getElementById(
	    "getInspectionFeeBtn"
	);

	const bookingQuoteMessage = document.getElementById(
	    "bookingQuoteMessage"
	);

	const bookingQuoteSection = document.getElementById(
	    "bookingQuoteSection"
	);

	const acceptInspectionFee = document.getElementById(
	    "acceptInspectionFee"
	);

	const confirmCustomerBookingBtn = document.getElementById(
	    "confirmCustomerBookingBtn"
	);

	let selectedBookingSlot = null;
	let currentInspectionQuote = null;
	let bookingSubmissionInProgress = false;


    if (!page || !container || !dateInput) {
        return;
    }


    /* =====================================================
       1. CONFIGURATION
    ===================================================== */

    const specialisationId = page.dataset.serviceId;

    const PAGE_SIZE = 6;
	// Customers cannot select dates before today.
	dateInput.min = getToday();

	// Default to today when no date has been selected.
	if (!dateInput.value || dateInput.value < getToday()) {
	    dateInput.value = getToday();
	}
    let currentPage = 0;
    let totalPages = 0;
    let currentRequestController = null;


    /* =====================================================
       2. DATE HELPERS
    ===================================================== */

    function toLocalDateString(date) {

        const year = date.getFullYear();

        const month = String(
            date.getMonth() + 1
        ).padStart(2, "0");

        const day = String(
            date.getDate()
        ).padStart(2, "0");

        return `${year}-${month}-${day}`;
    }


    function getToday() {

        return toLocalDateString(new Date());

    }


    function getTomorrow() {

        const tomorrow = new Date();

        tomorrow.setDate(
            tomorrow.getDate() + 1
        );

        return toLocalDateString(tomorrow);

    }


    function formatDate(dateString) {

        if (!dateString) {
            return "Selected date";
        }

        const parts = dateString.split("-");

        if (parts.length !== 3) {
            return dateString;
        }

        const date = new Date(
            Number(parts[0]),
            Number(parts[1]) - 1,
            Number(parts[2])
        );

        return new Intl.DateTimeFormat(
            "en-IN",
            {
                day: "numeric",
                month: "short",
                year: "numeric"
            }
        ).format(date);

    }


    function formatTime(dateTimeString) {

        if (!dateTimeString) {
            return "";
        }

        const timePart = dateTimeString.split("T")[1];

        if (!timePart) {
            return dateTimeString;
        }

        const parts = timePart.split(":");

        const hours = Number(parts[0]);
        const minutes = Number(parts[1] || 0);

        const date = new Date();

        date.setHours(hours, minutes, 0, 0);

        return new Intl.DateTimeFormat(
            "en-IN",
            {
                hour: "numeric",
                minute: "2-digit",
                hour12: true
            }
        ).format(date);

    }


    /* =====================================================
       3. SAFE ELEMENT HELPERS
    ===================================================== */

    function createElement(
        tag,
        className,
        text
    ) {

        const element = document.createElement(tag);

        if (className) {
            element.className = className;
        }

        if (text !== undefined && text !== null) {
            element.textContent = String(text);
        }

        return element;

    }


    function createIcon(iconClass) {

        const icon = document.createElement("i");

        icon.className = iconClass;

        icon.setAttribute(
            "aria-hidden",
            "true"
        );

        return icon;

    }


    function appendIconText(
        parent,
        iconClass,
        text
    ) {

        const wrapper = createElement(
            "span",
            "kc-professional-icon-text"
        );

        wrapper.appendChild(
            createIcon(iconClass)
        );

        wrapper.appendChild(
            document.createTextNode(" " + text)
        );

        parent.appendChild(wrapper);

    }


    /* =====================================================
       4. LOADING STATE
    ===================================================== */

    function showLoading() {

        container.setAttribute(
            "aria-busy",
            "true"
        );

        container.replaceChildren();

        const loading = createElement(
            "div",
            "kc-professional-loading"
        );

        const spinner = createElement(
            "span",
            "kc-professional-spinner"
        );

        const content = createElement(
            "div"
        );

        content.appendChild(
            createElement(
                "strong",
                "",
                "Finding suitable professionals"
            )
        );

        content.appendChild(
            createElement(
                "p",
                "",
                "Checking service coverage and availability..."
            )
        );

        loading.appendChild(spinner);
        loading.appendChild(content);

        container.appendChild(loading);

        if (resultsCount) {
            resultsCount.textContent =
                "Searching for professionals...";
        }

        if (pagination) {
            pagination.hidden = true;
        }

    }


    /* =====================================================
       5. ERROR STATE
    ===================================================== */

    function showError(message) {

        container.setAttribute(
            "aria-busy",
            "false"
        );

        container.replaceChildren();

        const state = createElement(
            "div",
            "kc-professional-state kc-professional-error-state"
        );

        const icon = createElement(
            "div",
            "kc-professional-state-icon"
        );

        icon.appendChild(
            createIcon("bi bi-exclamation-circle")
        );

        state.appendChild(icon);

        state.appendChild(
            createElement(
                "h3",
                "",
                "We couldn't load professionals"
            )
        );

        state.appendChild(
            createElement(
                "p",
                "",
                message || "Please try again."
            )
        );

        const retry = createElement(
            "button",
            "kc-professional-retry-btn",
            "Try again"
        );

        retry.type = "button";

        retry.addEventListener(
            "click",
            function () {
                loadProfessionals();
            }
        );

        state.appendChild(retry);

        container.appendChild(state);

        if (resultsCount) {
            resultsCount.textContent =
                "Unable to load results";
        }

        if (pagination) {
            pagination.hidden = true;
        }

    }


    /* =====================================================
       6. EMPTY STATE
    ===================================================== */

    function showEmptyState() {

        container.setAttribute(
            "aria-busy",
            "false"
        );

        container.replaceChildren();

        const state = createElement(
            "div",
            "kc-professional-state"
        );

        const icon = createElement(
            "div",
            "kc-professional-state-icon"
        );

        icon.appendChild(
            createIcon("bi bi-person-search")
        );

        state.appendChild(icon);

        state.appendChild(
            createElement(
                "h3",
                "",
                "No professionals found"
            )
        );

        state.appendChild(
            createElement(
                "p",
                "",
                "We couldn't find an eligible professional for this service and date in your selected service area."
            )
        );

        state.appendChild(
            createElement(
                "p",
                "kc-professional-empty-hint",
                "Try another date or check your service address."
            )
        );

        container.appendChild(state);

        if (resultsCount) {
            resultsCount.textContent =
                "No professionals found";
        }

        if (pagination) {
            pagination.hidden = true;
        }

    }


    /* =====================================================
       7. VERIFICATION BADGES
    ===================================================== */

    function createVerificationBadge(
        label,
        status
    ) {

        const verified =
            String(status || "").toUpperCase() === "VERIFIED";

        const badge = createElement(
            "span",
            verified
                ? "kc-professional-badge kc-badge-verified"
                : "kc-professional-badge kc-badge-pending"
        );

        badge.appendChild(
            createIcon(
                verified
                    ? "bi bi-patch-check-fill"
                    : "bi bi-clock-history"
            )
        );

        badge.appendChild(
            document.createTextNode(
                verified
                    ? label + " verified"
                    : label + " not verified"
            )
        );

        return badge;

    }


    /* =====================================================
       8. PROFESSIONAL LOCATION
    ===================================================== */

    function getProfessionalLocation(worker) {

        const locality = worker.matchedLocality || "";
        const city = worker.matchedCity || "";
        const state = worker.matchedState || "";
        const pincode = worker.matchedPincode || "";

        const locationParts = [
            locality,
            city,
            state
        ].filter(Boolean);

        let location = locationParts.join(", ");

        if (pincode) {
            location += location
                ? " - " + pincode
                : pincode;
        }

        return location || "Service area information unavailable";

    }


    /* =====================================================
       9. APPOINTMENT SLOT RENDERING
    ===================================================== */

	
	/* =====================================================
	   BOOKING — SELECT AN ACTUAL AVAILABILITY SLOT
	===================================================== */

	function selectBookingSlot(worker, slot) {

	    if (!worker || !slot) {
	        return;
	    }

		const slotStart = new Date(
		    slot.startDateTime
		);

		if (
		    isNaN(slotStart.getTime()) ||
		    slotStart.getTime() <= Date.now()
		) {
		    alert(
		        "This appointment time has already passed. Please select another slot."
		    );

		    return;
		}
		
	    if (!worker.workerProfileId) {

	        alert(
	            "The professional profile ID is missing. Please refresh the professionals."
	        );

	        return;
	    }

	    if (!slot.startDateTime || !slot.endDateTime) {

	        alert(
	            "The selected appointment slot is invalid."
	        );

	        return;
	    }

	    if (!bookingPanel) {
	        console.error("Customer booking panel was not found.");
	        return;
	    }

	    selectedBookingSlot = {
	        workerProfileId: Number(worker.workerProfileId),
	        specialisationId: Number(specialisationId),
	        workerName: worker.workerName || "Professional",
	        appointmentStartDateTime: slot.startDateTime,
	        appointmentEndDateTime: slot.endDateTime
	    };

	    currentInspectionQuote = null;

	    bookingPanel.hidden = false;

	    if (bookingSuccessPanel) {
	        bookingSuccessPanel.hidden = true;
	    }

	    bookingProfessionalName.textContent =
	        selectedBookingSlot.workerName;

			// Display the actual professional information.

			const professionalDetails = [

			    worker.profession ||
			    worker.specialization ||
			    worker.specialisationName,

			    worker.experienceYears !== null &&
			    worker.experienceYears !== undefined
			        ? worker.experienceYears + " years experience"
			        : null,

			    getProfessionalLocation(worker)

			].filter(Boolean);

			bookingProfessionalDetails.textContent =
			    professionalDetails.join(" • ");
			
	    bookingAppointmentTime.textContent =
	        formatDate(slot.startDateTime.split("T")[0]) +
	        " • " +
	        formatTime(slot.startDateTime) +
	        " – " +
	        formatTime(slot.endDateTime);

	    bookingProblemDescription.value = "";

	    bookingQuoteSection.hidden = true;

	    bookingQuoteMessage.textContent = "";

	    acceptInspectionFee.checked = false;

	    confirmCustomerBookingBtn.disabled = true;

	    getInspectionFeeBtn.disabled = false;

	    getInspectionFeeBtn.innerHTML =
	        '<i class="bi bi-receipt"></i> Calculate inspection fee';

	    bookingPanel.scrollIntoView({
	        behavior: "smooth",
	        block: "start"
	    });

	}

	
	/* =====================================================
	   BOOKING — FORMAT CURRENCY
	===================================================== */

	function formatBookingMoney(amount, currencyCode) {

	    const value = Number(amount);

	    if (!Number.isFinite(value)) {
	        return "Not available";
	    }

	    const currency = currencyCode || "INR";

	    try {

	        return new Intl.NumberFormat("en-IN", {
	            style: "currency",
	            currency: currency
	        }).format(value);

	    } catch (error) {

	        return currency + " " + value.toFixed(2);

	    }

	}


	/* =====================================================
	   BOOKING — FETCH INSPECTION FEE QUOTATION
	===================================================== */

	async function fetchInspectionFeeQuote() {

	    if (!selectedBookingSlot) {

	        bookingQuoteMessage.textContent =
	            "Please select a professional and appointment slot first.";

	        return;

	    }

	   
		// Problem description is optional.
		const problem = bookingProblemDescription.value.trim();

		// But the maximum length still applies.
		if (problem.length > 2000) {
		    bookingQuoteMessage.textContent =
		        "Your description cannot exceed 2,000 characters.";

		    bookingProblemDescription.focus();
		    return;
		}
	    getInspectionFeeBtn.disabled = true;

	    getInspectionFeeBtn.textContent =
	        "Calculating inspection fee...";

	    bookingQuoteMessage.textContent =
	        "Calculating your inspection fee. Please wait.";

	    bookingQuoteSection.hidden = true;

	    currentInspectionQuote = null;

	    try {

	        const response = await fetch(
	            "/customer/api/bookings/inspection-fee",
	            {
	                method: "POST",

	                credentials: "same-origin",

					
					headers: {
					    "Content-Type": "application/json",
					    "Accept": "application/json",
					    ...getCsrfHeaders()
					},

	                body: JSON.stringify({
	                    workerProfileId:
	                        selectedBookingSlot.workerProfileId,

	                    specialisationId:
	                        selectedBookingSlot.specialisationId
	                })
	            }
	        );

	        const data = await response.json();

	        if (!response.ok) {

	            throw new Error(
	                data.message ||
	                "Unable to calculate the inspection fee."
	            );

	        }

	        if (
	            data.finalInspectionFee === null ||
	            data.finalInspectionFee === undefined ||
	            !data.currencyCode
	        ) {

	            throw new Error(
	                "The server returned an incomplete inspection fee quotation."
	            );

	        }

	        currentInspectionQuote = data;

			// Display the actual round-trip road distance.

			const roundTripDistance = Number(
			    data.roundTripDistanceKm
			);

			bookingRoundTripDistance.textContent =
			    Number.isFinite(roundTripDistance)
			        ? roundTripDistance.toFixed(2) + " km"
			        : "Not available";


			// Display the actual configured category travel rate.

			bookingTravelRate.textContent =
			    formatBookingMoney(
			        data.travelChargePerKm,
			        data.currencyCode
			    ) + " / km";
			
	        document.getElementById(
	            "bookingBaseFee"
	        ).textContent = formatBookingMoney(
	            data.baseInspectionFee,
	            data.currencyCode
	        );

	        document.getElementById(
	            "bookingTravelFee"
	        ).textContent = formatBookingMoney(
	            data.travelCharge,
	            data.currencyCode
	        );

	        document.getElementById(
	            "bookingFinalFee"
	        ).textContent = formatBookingMoney(
	            data.finalInspectionFee,
	            data.currencyCode
	        );

	        bookingQuoteSection.hidden = false;

	        acceptInspectionFee.checked = false;

	        confirmCustomerBookingBtn.disabled = true;

	        bookingQuoteMessage.textContent =
	            "Your inspection fee has been calculated. Review and accept it to continue.";

	        bookingQuoteSection.scrollIntoView({
	            behavior: "smooth",
	            block: "nearest"
	        });

	    } catch (error) {

	        console.error(
	            "KaamConnect inspection fee error:",
	            error
	        );

	        bookingQuoteMessage.textContent =
	            error.message;

	    } finally {

	        getInspectionFeeBtn.disabled = false;

	        getInspectionFeeBtn.innerHTML =
	            '<i class="bi bi-receipt"></i> Recalculate inspection fee';

	    }

	}


	/* =====================================================
	   BOOKING — CREATE CUSTOMER BOOKING
	===================================================== */

	async function submitCustomerBooking() {
	    if (bookingSubmissionInProgress) {
	        return;
	    }

	    if (!selectedBookingSlot || !currentInspectionQuote) {

	        bookingQuoteMessage.textContent =
	            "Please select a slot and calculate the inspection fee first.";

	        return;

	    }

	    if (!acceptInspectionFee.checked) {

	        bookingQuoteMessage.textContent =
	            "Please accept the inspection fee before confirming.";

	        return;

	    }

	    const problem = bookingProblemDescription.value.trim();

	    if (problem.length > 2000) {

	        bookingQuoteMessage.textContent =
	            "Your problem description is too long.";

	        return;

	    }

	    const bookingRequest = {

	        workerProfileId:
	            selectedBookingSlot.workerProfileId,

	        specialisationId:
	            selectedBookingSlot.specialisationId,

	        appointmentStartDateTime:
	            selectedBookingSlot.appointmentStartDateTime,

	        appointmentEndDateTime:
	            selectedBookingSlot.appointmentEndDateTime,

	        problemDescription: problem,

	        inspectionFeeAccepted: true,

	        acceptedInspectionFee:
	            currentInspectionQuote.finalInspectionFee

	    };

	    bookingSubmissionInProgress = true;

	    confirmCustomerBookingBtn.disabled = true;

	    confirmCustomerBookingBtn.textContent =
	        "Submitting your booking...";

	    try {

	        const response = await fetch(
	            "/customer/api/bookings",
	            {
	                method: "POST",

	                credentials: "same-origin",

					
					headers: {
					    "Content-Type": "application/json",
					    "Accept": "application/json",
					    ...getCsrfHeaders()
					},

	                body: JSON.stringify(bookingRequest)
	            }
	        );

	        const data = await response.json();

	        if (!response.ok) {

	            throw new Error(
	                data.message ||
	                "Your booking could not be submitted."
	            );

	        }

	        if (!data.bookingId) {

	            throw new Error(
	                "The server did not return a booking ID. Please check your booking history before trying again."
	            );

	        }

	        document.getElementById(
	            "confirmedBookingId"
	        ).textContent = data.bookingId;

	        document.getElementById(
	            "confirmedBookingStatus"
	        ).textContent =
	            data.bookingStatus || "REQUESTED";

	        document.getElementById(
	            "confirmedBookingFee"
	        ).textContent = formatBookingMoney(
	            data.inspectionFee,
	            data.currencyCode
	        );

	        bookingPanel.hidden = true;

	        bookingSuccessPanel.hidden = false;

	        bookingSuccessPanel.scrollIntoView({
	            behavior: "smooth",
	            block: "center"
	        });

	    } catch (error) {

	        console.error(
	            "KaamConnect booking submission error:",
	            error
	        );

	        bookingQuoteMessage.textContent =
	            error.message;

	        confirmCustomerBookingBtn.disabled = false;

	        confirmCustomerBookingBtn.innerHTML =
	            '<i class="bi bi-calendar-check"></i> Try booking again';

	    } finally {

	        bookingSubmissionInProgress = false;

	    }

	}

	
	
	function createSlotsSection(worker) {

	    const section = createElement(
	        "div",
	        "kc-professional-slots"
	    );

	    const availability = worker.dailyAvailability;

	    const heading = createElement(
	        "div",
	        "kc-professional-slots-heading"
	    );

	    heading.appendChild(
	        createElement(
	            "strong",
	            "",
	            "Available appointment slots"
	        )
	    );

	    if (availability && availability.date) {

	        heading.appendChild(
	            createElement(
	                "span",
	                "",
	                formatDate(availability.date)
	            )
	        );

	    }

	    section.appendChild(heading);

		const allSlots = availability &&
		    Array.isArray(availability.slots)
		        ? availability.slots
		        : [];

		// Only show slots whose start time is still in the future.
		const slots = allSlots.filter(function (slot) {

		    if (!slot.startDateTime) {
		        return false;
		    }

		    const parts = slot.startDateTime.split("T");

		    if (parts.length !== 2) {
		        return false;
		    }

		    const dateParts = parts[0].split("-");
		    const timeParts = parts[1].split(":");

		    const slotStart = new Date(
		        Number(dateParts[0]),
		        Number(dateParts[1]) - 1,
		        Number(dateParts[2]),
		        Number(timeParts[0]),
		        Number(timeParts[1]),
		        Number(timeParts[2] || 0)
		    );

		    return !isNaN(slotStart.getTime()) &&
		        slotStart.getTime() > Date.now();
		});

	    if (
	        !availability ||
	        availability.availableForWork !== true ||
	        slots.length === 0
	    ) {

	        section.appendChild(
	            createElement(
	                "p",
	                "kc-professional-no-slots",
	                "No appointment slots are available for this date."
	            )
	        );

	        return section;

	    }

	    const slotList = createElement(
	        "div",
	        "kc-professional-slot-list"
	    );

	    slots.forEach(function (slot) {

	        const start = formatTime(
	            slot.startDateTime
	        );

	        const end = formatTime(
	            slot.endDateTime
	        );

	        if (!start || !end) {
	            return;
	        }

	        const slotButton = createElement(
	            "button",
	            "kc-professional-slot-chip"
	        );

	        slotButton.type = "button";

	        slotButton.appendChild(
	            createIcon("bi bi-clock")
	        );

	        slotButton.appendChild(
	            document.createTextNode(
	                start + " – " + end
	            )
	        );

	        slotButton.setAttribute(
	            "aria-label",
	            "Book " + start + " to " + end
	        );

	        slotButton.addEventListener(
	            "click",
	            function () {

	                selectBookingSlot(worker, slot);

	            }
	        );

	        slotList.appendChild(slotButton);

	    });

	    if (slotList.children.length === 0) {

	        section.appendChild(
	            createElement(
	                "p",
	                "kc-professional-no-slots",
	                "No valid appointment times were returned."
	            )
	        );

	    } else {

	        section.appendChild(slotList);

	        section.appendChild(
	            createElement(
	                "small",
	                "kc-professional-duration",
	                "Select an available time to continue booking."
	            )
	        );

	    }

	    if (availability.appointmentDurationMinutes) {

	        section.appendChild(
	            createElement(
	                "small",
	                "kc-professional-duration",
	                "Appointment duration: " +
	                availability.appointmentDurationMinutes +
	                " minutes"
	            )
	        );

	    }

	    return section;

	}



    /* =====================================================
       10. PROFESSIONAL CARD
    ===================================================== */

    function createProfessionalCard(worker) {

        const card = createElement(
            "article",
            "kc-professional-card"
        );

        const header = createElement(
            "div",
            "kc-professional-card-header"
        );

        const identity = createElement(
            "div",
            "kc-professional-identity"
        );

        /*
         * profilePhoto is a reference, not a verified
         * public image URL. Until a public image endpoint
         * exists, show a neutral placeholder.
         */

        const avatar = createElement(
            "div",
            "kc-professional-avatar"
        );

        avatar.appendChild(
            createIcon("bi bi-person-fill")
        );

        const nameBlock = createElement(
            "div",
            "kc-professional-name-block"
        );

        nameBlock.appendChild(
            createElement(
                "h3",
                "",
                worker.workerName || "Professional"
            )
        );

        nameBlock.appendChild(
            createElement(
                "p",
                "",
                worker.profession || worker.specialization ||
                "Service professional"
            )
        );

        identity.appendChild(avatar);
        identity.appendChild(nameBlock);

        header.appendChild(identity);

        card.appendChild(header);

        const reviews = createElement(
            "section",
            "kc-professional-reviews",
            "Loading ratings and reviews..."
        );
        reviews.setAttribute("aria-live", "polite");
        card.appendChild(reviews);
        loadProfessionalReviews(worker.workerProfileId, reviews);

        /* EXPERIENCE */

        const highlights = createElement(
            "div",
            "kc-professional-highlights"
        );

        if (
            worker.experienceYears !== null &&
            worker.experienceYears !== undefined
        ) {

            const experience = worker.experienceYears;

            appendIconText(
                highlights,
                "bi bi-briefcase",
                experience + (
                    Number(experience) === 1
                        ? " year experience"
                        : " years experience"
                )
            );

        }

        if (worker.specialisationName) {

            appendIconText(
                highlights,
                "bi bi-tools",
                worker.specialisationName
            );

        }
		
		
		if (
		    worker.roadDistanceKm !== null &&
		    worker.roadDistanceKm !== undefined
		) {
		    const distance = Number(worker.roadDistanceKm);
		    const categoryLabel =
		        worker.distanceCategory === "PREFERRED"
		            ? "Preferred"
		            : "Extended";

		    appendIconText(
		        highlights,
		        "bi bi-signpost-2",
		        distance.toFixed(1) + " km away · " + categoryLabel
		    );
		}


        card.appendChild(highlights);


        /* VERIFICATION */

        const verification = createElement(
            "div",
            "kc-professional-verification"
        );

        verification.appendChild(
            createVerificationBadge(
                "Identity",
                worker.identityVerificationStatus
            )
        );

        verification.appendChild(
            createVerificationBadge(
                "Skills",
                worker.skillVerificationStatus
            )
        );

        card.appendChild(verification);


        /* LOCATION */

        const location = createElement(
            "div",
            "kc-professional-location"
        );

        location.appendChild(
            createIcon("bi bi-geo-alt-fill")
        );

        location.appendChild(
            createElement(
                "span",
                "",
                getProfessionalLocation(worker)
            )
        );

        card.appendChild(location);


        /* DESCRIPTION */

        if (worker.professionalDescription) {

            card.appendChild(
                createElement(
                    "p",
                    "kc-professional-description",
                    worker.professionalDescription
                )
            );

        }


        /* APPOINTMENT SLOTS */

        card.appendChild(
            createSlotsSection(worker)
        );


        return card;

    }

    async function loadProfessionalReviews(workerProfileId, container) {
        if (!workerProfileId) {
            container.textContent = "Ratings and reviews are unavailable.";
            return;
        }

        try {
            const response = await fetch(
                `/customer/discover/workers/${encodeURIComponent(workerProfileId)}/reviews`,
                { credentials: "same-origin", headers: { "Accept": "application/json" } }
            );
            const data = await response.json();
            if (!response.ok) {
                throw new Error(data.message || "Unable to load reviews.");
            }

            container.replaceChildren();
            const heading = createElement("strong", "", "Customer reviews");
            container.appendChild(heading);

            if (data.averageRating !== null && data.averageRating !== undefined) {
                container.appendChild(createElement(
                    "p",
                    "kc-professional-rating",
                    `${Number(data.averageRating).toFixed(1)} / 5 · ${Number(data.totalReviews || 0)} reviews`
                ));
            } else {
                container.appendChild(createElement(
                    "p",
                    "kc-professional-rating",
                    "No customer ratings yet."
                ));
            }

            const reviewList = Array.isArray(data.reviews) ? data.reviews : [];
            reviewList.slice(0, 2).forEach(review => {
                const item = createElement("blockquote", "kc-professional-review");
                if (review.rating !== null && review.rating !== undefined) {
                    item.appendChild(createElement(
                        "strong",
                        "",
                        `${review.rating} / 5`
                    ));
                }
                if (review.comment) {
                    item.appendChild(createElement("p", "", review.comment));
                }
                if (review.customerName) {
                    item.appendChild(createElement(
                        "small",
                        "",
                        `— ${review.customerName}`
                    ));
                }
                container.appendChild(item);
            });
        } catch {
            container.textContent = "Ratings and reviews are temporarily unavailable.";
        }
    }


    /* =====================================================
       11. RENDER PROFESSIONAL CARDS
    ===================================================== */

    function renderProfessionals(data) {

        container.setAttribute(
            "aria-busy",
            "false"
        );

        container.replaceChildren();

        const professionals = Array.isArray(data.content)
            ? data.content
            : [];

        if (professionals.length === 0) {

            showEmptyState();
            return;

        }

        const grid = createElement(
            "div",
            "kc-professional-grid"
        );

        professionals.forEach(function (worker) {

            grid.appendChild(
                createProfessionalCard(worker)
            );

        });

        container.appendChild(grid);

        const totalElements = Number(
            data.totalElements || professionals.length
        );

        totalPages = Number(data.totalPages || 1);

        if (resultsCount) {

            resultsCount.textContent =
                totalElements +
                (totalElements === 1
                    ? " professional found"
                    : " professionals found");

        }

        updatePagination(data);

    }


    /* =====================================================
       12. PAGINATION
    ===================================================== */

    function updatePagination(data) {

        if (!pagination) {
            return;
        }

        totalPages = Number(
            data.totalPages || 1
        );

        const first = data.first === true ||
            currentPage === 0;

        const last = data.last === true ||
            currentPage >= totalPages - 1;

        if (totalPages <= 1) {

            pagination.hidden = true;
            return;

        }

        pagination.hidden = false;

        if (previousButton) {
            previousButton.disabled = first;
        }

        if (nextButton) {
            nextButton.disabled = last;
        }

        if (pageInfo) {

            pageInfo.textContent =
                "Page " +
                (currentPage + 1) +
                " of " +
                totalPages;

        }

    }


    /* =====================================================
       13. FETCH PROFESSIONALS
    ===================================================== */

    async function loadProfessionals() {

        if (
            !specialisationId ||
            !/^\d+$/.test(specialisationId)
        ) {

            showError(
                "The service specialisation could not be identified."
            );

            return;

        }

        const selectedDate = dateInput.value;

        if (!selectedDate) {

            showError(
                "Please select a service date."
            );

            return;

        }

        if (selectedDate < getToday()) {

            showError(
                "Please select today or a future date."
            );

            return;

        }

        if (currentRequestController) {
            currentRequestController.abort();
        }

        currentRequestController =
            new AbortController();

        showLoading();

        if (refreshButton) {
            refreshButton.disabled = true;
        }

        const params = new URLSearchParams({

            specialisationId: specialisationId,

            date: selectedDate,

            availableOnly: "false",

            sortBy: "LOCATION_RELEVANCE",

            page: String(currentPage),

            size: String(PAGE_SIZE)

        });

        try {

            const response = await fetch(
                "/customer/discover/workers?" + params.toString(),
                {
                    method: "GET",
                    credentials: "same-origin",
                    headers: {
                        "Accept": "application/json"
                    },
                    signal: currentRequestController.signal
                }
            );

            let data;

            try {

                data = await response.json();

            } catch (parseError) {

                throw new Error(
                    "The server returned an unreadable response."
                );

            }

            if (!response.ok) {

                if (response.status === 401) {

                    throw new Error(
                        "Your session has expired. Please log in again."
                    );

                }

                if (response.status === 400) {

                    throw new Error(
                        data.message ||
                        "Please check the selected date and service."
                    );

                }

                throw new Error(
                    data.message ||
                    "Unable to retrieve professionals right now."
                );

            }

            if (!data || !Array.isArray(data.content)) {

                throw new Error(
                    "The professional discovery response has an unexpected format."
                );

            }

            renderProfessionals(data);

        } catch (error) {

            if (error.name === "AbortError") {
                return;
            }

            console.error(
                "KaamConnect professional discovery error:",
                error
            );

            showError(error.message);

        } finally {

            if (refreshButton) {
                refreshButton.disabled = false;
            }

        }

    }


    /* =====================================================
       14. EVENT LISTENERS
    ===================================================== */

    if (dateInput) {

        dateInput.min = getToday();

        /*
         * Tomorrow is the initial selection so the customer
         * can immediately explore upcoming availability.
         */

        dateInput.value = getTomorrow();

		dateInput.addEventListener(
		    "change",
		    function () {

		        currentPage = 0;

		        selectedBookingSlot = null;
		        currentInspectionQuote = null;

		        if (bookingPanel) {
		            bookingPanel.hidden = true;
		        }

		        if (bookingSuccessPanel) {
		            bookingSuccessPanel.hidden = true;
		        }

		        loadProfessionals();

		    }
		);
    }


    if (refreshButton) {

        refreshButton.addEventListener(
            "click",
            function () {

                loadProfessionals();

            }
        );

    }


    if (previousButton) {

        previousButton.addEventListener(
            "click",
            function () {

                if (currentPage > 0) {

                    currentPage--;

                    loadProfessionals();

                    container.scrollIntoView({
                        behavior: "smooth",
                        block: "start"
                    });

                }

            }
        );

    }


    if (nextButton) {

        nextButton.addEventListener(
            "click",
            function () {

                if (currentPage < totalPages - 1) {

                    currentPage++;

                    loadProfessionals();

                    container.scrollIntoView({
                        behavior: "smooth",
                        block: "start"
                    });

                }

            }
        );

    }

	
	/* =====================================================
	   BOOKING EVENT LISTENERS
	===================================================== */

	if (getInspectionFeeBtn) {

	    getInspectionFeeBtn.addEventListener(
	        "click",
	        fetchInspectionFeeQuote
	    );

	}

	if (acceptInspectionFee) {

	    acceptInspectionFee.addEventListener(
	        "change",
	        function () {

	            confirmCustomerBookingBtn.disabled =
	                !acceptInspectionFee.checked ||
	                !currentInspectionQuote;

	        }
	    );

	}

	if (confirmCustomerBookingBtn) {

	    confirmCustomerBookingBtn.addEventListener(
	        "click",
	        submitCustomerBooking
	    );

	}

    /* =====================================================
       15. INITIALIZE
    ===================================================== */

    const findButtons = [
        "findProfessionalsBtn",
        "loadProfessionalsBtn",
        "finalFindProfessionalsBtn"
    ];

    findButtons.forEach(function (buttonId) {

        const button = document.getElementById(buttonId);

        if (button) {

            button.addEventListener(
                "click",
                function () {

                    loadProfessionals();

                    const section = document.getElementById(
                        "professionalsSection"
                    );

                    if (section) {

                        section.scrollIntoView({
                            behavior: "smooth",
                            block: "start"
                        });

                    }

                }
            );

        }

    });


    /*
     * Load professionals automatically when the service
     * details page opens. The buttons can refresh the list.
     */

    loadProfessionals();


    console.log(
        "KaamConnect Professional Discovery initialized.",
        {
            specialisationId: specialisationId,
            pageSize: PAGE_SIZE
        }
    );

});
