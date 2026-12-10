package com.drivelogix.model;

import java.util.Objects;


public abstract class Vehicle {

    private static long idSequence = 1L;

    private final long id;
    private final long sellerId;
    private String brand;
    private String model;
    private int year;
    private double dailyPrice;
    private VehicleStatus status;
    private String imageKey; // resource lookup key, e.g. "car_red"

    protected Vehicle(long sellerId, String brand, String model, int year,
                      double dailyPrice, String imageKey) {
        this.id = idSequence++;
        this.sellerId = sellerId;
        this.brand = Objects.requireNonNull(brand);
        this.model = Objects.requireNonNull(model);
        this.year = year;
        this.dailyPrice = dailyPrice;
        this.status = VehicleStatus.AVAILABLE;
        this.imageKey = imageKey;
    }

    public long getId() {
        return id;
    }

    public long getSellerId() {
        return sellerId;
    }

    public String getBrand() {
        return brand;
    }

    public void setBrand(String brand) {
        this.brand = brand;
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public int getYear() {
        return year;
    }

    public void setYear(int year) {
        this.year = year;
    }

    public double getDailyPrice() {
        return dailyPrice;
    }

    public void setDailyPrice(double dailyPrice) {
        this.dailyPrice = dailyPrice;
    }

    public VehicleStatus getStatus() {
        return status;
    }

    public void setStatus(VehicleStatus status) {
        this.status = status;
    }

    public String getImageKey() {
        return imageKey;
    }

    public void setImageKey(String imageKey) {
        this.imageKey = imageKey;
    }

    public abstract String getCategoryLabel();

    public abstract VehicleType getType();


    public abstract double getClassMultiplier();

    public double getEffectiveDailyPrice() {
        return dailyPrice * getClassMultiplier();
    }

    @Override
    public String toString() {
        return year + " " + brand + " " + model + " [" + getCategoryLabel() + "]";
    }
}
