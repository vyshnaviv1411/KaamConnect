
document.addEventListener("DOMContentLoaded", function () {
    "use strict";

    /* =====================================================
       1. CATEGORY IMAGE HANDLING
       ===================================================== */

    const CATEGORY_IMAGE_BASE = "/images/services/";

    const FALLBACK_IMAGE = CATEGORY_IMAGE_BASE + "handyman.webp";

    const categoryImages = {
        "plumbing": "plumbing.webp",
        "electrical": "electrical.webp",
        "electrical services": "electrical.webp",
        "home cleaning": "home-cleaning.webp",
        "painting": "painting.webp",
        "carpentry": "carpentry.webp",
        "appliance repair": "appliance-repair.webp",
        "ac services": "ac-services.webp",
        "pest control": "pest-control.webp",
        "gardening": "gardening.webp",
        "handyman services": "handyman.webp"
    };

    function normalizeName(value) {
        return (value || "")
            .toString()
            .trim()
            .toLowerCase()
            .replace(/\s+/g, " ");
    }

    document.querySelectorAll(".kc-discover-category-photo")
        .forEach(function (image) {

            const categoryName = normalizeName(
                image.dataset.categoryName
            );

            const imageFile =
                categoryImages[categoryName] || "handyman.webp";

            image.onerror = function () {
                image.onerror = null;
                image.src = FALLBACK_IMAGE;
            };

            image.src = CATEGORY_IMAGE_BASE + imageFile;
        });


    /* =====================================================
       2. CATEGORY CARD NAVIGATION
       ===================================================== */

    const categoryGrid = document.getElementById(
        "serviceCategoryGrid"
    );

    if (categoryGrid) {

        categoryGrid.addEventListener("click", function (event) {

            const categoryCard = event.target.closest(
                ".kc-discover-category-card"
            );

            if (!categoryCard || !categoryGrid.contains(categoryCard)) {
                return;
            }

            const categoryId = categoryCard.dataset.categoryId;

            if (!categoryId || !/^\d+$/.test(categoryId)) {
                console.error(
                    "KaamConnect: Invalid category ID.",
                    categoryId
                );
                return;
            }

            window.location.href =
                "/customer/category/" + encodeURIComponent(categoryId);
        });

    }


    /* =====================================================
       3. CATEGORY CAROUSEL
       ===================================================== */

    const carouselTrack = document.getElementById(
        "serviceCategoryGrid"
    );

    const previousButton = document.getElementById(
        "categoryCarouselPrev"
    );

    const nextButton = document.getElementById(
        "categoryCarouselNext"
    );

    function updateCarouselButtons() {

        if (!carouselTrack) {
            return;
        }

        const maxScroll =
            carouselTrack.scrollWidth - carouselTrack.clientWidth;

        if (previousButton) {
            previousButton.disabled =
                carouselTrack.scrollLeft <= 2;
        }

        if (nextButton) {
            nextButton.disabled =
                carouselTrack.scrollLeft >= maxScroll - 2;
        }
    }

    if (carouselTrack) {

        if (previousButton) {
            previousButton.addEventListener("click", function () {

                carouselTrack.scrollBy({
                    left: -280,
                    behavior: "smooth"
                });

            });
        }

        if (nextButton) {
            nextButton.addEventListener("click", function () {

                carouselTrack.scrollBy({
                    left: 280,
                    behavior: "smooth"
                });

            });
        }

        carouselTrack.addEventListener(
            "scroll",
            updateCarouselButtons
        );

        window.addEventListener(
            "resize",
            updateCarouselButtons
        );

        updateCarouselButtons();

        // Recheck after images and layout have loaded.
        window.addEventListener("load", updateCarouselButtons);
    }


    /* =====================================================
       4. CATEGORY SEARCH
       ===================================================== */

    const searchInput = document.getElementById(
        "serviceSearchInput"
    );

    const searchButton = document.getElementById(
        "serviceSearchButton"
    );

    const categoryCards = categoryGrid
        ? Array.from(
            categoryGrid.querySelectorAll(
                ".kc-discover-category-card"
            )
        )
        : [];

    function searchCategories() {

        if (!searchInput || categoryCards.length === 0) {
            return;
        }

        const searchTerm = normalizeName(searchInput.value);

        categoryCards.forEach(function (card) {

            const categoryName = normalizeName(
                card.dataset.categoryName
            );

            const cardText = normalizeName(card.textContent);

            const matches =
                searchTerm === "" ||
                categoryName.includes(searchTerm) ||
                cardText.includes(searchTerm);

            card.hidden = !matches;
        });

        // Start at the first matching card.
        if (carouselTrack) {
            carouselTrack.scrollTo({
                left: 0,
                behavior: "smooth"
            });

            updateCarouselButtons();
        }
    }

    if (searchButton) {
        searchButton.addEventListener(
            "click",
            searchCategories
        );
    }

    if (searchInput) {

        searchInput.addEventListener("keydown", function (event) {

            if (event.key === "Enter") {
                event.preventDefault();
                searchCategories();
            }

        });

        searchInput.addEventListener("input", function () {

            if (searchInput.value.trim() === "") {
                searchCategories();
            }

        });
    }


    /* =====================================================
       5. INITIALIZATION
       ===================================================== */

    console.log(
        "KaamConnect Discover Services initialized."
    );

});
