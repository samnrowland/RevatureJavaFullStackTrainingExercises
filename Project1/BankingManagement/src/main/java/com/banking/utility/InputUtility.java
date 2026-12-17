package com.banking.utility;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.InputMismatchException;
import java.util.Scanner;

import com.banking.exception.InsufficientBalanceException;
import com.banking.exception.InvalidAccountException;
import com.banking.exception.InvalidCustomerException;
import com.banking.operations.BankingOperations;

/**
 * Provides the interactive console menu and translates user input into calls
 * to {@link BankingOperations}. It also presents validation and database errors.
 */
public class InputUtility {
	private static final String NAME_REGEX = "^[A-Za-z][A-Za-z\\'\\-]+([\\ A-Za-z][A-Za-z\\'\\-]+)*";
	private static final String EMAIL_REGEX = "^[a-zA-Z0-9_+&*-]+(?:\\.[a-zA-Z0-9_+&*-]+)*@(?:[a-zA-Z0-9-]+\\.)+[a-zA-Z]{2,}$";
	private static final String PHONE_REGEX = "^(\\+\\d{1,2}\\s?)?\\(?\\d{3}\\)?[\\s.-]?\\d{3}[\\s.-]?\\d{4}$";
	
	/** Shared console input source. */
	private Scanner sc;
	/** Banking service implementation used for requested operations. */
	private BankingOperations bo;
	
	/** Stores the scanner and banking service used by menu actions. */
	public InputUtility(Scanner sc, BankingOperations bo) {
		this.sc = sc;
		this.bo = bo;
	}
	
	/**
	 * Runs the main banking menu until the user chooses exit. Each operation
	 * reads and validates input, delegates to the banking service, and reports
	 * success or failure to the console.
	 */
	public void menu() {
		int input = 0;
		while (input != 9) {
			for (int i = 0; i < 50; i++) {
			    System.out.println();
			}
			System.out.println("====================================");
			System.out.println("BANKING MANAGEMENT SYSTEM");
			System.out.println("====================================");
			System.out.println("1. Create Customer");
			System.out.println("2. Create Bank Account");
			System.out.println("3. View Customer Details");
			System.out.println("4. Deposit Money");
			System.out.println("5. Withdraw Money");
			System.out.println("6. Check Account Balance");
			System.out.println("7. Transfer Money");
			System.out.println("8. View Transaction History");
			System.out.println("9. Exit");
			System.out.println();
			System.out.print("Enter your choice: ");
			try {
				input = sc.nextInt();
			} catch (InputMismatchException e) {
				System.out.println("Invalid input");
				sc.nextLine();
				continue;
			}
			
			try {
				switch (input) {
					case 1: {
						createCustomer();
						break;
					}
					case 2: {
						createAccount();
						break;
					}
					case 3: {
						viewCustomerDetails();
						break;
					}
					case 4: {
						deposit();
						break;
					}
					case 5: {
						withdraw();
						break;
					}
					case 6: {
						checkAccountBalance();
						break;
					}
					case 7: {
						transfer();
						break;
					}
					case 8: {
						viewTrasactionHistory();
						break;
					}
					case 9:
						System.out.println("Goodbye!");
						return;
				}
			} catch (InputMismatchException e) {
				if (e.getMessage() != null) {
					System.out.println("\nInvalid input: " + e.getMessage());
				} else {
					System.out.println("\nInvalid input");
				}
			}
			System.out.println("\nPress enter to continue...");
			sc.nextLine();
			sc.nextLine();
		}
	}
	
