package com.example.demo.dto;

public class CustomerServiceLocationResponse {

    private Long addressId;
    private String addressLabel;
    private String addressLine;
    private String landmark;
    private String locality;
    private String city;
    private String state;
    private String pincode;

    public CustomerServiceLocationResponse() {
    }

    public CustomerServiceLocationResponse(
            Long addressId,
            String addressLabel,
            String addressLine,
            String landmark,
            String locality,
            String city,
            String state,
            String pincode) {

        this.addressId = addressId;
        this.addressLabel = addressLabel;
        this.addressLine = addressLine;
        this.landmark = landmark;
        this.locality = locality;
        this.city = city;
        this.state = state;
        this.pincode = pincode;
    }

    public Long getAddressId() {
        return addressId;
    }

    public String getAddressLabel() {
        return addressLabel;
    }

    public String getAddressLine() {
        return addressLine;
    }

    public String getLandmark() {
        return landmark;
    }

    public String getLocality() {
        return locality;
    }

    public String getCity() {
        return city;
    }

    public String getState() {
        return state;
    }

    public String getPincode() {
        return pincode;
    }
}