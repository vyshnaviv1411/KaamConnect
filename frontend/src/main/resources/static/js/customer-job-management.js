(() => {
    "use strict";

    function csrfHeaders() {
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

    async function readResponse(response) {
        const contentType = response.headers.get("content-type") || "";

        let body;

        if (contentType.includes("application/json")) {
            body = await response.json();
        } else {
            body = await response.text();
        }

        if (!response.ok) {
            const message =
                body?.message ||
                body?.detail ||
                body ||
                "The request could not be completed.";

            throw new Error(
                typeof message === "string"
                    ? message
                    : "The request could not be completed."
            );
        }

        return body;
    }

    // -----------------------------------------------------
    // CLOSE JOB
    // -----------------------------------------------------

    window.closeCustomerJob = async function (button) {

        const jobId = button.dataset.jobId;

        if (!jobId) {
            return;
        }

        const confirmed = window.confirm(
            "Are you sure you want to close this job? " +
            "Workers will no longer be able to respond to it."
        );

        if (!confirmed) {
            return;
        }

        const originalText = button.innerHTML;

        button.disabled = true;
        button.textContent = "Closing...";

        try {

            const response = await fetch(
                `/customer/api/jobs/${encodeURIComponent(jobId)}/close`,
                {
                    method: "PATCH",
                    headers: csrfHeaders()
                }
            );

            await readResponse(response);

            window.alert("Your job has been closed.");

            window.location.reload();

        } catch (error) {

            window.alert(error.message || "Unable to close this job.");

            button.disabled = false;
            button.innerHTML = originalText;
        }
    };

    // -----------------------------------------------------
    // ACCEPT / REJECT WORKER INTEREST
    // -----------------------------------------------------

    window.processCustomerInterest = async function (button, action) {

        const jobId = button.dataset.jobId;
        const interestId = button.dataset.interestId;

        if (!jobId || !interestId) {
            return;
        }

        if (action !== "accept" && action !== "reject") {
            return;
        }

        const message = action === "accept"
            ? "Select this worker? The opportunity will become FILLED and other pending interests will be rejected. This does not create a booking."
            : "Reject this worker's interest?";

        if (!window.confirm(message)) {
            return;
        }

        const originalText = button.innerHTML;

        button.disabled = true;
        button.textContent = "Processing...";

        const endpoint =
            `/customer/api/jobs/${encodeURIComponent(jobId)}` +
            `/interests/${encodeURIComponent(interestId)}/${action}`;

        try {

            const response = await fetch(endpoint, {
                method: "PATCH",
                headers: csrfHeaders()
            });

            await readResponse(response);

            window.alert(
                action === "accept"
                    ? "Worker selected. Continue through the booking workflow separately."
                    : "Worker interest rejected."
            );

            window.location.reload();

        } catch (error) {

            window.alert(error.message || "Unable to process this interest.");

            button.disabled = false;
            button.innerHTML = originalText;
        }
    };

    // -----------------------------------------------------
    // EDIT JOB
    // -----------------------------------------------------

    const editForm = document.getElementById("kcEditJobForm");

    if (editForm) {

        editForm.addEventListener("submit", async function (event) {

            event.preventDefault();

            const jobId = editForm.dataset.jobId;
            const message = document.getElementById("kcEditJobMessage");
            const submitButton = document.getElementById("kcEditJobSubmit");

            const preferredDate =
                document.getElementById("editPreferredDate").value || null;

            const preferredTimeSlot =
                document.getElementById("editPreferredTimeSlot").value || null;

            const minimumBudgetValue =
                document.getElementById("editMinimumBudget").value;

            const maximumBudgetValue =
                document.getElementById("editMaximumBudget").value;

            const request = {
                title: document.getElementById("editJobTitle").value.trim(),
                categoryId: Number(
                    document.getElementById("editJobCategory").value
                ),
                description: document.getElementById("editJobDescription").value.trim(),
                addressId: Number(
                    document.getElementById("editJobAddress").value
                ),
                minimumBudget: minimumBudgetValue === ""
                    ? null
                    : Number(minimumBudgetValue),
                maximumBudget: maximumBudgetValue === ""
                    ? null
                    : Number(maximumBudgetValue),
                preferredDate: preferredDate,
                preferredTimeSlot: preferredDate
                    ? preferredTimeSlot
                    : null
            };

            if (
                !request.title ||
                !request.description ||
                !request.categoryId ||
                !request.addressId
            ) {
                message.textContent = "Please complete all required fields.";
                message.className = "kc-post-job-message error";
                return;
            }

            if (
                request.minimumBudget !== null &&
                request.maximumBudget !== null &&
                request.minimumBudget > request.maximumBudget
            ) {
                message.textContent =
                    "Minimum budget cannot be greater than maximum budget.";
                message.className = "kc-post-job-message error";
                return;
            }

            if (
                request.minimumBudget !== null &&
                request.minimumBudget < 0
            ) {
                message.textContent = "Budget cannot be negative.";
                message.className = "kc-post-job-message error";
                return;
            }

            if (
                request.maximumBudget !== null &&
                request.maximumBudget < 0
            ) {
                message.textContent = "Budget cannot be negative.";
                message.className = "kc-post-job-message error";
                return;
            }

            submitButton.disabled = true;
            submitButton.querySelector("span").textContent = "Saving...";

            message.textContent = "";

            try {

                const response = await fetch(
                    `/customer/api/jobs/${encodeURIComponent(jobId)}`,
                    {
                        method: "PUT",
                        headers: csrfHeaders(),
                        body: JSON.stringify(request)
                    }
                );

                await readResponse(response);

                message.textContent = "Job updated successfully.";
                message.className = "kc-post-job-message success";

                window.location.href = `/customer/jobs/${encodeURIComponent(jobId)}`;

            } catch (error) {

                message.textContent =
                    error.message || "Unable to update your job.";

                message.className = "kc-post-job-message error";

                submitButton.disabled = false;
                submitButton.querySelector("span").textContent = "Save changes";
            }
        });
    }

	// -----------------------------------------------------
	// MY JOBS — SEARCH, FILTER AND SORT
	// -----------------------------------------------------

	let currentCustomerJobFilter = "ALL";

	function applyCustomerJobFilters() {

	    const list = document.getElementById("kcMyJobsList");

	    if (!list) {
	        return;
	    }

	    const searchInput = document.getElementById("kcJobsSearch");
	    const sortSelect = document.getElementById("kcJobsSort");

	    const searchTerm = (searchInput?.value || "")
	        .trim()
	        .toLowerCase();

	    const sortMode = sortSelect?.value || "newest";

	    const cards = Array.from(
	        list.querySelectorAll(".kc-my-job-card")
	    );

	    // Sort the cards.
	    cards.sort((a, b) => {

	        const aCreated = a.dataset.createdAt || "";
	        const bCreated = b.dataset.createdAt || "";

	        const aDate = a.dataset.preferredDate || "";
	        const bDate = b.dataset.preferredDate || "";

	        const aTitle = a.dataset.jobTitle || "";
	        const bTitle = b.dataset.jobTitle || "";

	        switch (sortMode) {

	            case "oldest":
	                return aCreated.localeCompare(bCreated);

	            case "date-asc":
	                if (!aDate || aDate === "null") return 1;
	                if (!bDate || bDate === "null") return -1;
	                return aDate.localeCompare(bDate);

	            case "date-desc":
	                if (!aDate || aDate === "null") return 1;
	                if (!bDate || bDate === "null") return -1;
	                return bDate.localeCompare(aDate);

	            case "title":
	                return aTitle.localeCompare(bTitle);

	            case "newest":
	            default:
	                return bCreated.localeCompare(aCreated);
	        }
	    });

	    cards.forEach(card => list.appendChild(card));

	    let visibleCount = 0;

	    cards.forEach(card => {

	        const status = card.dataset.jobStatus || "";

	        const searchableText = [
	            card.dataset.jobTitle,
	            card.dataset.jobCategory,
	            card.dataset.jobLocation,
	            card.innerText
	        ].join(" ").toLowerCase();

	        const matchesStatus =
	            currentCustomerJobFilter === "ALL" ||
	            status === currentCustomerJobFilter;

	        const matchesSearch =
	            !searchTerm || searchableText.includes(searchTerm);

	        const visible = matchesStatus && matchesSearch;

	        card.hidden = !visible;

	        if (visible) {
	            visibleCount++;
	        }
	    });

	    const emptyMessage = document.getElementById("kcJobsFilterEmpty");

	    if (emptyMessage) {
	        emptyMessage.hidden = visibleCount !== 0;
	    }
	}

	window.filterCustomerJobs = function (status, button) {

	    currentCustomerJobFilter = status;

	    document.querySelectorAll("[data-job-filter]").forEach(item => {
	        item.classList.remove("active");
	    });

	    if (button) {
	        button.classList.add("active");
	    }

	    applyCustomerJobFilters();
	};

	const jobsSearchInput = document.getElementById("kcJobsSearch");
	const jobsSortSelect = document.getElementById("kcJobsSort");

	if (jobsSearchInput) {
	    jobsSearchInput.addEventListener(
	        "input",
	        applyCustomerJobFilters
	    );
	}

	if (jobsSortSelect) {
	    jobsSortSelect.addEventListener(
	        "change",
	        applyCustomerJobFilters
	    );
	}

	applyCustomerJobFilters();
	
	// -----------------------------------------------------
	// SEARCH CLEAR BUTTON
	// -----------------------------------------------------

	const jobsSearchClear = document.getElementById("kcJobsSearchClear");

	function updateSearchClearButton() {

	    if (!jobsSearchInput || !jobsSearchClear) {
	        return;
	    }

	    jobsSearchClear.classList.toggle(
	        "visible",
	        jobsSearchInput.value.trim().length > 0
	    );
	}

	if (jobsSearchInput) {
	    jobsSearchInput.addEventListener(
	        "input",
	        updateSearchClearButton
	    );
	}

	if (jobsSearchClear && jobsSearchInput) {

	    jobsSearchClear.addEventListener("click", () => {

	        jobsSearchInput.value = "";

	        updateSearchClearButton();

	        applyCustomerJobFilters();

	        jobsSearchInput.focus();
	    });
	}
	
	// -----------------------------------------------------
	// REPOST EXPIRED OPPORTUNITY
	// -----------------------------------------------------

	const repostForm = document.getElementById("kcRepostJobForm");

	if (repostForm) {

	    const dateInput = document.getElementById("repostPreferredDate");

	    // Use the browser's local date for the minimum date.
	    const today = new Date();
	    const localToday = [
	        today.getFullYear(),
	        String(today.getMonth() + 1).padStart(2, "0"),
	        String(today.getDate()).padStart(2, "0")
	    ].join("-");

	    dateInput.min = localToday;

	    repostForm.addEventListener("submit", async function (event) {

	        event.preventDefault();

	        const jobId = repostForm.dataset.jobId;
	        const message = document.getElementById("kcRepostMessage");
	        const submitButton = document.getElementById("kcRepostSubmit");

	        const request = {
	            preferredDate: dateInput.value,
	            preferredTimeSlot:
	                document.getElementById("repostPreferredTimeSlot").value || null
	        };

	        if (!request.preferredDate) {
	            message.textContent = "Please select a new preferred date.";
	            message.className = "kc-post-job-message error";
	            return;
	        }

	        if (request.preferredDate < localToday) {
	            message.textContent = "The new preferred date cannot be in the past.";
	            message.className = "kc-post-job-message error";
	            return;
	        }

	        if (!window.confirm(
	            "Create a new opportunity using these job details and schedule?"
	        )) {
	            return;
	        }

	        submitButton.disabled = true;
	        submitButton.querySelector("span").textContent = "Reposting...";

	        message.textContent = "";

	        try {

	            const response = await fetch(
	                `/customer/api/jobs/${encodeURIComponent(jobId)}/repost`,
	                {
	                    method: "POST",
	                    headers: csrfHeaders(),
	                    body: JSON.stringify(request)
	                }
	            );

	            const result = await readResponse(response);

	            const newId = result.opportunityId;

	            if (!newId) {
	                throw new Error(
	                    "The new job was created, but its ID was not returned."
	                );
	            }

	            window.location.href = `/customer/jobs/${encodeURIComponent(newId)}`;

	        } catch (error) {

	            message.textContent =
	                error.message || "Unable to repost this opportunity.";

	            message.className = "kc-post-job-message error";

	            submitButton.disabled = false;
	            submitButton.querySelector("span").textContent = "Repost opportunity";
	        }
	    });
	}

})();