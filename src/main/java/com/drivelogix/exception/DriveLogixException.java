package com.drivelogix.exception;

/** Root exception type for all DriveLogix domain errors. */
public class DriveLogixException extends RuntimeException {
    public DriveLogixException(String message) {
        super(message);
    }

    public DriveLogixException(String message, Throwable cause) {
        super(message, cause);
    }
}
