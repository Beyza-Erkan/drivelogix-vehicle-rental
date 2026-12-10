package com.drivelogix.model;

/**
 * Strongly-typed vehicle category. Replaces stringly-typed "Car"/"Motorcycle"/"Truck"
 * usage across the UI and services.
 */
public enum VehicleType {
    CAR("Car", "Seat count", "seats", Car.CLASS_MULTIPLIER),
    MOTORCYCLE("Motorcycle", "Engine displacement (cc)", "cc", Motorcycle.CLASS_MULTIPLIER),
    TRUCK("Truck", "Cargo capacity (tons)", "t cargo", Truck.CLASS_MULTIPLIER);

    private final String label;
    private final String extraFieldLabel;
    private final String extraUnitLabel;
    private final double classMultiplier;

    VehicleType(String label, String extraFieldLabel,
                String extraUnitLabel, double classMultiplier) {
        this.label = label;
        this.extraFieldLabel = extraFieldLabel;
        this.extraUnitLabel = extraUnitLabel;
        this.classMultiplier = classMultiplier;
    }

    public String getLabel() {
        return label;
    }

    /** UI label for the per-type extra attribute (seats / cc / tons). */
    public String getExtraFieldLabel() {
        return extraFieldLabel;
    }

    /** Short unit label used in card details. */
    public String getExtraUnitLabel() {
        return extraUnitLabel;
    }

    public double getClassMultiplier() {
        return classMultiplier;
    }

    /** Lookup by user-facing label; returns null if no match. */
    public static VehicleType fromLabel(String label) {
        if (label == null) return null;
        for (VehicleType t : values()) {
            if (t.label.equalsIgnoreCase(label)) return t;
        }
        return null;
    }

    @Override
    public String toString() {
        return label;
    }
}
