package com.drivelogix.model;

public class Customer extends User {

    private String driverLicense;

    public Customer(String username, String password, String fullName, String driverLicense) {
        super(username, password, fullName);
        this.driverLicense = driverLicense;
    }

    public String getDriverLicense() {
        return driverLicense;
    }

    public void setDriverLicense(String driverLicense) {
        this.driverLicense = driverLicense;
    }

    @Override
    public Role getRole() {
        return Role.CUSTOMER;
    }

    @Override
    public boolean canCreateListings() {
        return false;
    }

    @Override
    public boolean canRent() {
        return true;
    }
}
