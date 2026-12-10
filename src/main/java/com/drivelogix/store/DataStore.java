package com.drivelogix.store;

import com.drivelogix.model.Car;
import com.drivelogix.model.Customer;
import com.drivelogix.model.Motorcycle;
import com.drivelogix.model.Rental;
import com.drivelogix.model.Seller;
import com.drivelogix.model.Truck;
import com.drivelogix.model.User;
import com.drivelogix.model.Vehicle;

public final class DataStore {

    private static final DataStore INSTANCE = new DataStore();

    private final User[] users = new User[100];
    private final Vehicle[] vehicles = new Vehicle[100];
    private final Rental[] rentals = new Rental[100];

    private int userCount = 0;
    private int vehicleCount = 0;
    private int rentalCount = 0;

    private DataStore() {
        seed();
    }

    public static DataStore getInstance() {
        return INSTANCE;
    }

    public User[] getUsers() {
        return users;
    }

    public Vehicle[] getVehicles() {
        return vehicles;
    }

    public Rental[] getRentals() {
        return rentals;
    }

    public void addUser(User user) {
        if (userCount < users.length) {
            users[userCount++] = user;
        }
    }

    public void addVehicle(Vehicle vehicle) {
        if (vehicleCount < vehicles.length) {
            vehicles[vehicleCount++] = vehicle;
        }
    }

    public void addRental(Rental rental) {
        if (rentalCount < rentals.length) {
            rentals[rentalCount++] = rental;
        }
    }

    public void removeVehicle(Vehicle vehicle) {
        for (int i = 0; i < vehicleCount; i++) {
            if (vehicles[i] != null && vehicles[i].getId() == vehicle.getId()) {
                vehicles[i] = null;
                break;
            }
        }
    }

    private void seed() {
        User[] seedUsers = new User[] {
            new Seller("admin", "admin123", "Admin", "DriveLogix Auto"),
            new Seller("rapid", "rapid123", "Rafe Rapid", "Rapid Rentals"),
            new Customer("mustafa", "mustafa123", "Mustafa Yucel", "DL-99887")
        };
        for (User u : seedUsers) {
            if (u != null) addUser(u);
        }

        long adminId = seedUsers[0].getId();
        long rapidId = seedUsers[1].getId();

        Vehicle[] seedVehicles = new Vehicle[] {
            new Car(adminId, "Toyota", "Corolla", 2022, 45.0, 5, "toyota-corolla"),
            new Car(adminId, "Honda", "Civic", 2023, 50.0, 5, "honda-civic"),
            new Car(rapidId, "Tesla", "Model 3", 2024, 95.0, 5, "tesla-model-3"),
            new Car(rapidId, "BMW", "320i", 2021, 80.0, 5, "bmw-320-i"),
            new Motorcycle(adminId, "Yamaha", "MT-07", 2023, 35.0, 689, "yamaha-mt07"),
            new Motorcycle(rapidId, "Kawasaki", "Ninja 400", 2022, 40.0, 399, "kawasaki-ninja"),
            new Truck(adminId, "Ford", "F-150", 2022, 90.0, 1.5, "ford-f150"),
            new Truck(rapidId, "Iveco", "Daily", 2021, 110.0, 3.0, "iveco-daily")
        };
        for (Vehicle v : seedVehicles) {
            if (v != null) addVehicle(v);
        }
    }
}