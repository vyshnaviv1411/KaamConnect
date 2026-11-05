package com.example.demo.dto;

import jakarta.validation.constraints.NotNull;

public class CustomerNotificationPreferenceRequest {

    @NotNull
    private Boolean bookingUpdates;

    @NotNull
    private Boolean quotationUpdates;

    @NotNull
    private Boolean promotionalUpdates;

    public Boolean getBookingUpdates() {
        return bookingUpdates;
    }

    public void setBookingUpdates(Boolean bookingUpdates) {
        this.bookingUpdates = bookingUpdates;
    }

    public Boolean getQuotationUpdates() {
        return quotationUpdates;
    }

    public void setQuotationUpdates(Boolean quotationUpdates) {
        this.quotationUpdates = quotationUpdates;
    }

    public Boolean getPromotionalUpdates() {
        return promotionalUpdates;
    }

    public void setPromotionalUpdates(Boolean promotionalUpdates) {
        this.promotionalUpdates = promotionalUpdates;
    }
}