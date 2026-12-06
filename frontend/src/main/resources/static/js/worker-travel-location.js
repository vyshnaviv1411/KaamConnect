(function () {
    "use strict";

    const mapElement = document.getElementById("workerOriginMap");
    if (!mapElement || typeof L === "undefined") {
        return;
    }

    const searchInput = document.getElementById("workerOriginSearch");
    const suggestions = document.getElementById("workerOriginSuggestions");
    const status = document.getElementById("workerOriginStatus");
    const latitudeInput = document.getElementById("workerOriginLatitude");
    const longitudeInput = document.getElementById("workerOriginLongitude");
    const confirmButton = document.getElementById("workerOriginConfirm");
    const form = document.getElementById("workerOriginForm");
    const addressLine = document.getElementById("originAddress");
    const locality = document.getElementById("originLocality");
    const city = document.getElementById("originCity");
    const state = document.getElementById("originState");
    const pincode = document.getElementById("originPincode");

    const latitudeValue = latitudeInput.value.trim();
    const longitudeValue = longitudeInput.value.trim();
    const initialLatitude = Number(latitudeValue);
    const initialLongitude = Number(longitudeValue);
    const hasInitialLocation = latitudeValue !== ""
            && longitudeValue !== ""
            && Number.isFinite(initialLatitude)
            && initialLatitude >= -90 && initialLatitude <= 90
            && Number.isFinite(initialLongitude)
            && initialLongitude >= -180 && initialLongitude <= 180;
    const map = L.map(mapElement).setView(
            hasInitialLocation
                    ? [initialLatitude, initialLongitude]
                    : [20.5937, 78.9629],
            hasInitialLocation ? 16 : 5);
    L.tileLayer("https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png", {
        maxZoom: 19,
        attribution: "&copy; OpenStreetMap contributors"
    }).addTo(map);

    let marker = null;
    let selectedLatitude = null;
    let selectedLongitude = null;
    let confirmed = false;
    let searchTimer = null;
    let searchVersion = 0;
    let reverseVersion = 0;

    function setStatus(message) {
        status.textContent = message;
    }

    function updateAddress(address, fallback) {
        const street = [
            address.house_number,
            address.road || address.pedestrian || address.residential
        ].filter(Boolean).join(" ");
        addressLine.value = (street || fallback || "").slice(0, 255);
        locality.value = address.suburb || address.neighbourhood
                || address.quarter || address.village || "";
        city.value = address.city || address.town || address.city_district
                || address.village || "";
        state.value = address.state || address.state_district || "";
        pincode.value = (address.postcode || "")
                .replace(/\D/g, "").slice(0, 6);
    }

    async function reverseGeocode(latitude, longitude) {
        const version = ++reverseVersion;
        searchInput.value = "";
        updateAddress({}, "");
        setStatus("Finding the address for this map point...");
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
            if (version !== reverseVersion) {
                return;
            }
            searchInput.value = result.displayName;
            updateAddress(result.address || {}, result.displayName);
            setStatus("Address found. Confirm the location before saving.");
        } catch (error) {
            if (version !== reverseVersion) {
                return;
            }
            console.error("Travel-origin reverse geocoding failed:", error);
            setStatus(
                    "Coordinates are retained. Enter the address manually, then confirm the location.");
        }
    }

    function placeMarker(latitude, longitude, zoom) {
        selectedLatitude = Number(latitude);
        selectedLongitude = Number(longitude);
        if (!Number.isFinite(selectedLatitude)
                || !Number.isFinite(selectedLongitude)
                || selectedLatitude < -90 || selectedLatitude > 90
                || selectedLongitude < -180 || selectedLongitude > 180) {
            setStatus("The selected coordinates are invalid.");
            return;
        }
        latitudeInput.value = "";
        longitudeInput.value = "";
        confirmed = false;
        confirmButton.disabled = false;
        if (marker) {
            map.removeLayer(marker);
        }
        marker = L.marker(
                [selectedLatitude, selectedLongitude],
                { draggable: true }).addTo(map);
        map.setView([selectedLatitude, selectedLongitude], zoom || 17);
        marker.on("dragend", function (event) {
            const position = event.target.getLatLng();
            selectedLatitude = position.lat;
            selectedLongitude = position.lng;
            confirmed = false;
            latitudeInput.value = "";
            longitudeInput.value = "";
            reverseGeocode(selectedLatitude, selectedLongitude);
        });
        setStatus("Move the pin if needed, then confirm the location.");
    }

    async function searchAddresses() {
        const query = [
            searchInput.value.trim(),
            locality.value,
            city.value,
            state.value,
            pincode.value,
            "India"
        ].filter(Boolean).join(", ");
        if (searchInput.value.trim().length < 3) {
            suggestions.replaceChildren();
            suggestions.style.display = "none";
            return;
        }

        const version = ++searchVersion;
        setStatus("Searching addresses...");
        try {
            const response = await fetch(
                    "/location/search?query=" + encodeURIComponent(query));
            if (!response.ok) {
                throw new Error("Address search failed.");
            }
            const results = await response.json();
            if (version !== searchVersion) {
                return;
            }
            suggestions.replaceChildren();
            if (results.length === 0) {
                suggestions.style.display = "none";
                setStatus("No matching addresses found. Try adding a city or PIN code.");
                return;
            }
            results.forEach(function (result) {
                const option = document.createElement("button");
                option.type = "button";
                option.className = "kc-map-suggestion";
                option.textContent = result.displayName;
                option.addEventListener("click", function () {
                    placeMarker(result.latitude, result.longitude, 17);
                    searchInput.value = result.displayName;
                    updateAddress(result.address || {}, result.displayName);
                    suggestions.replaceChildren();
                    suggestions.style.display = "none";
                    setStatus("Location selected. Confirm it before saving.");
                });
                suggestions.appendChild(option);
            });
            suggestions.style.display = "block";
            setStatus("Select the correct address from the results.");
        } catch (error) {
            if (version !== searchVersion) {
                return;
            }
            console.error("Travel-origin address search failed:", error);
            suggestions.style.display = "none";
            setStatus("Address search is unavailable. Place the map pin manually.");
        }
    }

    searchInput.addEventListener("input", function () {
        clearTimeout(searchTimer);
        confirmed = false;
        latitudeInput.value = "";
        longitudeInput.value = "";
        confirmButton.disabled = true;
        searchTimer = setTimeout(searchAddresses, 1000);
    });

    document.getElementById("workerOriginFind")
            .addEventListener("click", function () {
                clearTimeout(searchTimer);
                searchAddresses();
            });

    map.on("click", function (event) {
        placeMarker(event.latlng.lat, event.latlng.lng, 17);
        reverseGeocode(event.latlng.lat, event.latlng.lng);
    });

    document.getElementById("workerOriginCurrent")
            .addEventListener("click", function () {
                if (!navigator.geolocation) {
                    setStatus("Current location is unavailable in this browser.");
                    return;
                }
                setStatus("Getting your current location...");
                navigator.geolocation.getCurrentPosition(
                        function (position) {
                            placeMarker(
                                    position.coords.latitude,
                                    position.coords.longitude,
                                    17);
                            reverseGeocode(
                                    position.coords.latitude,
                                    position.coords.longitude);
                        },
                        function (error) {
                            setStatus(error.code === error.PERMISSION_DENIED
                                    ? "Location permission was denied. Search for an address or place the pin manually."
                                    : "Current location is unavailable. Search or place the pin manually.");
                        },
                        { enableHighAccuracy: true, timeout: 10000 });
            });

    confirmButton.addEventListener("click", function () {
        if (!Number.isFinite(selectedLatitude)
                || !Number.isFinite(selectedLongitude)
                || selectedLatitude < -90 || selectedLatitude > 90
                || selectedLongitude < -180 || selectedLongitude > 180) {
            setStatus("Select a valid map location first.");
            return;
        }
        latitudeInput.value = String(selectedLatitude);
        longitudeInput.value = String(selectedLongitude);
        confirmed = true;
        setStatus("Location confirmed. You can save the travel origin.");
    });

    form.addEventListener("submit", function (event) {
        const latitude = Number(latitudeInput.value);
        const longitude = Number(longitudeInput.value);
        if (!confirmed || !Number.isFinite(latitude)
                || !Number.isFinite(longitude)
                || latitude < -90 || latitude > 90
                || longitude < -180 || longitude > 180) {
            event.preventDefault();
            setStatus("Choose and confirm a valid location before saving.");
        }
    });

    if (hasInitialLocation) {
        placeMarker(initialLatitude, initialLongitude, 16);
        latitudeInput.value = String(initialLatitude);
        longitudeInput.value = String(initialLongitude);
        confirmed = true;
        setStatus("Current travel origin loaded. Select a new point to change it.");
    }
    requestAnimationFrame(function () {
        map.invalidateSize();
    });
})();
