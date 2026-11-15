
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
