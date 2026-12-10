package com.drivelogix.service;

import com.drivelogix.exception.AuthException;
import com.drivelogix.exception.NotFoundException;
import com.drivelogix.exception.RentalException;
import com.drivelogix.exception.ValidationException;
import com.drivelogix.model.Customer;
import com.drivelogix.model.Rental;
import com.drivelogix.model.RentalTier;
import com.drivelogix.model.User;
import com.drivelogix.model.Vehicle;
import com.drivelogix.model.VehicleStatus;
import com.drivelogix.model.VehicleType;
import com.drivelogix.store.DataStore;

import java.time.LocalDate;

public class VehicleService {

    private final DataStore store;
    private final PricingService pricingService;

    public VehicleService(DataStore store, PricingService pricingService) {
        this.store = store;
        this.pricingService = pricingService;
    }

    public Vehicle[] search(String brand, String model, VehicleType type, Double maxPrice,
                                boolean onlyAvailable) {
        Vehicle[] temp = new Vehicle[store.getVehicles().length];
        int count = 0;
        for (Vehicle v : store.getVehicles()) {
            if (v == null) continue;
            if (onlyAvailable && v.getStatus() != VehicleStatus.AVAILABLE) {
                continue;
            }
            if (brand != null && !brand.isBlank()
                    && !v.getBrand().toLowerCase().contains(brand.toLowerCase())) {
                continue;
            }
            if (model != null && !model.isBlank()
                    && !v.getModel().toLowerCase().contains(model.toLowerCase())) {
                continue;
            }
            if (type != null && v.getType() != type) {
                continue;
            }
            if (maxPrice != null && v.getEffectiveDailyPrice() > maxPrice) {
                continue;
            }
            temp[count++] = v;
        }
        Vehicle[] result = new Vehicle[count];
        for (int i = 0; i < count; i++) {
            result[i] = temp[i];
        }
        return result;
    }

    public Vehicle[] listingsOf(long sellerId) {
        Vehicle[] temp = new Vehicle[store.getVehicles().length];
        int count = 0;
        for (Vehicle v : store.getVehicles()) {
            if (v != null && v.getSellerId() == sellerId) {
                temp[count++] = v;
            }
        }
        Vehicle[] result = new Vehicle[count];
        for (int i = 0; i < count; i++) {
            result[i] = temp[i];
        }
        return result;
    }

    public Rental[] rentalsOf(long customerId) {
        Rental[] temp = new Rental[store.getRentals().length];
        int count = 0;
        for (Rental r : store.getRentals()) {
            if (r != null && r.getCustomerId() == customerId) {
                temp[count++] = r;
            }
        }
        Rental[] result = new Rental[count];
        for (int i = 0; i < count; i++) {
            result[i] = temp[i];
        }
        return result;
    }

    public Vehicle findVehicle(long vehicleId) {
        for (Vehicle v : store.getVehicles()) {
            if (v != null && v.getId() == vehicleId) {
                return v;
            }
        }
        throw new NotFoundException("Vehicle " + vehicleId + " not found");
    }

    public void addVehicle(User actor, Vehicle vehicle) {
        if (actor == null || !actor.canCreateListings()) {
            throw new AuthException("Only sellers can create listings");
        }
        if (vehicle.getSellerId() != actor.getId()) {
            throw new AuthException("Vehicle owner mismatch");
        }
        if (vehicle.getDailyPrice() <= 0) {
            throw new ValidationException("Daily price must be positive");
        }
        store.addVehicle(vehicle);
    }

    public void removeVehicle(User actor, long vehicleId) {
        Vehicle v = findVehicle(vehicleId);
        if (actor == null || actor.getId() != v.getSellerId()) {
            throw new AuthException("Only the owning seller can remove this listing");
        }
        if (v.getStatus() == VehicleStatus.RENTED) {
            throw new RentalException("Cannot remove a vehicle that is currently rented");
        }
        store.removeVehicle(v);
    }

    public Rental rent(User actor, long vehicleId, LocalDate start, LocalDate end) {
        if (actor == null || !actor.canRent()) {
            throw new AuthException("Only customers can rent vehicles");
        }
        if (start == null || end == null) {
            throw new ValidationException("Start and end dates are required");
        }
        if (!end.isAfter(start)) {
            throw new ValidationException("End date must be after start date");
        }
        if (start.isBefore(LocalDate.now())) {
            throw new ValidationException("Start date cannot be in the past");
        }
        Vehicle v = findVehicle(vehicleId);
        if (v.getStatus() != VehicleStatus.AVAILABLE) {
            throw new RentalException("Vehicle is not available");
        }
        long days = pricingService.computeDays(start, end);
        RentalTier tier = pricingService.tierFor(days);
        double total = pricingService.computeTotal(v, start, end);

        Rental rental = new Rental(v.getId(), actor.getId(), start, end, tier, total);
        v.setStatus(VehicleStatus.RENTED);
        store.addRental(rental);
        return rental;
    }

    public void returnRental(User actor, long rentalId) {
        Rental rental = null;
        for (Rental r : store.getRentals()) {
            if (r != null && r.getId() == rentalId) {
                rental = r;
                break;
            }
        }
        if (rental == null) {
            throw new NotFoundException("Rental " + rentalId + " not found");
        }
        if (!(actor instanceof Customer) || actor.getId() != rental.getCustomerId()) {
            throw new AuthException("Only the renting customer can return this vehicle");
        }
        if (rental.isReturned()) {
            throw new RentalException("Rental is already returned");
        }
        if (LocalDate.now().isBefore(rental.getEndDate())) {
            throw new RentalException(
                    "Returns are allowed on or after the rental end date ("
                            + rental.getEndDate() + ")");
        }
        rental.markReturned();
        Vehicle v = findVehicle(rental.getVehicleId());
        v.setStatus(VehicleStatus.AVAILABLE);
    }
}