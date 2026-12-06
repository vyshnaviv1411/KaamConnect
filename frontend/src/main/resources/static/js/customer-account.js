
document.addEventListener("DOMContentLoaded", function () {

    // -----------------------------------------------------
    // PROFILE PHOTO PREVIEW
    // -----------------------------------------------------

    const photoInput = document.getElementById("kcPhotoFile");
    const photoPreview = document.getElementById("kcPhotoPreview");
    const photoInitial = document.getElementById("kcPhotoInitial");

    if (photoInput) {
        photoInput.addEventListener("change", function () {

            const file = this.files && this.files[0];

            if (!file) {
                return;
            }

            const allowedTypes = [
                "image/jpeg",
                "image/png",
                "image/webp"
            ];

            if (!allowedTypes.includes(file.type)) {
                alert("Please choose a JPG, PNG or WEBP image.");
                this.value = "";
                return;
            }

            if (file.size > 5 * 1024 * 1024) {
                alert("The image must be 5 MB or smaller.");
                this.value = "";
                return;
            }

            const reader = new FileReader();

            reader.onload = function (event) {

                if (photoPreview) {
                    photoPreview.src = event.target.result;
                    photoPreview.style.display = "block";
                }

                if (photoInitial) {
                    photoInitial.style.display = "none";
                }
            };

            reader.readAsDataURL(file);
        });
    }

    // -----------------------------------------------------
    // ACCOUNT NAVIGATION HIGHLIGHT
    // -----------------------------------------------------

    const navLinks = document.querySelectorAll(
        ".kc-account-nav-link"
    );

    navLinks.forEach(function (link) {

        link.addEventListener("click", function () {

            navLinks.forEach(function (item) {
                item.classList.remove("active");
            });

            this.classList.add("active");
        });
    });

    // -----------------------------------------------------
    // ADDRESS FORM RESET
    // -----------------------------------------------------

    window.kcResetAddressForm = function () {

        const form = document.getElementById("kcAddressForm");

        if (!form) {
            return;
        }

        form.reset();

		document.getElementById("kcLatitude").value = "";
		document.getElementById("kcLongitude").value = "";

		if (window.kcClearAddressMap) {
		    window.kcClearAddressMap();
		}
        document.getElementById("kcAddressId").value = "";

        document.getElementById("kcAddressFormTitle").textContent =
            "Add a new address";

        document.getElementById("kcAddressSubmit").innerHTML =
            '<i class="bi bi-plus-circle"></i> Save address';

        document.getElementById("kcAddressFormTitle")
            .scrollIntoView({
                behavior: "smooth",
                block: "center"
            });
    };

    // -----------------------------------------------------
    // EDIT SAVED ADDRESS
    // -----------------------------------------------------

    window.kcEditAddress = function (button) {

        const data = button.dataset;

        document.getElementById("kcAddressId").value =
            data.id || "";

        document.getElementById("kcAddressLabel").value =
            data.label || "";

        document.getElementById("kcAddressLine").value =
            data.line || "";

        document.getElementById("kcLandmark").value =
            data.landmark || "";

        document.getElementById("kcLocality").value =
            data.locality || "";

        document.getElementById("kcCity").value =
            data.city || "";

        document.getElementById("kcState").value =
            data.state || "";

        document.getElementById("kcPincode").value =
            data.pincode || "";
			const latitude = button.dataset.lat || "";
			const longitude = button.dataset.lng || "";

			document.getElementById("kcLatitude").value = latitude;
			document.getElementById("kcLongitude").value = longitude;

			if (window.kcLoadAddressMap) {
			    window.kcLoadAddressMap(latitude, longitude);
			}
			
        document.getElementById("kcAddressFormTitle").textContent =
            "Edit saved address";

        document.getElementById("kcAddressSubmit").innerHTML =
            '<i class="bi bi-check2-circle"></i> Update address';

        document.getElementById("kcAddressForm")
            .scrollIntoView({
                behavior: "smooth",
                block: "center"
            });
    };
	
	// -----------------------------------------------------
	// CUSTOMER ADDRESS MAP
	// -----------------------------------------------------

	const mapElement = document.getElementById("kcAddressMap");

	if (mapElement && typeof L !== "undefined") {

	    const latitudeInput = document.getElementById("kcLatitude");
	    const longitudeInput = document.getElementById("kcLongitude");
	    const searchButton = document.getElementById("kcFindLocation");
	    const searchInput = document.getElementById("kcMapSearch");
	    const confirmButton = document.getElementById("kcConfirmLocation");
	    const mapStatus = document.getElementById("kcMapStatus");
	    const addressForm = document.getElementById("kcAddressForm");

	    let selectedMarker = null;
	    let selectedLatitude = null;
	    let selectedLongitude = null;
	    let locationConfirmed = false;
	    let reverseRequestId = 0;

	    // Initial map view: India
	    const addressMap = L.map("kcAddressMap").setView(
	        [20.5937, 78.9629],
	        5
	    );

	    // OpenStreetMap map tiles
	    L.tileLayer("https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png", {
	        maxZoom: 19,
	        attribution: '&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a>'
	    }).addTo(addressMap);

	    // Keep the map dimensions correct when displayed
	    requestAnimationFrame(function () {
	        addressMap.invalidateSize();
	    });

	    function updateMapStatus(message) {
	        mapStatus.textContent = message;
	    }

	    function fillAddressFields(address, fallback) {
	        const street = [
	            address.house_number,
	            address.road || address.pedestrian || address.footway
	                    || address.residential
	        ].filter(Boolean).join(" ");
	        document.getElementById("kcAddressLine").value =
	            (street || fallback || "").slice(0, 255);
	        document.getElementById("kcLocality").value =
	            address.suburb || address.neighbourhood
	                    || address.quarter || address.village || "";
	        document.getElementById("kcCity").value =
	            address.city || address.town || address.city_district
	                    || address.village || "";
	        document.getElementById("kcState").value =
	            address.state || address.state_district || "";
	        document.getElementById("kcPincode").value =
	            (address.postcode || "").replace(/\D/g, "").slice(0, 6);
	    }

	    async function reverseGeocode(latitude, longitude) {
	        const requestId = ++reverseRequestId;
	        searchInput.value = "";
	        fillAddressFields({}, "");
	        updateMapStatus("Finding the address for this map point...");
	        try {
	            const response = await fetch(
	                    "/location/reverse?latitude="
	                            + encodeURIComponent(latitude)
	                            + "&longitude="
	                            + encodeURIComponent(longitude));
	            if (!response.ok) {
	                throw new Error("Address lookup failed.");
	            }
	            if (response.status === 204) {
	                throw new Error("No matching address was found.");
	            }
	            const result = await response.json();
	            if (requestId !== reverseRequestId) {
	                return;
	            }
	            searchInput.value = result.displayName;
	            fillAddressFields(result.address || {}, result.displayName);
	            updateMapStatus(
	                    "Address found. Confirm the location before saving.");
	        } catch (error) {
	            if (requestId !== reverseRequestId) {
	                return;
	            }
	            console.error("Address reverse-geocoding error:", error);
	            updateMapStatus(
	                    "Coordinates are retained. Enter or correct the address manually, then confirm the location.");
	        }
	    }

	    function placeAddressMarker(latitude, longitude, zoom) {

	        selectedLatitude = Number(latitude);
	        selectedLongitude = Number(longitude);

	        if (selectedMarker) {
	            addressMap.removeLayer(selectedMarker);
	        }

	        selectedMarker = L.marker(
	            [selectedLatitude, selectedLongitude],
	            { draggable: true }
	        ).addTo(addressMap);

	        addressMap.setView(
	            [selectedLatitude, selectedLongitude],
	            zoom || 17
	        );

	        locationConfirmed = false;
	        confirmButton.disabled = false;

	        latitudeInput.value = "";
	        longitudeInput.value = "";

	        updateMapStatus(
	            "Location found. Adjust the pin if needed, then confirm it."
	        );

	        selectedMarker.on("dragend", function (event) {

	            const position = event.target.getLatLng();

	            selectedLatitude = position.lat;
	            selectedLongitude = position.lng;

	            locationConfirmed = false;
	            latitudeInput.value = "";
	            longitudeInput.value = "";

	            updateMapStatus(
	                "Pin moved. Please confirm your updated location."
	            );
	            reverseGeocode(selectedLatitude, selectedLongitude);
	        });
	    }

		
		let searchTimer = null;
		let latestSearchId = 0;

		const suggestionsBox = document.getElementById("kcMapSuggestions");

		// Search automatically while the customer types
		async function searchAddressSuggestions() {

		    const typedAddress = searchInput.value.trim();

		    if (typedAddress.length < 3) {
		        suggestionsBox.innerHTML = "";
		        suggestionsBox.style.display = "none";
		        return;
		    }

		    const searchId = ++latestSearchId;

		    const locality = document.getElementById("kcLocality").value;
		    const city = document.getElementById("kcCity").value;
		    const state = document.getElementById("kcState").value;
		    const pincode = document.getElementById("kcPincode").value;

		    const query = [
		        typedAddress,
		        locality,
		        city,
		        state,
		        pincode,
		        "India"
		    ].filter(Boolean).join(", ");

		    updateMapStatus("Finding matching addresses...");

		    try {

		        const response = await fetch(
		                "/location/search?query=" + encodeURIComponent(query));

		        if (!response.ok) {
		            throw new Error("Address search failed.");
		        }

		        const results = await response.json();

		        // Ignore old responses if a newer search has started
		        if (searchId !== latestSearchId) {
		            return;
		        }

		        suggestionsBox.innerHTML = "";

		        if (!results.length) {

		            suggestionsBox.style.display = "none";

		            updateMapStatus(
		                "No matching address found. Try adding your city or PIN code."
		            );

		            return;
		        }

		        results.forEach(function (result) {

		            const suggestion = document.createElement("button");

		            suggestion.type = "button";
		            suggestion.className = "kc-map-suggestion";
		            suggestion.textContent = result.displayName;

		            suggestion.addEventListener("click", function () {

		                placeAddressMarker(
		                    Number(result.latitude),
		                    Number(result.longitude),
		                    17
		                );
		                searchInput.value = result.displayName;
		                fillAddressFields(
		                        result.address || {}, result.displayName);

		                suggestionsBox.style.display = "none";
		                suggestionsBox.innerHTML = "";

		                updateMapStatus(
		                    "Location found. Adjust the pin if necessary and confirm it."
		                );
		            });

		            suggestionsBox.appendChild(suggestion);
		        });

		        suggestionsBox.style.display = "block";

		        updateMapStatus("Select your address from the suggestions.");

		    } catch (error) {

		        console.error("Address autocomplete error:", error);

		        suggestionsBox.style.display = "none";

		        updateMapStatus(
		            "Unable to search addresses right now. Please try again."
		        );
		    }
		}

		// Wait until typing pauses before searching
		searchInput.addEventListener("input", function () {

		    clearTimeout(searchTimer);
		    locationConfirmed = false;
		    latitudeInput.value = "";
		    longitudeInput.value = "";
		    confirmButton.disabled = true;

		    searchTimer = setTimeout(
		        searchAddressSuggestions,
		        1000
		    );
		});

		// Keep the existing button as an optional way to trigger suggestions
		searchButton.addEventListener("click", function () {

		    clearTimeout(searchTimer);
		    searchAddressSuggestions();
		});


	    // Clicking directly on the map places the pin
	    addressMap.on("click", function (event) {

	        placeAddressMarker(
	            event.latlng.lat,
	            event.latlng.lng,
	            17
	        );
	        reverseGeocode(event.latlng.lat, event.latlng.lng);
	    });

	    document.getElementById("kcUseCurrentLocation")
	            .addEventListener("click", function () {
	        if (!navigator.geolocation) {
	            updateMapStatus(
	                    "Current location is unavailable in this browser.");
	            return;
	        }
	        updateMapStatus("Getting your current location...");
	        navigator.geolocation.getCurrentPosition(
	                function (position) {
	                    const latitude = position.coords.latitude;
	                    const longitude = position.coords.longitude;
	                    placeAddressMarker(latitude, longitude, 17);
	                    reverseGeocode(latitude, longitude);
	                },
	                function (error) {
	                    const message = error.code === error.PERMISSION_DENIED
	                            ? "Location permission was denied. Search for an address or place the pin manually."
	                            : "Current location is unavailable. Search for an address or place the pin manually.";
	                    updateMapStatus(message);
	                },
	                { enableHighAccuracy: true, timeout: 10000 }
	        );
	    });

	    // Confirm the selected coordinates
	    confirmButton.addEventListener("click", function () {

	        if (
	            selectedLatitude === null ||
	            selectedLongitude === null ||
	            !Number.isFinite(selectedLatitude) ||
	            !Number.isFinite(selectedLongitude) ||
	            selectedLatitude < -90 || selectedLatitude > 90 ||
	            selectedLongitude < -180 || selectedLongitude > 180
	        ) {
	            updateMapStatus("Please search for your address or place a map pin first.");
	            return;
	        }

	        latitudeInput.value = selectedLatitude;
	        longitudeInput.value = selectedLongitude;

	        locationConfirmed = true;

	        updateMapStatus(
	            "Location confirmed successfully. You can now save your address."
	        );
	    });

	    // Clear map when adding a new address
	    window.kcClearAddressMap = function () {

	        if (selectedMarker) {
	            addressMap.removeLayer(selectedMarker);
	            selectedMarker = null;
	        }

	        selectedLatitude = null;
	        selectedLongitude = null;
	        locationConfirmed = false;

	        latitudeInput.value = "";
	        longitudeInput.value = "";

	        confirmButton.disabled = true;

	        addressMap.setView([20.5937, 78.9629], 5);

	        updateMapStatus(
	            "Search for your address to place the map pin."
	        );

	        requestAnimationFrame(function () {
	            addressMap.invalidateSize();
	        });
	    };

	    // Load previously saved coordinates when editing an address
	    window.kcLoadAddressMap = function (latitude, longitude) {

	        if (
	            latitude === "" ||
	            longitude === "" ||
	            latitude === null ||
	            longitude === null
	        ) {

	            window.kcClearAddressMap();
	            return;
	        }

	        placeAddressMarker(
	            parseFloat(latitude),
	            parseFloat(longitude),
	            17
	        );

	        latitudeInput.value = selectedLatitude;
	        longitudeInput.value = selectedLongitude;

	        locationConfirmed = true;

	        updateMapStatus(
	            "Saved location loaded. Drag the pin if you want to change it."
	        );

	        requestAnimationFrame(function () {
	            addressMap.invalidateSize();
	        });
	    };

	    // Do not save an address without confirming its map location
	    addressForm.addEventListener("submit", function (event) {

	        if (
	            !locationConfirmed ||
	            !latitudeInput.value ||
	            !longitudeInput.value ||
	            !Number.isFinite(Number(latitudeInput.value)) ||
	            !Number.isFinite(Number(longitudeInput.value)) ||
	            Number(latitudeInput.value) < -90 ||
	            Number(latitudeInput.value) > 90 ||
	            Number(longitudeInput.value) < -180 ||
	            Number(longitudeInput.value) > 180
	        ) {

	            event.preventDefault();

	            alert(
	                "Please search for your address, place the map pin and confirm your exact location before saving."
	            );

	            document.getElementById("kcAddressMap").scrollIntoView({
	                behavior: "smooth",
	                block: "center"
	            });
	        }
	    });
	}

    // -----------------------------------------------------
    // ACCOUNT DEACTIVATION
    // -----------------------------------------------------

    window.kcConfirmDeactivation = function () {

        const password =
            document.getElementById("kcDeactivatePassword");

        if (!password || !password.value.trim()) {
			alert(
			    window.kcTranslateAccountText
			        ? window.kcTranslateAccountText("Please enter your password.")
			        : "Please enter your password."
			);
            return false;
        }

        return confirm(
            "Are you sure you want to deactivate your KaamConnect account? " +
            "You will be logged out if the backend successfully deactivates it."
        );
    };

});