	/** Reads customer details and delegates customer creation to the service. */
	public void createCustomer() {
		sc.nextLine();
		System.out.print("Enter customer name: ");
		String name = sc.nextLine();
		name = name.strip();
		if (name.length() == 0) {
			System.out.println("Invalid name: Name can't be empty");
			return;
		} else if (!(name.matches(NAME_REGEX))) {
			System.out.println("Invalid name: " + name);
			return;
		}
		System.out.print("Enter customer email: ");
		String email = sc.nextLine();
		if (!(email.matches(EMAIL_REGEX))) {
			System.out.println("Invalid email: " + email);
			return;
		}
		System.out.print("Enter customer phone number: ");
		String phoneNumber = sc.nextLine();
		if (!(phoneNumber.matches(PHONE_REGEX))) {
			System.out.println("\nInvalid phone number: " + phoneNumber);
			return;
		}
		try {
			int result = bo.createCustomer(name, email, phoneNumber);
			if (result > 0) {
				System.out.println("\nCustomer successfully created with ID " + result);
			} else {
				System.out.println("\nIssue with creating customer");
			}
		} catch (SQLException e) {
			System.out.println("\nSQL Exception | Error Code: " + e.getErrorCode() + " | Message: " + e.getMessage());
		}
	}
	
	/** Reads account type and customer ID, then creates the selected account type. */
	public void createAccount() throws InputMismatchException {
		System.out.print("Enter account type (1 - Savings, 2 - Current): ");
		int type = sc.nextInt();
		if (type < 1 || type > 2) { System.out.println("\nInvalid account type: " + type); return; }
		System.out.print("Enter customer ID: ");
		int cid = sc.nextInt();
		try {
			long result = 0;
			if (type == 1) { result = bo.createSavingsAccount(cid); } 
			else if (type == 2){ result = bo.createCurrentAccount(cid); }
			
			if (result > 0) {
				System.out.println("\nAccount successfully created with Account Number " + result);
			} else {
				System.out.println("\nIssue with creating account");
			}
		} catch (InvalidCustomerException e) {
			System.out.println("\n" + e.getMessage());
		} catch (SQLException e) {
			System.out.println("\nSQL Exception | Error Code: " + e.getErrorCode() + " | Message: " + e.getMessage());
		}	
	}
	
	/** Reads a customer ID and requests that customer's saved details. */
	public void viewCustomerDetails() throws InputMismatchException {
		System.out.print("Enter customer ID: ");
		int cid = sc.nextInt();
		try {
			boolean result = bo.viewCustomerDetails(cid);
			if (!result) {
				System.out.println("\nIssue with retrieving customer details");
			}
		} catch (InvalidCustomerException e) {
			System.out.println("\n" + e.getMessage());
		} catch (SQLException e) {
			System.out.println("\nSQL Exception | Error Code: " + e.getErrorCode() + " | Message: " + e.getMessage());
		}
	}
	
	/** Validates an account number and positive monetary amount, then deposits funds. */
	public void deposit() throws InputMismatchException {
		System.out.print("Enter account number: ");
		long aNum = sc.nextLong();
		System.out.print("Enter amount to deposit: ");
		BigDecimal amount = readMoneyAmount();
		if (amount == null) { return; }
		if (amount.signum() <= 0 || !bo.isValidMoney(amount)) {
			System.out.println("\nInvalid input for amount: " + amount);
			return;
		}
		try {
			boolean result = bo.deposit(aNum, amount);
			if (result) {
				System.out.println("\nSuccessfully deposited $" + String.format("%.2f", amount) + " into Account " + aNum);
			} else {
				System.out.println("\nIssue with depositing into Account " + aNum);
			}
		} catch (InvalidAccountException e) {
			System.out.println("\n" + e.getMessage());
		} catch (SQLException e) {
			System.out.println("\nSQL Exception | Error Code: " + e.getErrorCode() + " | Message: " + e.getMessage());
		}
	}
	
