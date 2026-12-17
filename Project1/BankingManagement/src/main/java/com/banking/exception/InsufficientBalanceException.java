package com.banking.exception;

/**
 * Signals that an account cannot cover a requested withdrawal or transfer.
 */
public class InsufficientBalanceException extends RuntimeException {
	/** Application-specific code identifying insufficient-funds failures. */
	private final String errorCode;

	/** Creates an exception with a default insufficient-balance error code. */
    public InsufficientBalanceException(String message) {
        super(message);
        this.errorCode = "ERR_BALANCE";
    }

	/** Creates an exception with a custom cause and error code. */
    public InsufficientBalanceException(String message, Throwable cause, String errorCode) {
        super(message, cause);
        this.errorCode = errorCode;
    }

	/** @return the application-specific error code */
    public String getErrorCode() {
        return errorCode;
    }
}