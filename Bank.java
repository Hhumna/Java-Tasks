import java.util.*;

/**
 * Bank orchestrates creation, lookup, and cross-account operations.
 */
public class Bank {
	private final String bankOwnerName;
	private final Map<String, Account> accountsByNumber;
	private final Map<String, SavingsAccount> savingsByPhone;
	private final Map<String, CheckingAccount> checkingByPhone;

	public Bank(String bankOwnerName) {
		this.bankOwnerName = bankOwnerName;
		this.accountsByNumber = new HashMap<>();
		this.savingsByPhone = new HashMap<>();
		this.checkingByPhone = new HashMap<>();
	}

	public String getBankOwnerName() {
		return bankOwnerName;
	}

	public Collection<Account> getAllAccounts() {
		return accountsByNumber.values();
	}

	public boolean hasSavingsForPhone(String phone) {
		return savingsByPhone.containsKey(phone);
	}

	public boolean hasCheckingForPhone(String phone) {
		return checkingByPhone.containsKey(phone);
	}

	public Account getAccount(String accountNumber) {
		return accountsByNumber.get(accountNumber);
	}

	public void closeAccount(String accountNumber) {
		Account acc = accountsByNumber.remove(accountNumber);
		if (acc == null) {
			throw new IllegalArgumentException("Account not found");
		}
		String phone = acc.getCustomer().getPhoneNumber();
		if (acc instanceof SavingsAccount) {
			savingsByPhone.remove(phone);
		}
		if (acc instanceof CheckingAccount) {
			checkingByPhone.remove(phone);
		}
	}

	public SavingsAccount openSavings(String accountNumber, Customer customer, double initialDeposit) {
		validateNewAccountNumber(accountNumber);
		// One savings account per customer (by phone number)
		if (hasSavingsForPhone(customer.getPhoneNumber())) {
			throw new IllegalArgumentException("Customer already has a savings account");
		}
		SavingsAccount sa = new SavingsAccount(accountNumber, customer, initialDeposit);
		accountsByNumber.put(accountNumber, sa);
		savingsByPhone.put(customer.getPhoneNumber(), sa);
		return sa;
	}

	public CheckingAccount openChecking(String accountNumber, Customer customer, double initialDeposit) {
		validateNewAccountNumber(accountNumber);
		// One checking account per customer (by phone number)
		if (hasCheckingForPhone(customer.getPhoneNumber())) {
			throw new IllegalArgumentException("Customer already has a checking account");
		}
		CheckingAccount ca = new CheckingAccount(accountNumber, customer, initialDeposit);
		accountsByNumber.put(accountNumber, ca);
		checkingByPhone.put(customer.getPhoneNumber(), ca);
		return ca;
	}

	private void validateNewAccountNumber(String accountNumber) {
		if (accountNumber == null || accountNumber.isEmpty()) {
			throw new IllegalArgumentException("Account number cannot be empty");
		}
		if (accountsByNumber.containsKey(accountNumber)) {
			throw new IllegalArgumentException("Account number already exists");
		}
	}

	public void transfer(String fromAccNum, String toAccNum, double amount) {
		Account from = getAccount(fromAccNum);
		Account to = getAccount(toAccNum);
		if (from == null || to == null) {
			throw new IllegalArgumentException("Invalid account number(s)");
		}
		from.transferAmount(to, amount);
	}

	public void applyZakatForSavings(String accountNumber) {
		Account acc = getAccount(accountNumber);
		// Only savings accounts are eligible for zakat
		if (!(acc instanceof SavingsAccount)) {
			throw new IllegalArgumentException("Not a savings account");
		}
		((SavingsAccount) acc).applyZakatIfEligible();
	}

	public void applyInterestForSavings(String accountNumber) {
		Account acc = getAccount(accountNumber);
		if (!(acc instanceof SavingsAccount)) {
			throw new IllegalArgumentException("Not a savings account");
		}
		((SavingsAccount) acc).applyInterest();
	}

	// Admin functionality for interest rate management
	public void setInterestRate(double ratePercent) {
		SavingsAccount.setAnnualInterestRate(ratePercent);
	}

	public double getCurrentInterestRate() {
		return SavingsAccount.getAnnualInterestRate();
	}
}
