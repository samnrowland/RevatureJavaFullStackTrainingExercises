package com.banking.model;

import java.sql.ResultSet;
import java.sql.SQLException;

/** Represents a bank customer and provides database result mapping. */
public class Customer {
	private int id;
	private String name;
	private String email;
	private String phoneNumber;
	
	/**
	 * Converts the current row of a customer query into a {@link Customer} object.
	 *
	 * @param result query result positioned on a customer row
	 * @return a populated customer
	 * @throws SQLException if any customer column cannot be read
	 */
	public static Customer resultToCustomer(ResultSet result) throws SQLException {
		Customer c = new Customer();
		c.setId(result.getInt("customer_id"));
		c.setName(result.getString("customer_name"));
		c.setEmail(result.getString("email"));
		c.setPhoneNumber(result.getString("phone"));
		return c;
	}
	
	/** Creates an empty customer, primarily for database mapping. */
	private Customer(){}
	
	/** Creates a customer from name and contact details. */
	private Customer(String name, String email, String phoneNumber) {
		this.name = name;
		this.email = email;
		this.phoneNumber = phoneNumber;
	}
	
	/** Creates a fully identified customer. */
	private Customer(int id, String name, String email, String phoneNumber) {
		this.id = id;
		this.name = name;
		this.email = email;
		this.phoneNumber = phoneNumber;
	}
	
	/** @return the customer ID */
	public int getId() {
		return id;
	}
	
	/** Sets the customer ID. */
	public void setId(int id) {
		this.id = id;
	}
	
	/** @return the customer's name */
	public String getName() {
		return name;
	}

	/** Sets the customer's name. */
	public void setName(String name) {
		this.name = name;
	}

	/** @return the customer's email */
	public String getEmail() {
		return email;
	}

	/** Sets the customer's email. */
	public void setEmail(String email) {
		this.email = email;
	}

	/** @return the customer's phone number */
	public String getPhoneNumber() {
		return phoneNumber;
	}

	/** Sets the customer's phone number. */
	public void setPhoneNumber(String phoneNumber) {
		this.phoneNumber = phoneNumber;
	}
	
	/** Formats customer fields for console display. */
	@Override
	public String toString() {
		return "Customer ID: " + id + " | Name: " + name + " | Email: " + email + " | Phone Number: " + phoneNumber;
	}
}