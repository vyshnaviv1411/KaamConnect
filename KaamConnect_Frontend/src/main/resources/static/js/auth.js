/* =========================================================
   KAAMCONNECT — AUTHENTICATION INTERACTIONS
   ========================================================= */

document.addEventListener("DOMContentLoaded", function () {

    "use strict";


    /* =====================================================
       1. LOGIN ROLE SELECTION
       ===================================================== */

    const loginRoleButtons =
        document.querySelectorAll("[data-login-role]");

    const loginRoleInput =
        document.getElementById("loginRole");


    function selectLoginRole(role) {

        if (!loginRoleInput) {
            return;
        }

        loginRoleInput.value = role;

        loginRoleButtons.forEach(function (button) {

            const active =
                button.dataset.loginRole === role;

            button.classList.toggle("active", active);

            button.setAttribute(
                "aria-pressed",
                String(active)
            );

        });

    }


    loginRoleButtons.forEach(function (button) {

        button.addEventListener("click", function () {

            selectLoginRole(button.dataset.loginRole);

        });

    });


    if (loginRoleInput) {
        selectLoginRole(loginRoleInput.value);
    }


    /* =====================================================
       2. REGISTRATION ROLE SELECTION
       ===================================================== */

    const registerRoleButtons =
        document.querySelectorAll("[data-register-role]");

    const registerRoleInput =
        document.getElementById("registerRole");


    function selectRegisterRole(role) {

        if (!registerRoleInput) {
            return;
        }

        registerRoleInput.value = role;

        registerRoleButtons.forEach(function (button) {

            const active =
                button.dataset.registerRole === role;

            button.classList.toggle("active", active);

            button.setAttribute(
                "aria-pressed",
                String(active)
            );

        });

    }


    registerRoleButtons.forEach(function (button) {

        button.addEventListener("click", function () {

            selectRegisterRole(button.dataset.registerRole);

        });

    });


    if (registerRoleInput) {
        selectRegisterRole(registerRoleInput.value);
    }


    /* =====================================================
       3. PASSWORD VISIBILITY
       ===================================================== */

    const passwordToggles =
        document.querySelectorAll("[data-password-toggle]");


    passwordToggles.forEach(function (button) {

        button.addEventListener("click", function () {

            const inputId = button.dataset.passwordToggle;

            const input = document.getElementById(inputId);

            if (!input) {
                return;
            }

            const icon = button.querySelector("i");

            const currentlyHidden =
                input.type === "password";

            input.type =
                currentlyHidden ? "text" : "password";

            if (icon) {

                icon.classList.toggle(
                    "bi-eye",
                    !currentlyHidden
                );

                icon.classList.toggle(
                    "bi-eye-slash",
                    currentlyHidden
                );

            }

            button.setAttribute(
                "aria-label",
                currentlyHidden
                    ? "Hide password"
                    : "Show password"
            );

        });

    });


    /* =====================================================
       4. CONFIRM PASSWORD VALIDATION
       ===================================================== */

    const registerForm =
        document.getElementById("registerForm");

    const passwordInput =
        document.getElementById("registerPassword");

    const confirmPasswordInput =
        document.getElementById("confirmPassword");


    function validatePasswordMatch() {

        if (!passwordInput || !confirmPasswordInput) {
            return true;
        }

        if (
            confirmPasswordInput.value &&
            passwordInput.value !== confirmPasswordInput.value
        ) {

            confirmPasswordInput.setCustomValidity(
                "Your passwords do not match."
            );

            return false;

        }

        confirmPasswordInput.setCustomValidity("");

        return true;

    }


    if (passwordInput && confirmPasswordInput) {

        passwordInput.addEventListener(
            "input",
            validatePasswordMatch
        );

        confirmPasswordInput.addEventListener(
            "input",
            validatePasswordMatch
        );

    }


    /* =====================================================
       5. PHONE NUMBER INPUT
       ===================================================== */

    const phoneInput =
        document.getElementById("registerPhone");


    if (phoneInput) {

        phoneInput.addEventListener("input", function () {

            this.value = this.value.replace(/\D/g, "").slice(0, 15);

        });

    }


    /* =====================================================
       6. FORM SUBMISSION FEEDBACK
       ===================================================== */

    const authForms = document.querySelectorAll(
        "#loginForm, #registerForm"
    );


    authForms.forEach(function (form) {

        form.addEventListener("submit", function (event) {

            if (form.id === "registerForm") {

                if (!validatePasswordMatch()) {

                    event.preventDefault();

                    confirmPasswordInput.reportValidity();

                    return;

                }

            }

            const submitButton =
                form.querySelector('button[type="submit"]');

            if (!submitButton) {
                return;
            }

            const loadingLabel =
                submitButton.dataset.loadingLabel;

            submitButton.disabled = true;

            if (loadingLabel) {

                submitButton.innerHTML = `
                    <span>${loadingLabel}</span>
                    <i class="bi bi-arrow-repeat kc-loading-icon"></i>
                `;

            }

        });

    });

});