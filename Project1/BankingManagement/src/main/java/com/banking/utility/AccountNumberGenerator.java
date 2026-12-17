package com.banking.utility;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.concurrent.ThreadLocalRandom;

import com.banking.database.DBConnection;

/**
 * Generates random, database-checked identifiers for customers, accounts,
 * and transactions.
 */
public class AccountNumberGenerator {
	/**
	 * Finds an unused nine-digit customer identifier.
	 *
	 * @return a random customer ID that is not currently stored
	 */
	public static int generateCustomerId() {
		while (true) {
			int number = ThreadLocalRandom.current().nextInt(100000000, 999999999);
			String sql = "SELECT * FROM customers WHERE customer_id=?";
			try (Connection conn = DBConnection.getConnection(); PreparedStatement statement = conn.prepareStatement(sql);) {
				statement.setInt(1, number);
				ResultSet result = statement.executeQuery();
				if (!result.next()) {
					return number; 
				}
			} catch (SQLException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
		}
	}
	
	/**
	 * Finds an unused ten-digit account number.
	 *
	 * @return a random account number that is not currently stored
	 */
	public static long generateAccountNumber() {
		while (true) {
			long number = ThreadLocalRandom.current().nextLong(1000000000, 9999999999L);
			String sql = "SELECT * FROM accounts WHERE account_number=?";
			try (Connection conn = DBConnection.getConnection(); PreparedStatement statement = conn.prepareStatement(sql);) {
				statement.setLong(1, number);
				ResultSet result = statement.executeQuery();
				if (!result.next()) {
					return number; 
				}
			} catch (SQLException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
		}
	}
	
	/**
	 * Finds an unused nine-digit transaction identifier.
	 *
	 * @return a random transaction ID that is not currently stored
	 */
	public static int generateTransactionId() {
		while (true) {
			int number = ThreadLocalRandom.current().nextInt(100000000, 999999999);
			String sql = "SELECT * FROM transactions WHERE transaction_id=?";
			try (Connection conn = DBConnection.getConnection(); PreparedStatement statement = conn.prepareStatement(sql);) {
				statement.setInt(1, number);
				ResultSet result = statement.executeQuery();
				if (!result.next()) {
					return number; 
				}
			} catch (SQLException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
		}
	}
}