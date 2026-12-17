package com.banking.operations;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import com.banking.BankOperations;
import com.banking.database.DBConnection;
import com.banking.exception.InsufficientBalanceException;
import com.banking.exception.InvalidAccountException;
import com.banking.exception.InvalidCustomerException;
import com.banking.model.Account;
import com.banking.model.CurrentAccount;
import com.banking.model.Customer;
import com.banking.model.SavingsAccount;
import com.banking.model.Transaction;
import com.banking.utility.AccountNumberGenerator;

/**
 * JDBC implementation of {@link BankOperations}. It persists customers,
 * accounts, balances, and transactions in the banking database.
 */
public class BankingOperations implements BankOperations {

	/** Inserts a customer with a generated unique ID and commits the change. */
	@Override
	public int createCustomer(String name, String email, String phoneNumber) throws SQLException {
		String sql = "INSERT INTO customers (customer_id, customer_name, email, phone) VALUES (?, ?, ?, ?);";

		try (Connection conn = DBConnection.getConnection();
				PreparedStatement statement = conn.prepareStatement(sql);) {
			int id = AccountNumberGenerator.generateCustomerId();
			statement.setInt(1, id);
			statement.setString(2, name);
			statement.setString(3, email);
			statement.setString(4, phoneNumber);
			int result = statement.executeUpdate();
			if (result > 0) {
				conn.commit();
				return id;
			}
		} catch (SQLException e) {
			throw e;
		}
		return 0;
	}

	/** Creates a savings account initialized to the savings minimum balance. */
	@Override
	public long createSavingsAccount(int customerId) throws InvalidCustomerException, SQLException {
		if (getCustomerFromId(customerId) != null) {
			String createAccountSQL = "INSERT INTO accounts (account_number, customer_id, account_type, balance) VALUES (?, ?, ?, ?);";
			try (Connection conn = DBConnection.getConnection();
					PreparedStatement statement = conn.prepareStatement(createAccountSQL);) {
				long number = AccountNumberGenerator.generateAccountNumber();
				statement.setLong(1, number);
				statement.setInt(2, customerId);
				statement.setString(3, "Savings");
				statement.setBigDecimal(4, SavingsAccount.getMinumumBalance());
				int result = statement.executeUpdate();
				if (result > 0) {
					conn.commit();
					return number;
				}
			} catch (SQLException e) {
				throw e;
			}
		} else {
			throw new InvalidCustomerException("Customer " + customerId + " does not exist");
		}
		return 0;
	}

	/** Creates a current account for an existing customer. */
	@Override
	public long createCurrentAccount(int customerId) throws InvalidCustomerException, SQLException {
		if (getCustomerFromId(customerId) != null) {
			String createAccountSQL = "INSERT INTO accounts (account_number, customer_id, account_type) VALUES (?, ?, ?);";
			try (Connection conn = DBConnection.getConnection();
					PreparedStatement statement = conn.prepareStatement(createAccountSQL);) {
				long number = AccountNumberGenerator.generateAccountNumber();
				statement.setLong(1, number);
				statement.setInt(2, customerId);
				statement.setString(3, "Current");
				int result = statement.executeUpdate();
				if (result > 0) {
					conn.commit();
					return number;
				}
			} catch (SQLException e) {
				throw e;
			}
		} else {
			throw new InvalidCustomerException("Customer " + customerId + " does not exist");
		}
		return 0;
	}

	/** Loads and prints customer details or throws for an unknown customer. */
	@Override
	public boolean viewCustomerDetails(int customerId) throws InvalidCustomerException, SQLException {
		String sql = "SELECT customer_id, customer_name, email, phone FROM customers WHERE customer_id=?;";

		try (Connection conn = DBConnection.getConnection();
				PreparedStatement statement = conn.prepareStatement(sql);) {
			statement.setLong(1, customerId);
			ResultSet result = statement.executeQuery();
			if (result.next()) {
				System.out.println("\n" + Customer.resultToCustomer(result).toString());
				return true;
			} else {
				throw new InvalidCustomerException("Customer " + customerId + " does not exist");
			}
		} catch (SQLException e) {
			throw e;
		}
	}

