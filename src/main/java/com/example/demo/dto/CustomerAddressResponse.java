
package com.example.demo.dto;

public class CustomerAddressResponse {

    private Long addressId;
    private String addressLabel;
    private String addressLine;
    private String landmark;
    private String locality;
    private String city;
    private String state;
    private String pincode;
    private Double latitude;
    private Double longitude;
    private boolean defaultAddress;

    public CustomerAddressResponse(
            Long addressId,
            String addressLabel,
            String addressLine,
            String landmark,
            String locality,
            String city,
            String state,
            String pincode,
            Double latitude,
            Double longitude,
            boolean defaultAddress) {

        this.addressId = addressId;
        this.addressLabel = addressLabel;
        this.addressLine = addressLine;
        this.landmark = landmark;
        this.locality = locality;
        this.city = city;
        this.state = state;
        this.pincode = pincode;
        this.latitude = latitude;
        this.longitude = longitude;
        this.defaultAddress = defaultAddress;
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

    public Double getLatitude() {
        return latitude;
    }

    public Double getLongitude() {
        return longitude;
    }

    public boolean isDefaultAddress() {
        return defaultAddress;
    }
}
