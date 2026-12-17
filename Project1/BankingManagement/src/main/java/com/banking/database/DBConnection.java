package com.banking.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

import io.github.cdimascio.dotenv.Dotenv;

/**
 * Centralizes creation of MySQL JDBC connections for the banking application.
 * Connections are opened with auto-commit disabled so callers can explicitly
 * commit or roll back grouped database changes.
 */
public class DBConnection {
	static Dotenv dotenv = Dotenv.load();
	
	/**
	 * Opens a connection to the local {@code banking_db} database.
	 * Any SQL failure is printed and {@code null} is returned.
	 *
	 * @return an open JDBC connection with auto-commit disabled, or {@code null}
	 *         if connection creation fails
	 * @throws SQLException 
	 */
	public static Connection getConnection() throws SQLException {
		String dbURL = dotenv.get("DB_URL");
		String dbUsername = dotenv.get("DB_USERNAME");
		String dbPassword = dotenv.get("DB_PASSWORD");
		
		if (dbURL == null || dbUsername == null || dbPassword == null) {
			return null;
		} else {
			try {
				Connection conn = DriverManager.getConnection(dbURL, dbUsername, dbPassword);
	
				if (conn != null) {
					conn.setAutoCommit(false);
					return conn;
				} else {
					System.out.println("Incorrect credentials");
				}
	
			} catch (SQLException e) {
				throw e;
			}
		}
		return null;
	}
}