	/** Adds an amount to an account and records a deposit transaction. */
	@Override
	public boolean deposit(long accountNum, BigDecimal amount) throws InvalidAccountException, SQLException {
		if (isValidMoney(amount)) {
			String sql = "UPDATE accounts SET balance = balance + ? WHERE account_number = ?;";
	
			if (getAccountFromNumber(accountNum) != null) {
				try (Connection conn = DBConnection.getConnection();
						PreparedStatement statement = conn.prepareStatement(sql);) {
					statement.setBigDecimal(1, amount);
					statement.setLong(2, accountNum);
					int result = statement.executeUpdate();
					conn.commit();
					if (result > 0) {
						insertTransaction(accountNum, "Deposit", amount);
						return true;
					}
				} catch (SQLException e) {
					throw e;
				}
			} else {
				throw new InvalidAccountException("Account " + accountNum + " does not exist");
			}
		}
		return false;
	}

	/**
	 * Removes an amount from an account after checking subtype balance rules,
	 * then records a withdrawal transaction.
	 */
	@Override
	public boolean withdraw(long accountNum, BigDecimal amount) throws InsufficientBalanceException, InvalidAccountException, SQLException {
		if (isValidMoney(amount)) {
			String sql = "UPDATE accounts SET balance = balance - ? WHERE account_number = ?;";
			Account a = getAccountFromNumber(accountNum);
			if (a != null) {
				if (!a.isBalanceSufficient(amount)) {
					throw new InsufficientBalanceException("Insufficient balance in Account " + accountNum);
				} 
				try (Connection conn = DBConnection.getConnection();
						PreparedStatement statement = conn.prepareStatement(sql);) {
					statement.setBigDecimal(1, amount);
					statement.setLong(2, accountNum);
					int result = statement.executeUpdate();
					conn.commit();
					if (result > 0) {	
						insertTransaction(accountNum, "Withdraw", amount);
						return true;
					}
				} catch (SQLException e) {
					throw e;
				}
			} else {
				throw new InvalidAccountException("Account " + accountNum + " does not exist");
			}
		}
		return false;
	}

	/** Loads and prints the account representation, including its balance. */
	@Override
	public boolean checkAccountBalance(long accountNum) throws InvalidAccountException, SQLException{
		Account a = null;
		try {
			a = getAccountFromNumber(accountNum);
		} catch (SQLException e) {
			throw e;
		}
		if (a != null) {
			System.out.println("\n" + a.toString());
			return true;
		} else {
			throw new InvalidAccountException("Account " + accountNum + " does not exist");
		}
	}

	/**
	 * Validates source and destination accounts, then debits and credits them
	 * while recording linked debit and credit transfer transactions.
	 */
	@Override
	public boolean transfer(long fromNum, long toNum, BigDecimal amount) throws InsufficientBalanceException, InvalidAccountException, SQLException {
		if (isValidMoney(amount) && !(fromNum == toNum)) { 		
			String fromSQL = "UPDATE accounts SET balance = balance - ? WHERE account_number = ?";
			String toSQL = "UPDATE accounts SET balance = balance + ? WHERE account_number = ?";
			Account from = getAccountFromNumber(fromNum);
			Account to = getAccountFromNumber(toNum);
			Connection conn = DBConnection.getConnection();
			
			
			if (getAccountFromNumber(fromNum) == null) {
				throw new InvalidAccountException("\nAccount " + fromNum + " does not exist");
			} else if (getAccountFromNumber(toNum) == null) {
				throw new InvalidAccountException("\nAccount " + toNum + " does not exist");
			} else if (from.isBalanceSufficient(amount)) {
				try {
					String transactionRef = UUID.randomUUID().toString();
					conn = DBConnection.getConnection();
					conn.setSavepoint();
					PreparedStatement statement = conn.prepareStatement(fromSQL);
					statement.setBigDecimal(1, amount);
					statement.setLong(2, fromNum);
					int result = statement.executeUpdate();
					conn.commit();
					if (result > 0) {
						insertTransaction(fromNum, "Transfer", amount, "D-" + transactionRef);
					} else {
						conn.rollback();
						return false;
					}
					statement = conn.prepareStatement(toSQL);
					statement.setBigDecimal(1, amount);
					statement.setLong(2, toNum);
					result = statement.executeUpdate();
					conn.commit();
					if (result > 0) {
						insertTransaction(toNum, "Transfer", amount, "C-" + transactionRef);
					} else {
						conn.rollback();
						return false;
					}
					return true;
				} catch (SQLException e) {
					try {
						conn.rollback();
						throw e;
					} catch (SQLException e1) {
						throw e1;
					}
				}
			} else {
				throw new InsufficientBalanceException("Insufficient balance in Account " + fromNum);
			}
		}
		return false;
	}