	/** Validates withdrawal input and reports insufficient-funds or account errors. */
	public void withdraw() throws InputMismatchException {
		System.out.print("Enter account number: ");
		long aNum = sc.nextLong();
		System.out.print("Enter amount to withdraw: ");
		BigDecimal amount = readMoneyAmount();
		if (amount == null) { return; }
		if (amount.signum() <= 0 || !bo.isValidMoney(amount)) {
			System.out.println("\nInvalid input for amount: " + amount);
			return;
		}
		
		try {
			boolean result;
			result = bo.withdraw(aNum, amount);
			if (result) {
				System.out.println("\nSuccessfully withdrew $" + String.format("%.2f", amount) + " from Account " + aNum);
			} else {
				System.out.println("\nIssue with withdrawing from Account " + aNum);
			}
		} catch (InsufficientBalanceException e) {
			System.out.println("\n" + e.getMessage());
		} catch (InvalidAccountException e) {
			System.out.println("\n" + e.getMessage());
		} catch (SQLException e) {
			System.out.println("\nSQL Exception | Error Code: " + e.getErrorCode() + " | Message: " + e.getMessage());
		}
		
	}
	
	/** Reads an account number and asks the service to display its balance. */
	public void checkAccountBalance() throws InputMismatchException {
		System.out.print("Enter account number: ");
		long aNum = sc.nextLong();
		try {
			boolean result = bo.checkAccountBalance(aNum);
		} catch (InvalidAccountException e) {
			System.out.println("\n" + e.getMessage());
		} catch (SQLException e) {
			System.out.println("\nSQL Exception | Error Code: " + e.getErrorCode() + " | Message: " + e.getMessage());
		}
	}
	
	/** Reads source/destination accounts and amount, then performs a transfer. */
	public void transfer() throws InputMismatchException {
		System.out.print("Enter number of the account to transfer from: ");
		long fromNum = sc.nextLong();
		System.out.print("Enter number of the account to transfer to: ");
		long toNum = sc.nextLong();
		if (Long.compare(fromNum, toNum) == 0) {
			System.out.println("\nAccounts can't be the same");
			return;
		};
		System.out.print("Enter amount to transfer: ");
		BigDecimal amount = readMoneyAmount();
		if (amount == null) { return; }
		if (amount.signum() <= 0 || !bo.isValidMoney(amount)) {
			System.out.println("\nInvalid input for amount: " + amount);
			return;
		}
		try {
			boolean result = bo.transfer(fromNum, toNum, amount);
			if (result) {
				System.out.println("\nSuccessfully transfered $" + String.format("%.2f", amount) + " from Account " + fromNum + " to Account " + toNum);
			}
		} catch (InsufficientBalanceException e) {
			System.out.println("\n" + e.getMessage());
		} catch (InvalidAccountException e) {
			System.out.println("\n" + e.getMessage());
		} catch (SQLException e) {
			System.out.println("\nSQL Exception | Error Code: " + e.getErrorCode() + " | Message: " + e.getMessage());
		}
	}
	
	/** Reads an account number and filter, then requests its transaction history. */
	public void viewTrasactionHistory() throws InputMismatchException {
		System.out.print("Enter account number: ");
		long aNum = sc.nextLong();
		System.out.print("Enter filter (1 - All, 2 - Deposits, 3 - Withdrawls, 4 - Transfers): ");
		int filter = sc.nextInt();
		if (filter < 1 || filter > 4) { throw new InputMismatchException("Invalid filter: " + filter); }
		try {
			bo.viewTransactionHistory(aNum, filter);
		} catch (InvalidAccountException e) {
			System.out.println("\n" + e.getMessage());
		} catch (SQLException e) {
			System.out.println("\nSQL Exception | Error Code: " + e.getErrorCode() + " | Message: " + e.getMessage());
		}
	}

	/** Reads a finite decimal, retaining the old validation response for non-finite tokens. */
	private BigDecimal readMoneyAmount() {
		if (sc.hasNext("(?i)[+-]?(?:NaN|Infinity|∞)")) {
			System.out.println("\nInvalid input for amount: " + sc.next());
			return null;
		}
		return sc.nextBigDecimal();
	}
}