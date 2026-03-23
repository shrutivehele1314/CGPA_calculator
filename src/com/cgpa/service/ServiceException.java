package com.cgpa.service;

/**
 * Checked exception thrown by the service layer for business-rule violations
 * and recoverable database errors.
 */
public class ServiceException extends Exception {

    public ServiceException(String message) {
        super(message);
    }

    public ServiceException(String message, Throwable cause) {
        super(message, cause);
    }
}