	/**
	 * Retrieves an account's transactions and optionally filters the list by
	 * deposit, withdrawal, or transfer type before printing it.
	 */
	@Override
	public boolean viewTransactionHistory(long accountNum, int filter) throws InvalidAccountException, SQLException {
		String[] transactionTypes = {"Deposit", "Withdraw", "Transfer"};
		String sql = "SELECT transaction_id, account_number, transaction_type, amount, transaction_reference, transaction_date FROM transactions WHERE account_number = ?";
		List<Transaction> tList = new ArrayList<Transaction>();
		if (getAccountFromNumber(accountNum) == null) {
			throw new InvalidAccountException("Account " + accountNum + " does not exist");
		}
		
		try (Connection conn = DBConnection.getConnection();
				PreparedStatement statement = conn.prepareStatement(sql);) {
			statement.setLong(1, accountNum);
			ResultSet result = statement.executeQuery();
			while (result.next()) {
				tList.add(Transaction.resultToTransaction(result));
			}
		}
		
		System.out.println("\n");
		switch (filter) {
			case 1: {
				tList = tList.stream().sorted((a, b) -> b.getDate().compareTo(a.getDate())).toList();
				break;
			}
			default: {
				tList = tList.stream().filter(t -> t.getType().equals(transactionTypes[filter - 2])).sorted((a, b) -> b.getDate().compareTo(a.getDate())).toList();
				break;
			}
		}
		
		if (tList.size() > 0) {
			tList.stream().forEach(System.out::println);
		} else {
			System.out.println("No transactions found");
		}
		return true;
	}

	/** Private helper that loads one customer record by customer ID. */
	private Customer getCustomerFromId(int customerId) throws SQLException {
		String sql = "SELECT customer_id, customer_name, email, phone FROM customers WHERE customer_id=?;";

		try (Connection conn = DBConnection.getConnection();
				PreparedStatement statement = conn.prepareStatement(sql);) {
			statement.setLong(1, customerId);
			ResultSet result = statement.executeQuery();
			if (result.next()) {
				return Customer.resultToCustomer(result);
			}	
		} catch (SQLException e) {
			throw e;
		}
		return null;
	}

	/** Private helper that loads an account and instantiates its account subtype. */
	private Account getAccountFromNumber(long accountNum) throws SQLException {
		String sql = "SELECT account_number, customer_id, account_type, balance FROM accounts WHERE account_number=?;";

		try (Connection conn = DBConnection.getConnection();
				PreparedStatement statement = conn.prepareStatement(sql);) {
			statement.setLong(1, accountNum);
			ResultSet result = statement.executeQuery();
			if (result.next()) {
				return Account.resultToAccount(result);
			}
		} catch (SQLException e) {
			throw e;
		}
		return null;
	}

	/** Inserts a deposit or withdrawal record without a transfer reference. */
	private void insertTransaction(long accountNum, String type, BigDecimal amount) throws SQLException {
		String sql = "INSERT INTO transactions (transaction_id, account_number, transaction_type, amount) VALUES (?, ?, ?, ?);";
		
		try (Connection conn = DBConnection.getConnection();
				PreparedStatement statement = conn.prepareStatement(sql);) {
			statement.setInt(1, AccountNumberGenerator.generateTransactionId());
			statement.setLong(2, accountNum);
			statement.setString(3, type);
			statement.setBigDecimal(4, amount);
			int result = statement.executeUpdate();
			conn.commit();
		} catch (SQLException e) {
			throw e;
		}
	}
	
	/** Inserts a transfer record with a debit or credit transaction reference. */
	private void insertTransaction(long accountNum, String type, BigDecimal amount, String transactionReference) throws SQLException {
		String sql = "INSERT INTO transactions (transaction_id, account_number, transaction_type, amount, transaction_reference) VALUES (?, ?, ?, ?, ?);";
		
		try (Connection conn = DBConnection.getConnection();
				PreparedStatement statement = conn.prepareStatement(sql);) {
			statement.setInt(1, AccountNumberGenerator.generateTransactionId());
			statement.setLong(2, accountNum);
			statement.setString(3, type);
			statement.setBigDecimal(4, amount);
			statement.setString(5, transactionReference);
			int result = statement.executeUpdate();
			conn.commit();
		} catch (SQLException e) {
			throw e;
		}
	}
	
	/**
	 * Accepts only finite, non-negative values that resolve to at most two
	 * decimal places, as required for monetary input.
	 *
	 * @param amount the proposed monetary amount
	 * @return {@code true} when the amount is suitable for the application
	 */
	public boolean isValidMoney(BigDecimal amount) {
		if (amount.signum() < 0) {
	            return false;
	        }
		BigDecimal bd = amount.stripTrailingZeros();
		return bd.scale() <= 2;
	}
}