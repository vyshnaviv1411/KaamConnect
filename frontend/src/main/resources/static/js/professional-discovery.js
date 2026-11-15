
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

    if (!page || !container || !dateInput) {
        return;
    }


    /* =====================================================
       1. CONFIGURATION
    ===================================================== */

    const specialisationId = page.dataset.serviceId;

    const PAGE_SIZE = 6;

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
                "Appointment slots"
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

        const slots = availability &&
            Array.isArray(availability.slots)
                ? availability.slots
                : [];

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

            const slotChip = createElement(
                "span",
                "kc-professional-slot-chip"
            );

            slotChip.appendChild(
                createIcon("bi bi-clock")
            );

            slotChip.appendChild(
                document.createTextNode(
                    start + " – " + end
                )
            );

            slotList.appendChild(slotChip);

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
