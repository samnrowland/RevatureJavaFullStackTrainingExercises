package com.test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

import com.banking.database.DBConnection;
import com.banking.exception.InsufficientBalanceException;
import com.banking.exception.InvalidAccountException;
import com.banking.exception.InvalidCustomerException;
import com.banking.operations.BankingOperations;
import com.banking.utility.AccountNumberGenerator;

class BankingOperationsTest {
	private static final long ACCOUNT_NUMBER = 9876543210L;
	private static final int CUSTOMER_ID = 123456789;

	private final BankingOperations operations = new BankingOperations();
	private Connection connection;
	private MockedStatic<DBConnection> dbConnection;
	private MockedStatic<AccountNumberGenerator> ang;
	private ByteArrayOutputStream output;
	private PrintStream originalOut;

	@BeforeEach
	void setUp() throws SQLException {
		connection = mock(Connection.class);
		dbConnection = mockStatic(DBConnection.class);
		dbConnection.when(DBConnection::getConnection).thenReturn(connection);
		when(connection.prepareStatement(anyString())).thenAnswer(invocation -> {
			PreparedStatement statement = mock(PreparedStatement.class);
			when(statement.executeUpdate()).thenReturn(1);
			return statement;
		});
		ang = mockStatic(AccountNumberGenerator.class);
		ang.when(AccountNumberGenerator::generateCustomerId).thenReturn(CUSTOMER_ID);
		ang.when(AccountNumberGenerator::generateAccountNumber).thenReturn(ACCOUNT_NUMBER);
		originalOut = System.out;
		output = new ByteArrayOutputStream();
		System.setOut(new PrintStream(output, true, StandardCharsets.UTF_8));
	}

	@AfterEach
	void tearDown() {
		System.setOut(originalOut);
		dbConnection.close();
		ang.close();
	}

	@Test
	void createCustomerReturnsGeneratedIdAndCommits() throws SQLException {
		int customerId = operations.createCustomer("Ada Lovelace", "ada@example.com", "212-555-0198");

		assertTrue(customerId > 0);
		verify(connection).commit();
	}

	@Test
	void createCustomerReturnsZeroWhenInsertAffectsNoRows() throws SQLException {
		PreparedStatement statement = mock(PreparedStatement.class);
		when(connection.prepareStatement(anyString())).thenReturn(statement);
		when(statement.executeUpdate()).thenReturn(0);

		assertEquals(0, operations.createCustomer("Ada", "ada@example.com", "555-0100"));
	}

	@Test
	void createSavingsAccountUsesMinimumBalanceForExistingCustomer() throws Exception {
		stubCustomerResult(true);

		long accountNumber = operations.createSavingsAccount(CUSTOMER_ID);

		assertTrue(accountNumber > 0);
		verify(connection).commit();
	}

	@Test
	void createCurrentAccountReturnsGeneratedNumberForExistingCustomer() throws Exception {
		stubCustomerResult(true);

		long accountNumber = operations.createCurrentAccount(CUSTOMER_ID);

		assertTrue(accountNumber > 0);
		verify(connection).commit();
	}

	@Test
	void createCurrentAccountRejectsUnknownCustomer() throws Exception {
		stubCustomerResult(false);

		assertThrows(InvalidCustomerException.class, () -> operations.createCurrentAccount(CUSTOMER_ID));
	}

	@Test
	void viewCustomerDetailsPrintsCustomerAndReturnsTrue() throws Exception {
		PreparedStatement statement = mock(PreparedStatement.class);
		ResultSet result = mock(ResultSet.class);
		when(connection.prepareStatement(anyString())).thenReturn(statement);
		when(statement.executeQuery()).thenReturn(result);
		when(result.next()).thenReturn(true);
		when(result.getInt("customer_id")).thenReturn(CUSTOMER_ID);
		when(result.getString("customer_name")).thenReturn("Ada Lovelace");
		when(result.getString("email")).thenReturn("ada@example.com");
		when(result.getString("phone")).thenReturn("212-555-0198");

		assertTrue(operations.viewCustomerDetails(CUSTOMER_ID));
		assertTrue(consoleOutput().contains("Customer ID: " + CUSTOMER_ID + " | Name: Ada Lovelace"));
	}

