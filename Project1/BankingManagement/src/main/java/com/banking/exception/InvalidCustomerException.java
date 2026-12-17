package com.banking.exception;

/** Signals that a customer identifier could not be found or is invalid. */
public class InvalidCustomerException extends RuntimeException {
	/** Application-specific code identifying invalid-customer failures. */
	private final String errorCode;

	/** Creates an exception with a default invalid-customer error code. */
    public InvalidCustomerException(String message) {
        super(message);
        this.errorCode = "ERR_INVALID_CUSTOMER";
    }

	/** Creates an exception with a custom cause and error code. */
    public InvalidCustomerException(String message, Throwable cause, String errorCode) {
        super(message, cause);
        this.errorCode = errorCode;
    }

	/** @return the application-specific error code */
    public String getErrorCode() {
        return errorCode;
    }
}