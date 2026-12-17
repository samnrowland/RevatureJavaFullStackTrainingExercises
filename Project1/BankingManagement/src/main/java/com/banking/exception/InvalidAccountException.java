package com.banking.exception;

/** Signals that an account number could not be found or is invalid. */
public class InvalidAccountException extends RuntimeException {
	/** Application-specific code identifying invalid-account failures. */
	private final String errorCode;

	/** Creates an exception with a default invalid-account error code. */
    public InvalidAccountException(String message) {
        super(message);
        this.errorCode = "ERR_INVALID_ACCOUNT";
    }

	/** Creates an exception with a custom cause and error code. */
    public InvalidAccountException(String message, Throwable cause, String errorCode) {
        super(message, cause);
        this.errorCode = errorCode;
    }

	/** @return the application-specific error code */
    public String getErrorCode() {
        return errorCode;
    }
}