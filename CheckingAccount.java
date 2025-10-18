import java.time.LocalDateTime;

/**
 * Checking account with limited free transactions and overdraft support.
 */
public class CheckingAccount extends Account {
	private static final double overdraftLimit = 5000.0; // PKR
	private static final int freeTransactionsPerMonth = 2;
	private static final double transactionFee = 10.0;

	private int transactionsThisMonth;
	private int monthOfCounter;

	public CheckingAccount(String accountNumber, Customer customer, double initialDeposit) {
		super(accountNumber, customer, initialDeposit);
		this.monthOfCounter = LocalDateTime.now().getMonthValue();
		this.transactionsThisMonth = 0;
	}

	private void ensureMonthCounter() {
		// Reset transaction counter when month changes
		int currentMonth = LocalDateTime.now().getMonthValue();
		if (currentMonth != monthOfCounter) {
			monthOfCounter = currentMonth;
			transactionsThisMonth = 0;
		}
	}

	private void incrementAndMaybeChargeFee() {
		ensureMonthCounter();
		transactionsThisMonth++;
		// Charge fee after free transactions are used up
		if (transactionsThisMonth > freeTransactionsPerMonth) {
			if (balance - transactionFee < -overdraftLimit) {
				throw new IllegalStateException("Insufficient funds to cover transaction fee");
			}
			balance -= transactionFee;
			transactions.add(new Transaction(TransactionType.FEE, transactionFee, balance, "Transaction fee after free quota"));
		}
	}

	@Override
	public void makeDeposit(double amount) {
		if (amount <= 0) {
			throw new IllegalArgumentException("Deposit amount must be positive");
		}
		balance += amount;
		transactions.add(new Transaction(TransactionType.DEPOSIT, amount, balance, "Deposit"));
		incrementAndMaybeChargeFee();
	}

	@Override
	public void makeWithdrawal(double amount) {
		if (amount <= 0) {
			throw new IllegalArgumentException("Withdrawal amount must be positive");
		}
		// Checking accounts can go negative up to overdraft limit
		if (balance - amount < -overdraftLimit) {
			throw new IllegalArgumentException("Overdraft limit exceeded for checking withdrawal");
		}
		
		// Increment withdrawal counter and apply tax if needed
		incrementWithdrawalCounter();
		applyWithdrawalTaxIfNeeded();
		
		balance -= amount;
		transactions.add(new Transaction(TransactionType.WITHDRAWAL, amount, balance, "Withdrawal"));
		incrementAndMaybeChargeFee();
	}
}
