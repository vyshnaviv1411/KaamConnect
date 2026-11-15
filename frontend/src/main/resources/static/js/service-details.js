
/* =========================================================
   KAAMCONNECT — INDIVIDUAL SERVICE DETAILS
   File: static/js/service-details.js

   Responsibilities:
   1. Resolve service images.
   2. Populate illustrative problem cards.
   3. Populate typical work areas.
   4. Handle image fallbacks.
   5. Connect Find Professionals buttons to the
      professional discovery section.

   Worker discovery and booking are implemented separately.
   ========================================================= */

document.addEventListener("DOMContentLoaded", function () {
    "use strict";

    const IMAGE_ROOT = "/images/services/";
    const SPECIALISATION_IMAGE_ROOT =
        IMAGE_ROOT + "specialisations/";

    const FALLBACK_IMAGE = IMAGE_ROOT + "handyman.webp";

    const page = document.getElementById("serviceDetailsContent");

    if (!page) {
        return;
    }

    const serviceName = page.dataset.serviceName || "";
    const categoryName = page.dataset.categoryName || "";

    const normalizedService = normalizeName(serviceName);
    const normalizedCategory = normalizeName(categoryName);

    const heroImage = document.getElementById("serviceHeroImage");
    const inclusionsImage =
        document.getElementById("serviceInclusionsImage");

    const problemsGrid =
        document.getElementById("serviceProblemsGrid");

    const inclusionsList =
        document.getElementById("serviceInclusionsList");


    /* =====================================================
       1. CATEGORY IMAGE MAPPING
       ===================================================== */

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
        "handyman services": "handyman.webp",
        "home makeover": "home-makeover.webp",
        "salon at home": "salon-at-home.webp"
    };


    /* =====================================================
       2. SPECIALISATION IMAGE MAPPING

       Filenames correspond to the existing image collection.
       ===================================================== */

    const serviceImages = {

        // ELECTRICAL SERVICES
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
        "move-in/move-out cleaning":
            "move-in-move-out-cleaning.webp",
        "move in/move out cleaning":
            "move-in-move-out-cleaning.webp",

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


    /* =====================================================
       3. COMMON PROBLEM CONTENT

       These are illustrative examples for the frontend.
       They are not backend-provided service guarantees.
       ===================================================== */

    const serviceProblems = {

        "residential wiring": [
            {
                title: "Damaged wiring",
                description:
                    "Concerns about worn, exposed or damaged household wiring."
            },
            {
                title: "Frequent power interruptions",
                description:
                    "Electrical supply interruptions affecting parts of the home."
            },
            {
                title: "New wiring requirements",
                description:
                    "Planning wiring work for a new or renovated space."
            }
        ],

        "fan installation": [
            {
                title: "New fan installation",
                description:
                    "A ceiling or wall fan needs to be installed."
            },
            {
                title: "Fan replacement",
                description:
                    "An existing fan needs to be replaced with another unit."
            },
            {
                title: "Connection concerns",
                description:
                    "Questions about electrical connections or fan operation."
            }
        ],

        "switch and socket repair": [
            {
                title: "Loose switches",
                description:
                    "Switches feel loose or do not operate consistently."
            },
            {
                title: "Socket problems",
                description:
                    "Power sockets are not working as expected."
            },
            {
                title: "Replacement requirements",
                description:
                    "An old or damaged switch or socket needs attention."
            }
        ],

        "lighting installation": [
            {
                title: "New light installation",
                description:
                    "You want to add lighting to a room or another area."
            },
            {
                title: "Light replacement",
                description:
                    "An existing lighting fixture needs to be replaced."
            },
            {
                title: "Lighting arrangement",
                description:
                    "You need help with the placement of new light fixtures."
            }
        ],

        "electrical fault repair": [
            {
                title: "Unexpected power issues",
                description:
                    "Electrical supply problems affecting household areas."
            },
            {
                title: "Switch and socket faults",
                description:
                    "Switches or sockets are not functioning correctly."
            },
            {
                title: "Unusual electrical behavior",
                description:
                    "You notice unusual electrical behavior and need it checked."
            }
        ],

        "tap and faucet repair": [
            {
                title: "Leaking taps",
                description:
                    "Water continues dripping from a tap or faucet."
            },
            {
                title: "Difficult operation",
                description:
                    "A tap handle is difficult to turn or operate."
            },
            {
                title: "Faucet replacement",
                description:
                    "An existing faucet needs repair or replacement."
            }
        ],

        "pipe leakage repair": [
            {
                title: "Visible water leakage",
                description:
                    "Water is escaping from an accessible pipe."
            },
            {
                title: "Damp areas",
                description:
                    "You notice dampness around a plumbing connection."
            },
            {
                title: "Pipe connection issues",
                description:
                    "A pipe joint or connection may need inspection."
            }
        ],

        "bathroom plumbing": [
            {
                title: "Bathroom fixture problems",
                description:
                    "Bathroom plumbing fixtures need attention."
            },
            {
                title: "Water flow concerns",
                description:
                    "Water flow through bathroom fittings is inconsistent."
            },
            {
                title: "Plumbing replacement",
                description:
                    "A bathroom plumbing fixture needs replacement."
            }
        ],

        "drain cleaning": [
            {
                title: "Slow drainage",
                description:
                    "Water drains slowly from a sink or floor drain."
            },
            {
                title: "Blocked drains",
                description:
                    "A drain appears blocked and needs inspection."
            },
            {
                title: "Drain maintenance",
                description:
                    "You need help maintaining household drainage."
            }
        ],

        "water tank installation": [
            {
                title: "New tank installation",
                description:
                    "You need a water storage tank installed."
            },
            {
                title: "Tank replacement",
                description:
                    "An existing tank needs to be replaced."
            },
            {
                title: "Installation planning",
                description:
                    "You need help assessing installation requirements."
            }
        ],

        "full home cleaning": [
            {
                title: "Entire home cleaning",
                description:
                    "Multiple rooms need a thorough cleaning."
            },
            {
                title: "Hard-to-reach areas",
                description:
                    "Areas that are difficult to clean need attention."
            },
            {
                title: "General home refresh",
                description:
                    "You want to refresh the cleanliness of your home."
            }
        ],

        "bathroom deep cleaning": [
            {
                title: "Tile and surface buildup",
                description:
                    "Bathroom surfaces need a more thorough clean."
            },
            {
                title: "Fixture cleaning",
                description:
                    "Bathroom fixtures need detailed cleaning."
            },
            {
                title: "Difficult stains",
                description:
                    "Visible stains require additional cleaning attention."
            }
        ],

        "kitchen deep cleaning": [
            {
                title: "Grease buildup",
                description:
                    "Kitchen surfaces have accumulated grease."
            },
            {
                title: "Cabinet and counter cleaning",
                description:
                    "Kitchen storage and work surfaces need cleaning."
            },
            {
                title: "Detailed kitchen cleaning",
                description:
                    "The kitchen needs a more thorough cleaning session."
            }
        ],

        "sofa cleaning": [
            {
                title: "Visible sofa stains",
                description:
                    "Sofa upholstery has visible stains or marks."
            },
            {
                title: "Dust accumulation",
                description:
                    "Dust and everyday dirt have accumulated on upholstery."
            },
            {
                title: "Upholstery refresh",
                description:
                    "You want to refresh the appearance of your sofa."
            }
        ],

        "move-in/move-out cleaning": [
            {
                title: "Preparing a new home",
                description:
                    "A home needs cleaning before moving in."
            },
            {
                title: "Moving out",
                description:
                    "You need to clean a home before handing it over."
            },
            {
                title: "Empty property cleaning",
                description:
                    "An unoccupied property needs a thorough clean."
            }
        ],

        "interior wall painting": [
            {
                title: "Faded wall finishes",
                description:
                    "Interior walls look faded and need a fresh finish."
            },
            {
                title: "Room color changes",
                description:
                    "You want to change the color of an interior space."
            },
            {
                title: "Interior painting work",
                description:
                    "One or more indoor walls need painting."
            }
        ],

        "exterior painting": [
            {
                title: "Weathered exterior walls",
                description:
                    "Outdoor wall surfaces look worn or faded."
            },
            {
                title: "Exterior refresh",
                description:
                    "You want to refresh the appearance of your exterior walls."
            },
            {
                title: "New exterior finish",
                description:
                    "An exterior surface needs a new paint finish."
            }
        ],

        "texture painting": [
            {
                title: "Decorative wall finish",
                description:
                    "You want a textured finish on a selected wall."
            },
            {
                title: "Feature wall",
                description:
                    "A wall needs a distinctive decorative appearance."
            },
            {
                title: "Finish selection",
                description:
                    "You need help discussing suitable textured finishes."
            }
        ],

        "wall repainting": [
            {
                title: "Peeling paint",
                description:
                    "Existing wall paint is peeling or deteriorating."
            },
            {
                title: "Discolored walls",
                description:
                    "Walls have become discolored or uneven in appearance."
            },
            {
                title: "Fresh coat of paint",
                description:
                    "You want to refresh an existing painted surface."
            }
        ],

        "furniture repair": [
            {
                title: "Loose furniture joints",
                description:
                    "Furniture joints or connections feel loose."
            },
            {
                title: "Damaged components",
                description:
                    "A furniture component appears damaged."
            },
            {
                title: "Furniture maintenance",
                description:
                    "A furniture item needs repair or adjustment."
            }
        ],

        "door repair": [
            {
                title: "Door alignment",
                description:
                    "A door does not open or close smoothly."
            },
            {
                title: "Door hardware issues",
                description:
                    "Door handles, hinges or related hardware need attention."
            },
            {
                title: "Door damage",
                description:
                    "A door has visible damage that needs assessment."
            }
        ],

        "furniture assembly": [
            {
                title: "New furniture assembly",
                description:
                    "New furniture needs to be assembled."
            },
            {
                title: "Disassembled furniture",
                description:
                    "Furniture needs to be assembled again after moving."
            },
            {
                title: "Assembly assistance",
                description:
                    "You need assistance putting furniture components together."
            }
        ],

        "shelf installation": [
            {
                title: "Wall shelf installation",
                description:
                    "You want to install a shelf on a suitable wall."
            },
            {
                title: "Storage organization",
                description:
                    "Additional shelving is needed for storage."
            },
            {
                title: "Shelf replacement",
                description:
                    "An existing shelf needs replacement or adjustment."
            }
        ],

        "refrigerator repair": [
            {
                title: "Cooling concerns",
                description:
                    "The refrigerator is not cooling as expected."
            },
            {
                title: "Unusual operation",
                description:
                    "The appliance is behaving differently than usual."
            },
            {
                title: "Appliance inspection",
                description:
                    "The refrigerator needs professional assessment."
            }
        ],

        "washing machine repair": [
            {
                title: "Washing cycle issues",
                description:
                    "The washing machine does not complete a cycle properly."
            },
            {
                title: "Water drainage concerns",
                description:
                    "Water is not draining as expected."
            },
            {
                title: "Unusual operation",
                description:
                    "The appliance makes unusual sounds or behaves unexpectedly."
            }
        ],

        "ac gas refilling": [
            {
                title: "Cooling performance concerns",
                description:
                    "The AC is not cooling as expected."
            },
            {
                title: "Refrigerant assessment",
                description:
                    "You need a professional to assess refrigerant requirements."
            },
            {
                title: "AC performance check",
                description:
                    "The cooling system needs professional evaluation."
            }
        ],

        "ac general service": [
            {
                title: "Routine maintenance",
                description:
                    "Your AC needs periodic maintenance."
            },
            {
                title: "Dust and filter buildup",
                description:
                    "The unit may need filter and component cleaning."
            },
            {
                title: "Performance concerns",
                description:
                    "The AC is not performing as expected."
            }
        ],

        "ac installation": [
            {
                title: "New AC installation",
                description:
                    "A new air conditioning unit needs installation."
            },
            {
                title: "Relocation",
                description:
                    "An existing AC unit needs to be moved."
            },
            {
                title: "Installation assessment",
                description:
                    "You need help assessing installation requirements."
            }
        ],

        "ac repair": [
            {
                title: "Cooling problems",
                description:
                    "Your AC is not cooling the room properly."
            },
            {
                title: "Unusual noise",
                description:
                    "The AC makes unusual sounds during operation."
            },
            {
                title: "Operational issues",
                description:
                    "The AC is not functioning as expected."
            }
        ]
    };


    /* =====================================================
       4. TYPICAL WORK AREAS

       These are discussion points, not guaranteed inclusions.
       The actual work scope must be confirmed by the professional.
       ===================================================== */

    const serviceInclusions = {

        "electrical services": [
            "Understand the reported electrical issue",
            "Inspect the relevant electrical components",
            "Discuss the required repair or installation",
            "Explain the proposed work before proceeding",
            "Review the work scope with the customer"
        ],

        "plumbing": [
            "Understand the reported plumbing issue",
            "Inspect accessible pipes and fixtures",
            "Identify the likely source of the issue",
            "Discuss the proposed repair or installation",
            "Confirm the work scope before proceeding"
        ],

        "home cleaning": [
            "Discuss the areas that need cleaning",
            "Identify the required cleaning tasks",
            "Review accessible surfaces and fixtures",
            "Confirm the expected cleaning scope",
            "Discuss any special cleaning requirements"
        ],

        "painting": [
            "Discuss the selected areas and finish",
            "Review the condition of the surfaces",
            "Discuss preparation requirements",
            "Review paint and material requirements",
            "Confirm the proposed painting scope"
        ],

        "carpentry": [
            "Understand the furniture or fitting issue",
            "Inspect the relevant item or installation area",
            "Discuss repair or assembly requirements",
            "Review the materials and hardware needed",
            "Confirm the proposed work scope"
        ],

        "appliance repair": [
            "Understand the appliance issue",
            "Inspect the reported symptoms",
            "Discuss possible repair requirements",
            "Review relevant parts or material requirements",
            "Confirm the proposed repair scope"
        ],

        "ac services": [
            "Understand the AC performance issue",
            "Inspect the relevant AC components",
            "Discuss cleaning or repair requirements",
            "Review any required materials or parts",
            "Confirm the proposed service scope"
        ]
    };


    /* =====================================================
       5. NORMALIZE SERVICE NAMES
       ===================================================== */

    function normalizeName(value) {
        return (value || "")
            .toString()
            .trim()
            .toLowerCase()
            .replace(/\s+/g, " ");
    }


    /* =====================================================
       6. RESOLVE CATEGORY IMAGE
       ===================================================== */

    function getCategoryImage() {
        return categoryImages[normalizedCategory] || "handyman.webp";
    }


    /* =====================================================
       7. RESOLVE SERVICE IMAGE
       ===================================================== */

    function getServiceImage() {
        return serviceImages[normalizedService] || null;
    }


    /* =====================================================
       8. SAFE IMAGE LOADING
       ===================================================== */

    function setImageSource(image, source, fallback) {
        if (!image) {
            return;
        }

        image.onerror = null;

        image.onload = function () {
            image.classList.add("kc-service-image-loaded");
        };

        image.onerror = function () {
            image.onerror = null;
            image.onload = null;

            if (image.src !== new URL(fallback, window.location.origin).href) {
                image.src = fallback;
            }

            image.classList.add("kc-service-image-fallback");
        };

        image.classList.remove(
            "kc-service-image-loaded",
            "kc-service-image-fallback"
        );

        image.src = source;
    }


    /* =====================================================
       9. LOAD HERO AND INCLUSIONS IMAGES
       ===================================================== */

    const serviceImage = getServiceImage();

    const heroSource = serviceImage
        ? SPECIALISATION_IMAGE_ROOT + serviceImage
        : IMAGE_ROOT + getCategoryImage();

    const inclusionsSource = IMAGE_ROOT + getCategoryImage();

    setImageSource(
        heroImage,
        heroSource,
        FALLBACK_IMAGE
    );

    setImageSource(
        inclusionsImage,
        inclusionsSource,
        FALLBACK_IMAGE
    );


    /* =====================================================
       10. GET COMMON PROBLEM CONTENT
       ===================================================== */

    function getProblems() {
        return serviceProblems[normalizedService] || [
            {
                title: "Service requirement",
                description:
                    "You need assistance with " + serviceName + "."
            },
            {
                title: "Inspection and assessment",
                description:
                    "A professional can assess your specific requirement."
            },
            {
                title: "Repair or service planning",
                description:
                    "Discuss the appropriate work based on the assessment."
            }
        ];
    }


    /* =====================================================
       11. CREATE PROBLEM CARDS
       ===================================================== */

    function createProblemCard(problem, index) {
        const card = document.createElement("article");
        card.className = "kc-service-problem-card";

        const image = document.createElement("img");
        image.className = "kc-service-problem-image";
        image.alt = problem.title;
        image.loading = "lazy";

        /*
         * Use the service image for the first card and
         * the category image for the remaining cards.
         *
         * These are illustrative service/category images,
         * not photographs of verified individual problems.
         */

        const cardImageSource =
            index === 1
                ? inclusionsSource
                : heroSource;

        setImageSource(
            image,
            cardImageSource,
            FALLBACK_IMAGE
        );

        const body = document.createElement("div");
        body.className = "kc-service-problem-body";

        const title = document.createElement("h3");
        title.textContent = problem.title;

        const description = document.createElement("p");
        description.textContent = problem.description;

        body.appendChild(title);
        body.appendChild(description);

        card.appendChild(image);
        card.appendChild(body);

        return card;
    }


    function renderProblems() {
        if (!problemsGrid) {
            return;
        }

        problemsGrid.replaceChildren();

        getProblems().forEach(function (problem, index) {
            problemsGrid.appendChild(
                createProblemCard(problem, index)
            );
        });
    }


    /* =====================================================
       12. RESOLVE TYPICAL WORK AREAS
       ===================================================== */

    function getInclusions() {
        return serviceInclusions[normalizedCategory] || [
            "Discuss your specific service requirement",
            "Review the relevant work area",
            "Understand the required materials or equipment",
            "Discuss the proposed work before proceeding",
            "Confirm the work scope with the professional"
        ];
    }


    /* =====================================================
       13. RENDER TYPICAL WORK AREAS
       ===================================================== */

    function renderInclusions() {
        if (!inclusionsList) {
            return;
        }

        inclusionsList.replaceChildren();

        getInclusions().forEach(function (item) {
            const inclusion = document.createElement("div");

            inclusion.className =
                "kc-service-inclusion-item";

            const icon = document.createElement("i");

            icon.className = "bi bi-check-circle-fill";
            icon.setAttribute("aria-hidden", "true");

            const text = document.createElement("span");

            text.textContent = item;

            inclusion.appendChild(icon);
            inclusion.appendChild(text);

            inclusionsList.appendChild(inclusion);
        });
    }


    /* =====================================================
       14. FIND PROFESSIONALS BUTTONS

       This batch only navigates to the discovery section.
       Actual API integration comes in Batch 2.
       ===================================================== */

    function scrollToProfessionals() {
        const section = document.getElementById(
            "professionalsSection"
        );

        if (!section) {
            return;
        }

        section.scrollIntoView({
            behavior: "smooth",
            block: "start"
        });
    }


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
                scrollToProfessionals
            );
        }
    });


    /* =====================================================
       15. INITIALIZE PAGE
       ===================================================== */

    renderProblems();
    renderInclusions();

    console.log(
        "KaamConnect Service Details initialized:",
        {
            serviceName: serviceName,
            categoryName: categoryName,
            specialisationImage: serviceImage || "category fallback"
        }
    );

});
