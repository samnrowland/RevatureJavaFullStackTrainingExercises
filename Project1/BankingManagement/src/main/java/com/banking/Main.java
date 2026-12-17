package com.banking;

import java.util.Scanner;

import com.banking.operations.BankingOperations;
import com.banking.utility.InputUtility;

/**
 * Console application entry point for the banking management system.
 */
public class Main {

	/**
	 * Creates the input scanner and application services, then starts the
	 * interactive banking menu.
	 *
	 * @param args command-line arguments (not used)
	 */
	public static void main(String[] args) {
		Scanner sc = new Scanner(System.in);
		BankingOperations bo = new BankingOperations();
		InputUtility iu = new InputUtility(sc, bo);
		iu.menu();
	}
	
}