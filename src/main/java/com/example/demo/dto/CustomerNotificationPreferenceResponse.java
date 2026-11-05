package com.example.demo.dto;

public class CustomerNotificationPreferenceResponse {

    private Long preferenceId;
    private boolean bookingUpdates;
    private boolean quotationUpdates;
    private boolean promotionalUpdates;

    public CustomerNotificationPreferenceResponse(
            Long preferenceId,
            boolean bookingUpdates,
            boolean quotationUpdates,
            boolean promotionalUpdates) {

        this.preferenceId = preferenceId;
        this.bookingUpdates = bookingUpdates;
        this.quotationUpdates = quotationUpdates;
        this.promotionalUpdates = promotionalUpdates;
    }

    public Long getPreferenceId() {
        return preferenceId;
    }

    public boolean isBookingUpdates() {
        return bookingUpdates;
    }

    public boolean isQuotationUpdates() {
        return quotationUpdates;
    }

    public boolean isPromotionalUpdates() {
        return promotionalUpdates;
    }
}