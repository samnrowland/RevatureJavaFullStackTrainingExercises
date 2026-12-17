package com.banking.model;

/**
 * Represents a current account, which uses the base account balance rules and
 * does not enforce a minimum-balance requirement.
 */
public class CurrentAccount extends Account {

	/** Creates an unpopulated current account with a zero balance. */
	public CurrentAccount() {
		super();
	}
	
	/** Creates a zero-balance current account associated with a customer. */
	public CurrentAccount(int customerId) {
		super(customerId);
	}

	/** Formats account number, customer ID, type, and balance for display. */
	@Override
	public String toString() {
		return "Account Number: " + number + " | Customer ID: " + customerId + " | Type: Current | Balance: $" + String.format("%.2f", balance); 
	}

}