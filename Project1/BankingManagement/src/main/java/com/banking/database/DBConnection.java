package com.banking.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Centralizes creation of MySQL JDBC connections for the banking application.
 * Connections are opened with auto-commit disabled so callers can explicitly
 * commit or roll back grouped database changes.
 */
public class DBConnection {
	
	/**
	 * Opens a connection to the local {@code banking_db} database.
	 * Any SQL failure is printed and {@code null} is returned.
	 *
	 * @return an open JDBC connection with auto-commit disabled, or {@code null}
	 *         if connection creation fails
	 */
	public static Connection getConnection() {
		String dbURL = "jdbc:mysql://localhost:3306/banking_db?useSSL=false";
		String dbUsername = "root";
		String dbPassword = "rootpassword";

		try {
			Connection conn = DriverManager.getConnection(dbURL, dbUsername, dbPassword);

			if (conn != null) {
				conn.setAutoCommit(false);
				return conn;
			} else {
				System.out.println("Incorrect credentials");
			}

		} catch (SQLException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}

		return null;
	}
}