public class BankAppTest {
    public static void main(String[] args) {
        // Basic scenario-based checks to exercise major features
        Bank bank = new Bank("Admin Owner");

        Customer alice = new Customer("Alice", "Street 1", "0300-0000001");
        Customer bob   = new Customer("Bob",   "Street 2", "0300-0000002");

        // Open accounts
        SavingsAccount sa = bank.openSavings("S-1001", alice, 25000);
        CheckingAccount ca = bank.openChecking("C-2001", bob, 5000);

        // Deposits and withdrawals
        sa.makeDeposit(5000);
        sa.makeWithdrawal(2000);
        ca.makeDeposit(1000);
        ca.makeWithdrawal(500);

        // Transfer
        bank.transfer("S-1001", "C-2001", 3000);

        // Interest and zakat
        SavingsAccount.setAnnualInterestRate(5.0);
        sa.applyInterest();
        bank.applyZakatForSavings("S-1001");

        // Test admin functionality for interest rate management
        System.out.println("Current interest rate: " + bank.getCurrentInterestRate() + "%");
        bank.setInterestRate(7.5);
        System.out.println("New interest rate set by admin: " + bank.getCurrentInterestRate() + "%");

        // Test withdrawal tax functionality
        System.out.println("\n=== Testing Withdrawal Tax ===");
        System.out.println("Remaining free withdrawals for savings account: " + sa.getRemainingFreeWithdrawals());
        System.out.println("Remaining free withdrawals for checking account: " + ca.getRemainingFreeWithdrawals());
        
        // Make additional withdrawals to trigger tax
        System.out.println("Making 3rd withdrawal from savings account (should trigger 10 PKR tax)...");
        sa.makeWithdrawal(1000);
        System.out.println("Making 3rd withdrawal from checking account (should trigger 10 PKR tax)...");
        ca.makeWithdrawal(500);

        // Simple validations (throw on failure)
        if (bank.getAccount("S-1001") == null) {
            throw new AssertionError("Savings account should exist");
        }
        if (bank.getAccount("C-2001") == null) {
            throw new AssertionError("Checking account should exist");
        }
        if (sa.getBalance() <= 0) {
            throw new AssertionError("Savings balance should be positive after operations");
        }
        if (ca.getBalance() <= 0) {
            throw new AssertionError("Checking balance should be positive after operations");
        }

        // Print statements to observe program output and deductions
        sa.printStatement();
        ca.printStatement();
        sa.displayAllDeductions();
        ca.displayAllDeductions();

        System.out.println("All test scenarios executed successfully.");
    }
}


