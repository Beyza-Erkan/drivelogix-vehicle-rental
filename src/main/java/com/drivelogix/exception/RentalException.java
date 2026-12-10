package com.drivelogix.exception;

/** Thrown when a rental operation violates business rules. */
public class RentalException extends DriveLogixException {
    public RentalException(String message) {
        super(message);
    }
}
