package com.banking.model;

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Abstract representation of a bank account. It stores the account number,
 * owning customer ID, and balance; account subtypes add balance policies.
 */
public abstract class Account {
	/** The unique account number. */
	protected long number;
	/** The ID of the customer that owns this account. */
	protected int customerId;
	/** The current account balance. */
	protected BigDecimal balance;
	
	/**
	 * Maps one database result row to the matching account subtype.
	 *
	 * @param result the query result positioned on an account row
	 * @return a {@link SavingsAccount} or {@link CurrentAccount}
	 * @throws SQLException if a required column cannot be read
	 */
	public static Account resultToAccount(ResultSet result) throws SQLException {
		Account a;
		if (result.getString("account_type").equals("Savings")) {
			a = new SavingsAccount();
		} else {
			a = new CurrentAccount();
		}
		a.setNumber(result.getLong("account_number"));
		a.setCustomerId(result.getInt("customer_id"));
		a.setBalance(result.getBigDecimal("balance"));
		return a;
	}
	
	/** Initializes an account with a zero balance. */
	protected Account() {
		balance = BigDecimal.ZERO;
	}
	
	/** Initializes an account for a customer with a zero balance. */
	protected Account(int customerId) {
		this.customerId = customerId;
		balance = BigDecimal.ZERO;
	}
	
	/** Initializes all persisted account values. */
	protected Account(long number, int customerId, BigDecimal balance) {
		this.number = number;
		this.customerId = customerId;
		this.balance = balance;
	}
	
	/** @return the account number */
	public long getNumber() {
		return number;
	}

	/** Sets the account number. */
	public void setNumber(long number) {
		this.number = number;
	}

	/** @return the owning customer's ID */
	public int getCustomerId() {
		return customerId;
	}

	/** Sets the owning customer's ID. */
	public void setCustomerId(int customerId) {
		this.customerId = customerId;
	}

	/** @return the current balance */
	public BigDecimal getBalance() {
		return balance;
	}

	/** Sets the current balance. */
	public void setBalance(BigDecimal balance) {
		this.balance = balance;
	}
	
	/**
	 * Checks whether this account has enough balance for the requested amount.
	 * Subclasses may impose extra constraints.
	 */
	public boolean isBalanceSufficient(BigDecimal amount) {
		return balance.compareTo(amount) >= 0;
	}

	/**
	 * Returns a human-readable summary of the account.
	 * Subclasses identify the account type and add subtype-specific details.
	 */
	@Override
	public abstract String toString();
		
}