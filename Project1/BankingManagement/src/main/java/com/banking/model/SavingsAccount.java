package com.banking.model;

import java.math.BigDecimal;

/**
 * Represents a savings account that must keep at least $100 of balance.
 * Withdrawal and sufficient-funds checks preserve this minimum.
 */
public class SavingsAccount extends Account {
	/** Minimum balance that must remain after a withdrawal. */
	private static final BigDecimal minimumBalance = new BigDecimal("100.00");
	
	/** Creates an unpopulated savings account with a zero balance. */
	public SavingsAccount() {
		super();
	}
	
	/** Creates a customer savings account initialized with the minimum balance. */
	public SavingsAccount(int customerId) {
		super(customerId);
		balance = minimumBalance;
	}
	
	/** Checks that both the requested amount and minimum reserve are available. */
	@Override
	public boolean isBalanceSufficient(BigDecimal amount) {
		return balance.compareTo(amount.add(minimumBalance)) >= 0;
	}
	
	/** @return the $100 minimum balance required for savings accounts */
	public static BigDecimal getMinumumBalance() {
		return minimumBalance;
	}

	/** Formats savings account details, including the minimum balance. */
	@Override
	public String toString() {
		return "Account Number: " + number + " | Customer ID: " + customerId + " | Type: Savings | Balance: $" + String.format("%.2f", balance) + " | Minimum Balance: $" + String.format("%.2f", minimumBalance); 
	}

}