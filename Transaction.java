import java.time.LocalDateTime;

public class Transaction {
	private final TransactionType type;
	private final double amount;
	private final LocalDateTime timestamp;
	private final String description;
	private final double resultingBalance;

	public Transaction(TransactionType type, double amount, double resultingBalance, String description) {
		this.type = type;
		this.amount = amount;
		this.resultingBalance = resultingBalance;
		this.description = description;
		this.timestamp = LocalDateTime.now();
	}

	public TransactionType getType() {
		return type;
	}

	public double getAmount() {
		return amount;
	}

	public LocalDateTime getTimestamp() {
		return timestamp;
	}

	public String getDescription() {
		return description;
	}

	public double getResultingBalance() {
		return resultingBalance;
	}
}
