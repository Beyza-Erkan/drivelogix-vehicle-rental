package com.drivelogix.model;

public class Car extends Vehicle {

    public static final double CLASS_MULTIPLIER = 1.0;

    private int seatCount;

    public Car(long sellerId, String brand, String model, int year,
               double dailyPrice, int seatCount, String imageKey) {
        super(sellerId, brand, model, year, dailyPrice, imageKey);
        this.seatCount = seatCount;
    }

    public int getSeatCount() {
        return seatCount;
    }

    public void setSeatCount(int seatCount) {
        this.seatCount = seatCount;
    }

    @Override
    public String getCategoryLabel() {
        return VehicleType.CAR.getLabel();
    }

    @Override
    public VehicleType getType() {
        return VehicleType.CAR;
    }

    @Override
    public double getClassMultiplier() {
        return CLASS_MULTIPLIER;
    }
}
