package com.drivelogix.service;

import com.drivelogix.exception.AuthException;
import com.drivelogix.exception.RentalException;
import com.drivelogix.exception.ValidationException;
import com.drivelogix.model.Car;
import com.drivelogix.model.Customer;
import com.drivelogix.model.Rental;
import com.drivelogix.model.RentalTier;
import com.drivelogix.model.Seller;
import com.drivelogix.model.Vehicle;
import com.drivelogix.model.VehicleStatus;
import com.drivelogix.model.VehicleType;
import com.drivelogix.store.DataStore;

import java.lang.reflect.Constructor;
import java.time.LocalDate;
import java.util.Arrays;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class VehicleServiceTest {

    private DataStore newStore() throws Exception {
        Constructor<DataStore> ctor = DataStore.class.getDeclaredConstructor();
        ctor.setAccessible(true);
        return ctor.newInstance();
    }

    @Test
    void rentingComputesShortTermTotal() throws Exception {
        DataStore store = newStore();
        PricingService pricing = new PricingService();
        VehicleService service = new VehicleService(store, pricing);

        Customer customer = (Customer) Arrays.stream(store.getUsers())
                .filter(u -> u != null && u.getUsername().equals("mustafa")).findFirst().orElseThrow();
        Vehicle car = Arrays.stream(store.getVehicles())
                .filter(v -> v instanceof Car).findFirst().orElseThrow();

        LocalDate start = LocalDate.now();
        LocalDate end = start.plusDays(3);
        Rental r = service.rent(customer, car.getId(), start, end);

        assertEquals(RentalTier.SHORT_TERM, r.getTier());
        double expected = car.getEffectiveDailyPrice() * 3;
        assertEquals(Math.round(expected * 100.0) / 100.0, r.getTotalPrice());
        assertEquals(VehicleStatus.RENTED, car.getStatus());
    }

    @Test
    void weeklyTierApplies10Percent() throws Exception {
        DataStore store = newStore();
        VehicleService service = new VehicleService(store, new PricingService());
        Customer customer = (Customer) Arrays.stream(store.getUsers())
                .filter(u -> u != null && u.getUsername().equals("mustafa")).findFirst().orElseThrow();
        Vehicle car = Arrays.stream(store.getVehicles())
                .filter(v -> v instanceof Car).findFirst().orElseThrow();

        LocalDate start = LocalDate.now();
        LocalDate end = start.plusDays(10);
        Rental r = service.rent(customer, car.getId(), start, end);

        assertEquals(RentalTier.LONG_TERM_WEEKLY, r.getTier());
        double expected = car.getEffectiveDailyPrice() * 10 * 0.9;
        assertEquals(Math.round(expected * 100.0) / 100.0, r.getTotalPrice());
    }

    @Test
    void monthlyTierApplies20Percent() throws Exception {
        DataStore store = newStore();
        VehicleService service = new VehicleService(store, new PricingService());
        Customer customer = (Customer) Arrays.stream(store.getUsers())
                .filter(u -> u != null && u.getUsername().equals("mustafa")).findFirst().orElseThrow();
        Vehicle car = Arrays.stream(store.getVehicles())
                .filter(v -> v instanceof Car).findFirst().orElseThrow();

        LocalDate start = LocalDate.now();
        LocalDate end = start.plusDays(30);
        Rental r = service.rent(customer, car.getId(), start, end);

        assertEquals(RentalTier.LONG_TERM_30_PLUS, r.getTier());
        double expected = car.getEffectiveDailyPrice() * 30 * 0.8;
        assertEquals(Math.round(expected * 100.0) / 100.0, r.getTotalPrice());
    }

    @Test
    void sellerCannotRent() throws Exception {
        DataStore store = newStore();
        VehicleService service = new VehicleService(store, new PricingService());
        Seller seller = (Seller) Arrays.stream(store.getUsers())
                .filter(u -> u != null && u.getUsername().equals("admin")).findFirst().orElseThrow();
        Vehicle car = Arrays.stream(store.getVehicles())
                .filter(v -> v != null).findFirst().orElseThrow();

        assertThrows(AuthException.class,
                () -> service.rent(seller, car.getId(),
                        LocalDate.now(), LocalDate.now().plusDays(2)));
    }

    @Test
    void customerCannotAddListings() throws Exception {
        DataStore store = newStore();
        VehicleService service = new VehicleService(store, new PricingService());
        Customer customer = (Customer) Arrays.stream(store.getUsers())
                .filter(u -> u != null && u.getUsername().equals("mustafa")).findFirst().orElseThrow();

        Car v = new Car(customer.getId(), "X", "Y", 2024, 10, 4, "k");
        assertThrows(AuthException.class, () -> service.addVehicle(customer, v));
    }

    @Test
    void searchFiltersByCategoryAndPrice() throws Exception {
        DataStore store = newStore();
        VehicleService service = new VehicleService(store, new PricingService());
        Vehicle[] motorcycles = service.search(null, null, VehicleType.MOTORCYCLE, null, true);
        assertTrue(motorcycles.length >= 2);
        for (Vehicle v : motorcycles) {
            assertEquals(VehicleType.MOTORCYCLE, v.getType());
        }

        Vehicle[] cheap = service.search(null, null, null, 40.0, true);
        for (Vehicle v : cheap) {
            assertTrue(v.getEffectiveDailyPrice() <= 40.0);
        }
    }

    @Test
    void cannotReturnBeforeEndDate() throws Exception {
        DataStore store = newStore();
        VehicleService service = new VehicleService(store, new PricingService());
        Customer customer = (Customer) Arrays.stream(store.getUsers())
                .filter(u -> u != null && u.getUsername().equals("mustafa")).findFirst().orElseThrow();
        Vehicle car = Arrays.stream(store.getVehicles())
                .filter(v -> v instanceof Car).findFirst().orElseThrow();
        Rental r = service.rent(customer, car.getId(),
                LocalDate.now(), LocalDate.now().plusDays(5));
        assertThrows(RentalException.class,
                () -> service.returnRental(customer, r.getId()));
    }

    @Test
    void validationRejectsPastStartDate() throws Exception {
        DataStore store = newStore();
        VehicleService service = new VehicleService(store, new PricingService());
        Customer customer = (Customer) Arrays.stream(store.getUsers())
                .filter(u -> u != null && u.getUsername().equals("mustafa")).findFirst().orElseThrow();
        Vehicle car = Arrays.stream(store.getVehicles())
                .filter(v -> v != null).findFirst().orElseThrow();
        assertThrows(ValidationException.class,
                () -> service.rent(customer, car.getId(),
                        LocalDate.now().minusDays(1), LocalDate.now().plusDays(1)));
    }
}