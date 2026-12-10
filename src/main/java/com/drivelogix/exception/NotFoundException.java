package com.drivelogix.exception;

/** Thrown when a requested entity does not exist in storage. */
public class NotFoundException extends DriveLogixException {
    public NotFoundException(String message) {
        super(message);
    }
}
