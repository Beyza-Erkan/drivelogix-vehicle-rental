package com.drivelogix.exception;

/** Thrown when login credentials are invalid or a user is unauthorized. */
public class AuthException extends DriveLogixException {
    public AuthException(String message) {
        super(message);
    }
}
