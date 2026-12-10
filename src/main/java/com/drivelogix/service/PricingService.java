package com.drivelogix.service;

import com.drivelogix.model.RentalTier;
import com.drivelogix.model.Vehicle;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;


public class PricingService {

    public long computeDays(LocalDate start, LocalDate end) {
        long days = ChronoUnit.DAYS.between(start, end);
        return Math.max(days, 1L);
    }

    public RentalTier tierFor(long days) {
        return RentalTier.forDays(days);
    }

    public double computeTotal(Vehicle vehicle, LocalDate start, LocalDate end) {
        long days = computeDays(start, end);
        RentalTier tier = RentalTier.forDays(days);
        double gross = vehicle.getEffectiveDailyPrice() * days;
        double net = gross * (1.0 - tier.getDiscountRate());
        return Math.round(net * 100.0) / 100.0;
    }
}
