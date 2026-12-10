package com.drivelogix.model;

import java.time.LocalDate;

/** A booking of a vehicle by a customer over a date range. */
public class Rental {

    private static long idSequence = 1L;

    private final long id;
    private final long vehicleId;
    private final long customerId;
    private final LocalDate startDate;
    private final LocalDate endDate;
    private final RentalTier tier;
    private final double totalPrice;
    private boolean returned;

    public Rental(long vehicleId, long customerId,
                  LocalDate startDate, LocalDate endDate,
                  RentalTier tier, double totalPrice) {
        this.id = idSequence++;
        this.vehicleId = vehicleId;
        this.customerId = customerId;
        this.startDate = startDate;
        this.endDate = endDate;
        this.tier = tier;
        this.totalPrice = totalPrice;
        this.returned = false;
    }

    public long getId() {
        return id;
    }

    public long getVehicleId() {
        return vehicleId;
    }

    public long getCustomerId() {
        return customerId;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public RentalTier getTier() {
        return tier;
    }

    public double getTotalPrice() {
        return totalPrice;
    }

    public boolean isReturned() {
        return returned;
    }

    public void markReturned() {
        this.returned = true;
    }
}
