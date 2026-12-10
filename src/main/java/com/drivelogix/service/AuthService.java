package com.drivelogix.service;

import com.drivelogix.exception.AuthException;
import com.drivelogix.exception.ValidationException;
import com.drivelogix.model.Customer;
import com.drivelogix.model.Role;
import com.drivelogix.model.Seller;
import com.drivelogix.model.User;
import com.drivelogix.store.DataStore;

public class AuthService {

    private final DataStore store;

    public AuthService(DataStore store) {
        this.store = store;
    }

    public User login(String username, String password) {
        if (username == null || username.isBlank()) {
            throw new ValidationException("Username is required");
        }
        if (password == null || password.isEmpty()) {
            throw new ValidationException("Password is required");
        }
        User[] users = store.getUsers();
        for (User u : users) {
            if (u != null && u.getUsername().equalsIgnoreCase(username)
                    && u.getPassword().equals(password)) {
                return u;
            }
        }
        throw new AuthException("Invalid username or password");
    }

    public User register(Role role, String username, String password,
                         String fullName, String extra) {
        if (role == null) {
            throw new ValidationException("Role is required");
        }
        if (username == null || username.isBlank()
                || password == null || password.length() < 4
                || fullName == null || fullName.isBlank()) {
            throw new ValidationException(
                    "Username, full name, and a password with 4+ characters are required");
        }
        for (User u : store.getUsers()) {
            if (u != null && u.getUsername().equalsIgnoreCase(username)) {
                throw new ValidationException("Username already taken");
            }
        }

        User created;
        if (role == Role.CUSTOMER) {
            String license = (extra == null || extra.isBlank()) ? "N/A" : extra;
            created = new Customer(username, password, fullName, license);
        } else {
            String company = (extra == null || extra.isBlank()) ? fullName : extra;
            created = new Seller(username, password, fullName, company);
        }
        store.addUser(created);
        return created;
    }
}