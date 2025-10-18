import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Base abstraction for bank accounts.
 * Encapsulates shared data and behavior; subclasses specialize withdrawals.
 */
public abstract class Account {
	protected final String accountNumber;
	protected double balance;
	protected final LocalDateTime dateCreated;
	protected final Customer customer;
	protected final List<Transaction> transactions;
	
	// Withdrawal tracking for tax calculation
	private int withdrawalsThisMonth;
	private int monthOfWithdrawalCounter;
	private static final double WITHDRAWAL_TAX = 10.0; // 10 rupees tax after 2 withdrawals
	private static final int FREE_WITHDRAWALS_PER_MONTH = 2;

	protected Account(String accountNumber, Customer customer, double initialDeposit) {
		this.accountNumber = accountNumber;
		this.customer = customer;
		this.balance = initialDeposit;
		this.dateCreated = LocalDateTime.now();
		this.transactions = new ArrayList<>();
		this.monthOfWithdrawalCounter = LocalDateTime.now().getMonthValue();
		this.withdrawalsThisMonth = 0;
		// Record initial deposit if customer puts money in
		if (initialDeposit > 0) {
			transactions.add(new Transaction(TransactionType.DEPOSIT, initialDeposit, balance, "Initial deposit"));
		}
	}

	public String getAccountNumber() {
		return accountNumber;
	}

	public double getBalance() {
		return balance;
	}

	public LocalDateTime getDateCreated() {
		return dateCreated;
	}

	public Customer getCustomer() {
		return customer;
	}

	public List<Transaction> getTransactions() {
		return transactions;
	}

	public void checkBalance() {
		System.out.println("Account: " + accountNumber + ", Name: " + customer.getName() + ", Balance: " + balance);
	}

	public void printStatement() {
		System.out.println("==== Statement for Account " + accountNumber + " ====");
		System.out.println("Customer: " + customer.getName() + "; Address: " + customer.getAddress() + "; Phone: " + customer.getPhoneNumber());
		System.out.println("Date Created: " + dateCreated);
		for (Transaction t : transactions) {
			System.out.println(t.getTimestamp() + " | " + t.getType() + " | Amt: " + t.getAmount() + " | Bal: " + t.getResultingBalance() + " | " + t.getDescription());
		}
	}

	public void makeDeposit(double amount) {
		// Can't deposit negative or zero amounts
		if (amount <= 0) {
			throw new IllegalArgumentException("Deposit amount must be positive");
		}
		balance += amount;
		transactions.add(new Transaction(TransactionType.DEPOSIT, amount, balance, "Deposit"));
	}

	public abstract void makeWithdrawal(double amount);

	public void transferAmount(Account toAccount, double amount) {
		// Basic sanity checks
		if (toAccount == null) {
			throw new IllegalArgumentException("Target account is null");
		}
		if (this == toAccount) {
			throw new IllegalArgumentException("Cannot transfer to the same account");
		}
		// Withdraw from this account first, then deposit to target
		this.makeWithdrawal(amount);
		toAccount.makeDeposit(amount);
		// Record transfer on both accounts
		transactions.add(new Transaction(TransactionType.TRANSFER_OUT, amount, balance, "Transfer to " + toAccount.getAccountNumber()));
		toAccount.getTransactions().add(new Transaction(TransactionType.TRANSFER_IN, amount, toAccount.getBalance(), "Transfer from " + this.getAccountNumber()));
	}

	public double calculateZakat() {
		return 0.0; // Default: only savings accounts pay zakat
	}

	public void displayAllDeductions() {
		System.out.println("==== Deductions for Account " + accountNumber + " ====");
		for (Transaction t : transactions) {
			if (t.getType() == TransactionType.FEE || t.getType() == TransactionType.ZAKAT || t.getType() == TransactionType.WITHDRAWAL_TAX) {
				System.out.println(t.getTimestamp() + " | " + t.getType() + " | Amt: " + t.getAmount() + " | " + t.getDescription());
			}
		}
	}

	// Withdrawal tracking and tax calculation methods
	protected void ensureWithdrawalMonthCounter() {
		// Reset withdrawal counter when month changes
		int currentMonth = LocalDateTime.now().getMonthValue();
		if (currentMonth != monthOfWithdrawalCounter) {
			monthOfWithdrawalCounter = currentMonth;
			withdrawalsThisMonth = 0;
		}
	}

	protected void incrementWithdrawalCounter() {
		ensureWithdrawalMonthCounter();
		withdrawalsThisMonth++;
	}

	protected void applyWithdrawalTaxIfNeeded() {
		// Apply 10 rupee tax after 2 withdrawals per month
		if (withdrawalsThisMonth > FREE_WITHDRAWALS_PER_MONTH) {
			// Check if account has sufficient balance for tax
			if (balance >= WITHDRAWAL_TAX) {
				balance -= WITHDRAWAL_TAX;
				transactions.add(new Transaction(TransactionType.WITHDRAWAL_TAX, WITHDRAWAL_TAX, balance, "Withdrawal tax after " + FREE_WITHDRAWALS_PER_MONTH + " free withdrawals"));
			} else {
				// If insufficient balance, throw exception
				throw new IllegalStateException("Insufficient funds to cover withdrawal tax of " + WITHDRAWAL_TAX + " PKR");
			}
		}
	}

	public int getWithdrawalsThisMonth() {
		ensureWithdrawalMonthCounter();
		return withdrawalsThisMonth;
	}

	public int getRemainingFreeWithdrawals() {
		ensureWithdrawalMonthCounter();
		return Math.max(0, FREE_WITHDRAWALS_PER_MONTH - withdrawalsThisMonth);
	}
}
