
document.addEventListener("DOMContentLoaded", () => {

    // ==========================================
    // ELEMENT REFERENCES
    // ==========================================

    const form = document.getElementById("kcPostJobForm");
    const photosInput = document.getElementById("jobPhotos");
    const preview = document.getElementById("kcPhotoPreview");
    const message = document.getElementById("kcPostJobMessage");
    const submitButton = document.getElementById("kcPostJobSubmit");

    const preferredDateInput =
        document.getElementById("preferredDate");

    const preferredTimeSlotInput =
        document.getElementById("preferredTimeSlot");

    if (!form) return;

    // ==========================================
    // PREVENT PAST DATES
    // ==========================================

    function setMinimumDate() {

        const today = new Date();

        const year = today.getFullYear();
        const month = String(today.getMonth() + 1).padStart(2, "0");
        const day = String(today.getDate()).padStart(2, "0");

        const todayString = `${year}-${month}-${day}`;

        if (preferredDateInput) {
            preferredDateInput.min = todayString;
        }
    }

    setMinimumDate();

    if (preferredDateInput) {
        preferredDateInput.addEventListener("change", () => {

            if (preferredDateInput.value &&
                preferredDateInput.value < preferredDateInput.min) {

                preferredDateInput.value = "";

                showMessage(
                    "Please select today or a future date.",
                    "error"
                );
            }
        });
    }
	
	// ==========================================
	// PREFERRED DATE + AVAILABLE TIME SLOTS
	// ==========================================

	const timeSlotOptions = Array.from(
	    preferredTimeSlotInput.options
	).filter(option => option.value !== "");

	function updateAvailableTimeSlots() {

	    const selectedDate = preferredDateInput.value;
	    const now = new Date();

	    const year = now.getFullYear();
	    const month = String(now.getMonth() + 1).padStart(2, "0");
	    const day = String(now.getDate()).padStart(2, "0");

	    const todayString = `${year}-${month}-${day}`;

	    const isToday = selectedDate === todayString;

	    const currentMinutes =
	        now.getHours() * 60 + now.getMinutes();

	    let availableCount = 0;

	    timeSlotOptions.forEach(option => {

	        const startTime = option.value.split("-")[0];
	        const [hours, minutes] = startTime.split(":").map(Number);

	        const slotStartMinutes = hours * 60 + minutes;

	        const isPast =
	            isToday && slotStartMinutes <= currentMinutes;

	        const shouldHide = !selectedDate || isPast;

	        option.hidden = shouldHide;
	        option.disabled = shouldHide;

	        if (!shouldHide) {
	            availableCount++;
	        }
	    });

	    // Clear a previously selected slot if it is no longer valid.
	    const selectedOption =
	        preferredTimeSlotInput.selectedOptions[0];

	    if (selectedOption && selectedOption.value &&
	        selectedOption.disabled) {
	        preferredTimeSlotInput.value = "";
	    }

	    const hint = document.getElementById("preferredTimeSlotHint");

	    if (!selectedDate) {

	        preferredTimeSlotInput.disabled = true;
	        preferredTimeSlotInput.options[0].text =
	            "Choose a service date first";

	        hint.textContent =
	            "Select a date to see available time slots.";

	    } else if (isToday && availableCount === 0) {

	        preferredTimeSlotInput.disabled = true;
	        preferredTimeSlotInput.options[0].text =
	            "No time slots remaining today";

	        hint.textContent =
	            "Please select tomorrow or another future date.";

	    } else {

	        preferredTimeSlotInput.disabled = false;
	        preferredTimeSlotInput.options[0].text =
	            "Choose a preferred time slot";

	        hint.textContent =
	            `${availableCount} time slot(s) available for your selected date.`;
	    }
	}

	// Set the minimum selectable date.
	function setMinimumDate() {

	    const now = new Date();

	    const year = now.getFullYear();
	    const month = String(now.getMonth() + 1).padStart(2, "0");
	    const day = String(now.getDate()).padStart(2, "0");

	    preferredDateInput.min = `${year}-${month}-${day}`;
	}

	setMinimumDate();

	preferredDateInput.addEventListener(
	    "change",
	    updateAvailableTimeSlots
	);

	updateAvailableTimeSlots();

    // ==========================================
    // CSRF PROTECTION
    // ==========================================

    function csrfHeaders() {

        const token =
            document.querySelector('meta[name="_csrf"]')?.content;

        const header =
            document.querySelector('meta[name="_csrf_header"]')?.content;

        return token && header
            ? { [header]: token }
            : {};
    }

    // ==========================================
    // PHOTO VALIDATION
    // ==========================================

    const MAX_PHOTOS = 5;
    const MAX_SIZE = 5 * 1024 * 1024;

    let selectedFiles = [];

    function showMessage(text, type) {

        message.textContent = text;
        message.className = "kc-post-job-message " + type;
    }

    function validatePhotos(files) {

        if (files.length > MAX_PHOTOS) {
            throw new Error("You can select a maximum of 5 photos.");
        }

        for (const file of files) {

            if (!["image/jpeg", "image/png"].includes(file.type)) {
                throw new Error("Only JPEG and PNG photos are allowed.");
            }

            if (file.size > MAX_SIZE) {
                throw new Error("Each photo must be 5 MB or smaller.");
            }
        }
    }

    // ==========================================
    // PHOTO PREVIEW
    // ==========================================

    function renderPreview() {

        preview.replaceChildren();

        selectedFiles.forEach(file => {

            const image = document.createElement("img");
            const objectUrl = URL.createObjectURL(file);

            image.src = objectUrl;
            image.alt = file.name;

            image.onload = () => URL.revokeObjectURL(objectUrl);

            preview.appendChild(image);
        });
    }

    photosInput.addEventListener("change", () => {

        try {

            selectedFiles = Array.from(photosInput.files);

            validatePhotos(selectedFiles);

            renderPreview();
            showMessage("", "");

        } catch (error) {

            selectedFiles = [];
            photosInput.value = "";

            renderPreview();

            showMessage(error.message, "error");
        }
    });

    // ==========================================
    // RESPONSE HANDLING
    // ==========================================

    async function readResponse(response) {

        const text = await response.text();

        if (!response.ok) {

            let detail = text;

            try {
                const json = JSON.parse(text);
                detail = json.message || json.detail || json.error || text;
            } catch (_) {}

            throw new Error(detail || "Request failed.");
        }

        if (!text) return {};

        return JSON.parse(text);
    }

    // ==========================================
    // CREATE OPPORTUNITY
    // ==========================================

    form.addEventListener("submit", async event => {

        event.preventDefault();

        try {

            const title =
                document.getElementById("jobTitle").value.trim();

            const categoryId =
                document.getElementById("jobCategory").value;

            const description =
                document.getElementById("jobDescription").value.trim();

            const addressId =
                document.getElementById("jobAddress").value;

            const minimumValue =
                document.getElementById("minimumBudget").value;

            const maximumValue =
                document.getElementById("maximumBudget").value;

            const preferredDate =
                preferredDateInput?.value || "";

            const preferredTimeSlot =
                preferredTimeSlotInput?.value || "";

            // Required field validation

            if (!title || !categoryId || !description || !addressId) {
                throw new Error("Please complete all required fields.");
            }

            if (title.length > 150 || description.length > 2000) {
                throw new Error("Please check the title and description length.");
            }

            // Date validation

            if (preferredDateInput && preferredDateInput.min &&
                preferredDate &&
                preferredDate < preferredDateInput.min) {

                throw new Error("Please select today or a future date.");
            }

            // Budget validation

            const minimumBudget =
                minimumValue === "" ? null : Number(minimumValue);

            const maximumBudget =
                maximumValue === "" ? null : Number(maximumValue);

            if (minimumBudget !== null &&
                (!Number.isFinite(minimumBudget) || minimumBudget < 0)) {
                throw new Error("Enter a valid minimum budget.");
            }

            if (maximumBudget !== null &&
                (!Number.isFinite(maximumBudget) || maximumBudget < 0)) {
                throw new Error("Enter a valid maximum budget.");
            }

            if (minimumBudget !== null &&
                maximumBudget !== null &&
                minimumBudget > maximumBudget) {
                throw new Error("Minimum budget cannot exceed maximum budget.");
            }

            if (preferredTimeSlot && !preferredDate) {
                throw new Error("Please select a preferred service date for your time slot.");
            }

            validatePhotos(selectedFiles);

            // Request payload

            const payload = {

                categoryId: Number(categoryId),
                addressId: Number(addressId),

                title,
                description,

                minimumBudget,
                maximumBudget,

                preferredDate: preferredDate || null,
                preferredTimeSlot: preferredTimeSlot || null
            };

            submitButton.disabled = true;

            submitButton.querySelector("span").textContent =
                "Posting your job...";

            showMessage("Creating your job...", "");

            // STEP 1: CREATE JOB

            const createResponse = await fetch(
                "/customer/api/opportunities",
                {
                    method: "POST",

                    headers: {
                        "Content-Type": "application/json",
                        ...csrfHeaders()
                    },

                    body: JSON.stringify(payload)
                }
            );

            const opportunity = await readResponse(createResponse);

            if (!opportunity.opportunityId) {
                throw new Error("The job was created but its ID was not returned.");
            }

            // STEP 2: UPLOAD PHOTOS

            if (selectedFiles.length > 0) {

                showMessage("Job created. Uploading your photos...", "");

                const formData = new FormData();

                selectedFiles.forEach(file => {
                    formData.append("files", file);
                });

                const photoResponse = await fetch(
                    `/customer/api/opportunities/${opportunity.opportunityId}/photos`,
                    {
                        method: "POST",

                        headers: {
                            ...csrfHeaders()
                        },

                        body: formData
                    }
                );

                await readResponse(photoResponse);
            }

            // STEP 3: SUCCESS

            showMessage(
                "Your job has been posted successfully!",
                "success"
            );

            form.reset();

            selectedFiles = [];

            renderPreview();

            setMinimumDate();

            setTimeout(() => {
                window.location.href =
                    "/customer/dashboard?tab=post-job";
            }, 1200);

        } catch (error) {

            showMessage(
                error.message || "Unable to post your job.",
                "error"
            );

        } finally {

            submitButton.disabled = false;

            submitButton.querySelector("span").textContent =
                "Post my job";
        }
    });
});