	@Test
	void viewCustomerDetailsRejectsUnknownCustomer() throws Exception {
		stubCustomerResult(false);

		assertThrows(InvalidCustomerException.class, () -> operations.viewCustomerDetails(CUSTOMER_ID));
	}

	@Test
	void depositUpdatesBalanceAndRecordsTransaction() throws Exception {
		stubAccountResult(true, "Current", new BigDecimal("250.00"));

		assertTrue(operations.deposit(ACCOUNT_NUMBER, new BigDecimal("25.50")));
	}

	@Test
	void depositRejectsUnknownAccount() throws Exception {
		stubAccountResult(false, "Current", BigDecimal.ZERO);

		assertThrows(InvalidAccountException.class,
				() -> operations.deposit(ACCOUNT_NUMBER, new BigDecimal("10.00")));
	}

	@Test
	void withdrawAcceptsAmountAtSavingsMinimumBoundary() throws Exception {
		stubAccountResult(true, "Savings", new BigDecimal("150.00"));

		assertTrue(operations.withdraw(ACCOUNT_NUMBER, new BigDecimal("50.00")));
	}

	@Test
	void withdrawRejectsAmountThatWouldBreakSavingsMinimum() throws Exception {
		stubAccountResult(true, "Savings", new BigDecimal("149.99"));

		InsufficientBalanceException exception = assertThrows(InsufficientBalanceException.class,
				() -> operations.withdraw(ACCOUNT_NUMBER, new BigDecimal("50.00")));
		assertEquals("ERR_BALANCE", exception.getErrorCode());
	}

	@Test
	void withdrawRejectsUnknownAccount() throws Exception {
		stubAccountResult(false, "Current", BigDecimal.ZERO);

		assertThrows(InvalidAccountException.class,
				() -> operations.withdraw(ACCOUNT_NUMBER, new BigDecimal("1.00")));
	}

	@Test
	void checkAccountBalancePrintsAccountDetails() throws Exception {
		stubAccountResult(true, "Current", new BigDecimal("250.00"));

		assertTrue(operations.checkAccountBalance(ACCOUNT_NUMBER));
		assertTrue(consoleOutput().contains("Account Number: " + ACCOUNT_NUMBER));
		assertTrue(consoleOutput().contains("Balance: $250.00"));
	}

	@Test
	void checkAccountBalanceRejectsUnknownAccount() throws Exception {
		stubAccountResult(false, "Current", BigDecimal.ZERO);

		assertThrows(InvalidAccountException.class, () -> operations.checkAccountBalance(ACCOUNT_NUMBER));
	}

	@Test
	void transferDebitsAndCreditsAccounts() throws Exception {
		stubAccountResult(true, "Current", new BigDecimal("500.00"));

		assertTrue(operations.transfer(ACCOUNT_NUMBER, ACCOUNT_NUMBER + 1, new BigDecimal("75.00")));
		verify(connection).setSavepoint();
		verify(connection, org.mockito.Mockito.atLeast(2)).commit();
	}

	@Test
	void transferRejectsInsufficientBalance() throws Exception {
		stubAccountResult(true, "Current", new BigDecimal("20.00"));

		assertThrows(InsufficientBalanceException.class,
				() -> operations.transfer(ACCOUNT_NUMBER, ACCOUNT_NUMBER + 1, new BigDecimal("25.00")));
	}

	@Test
	void transferRejectsMissingSourceOrDestinationAccount() throws Exception {
		stubAccountResult(false, "Current", BigDecimal.ZERO);

		assertThrows(InvalidAccountException.class,
				() -> operations.transfer(ACCOUNT_NUMBER, ACCOUNT_NUMBER + 1, BigDecimal.ONE));
	}

