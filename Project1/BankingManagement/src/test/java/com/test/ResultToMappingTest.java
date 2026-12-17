package com.test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.sql.Date;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;

import com.banking.model.Account;
import com.banking.model.CurrentAccount;
import com.banking.model.Customer;
import com.banking.model.SavingsAccount;
import com.banking.model.Transaction;

public class ResultToMappingTest {
	@Test
	void resultToCustomerCopiesAllCustomerFields() throws SQLException {
		ResultSet result = mock(ResultSet.class);
		when(result.getInt("customer_id")).thenReturn(123456789);
		when(result.getString("customer_name")).thenReturn("Ada Lovelace");
		when(result.getString("email")).thenReturn("ada@example.com");
		when(result.getString("phone")).thenReturn("212-555-0198");

		Customer customer = Customer.resultToCustomer(result);

		assertEquals(123456789, customer.getId());
		assertEquals("Ada Lovelace", customer.getName());
		assertEquals("ada@example.com", customer.getEmail());
		assertEquals("212-555-0198", customer.getPhoneNumber());
		verify(result).getInt("customer_id");
	}

	@Test
	void resultToAccountCreatesSavingsAccountAndCopiesFields() throws SQLException {
		ResultSet result = mock(ResultSet.class);
		BigDecimal balance = new BigDecimal("125.40");
		when(result.getString("account_type")).thenReturn("Savings");
		when(result.getLong("account_number")).thenReturn(9876543210L);
		when(result.getInt("customer_id")).thenReturn(123456789);
		when(result.getBigDecimal("balance")).thenReturn(balance);

		Account account = Account.resultToAccount(result);

		assertInstanceOf(SavingsAccount.class, account);
		assertEquals(9876543210L, account.getNumber());
		assertEquals(123456789, account.getCustomerId());
		assertEquals(balance, account.getBalance());
	}

	@Test
	void resultToAccountCreatesCurrentAccountForCurrentType() throws SQLException {
		ResultSet result = mock(ResultSet.class);
		BigDecimal balance = new BigDecimal("0.00");
		when(result.getString("account_type")).thenReturn("Current");
		when(result.getLong("account_number")).thenReturn(1000000001L);
		when(result.getInt("customer_id")).thenReturn(42);
		when(result.getBigDecimal("balance")).thenReturn(balance);

		Account account = Account.resultToAccount(result);

		assertInstanceOf(CurrentAccount.class, account);
		assertEquals(1000000001L, account.getNumber());
		assertEquals(42, account.getCustomerId());
		assertEquals(balance, account.getBalance());
	}

	@Test
	void resultToTransactionCopiesAllTransactionFields() throws SQLException {
		ResultSet result = mock(ResultSet.class);
		Timestamp transactionDate = Timestamp.valueOf("2026-12-15 10:00:00");
		BigDecimal amount = new BigDecimal("42.75");
		when(result.getInt("transaction_id")).thenReturn(7654321);
		when(result.getLong("account_number")).thenReturn(9876543210L);
		when(result.getString("transaction_type")).thenReturn("Deposit");
		when(result.getBigDecimal("amount")).thenReturn(amount);
		when(result.getString("transaction_reference")).thenReturn("DEP-0001");
		when(result.getTimestamp("transaction_date")).thenReturn(transactionDate);

		Transaction transaction = Transaction.resultToTransaction(result);

		assertEquals(7654321, transaction.getId());
		assertEquals(9876543210L, transaction.getAccountNumber());
		assertEquals("Deposit", transaction.getType());
		assertEquals(amount, transaction.getAmount());
		assertEquals("DEP-0001", transaction.getRef());
		assertEquals(LocalDateTime.parse("2026-12-15T10:00:00"), transaction.getDate());
	}
}