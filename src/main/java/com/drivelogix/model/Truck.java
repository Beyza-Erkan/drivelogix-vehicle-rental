package com.drivelogix.model;

/** Heavy cargo vehicle. Pricier than a car. */
public class Truck extends Vehicle {

    public static final double CLASS_MULTIPLIER = 1.3;

    private double cargoCapacityTons;

    public Truck(long sellerId, String brand, String model, int year,
                 double dailyPrice, double cargoCapacityTons, String imageKey) {
        super(sellerId, brand, model, year, dailyPrice, imageKey);
        this.cargoCapacityTons = cargoCapacityTons;
    }

    public double getCargoCapacityTons() {
        return cargoCapacityTons;
    }

    public void setCargoCapacityTons(double cargoCapacityTons) {
        this.cargoCapacityTons = cargoCapacityTons;
    }

    @Override
    public String getCategoryLabel() {
        return VehicleType.TRUCK.getLabel();
    }

    @Override
    public VehicleType getType() {
        return VehicleType.TRUCK;
    }

    @Override
    public double getClassMultiplier() {
        return CLASS_MULTIPLIER;
    }
}
