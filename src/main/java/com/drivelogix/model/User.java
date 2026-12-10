package com.drivelogix.model;

import java.util.Objects;


public abstract class User {

    private static long idSequence = 1L;

    private final long id;
    private String username;
    private String password;
    private String fullName;

    protected User(String username, String password, String fullName) {
        this.id = idSequence++;
        this.username = Objects.requireNonNull(username);
        this.password = Objects.requireNonNull(password);
        this.fullName = Objects.requireNonNull(fullName);
    }

    public long getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public abstract Role getRole();

    public abstract boolean canCreateListings();

    public abstract boolean canRent();

    @Override
    public String toString() {
        return getRole().getLabel() + " " + fullName + " (@" + username + ")";
    }
}
