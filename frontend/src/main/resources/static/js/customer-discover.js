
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

    const carouselSection = carouselTrack
        ? carouselTrack.closest(".kc-discover-section")
        : null;
    const reducedMotion = window.matchMedia(
        "(prefers-reduced-motion: reduce)"
    );
    const hoverAvailable = window.matchMedia("(hover: hover)");
    let carouselLoopWidth = 0;
    let carouselHovered = false;
    let carouselFocused = false;
    let interactionPauseUntil = 0;
    let previousFrameTime = 0;
    let rebuildCarouselLoop = function () {};
    let pauseForInteraction = function () {};

    function updateCarouselButtons() {

        if (!carouselTrack) {
            return;
        }

        const visibleCards = Array.from(
            carouselTrack.querySelectorAll(
                ".kc-discover-category-card:not([data-carousel-clone])"
            )
        ).filter(function (card) {
            return !card.hidden;
        });
        const canNavigate = visibleCards.length > 1;

        if (previousButton) {
            previousButton.disabled = !canNavigate;
        }

        if (nextButton) {
            nextButton.disabled = !canNavigate;
        }
    }

    if (carouselTrack) {

        rebuildCarouselLoop = function () {
            carouselTrack.querySelectorAll(
                "[data-carousel-clone='true']"
            ).forEach(function (clone) {
                clone.remove();
            });

            const visibleCards = Array.from(
                carouselTrack.querySelectorAll(
                    ".kc-discover-category-card:not([data-carousel-clone])"
                )
            ).filter(function (card) {
                return !card.hidden;
            });

            carouselLoopWidth = 0;
            carouselTrack.scrollLeft = 0;

            if (visibleCards.length < 2) {
                updateCarouselButtons();
                return;
            }

            const gap = parseFloat(
                window.getComputedStyle(carouselTrack).columnGap
            ) || 0;
            const setWidth = visibleCards.reduce(function (width, card) {
                return width + card.getBoundingClientRect().width;
            }, 0) + gap * (visibleCards.length - 1);

            if (setWidth <= 0) {
                updateCarouselButtons();
                return;
            }

            const copyCount = Math.ceil(
                carouselTrack.clientWidth / setWidth
            ) + 1;

            for (let copyIndex = 0; copyIndex < copyCount; copyIndex += 1) {
                visibleCards.forEach(function (card) {
                    const clone = card.cloneNode(true);
                    clone.dataset.carouselClone = "true";
                    clone.setAttribute("aria-hidden", "true");
                    clone.tabIndex = -1;
                    clone.style.animation = "none";
                    carouselTrack.appendChild(clone);
                });
            }

            const firstClone = carouselTrack.querySelector(
                "[data-carousel-clone='true']"
            );
            if (firstClone) {
                carouselLoopWidth =
                    firstClone.getBoundingClientRect().left
                    - visibleCards[0].getBoundingClientRect().left;
            }
            updateCarouselButtons();
        };

        function normalizeCarouselPosition() {
            if (carouselLoopWidth <= 0) {
                return;
            }
            if (carouselTrack.scrollLeft >= carouselLoopWidth) {
                carouselTrack.scrollLeft -= carouselLoopWidth;
            } else if (carouselTrack.scrollLeft < 0) {
                carouselTrack.scrollLeft += carouselLoopWidth;
            }
        }

        pauseForInteraction = function () {
            interactionPauseUntil = Date.now() + 5000;
        };

        function moveCarousel(direction) {
            if (carouselLoopWidth <= 0) {
                return;
            }

            pauseForInteraction();
            normalizeCarouselPosition();
            const step = 280;
            const currentPosition = carouselTrack.scrollLeft;

            if (direction > 0 && currentPosition + step >= carouselLoopWidth) {
                const remainder = currentPosition + step - carouselLoopWidth;
                carouselTrack.scrollLeft = 0;
                carouselTrack.scrollBy({
                    left: remainder,
                    behavior: reducedMotion.matches ? "auto" : "smooth"
                });
            } else if (direction < 0 && currentPosition - step < 0) {
                const remainder = currentPosition - step;
                carouselTrack.scrollLeft = carouselLoopWidth;
                carouselTrack.scrollBy({
                    left: remainder,
                    behavior: reducedMotion.matches ? "auto" : "smooth"
                });
            } else {
                carouselTrack.scrollBy({
                    left: direction * step,
                    behavior: reducedMotion.matches ? "auto" : "smooth"
                });
            }
        }

        if (previousButton) {
            previousButton.addEventListener("click", function () {
                moveCarousel(-1);
            });
        }

        if (nextButton) {
            nextButton.addEventListener("click", function () {
                moveCarousel(1);
            });
        }

        carouselTrack.addEventListener("scroll", function () {
            normalizeCarouselPosition();
            updateCarouselButtons();
        });

        if (carouselSection) {
            carouselSection.addEventListener("pointerenter", function () {
                carouselHovered = hoverAvailable.matches;
            });
            carouselSection.addEventListener("pointerleave", function () {
                carouselHovered = false;
            });
            carouselSection.addEventListener("focusin", function () {
                carouselFocused = true;
            });
            carouselSection.addEventListener("focusout", function (event) {
                if (!carouselSection.contains(event.relatedTarget)) {
                    carouselFocused = false;
                }
            });
            carouselSection.addEventListener(
                "pointerdown", pauseForInteraction, { passive: true }
            );
            carouselSection.addEventListener(
                "wheel", pauseForInteraction, { passive: true }
            );
        }

        function animateCarousel(timestamp) {
            if (previousFrameTime === 0) {
                previousFrameTime = timestamp;
            }
            const elapsed = Math.min(timestamp - previousFrameTime, 50);
            previousFrameTime = timestamp;

            const shouldMove = carouselLoopWidth > 0
                && !reducedMotion.matches
                && document.visibilityState === "visible"
                && !carouselHovered
                && !carouselFocused
                && Date.now() >= interactionPauseUntil;

            carouselTrack.classList.toggle("is-autoplaying", shouldMove);
            if (shouldMove) {
                carouselTrack.scrollLeft += elapsed * 0.025;
                normalizeCarouselPosition();
            }
            window.requestAnimationFrame(animateCarousel);
        }

        rebuildCarouselLoop();

        window.addEventListener("resize", function () {
            rebuildCarouselLoop();
        });

        document.addEventListener("visibilitychange", function () {
            previousFrameTime = 0;
        });

        if (typeof reducedMotion.addEventListener === "function") {
            reducedMotion.addEventListener("change", function () {
                previousFrameTime = 0;
            });
        }
        window.requestAnimationFrame(animateCarousel);
    } else {
        if (previousButton) {
            previousButton.disabled = true;
        }
        if (nextButton) {
            nextButton.disabled = true;
        }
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
                ".kc-discover-category-card:not([data-carousel-clone])"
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
            rebuildCarouselLoop();
            pauseForInteraction();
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
