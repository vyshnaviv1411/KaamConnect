document.querySelectorAll(".kc-booked-professional-photo").forEach((photo) => {
    const showInitials = () => {
        photo.hidden = true;
        if (photo.nextElementSibling) {
            photo.nextElementSibling.hidden = false;
        }
    };

    photo.addEventListener("error", showInitials, { once: true });
    if (photo.complete && photo.naturalWidth === 0) {
        showInitials();
    }
});
