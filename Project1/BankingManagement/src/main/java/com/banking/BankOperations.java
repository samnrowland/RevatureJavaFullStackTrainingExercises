package com.banking;

import java.math.BigDecimal;
import java.sql.SQLException;

import com.banking.exception.InsufficientBalanceException;
import com.banking.exception.InvalidAccountException;
import com.banking.exception.InvalidCustomerException;

/**
 * Defines the public operations supported by the banking management application.
 * Implementations are responsible for customer/account persistence, balance
 * changes, and transaction recording.
 */
public interface BankOperations {
	/** Creates a customer and returns {@code true} when the database operation succeeds. */
	public int createCustomer(String name, String email, String phoneNumber) throws SQLException;
	/** Creates a savings account for the supplied existing customer ID. */
	public long createSavingsAccount(int customerId) throws InvalidCustomerException, SQLException;
	/** Creates a current account for the supplied existing customer ID. */
	public long createCurrentAccount(int customerId) throws InvalidCustomerException, SQLException;
	/** Loads and displays details for the specified customer. */
	public boolean viewCustomerDetails(int customerId) throws InvalidCustomerException, SQLException;
	/** Deposits the supplied amount into the specified account. */
	public boolean deposit(long accountId, BigDecimal amount) throws InvalidAccountException, SQLException;
	/** Withdraws the supplied amount if the account exists and has sufficient funds. */
	public boolean withdraw(long accountId, BigDecimal amount) throws InvalidAccountException, InsufficientBalanceException, SQLException;
	/** Displays the current balance and account details for the specified account. */
	public boolean checkAccountBalance(long accountId) throws InvalidAccountException, SQLException; 
	/** Transfers funds from one account to another as an atomic pair of operations. */
	public boolean transfer(long fromId, long toId, BigDecimal amount) throws InvalidAccountException, InsufficientBalanceException, SQLException;
	/** Displays transaction history for an account using the supplied filter value. */
	public boolean viewTransactionHistory(long accountId, int filter) throws InvalidAccountException, SQLException;
	
}