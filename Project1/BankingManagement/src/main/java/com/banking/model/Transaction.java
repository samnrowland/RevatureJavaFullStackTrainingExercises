package com.banking.model;

import java.math.BigDecimal;
import java.sql.Date;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;

/** Represents a persisted deposit, withdrawal, or transfer transaction. */
public class Transaction {
	
	private int id;
	private long accountNumber;
	private String type;
	private BigDecimal amount;
	private String ref;
	private LocalDateTime date;
	
	/**
	 * Converts the current database row into a {@link Transaction} object.
	 *
	 * @param result query result positioned on a transaction row
	 * @return a populated transaction
	 * @throws SQLException if a transaction column cannot be read
	 */
	public static Transaction resultToTransaction(ResultSet result) throws SQLException{
		Transaction t = new Transaction();
		t.setId(result.getInt("transaction_id"));
		t.setAccountNumber(result.getLong("account_number"));
		t.setType(result.getString("transaction_type"));
		t.setAmount(result.getBigDecimal("amount"));
		t.setRef(result.getString("transaction_reference"));
		t.setDate(result.getTimestamp("transaction_date").toLocalDateTime());
		
		return t;
		
	}
	
	/** Creates an empty transaction, primarily for database mapping. */
	private Transaction(){}
	
	/** Creates a fully populated transaction; retained for model construction. */
	private Transaction(int id, int accountNumber,  String type, BigDecimal amount, String ref, LocalDateTime date) {
		this.id = id;
		this.accountNumber = accountNumber;
		this.type = type;
		this.amount = amount;
		this.date = date;
		this.ref = ref;
		this.date = date;
	}
	
	/** @return the transaction ID */
	public int getId() {
		return id;
	}
	
	/** Sets the transaction ID. */
	public void setId(int id) {
		this.id = id;
	}

	/** @return the affected account number */
	public long getAccountNumber() {
		return accountNumber;
	}

	/** Sets the affected account number. */
	public void setAccountNumber(long accountNumber) {
		this.accountNumber = accountNumber;
	}
	
	/** @return the transaction type */
	public String getType() {
		return type;
	}

	/** Sets the transaction type. */
	public void setType(String type) {
		this.type = type;
	}

	/** @return the transaction amount */
	public BigDecimal getAmount() {
		return amount;
	}

	/** Sets the transaction amount. */
	public void setAmount(BigDecimal amount) {
		this.amount = amount;
	}

	/** @return the transaction date */
	public LocalDateTime getDate() {
		return date;
	}

	/** Sets the transaction date. */
	public void setDate(LocalDateTime date) {
		this.date = date;
	}

	/** @return the optional transaction reference */
	public String getRef() {
		return ref;
	}

	/** Sets the optional transaction reference. */
	public void setRef(String ref) {
		this.ref = ref;
	}
	
	/** Formats transaction details for console display. */
	@Override
	public String toString() {
		return "Transaction ID: " + id + " | Account Number: " + accountNumber + " | Type: " + type + " | Amount: $" + amount + " | Reference: " + ref + " | Date: " + date.toString();
	}
	
}