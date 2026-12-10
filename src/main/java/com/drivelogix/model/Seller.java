package com.drivelogix.model;

public class Seller extends User {

    private String companyName;

    public Seller(String username, String password, String fullName, String companyName) {
        super(username, password, fullName);
        this.companyName = companyName;
    }

    public String getCompanyName() {
        return companyName;
    }

    public void setCompanyName(String companyName) {
        this.companyName = companyName;
    }

    @Override
    public Role getRole() {
        return Role.SELLER;
    }

    @Override
    public boolean canCreateListings() {
        return true;
    }

    @Override
    public boolean canRent() {
        return false;
    }
}
