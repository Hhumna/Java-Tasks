/**
 * Savings account that earns interest and is eligible for zakat deductions.
 */
public class SavingsAccount extends Account {
	private static double annualInterestRate = 0.0; // percentage, e.g., 5.0 means 5%

	public SavingsAccount(String accountNumber, Customer customer, double initialDeposit) {
		super(accountNumber, customer, initialDeposit);
	}

	public static void setAnnualInterestRate(double ratePercent) {
		// Bank sets the rate for all savings accounts
		if (ratePercent < 0) {
			throw new IllegalArgumentException("Interest rate cannot be negative");
		}
		annualInterestRate = ratePercent;
	}

	public static double getAnnualInterestRate() {
		return annualInterestRate;
	}

	@Override
	public void makeWithdrawal(double amount) {
		if (amount <= 0) {
			throw new IllegalArgumentException("Withdrawal amount must be positive");
		}
		// Savings accounts can't go negative - no overdraft
		if (amount > balance) {
			throw new IllegalArgumentException("Insufficient funds for savings withdrawal");
		}
		
		// Increment withdrawal counter and apply tax if needed
		incrementWithdrawalCounter();
		applyWithdrawalTaxIfNeeded();
		
		balance -= amount;
		transactions.add(new Transaction(TransactionType.WITHDRAWAL, amount, balance, "Withdrawal"));
	}

	public double calculateInterestAmount() {
		// Simple annual interest calculation
		return balance * (annualInterestRate / 100.0);
	}

	public void applyInterest() {
		double interest = calculateInterestAmount();
		if (interest > 0) {
			balance += interest;
			transactions.add(new Transaction(TransactionType.INTEREST, interest, balance, "Annual interest applied"));
		}
	}

	@Override
	public double calculateZakat() {
		// Zakat threshold: 20,000 PKR, rate: 2.5%
		if (balance >= 20000) {
			return (balance * 2.5) / 100.0;
		}
		return 0.0;
	}

	public void applyZakatIfEligible() {
		double zakat = calculateZakat();
		if (zakat > 0) {
			balance -= zakat;
			transactions.add(new Transaction(TransactionType.ZAKAT, zakat, balance, "Annual zakat deduction"));
		}
	}
}
