package com.drivelogix.model;

/** Account roles available in DriveLogix. */
public enum Role {
    CUSTOMER("Customer"),
    SELLER("Seller");

    private final String label;

    Role(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
