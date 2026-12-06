/* =========================================================
   KAAMCONNECT — FRONTEND INTERACTIONS
   ========================================================= */

document.addEventListener("DOMContentLoaded", function () {

    // -----------------------------------------------------
    // 1. Mobile navigation
    // -----------------------------------------------------

    const menuToggle = document.querySelector(".kc-menu-toggle");
    const navigation = document.querySelector("#kcNavigation");

    if (menuToggle && navigation) {

        menuToggle.addEventListener("click", function () {

            const isOpen = navigation.classList.toggle("is-open");

            menuToggle.setAttribute(
                "aria-expanded",
                String(isOpen)
            );

            menuToggle.innerHTML = isOpen
                ? '<i class="bi bi-x-lg"></i>'
                : '<i class="bi bi-list"></i>';
        });


        // Close menu after clicking a navigation link.

        navigation.querySelectorAll("a").forEach(function (link) {

            link.addEventListener("click", function () {

                navigation.classList.remove("is-open");

                menuToggle.setAttribute(
                    "aria-expanded",
                    "false"
                );

                menuToggle.innerHTML =
                    '<i class="bi bi-list"></i>';
            });

        });

    }


    // -----------------------------------------------------
    // 2. Current year in footer
    // -----------------------------------------------------

    const currentYear = document.getElementById("currentYear");

    if (currentYear) {
        currentYear.textContent = new Date().getFullYear();
    }

    const backToTop = document.getElementById("kcBackToTop");

    if (backToTop) {
        backToTop.addEventListener("click", function () {
            const reduceMotion = window.matchMedia
                && window.matchMedia("(prefers-reduced-motion: reduce)").matches;

            window.scrollTo({
                top: 0,
                behavior: reduceMotion ? "auto" : "smooth"
            });
        });
    }


    // -----------------------------------------------------
    // 3. Scroll reveal animations
    // -----------------------------------------------------

    const revealElements = document.querySelectorAll(
        ".kc-service-card, .kc-journey-card, .kc-trust-item"
    );

    if ("IntersectionObserver" in window) {

        const observer = new IntersectionObserver(
            function (entries, currentObserver) {

                entries.forEach(function (entry) {

                    if (entry.isIntersecting) {

                        entry.target.classList.add("is-visible");

                        currentObserver.unobserve(entry.target);
                    }

                });

            },
            {
                threshold: 0.12
            }
        );


        revealElements.forEach(function (element, index) {

            element.classList.add("kc-reveal");

            element.style.transitionDelay =
                (index % 4) * 70 + "ms";

            observer.observe(element);

        });

    } else {

        revealElements.forEach(function (element) {
            element.classList.add("is-visible");
        });

    }


    // -----------------------------------------------------
    // 4. Smooth scrolling for internal links
    // -----------------------------------------------------

    document.querySelectorAll('a[href^="#"]').forEach(function (link) {

        link.addEventListener("click", function (event) {

            const targetId = link.getAttribute("href");

            if (!targetId || targetId === "#") {
                return;
            }

            const target = document.querySelector(targetId);

            if (target) {

                event.preventDefault();

                target.scrollIntoView({
                    behavior: "smooth",
                    block: "start"
                });

            }

        });

    });

});