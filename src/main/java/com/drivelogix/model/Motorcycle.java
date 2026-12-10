package com.drivelogix.model;

/** Two-wheeled vehicle. Cheaper than a car. */
public class Motorcycle extends Vehicle {

    public static final double CLASS_MULTIPLIER = 0.8;

    private int engineCc;

    public Motorcycle(long sellerId, String brand, String model, int year,
                      double dailyPrice, int engineCc, String imageKey) {
        super(sellerId, brand, model, year, dailyPrice, imageKey);
        this.engineCc = engineCc;
    }

    public int getEngineCc() {
        return engineCc;
    }

    public void setEngineCc(int engineCc) {
        this.engineCc = engineCc;
    }

    @Override
    public String getCategoryLabel() {
        return VehicleType.MOTORCYCLE.getLabel();
    }

    @Override
    public VehicleType getType() {
        return VehicleType.MOTORCYCLE;
    }

    @Override
    public double getClassMultiplier() {
        return CLASS_MULTIPLIER;
    }
}
