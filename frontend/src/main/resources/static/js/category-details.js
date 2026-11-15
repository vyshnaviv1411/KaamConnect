
document.addEventListener("DOMContentLoaded", function () {
    "use strict";

    /* =========================================
       IMAGE PATHS
    ========================================= */

    const CATEGORY_IMAGE_BASE = "/images/services/";
    const SERVICE_IMAGE_BASE =
        CATEGORY_IMAGE_BASE + "specialisations/";

    const FALLBACK_IMAGE =
        CATEGORY_IMAGE_BASE + "handyman.webp";


    /* =========================================
       CATEGORY IMAGE MAPPING
    ========================================= */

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


    /* =========================================
       SPECIALISATION IMAGE MAPPING
    ========================================= */

    const serviceImages = {

        // ELECTRICAL
        "residential wiring": "residential-wiring.webp",
        "fan installation": "fan-installation.webp",
        "switch and socket repair": "switch-socket-repair.webp",
        "lighting installation": "lighting-installation.webp",
        "electrical fault repair": "electrical-fault-repair.webp",

        // PLUMBING
        "tap and faucet repair": "tap-faucet-repair.webp",
        "pipe leakage repair": "pipe-leakage-repair.webp",
        "bathroom plumbing": "bathroom-plumbing.webp",
        "drain cleaning": "drain-cleaning.webp",
        "water tank installation": "water-tank-installation.webp",

        // HOME CLEANING
        "full home cleaning": "full-home-cleaning.webp",
        "bathroom deep cleaning": "bathroom-deep-cleaning.webp",
        "kitchen deep cleaning": "kitchen-deep-cleaning.webp",
        "sofa cleaning": "sofa-cleaning.webp",
        "move-in/move-out cleaning": "move-in-move-out-cleaning.webp",
        "move in/move out cleaning": "move-in-move-out-cleaning.webp",

        // PAINTING
        "interior wall painting": "interior-wall-painting.webp",
        "exterior painting": "exterior-painting.webp",
        "texture painting": "texture-painting.webp",
        "wall repainting": "wall-repainting.webp",

        // CARPENTRY
        "furniture repair": "furniture-repair.webp",
        "door repair": "door-repair.webp",
        "furniture assembly": "furniture-assembly.webp",
        "shelf installation": "shelf-installation.webp",

        // APPLIANCE REPAIR
        "refrigerator repair": "refrigerator-repair.webp",
        "washing machine repair": "washing-machine-repair.webp",

        // AC SERVICES
        "ac gas refilling": "ac-gas-refilling.webp",
        "ac general service": "ac-general-service.webp",
        "ac installation": "ac-installation.webp",
        "ac repair": "ac-repair.webp"
    };


    /* =========================================
       NAME NORMALIZATION
    ========================================= */

    function normalizeName(value) {

        return (value || "")
            .toString()
            .trim()
            .toLowerCase()
            .replace(/\s+/g, " ");
    }


    /* =========================================
       IMAGE LOADING AND FALLBACK
    ========================================= */

    function loadImage(image, source) {

        image.classList.remove(
            "kc-image-loaded",
            "kc-image-fallback"
        );

        image.onerror = function () {

            image.onerror = null;
            image.onload = null;

            console.error(
                "KaamConnect: Image failed to load:",
                source
            );

            image.src = FALLBACK_IMAGE;

            image.classList.add("kc-image-fallback");
        };

        image.onload = function () {

            image.classList.add("kc-image-loaded");
        };

        image.src = source;
    }


    /* =========================================
       CATEGORY HERO IMAGE
    ========================================= */

    const heroImage = document.getElementById(
        "categoryHeroImage"
    );

    if (heroImage) {

        const categoryName = normalizeName(
            heroImage.dataset.category
        );

        const imageFile =
            categoryImages[categoryName] || "handyman.webp";

        loadImage(
            heroImage,
            CATEGORY_IMAGE_BASE + imageFile
        );
    }


    /* =========================================
       INDIVIDUAL SPECIALISATION IMAGES
    ========================================= */

    const specialisationImages = document.querySelectorAll(
        ".kc-specialisation-photo"
    );

    specialisationImages.forEach(function (image) {

        const serviceName = normalizeName(
            image.dataset.service
        );

        const imageFile = serviceImages[serviceName];

        if (!imageFile) {

            console.warn(
                "KaamConnect: No image mapping found for:",
                serviceName
            );

            loadImage(image, FALLBACK_IMAGE);

            return;
        }

        const imagePath = SERVICE_IMAGE_BASE + imageFile;

        loadImage(image, imagePath);

    });


    console.log(
        "KaamConnect Category Details images initialized."
    );

});
