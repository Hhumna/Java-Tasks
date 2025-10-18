import java.util.Scanner;

/**
 * Console UI for managing accounts and demonstrating program execution flow.
 */
public class BankApp {
    private static final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        Bank bank = new Bank("Admin Owner");
        boolean running = true;
        while (running) {
            printMainMenu();
            int choice = readInt("Select an option: ");
            try {
                switch (choice) {
                    case 1:
                        openNewAccount(bank);
                        break;
                    case 2:
                        closeAccount(bank);
                        break;
                    case 3:
                        loginToAccount(bank);
                        break;
                    case 4:
                        setSavingsInterestRate();
                        break;
                    case 5:
                        displayAllAccounts(bank);
                        break;
                    case 6:
                        displayAllDeductions(bank);
                        break;
                    case 0:
                        running = false;
                        System.out.println("Exiting...");
                        break;
                    default:
                        System.out.println("Invalid option");
                }
            } catch (Exception ex) {
                System.out.println("Error: " + ex.getMessage());
            }
        }
    }

    private static void printMainMenu() {
        System.out.println();
        System.out.println("===== Account Management System (Admin) =====");
        System.out.println("1) Open New Account");
        System.out.println("2) Close Account");
        System.out.println("3) Login to Account");
        System.out.println("4) Set Savings Interest Rate");
        System.out.println("5) Display All Accounts (with bank owner)");
        System.out.println("6) Display All Accounts' Deductions");
        System.out.println("0) Exit");
    }

    private static void openNewAccount(Bank bank) {
        System.out.println("Open Account Type: 1) Savings  2) Checking");
        int type = readInt("Choose type: ");
        String accountNumber = readString("Account Number: ");
        String name = readString("Customer Name: ");
        String address = readString("Customer Address: ");
        String phone = readString("Customer Phone: ");
        double initial = readDouble("Initial Deposit: ");
        Customer customer = new Customer(name, address, phone);
        if (type == 1) {
            bank.openSavings(accountNumber, customer, initial);
            System.out.println("Savings account opened: " + accountNumber);
        } else if (type == 2) {
            bank.openChecking(accountNumber, customer, initial);
            System.out.println("Checking account opened: " + accountNumber);
        } else {
            System.out.println("Invalid account type");
        }
    }

    private static void closeAccount(Bank bank) {
        String acc = readString("Enter account number to close: ");
        bank.closeAccount(acc);
        System.out.println("Account closed: " + acc);
    }

    private static void loginToAccount(Bank bank) {
        String acc = readString("Enter account number to login: ");
        Account account = bank.getAccount(acc);
        if (account == null) {
            System.out.println("Account not found");
            return;
        }
        boolean inSession = true;
        while (inSession) {
            printAccountMenu(account);
            int ch = readInt("Select: ");
            try {
                switch (ch) {
                    case 1:
                        account.checkBalance();
                        break;
                    case 2:
                        double dep = readDouble("Deposit amount: ");
                        account.makeDeposit(dep);
                        System.out.println("Deposited.");
                        break;
                    case 3:
                        double wd = readDouble("Withdrawal amount: ");
                        account.makeWithdrawal(wd);
                        System.out.println("Withdrawn.");
                        break;
                    case 4:
                        String to = readString("Transfer to account number: ");
                        double amt = readDouble("Amount: ");
                        bank.transfer(account.getAccountNumber(), to, amt);
                        System.out.println("Transferred.");
                        break;
                    case 5:
                        account.printStatement();
                        break;
                    case 6:
                        account.displayAllDeductions();
                        break;
                    case 7:
                        if (account instanceof SavingsAccount) {
                            ((SavingsAccount) account).applyZakatIfEligible();
                            System.out.println("Zakat processed if eligible.");
                        } else {
                            System.out.println("Zakat only applies to Savings accounts.");
                        }
                        break;
                    case 8:
                        if (account instanceof SavingsAccount) {
                            ((SavingsAccount) account).applyInterest();
                            System.out.println("Interest applied.");
                        } else {
                            System.out.println("Interest applies only to Savings accounts.");
                        }
                        break;
                    case 0:
                        inSession = false;
                        break;
                    default:
                        System.out.println("Invalid option");
                }
            } catch (Exception ex) {
                System.out.println("Error: " + ex.getMessage());
            }
        }
    }

    private static void printAccountMenu(Account account) {
        System.out.println();
        System.out.println("===== Account Session: " + account.getAccountNumber() + " (" + account.getCustomer().getName() + ") =====");
        System.out.println("1) Check Balance");
        System.out.println("2) Make Deposit");
        System.out.println("3) Make Withdrawal");
        System.out.println("4) Transfer Amount");
        System.out.println("5) Print Statement");
        System.out.println("6) Display Deductions");
        System.out.println("7) Apply Zakat (Savings only)");
        System.out.println("8) Apply Interest (Savings only)");
        System.out.println("0) Logout");
    }

    private static void setSavingsInterestRate() {
        double rate = readDouble("Enter new annual interest rate (%) for Savings: ");
        SavingsAccount.setAnnualInterestRate(rate);
        System.out.println("Savings interest rate set to: " + SavingsAccount.getAnnualInterestRate() + "%");
    }

    private static void displayAllAccounts(Bank bank) {
        System.out.println("Bank Owner: " + bank.getBankOwnerName());
        for (Account a : bank.getAllAccounts()) {
            String type = (a instanceof SavingsAccount) ? "Savings" : (a instanceof CheckingAccount) ? "Checking" : "Unknown";
            System.out.println("[" + type + "] Acc#: " + a.getAccountNumber() + ", Name: " + a.getCustomer().getName() + ", Phone: " + a.getCustomer().getPhoneNumber());
            System.out.println("    Address: " + a.getCustomer().getAddress());
            System.out.println("    Created: " + a.getDateCreated() + ", Balance: " + a.getBalance());
        }
    }

    private static void displayAllDeductions(Bank bank) {
        for (Account a : bank.getAllAccounts()) {
            String type = (a instanceof SavingsAccount) ? "Savings" : (a instanceof CheckingAccount) ? "Checking" : "Unknown";
            System.out.println();
            System.out.println("----- Deductions for Acc# " + a.getAccountNumber() + " (" + type + ") -----");
            a.displayAllDeductions();
        }
    }

    private static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine();
            try {
                return Integer.parseInt(line.trim());
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid integer.");
            }
        }
    }

    private static double readDouble(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine();
            try {
                return Double.parseDouble(line.trim());
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }

    private static String readString(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }
}
