public class Demo {
    public static void main(String[] args) {
        System.out.println("=== Banking System Demo ===");
        
        // Create bank and customers
        Bank bank = new Bank("Admin Owner");
        Customer customer1 = new Customer("John Doe", "123 Main St", "0300-1234567");
        Customer customer2 = new Customer("Jane Smith", "456 Oak Ave", "0300-7654321");
        
        // Open accounts
        SavingsAccount savings = bank.openSavings("S-001", customer1, 10000);
        CheckingAccount checking = bank.openChecking("C-001", customer2, 5000);
        
        System.out.println("\n=== Admin Interest Rate Management ===");
        System.out.println("Initial interest rate: " + bank.getCurrentInterestRate() + "%");
        
        // Admin sets new interest rate
        bank.setInterestRate(6.5);
        System.out.println("Admin sets new interest rate: " + bank.getCurrentInterestRate() + "%");
        
        System.out.println("\n=== Withdrawal Tax Demonstration ===");
        
        // Show initial withdrawal counts
        System.out.println("Savings account - Remaining free withdrawals: " + savings.getRemainingFreeWithdrawals());
        System.out.println("Checking account - Remaining free withdrawals: " + checking.getRemainingFreeWithdrawals());
        
        // Make first two withdrawals (should be free)
        System.out.println("\nMaking 1st withdrawal from savings (1000 PKR)...");
        savings.makeWithdrawal(1000);
        System.out.println("Savings balance: " + savings.getBalance());
        
        System.out.println("Making 2nd withdrawal from savings (500 PKR)...");
        savings.makeWithdrawal(500);
        System.out.println("Savings balance: " + savings.getBalance());
        
        // Make third withdrawal (should trigger 10 PKR tax)
        System.out.println("Making 3rd withdrawal from savings (200 PKR) - should trigger 10 PKR tax...");
        savings.makeWithdrawal(200);
        System.out.println("Savings balance after tax: " + savings.getBalance());
        
        // Show withdrawal count
        System.out.println("Withdrawals this month: " + savings.getWithdrawalsThisMonth());
        System.out.println("Remaining free withdrawals: " + savings.getRemainingFreeWithdrawals());
        
        // Display deductions
        System.out.println("\n=== All Deductions for Savings Account ===");
        savings.displayAllDeductions();
        
        System.out.println("\n=== Demo Completed Successfully ===");
    }
}