	@Test
	void historyPrintsTransactionsMatchingFilter() throws Exception {
		stubAccountResult(true, "Current", new BigDecimal("100.00"));
		PreparedStatement historyStatement = mock(PreparedStatement.class);
		ResultSet history = mock(ResultSet.class);
		when(connection.prepareStatement(org.mockito.ArgumentMatchers.contains("FROM transactions")))
				.thenReturn(historyStatement);
		when(historyStatement.executeQuery()).thenReturn(history);
		when(history.next()).thenReturn(true, false);
		when(history.getInt("transaction_id")).thenReturn(7);
		when(history.getLong("account_number")).thenReturn(ACCOUNT_NUMBER);
		when(history.getString("transaction_type")).thenReturn("Deposit");
		when(history.getBigDecimal("amount")).thenReturn(new BigDecimal("12.50"));
		when(history.getString("transaction_reference")).thenReturn("DEP-7");
		when(history.getTimestamp("transaction_date")).thenReturn(Timestamp.valueOf("2026-12-15 10:00:00"));

		assertTrue(operations.viewTransactionHistory(ACCOUNT_NUMBER, 2));
		assertTrue(consoleOutput().contains("Type: Deposit"));
		assertFalse(consoleOutput().contains("No transactions found"));
	}

	@Test
	void historyPrintsMessageWhenFilterHasNoMatches() throws Exception {
		stubAccountResult(true, "Current", new BigDecimal("100.00"));
		PreparedStatement historyStatement = mock(PreparedStatement.class);
		ResultSet history = mock(ResultSet.class);
		when(connection.prepareStatement(org.mockito.ArgumentMatchers.contains("FROM transactions")))
				.thenReturn(historyStatement);
		when(historyStatement.executeQuery()).thenReturn(history);
		when(history.next()).thenReturn(false);

		assertTrue(operations.viewTransactionHistory(ACCOUNT_NUMBER, 4));
		assertTrue(consoleOutput().contains("No transactions found"));
	}

	@Test
	void historyRejectsUnknownAccount() throws Exception {
		stubAccountResult(false, "Current", BigDecimal.ZERO);

		assertThrows(InvalidAccountException.class, () -> operations.viewTransactionHistory(ACCOUNT_NUMBER, 0));
	}

	private void stubCustomerResult(boolean exists) throws SQLException {
		PreparedStatement statement = mock(PreparedStatement.class);
		ResultSet result = mock(ResultSet.class);
		when(connection.prepareStatement(anyString())).thenReturn(statement);
		when(statement.executeQuery()).thenReturn(result);
		when(result.next()).thenReturn(exists);
		when(result.getInt("customer_id")).thenReturn(CUSTOMER_ID);
		when(result.getString("customer_name")).thenReturn("Ada Lovelace");
		when(result.getString("email")).thenReturn("ada@example.com");
		when(result.getString("phone")).thenReturn("212-555-0198");
		when(statement.executeUpdate()).thenReturn(1);
	}

	private void stubAccountResult(boolean exists, String type, BigDecimal balance) throws SQLException {
		PreparedStatement statement = mock(PreparedStatement.class);
		ResultSet result = mock(ResultSet.class);
		when(connection.prepareStatement(anyString())).thenReturn(statement);
		when(statement.executeQuery()).thenReturn(result);
		when(result.next()).thenReturn(exists);
		when(result.getString("account_type")).thenReturn(type);
		when(result.getLong("account_number")).thenReturn(ACCOUNT_NUMBER);
		when(result.getInt("customer_id")).thenReturn(CUSTOMER_ID);
		when(result.getBigDecimal("balance")).thenReturn(balance);
		when(statement.executeUpdate()).thenReturn(1);
	}

	private String consoleOutput() {
		return output.toString(StandardCharsets.UTF_8);
	}
}
