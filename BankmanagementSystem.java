import java.sql.*;
import java.util.Scanner;

public class BankManagementSystem {

    // DATABASE CONFIGURATION
    static final String URL = "jdbc:mysql://localhost:3306/bankmanagement";
    static final String USER = "root";
    static final String PASSWORD = System.getenv("DB_PASSWORD");

    static Scanner sc = new Scanner(System.in);

    // Database Connection
    static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    public static void main(String[] args) {

        System.out.println("===== BANK MANAGEMENT SYSTEM =====");

        if (!adminLogin()) {
            System.out.println("Too many failed attempts. Exiting...");
            return;
        }

        int choice;

        do {
            System.out.println("\n===== BANK MANAGEMENT SYSTEM =====");
            System.out.println("1. Create Account");
            System.out.println("2. Deposit Money");
            System.out.println("3. Withdraw Money");
            System.out.println("4. Check Balance");
            System.out.println("5. View Account Details");
            System.out.println("6. View All Accounts");
            System.out.println("7. Transfer Money");
            System.out.println("8. Transaction History");
            System.out.println("9. Search Account");
            System.out.println("10. Exit");

            System.out.print("Enter your choice: ");
            choice = readInt();

            switch (choice) {
                case 1:
                    createAccount();
                    break;

                case 2:
                    depositMoney();
                    break;

                case 3:
                    withdrawMoney();
                    break;

                case 4:
                    checkBalance();
                    break;

                case 5:
                    viewAccountDetails();
                    break;

                case 6:
                    viewAllAccounts();
                    break;

                case 7:
                    transferMoney();
                    break;

                case 8:
                    transactionHistory();
                    break;

                case 9:
                    searchAccount();
                    break;

                case 10:
                    System.out.println("Thank you for using Bank Management System!");
                    break;

                default:
                    System.out.println("Invalid choice. Please try again.");
            }

        } while (choice != 10);
    }

    // ADMIN LOGIN
    static boolean adminLogin() {

        String adminUsername = "admin";
        String adminPassword = "Bank@123";

        for (int attempt = 1; attempt <= 3; attempt++) {

            System.out.print("Enter Admin Username: ");
            String username = sc.nextLine();

            System.out.print("Enter Admin Password: ");
            String password = sc.nextLine();

            if (username.equals(adminUsername) &&
                password.equals(adminPassword)) {

                System.out.println("Login Successful!");
                return true;
            }

            System.out.println("Invalid credentials. Attempts left: "
                    + (3 - attempt));
        }

        return false;
    }

    // CREATE ACCOUNT
    static void createAccount() {

        System.out.print("Enter Customer Name: ");
        String name = sc.nextLine().trim();

        if (name.isEmpty()) {
            System.out.println("Name cannot be empty.");
            return;
        }

        String selectQuery = "SELECT MAX(account_no) FROM accounts";
        String insertQuery =
                "INSERT INTO accounts (account_no, name, balance) VALUES (?, ?, ?)";

        try (Connection con = getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(selectQuery)) {

            int accountNo = 1001;

            if (rs.next()) {
                accountNo = Math.max(1001, rs.getInt(1) + 1);
            }

            try (PreparedStatement ps = con.prepareStatement(insertQuery)) {

                ps.setInt(1, accountNo);
                ps.setString(2, name);
                ps.setDouble(3, 0.0);

                ps.executeUpdate();

                System.out.println("\nAccount Created Successfully!");
                System.out.println("Account Number: " + accountNo);
                System.out.println("Account Holder: " + name);
                System.out.println("Opening Balance: Rs. 0.00");
            }

        } catch (SQLException e) {
            System.out.println("Database Error: " + e.getMessage());
        }
    }

    // DEPOSIT MONEY
    static void depositMoney() {

        System.out.print("Enter Account Number: ");
        int accountNo = readInt();

        System.out.print("Enter Deposit Amount: ");
        double amount = readAmount();

        String updateQuery =
                "UPDATE accounts SET balance = balance + ? WHERE account_no = ?";
        String insertQuery =
                "INSERT INTO transactions (account_no, transaction_type, amount) VALUES (?, ?, ?)";

        try (Connection con = getConnection()) {

            con.setAutoCommit(false);

            try (PreparedStatement ps = con.prepareStatement(updateQuery)) {

                ps.setDouble(1, amount);
                ps.setInt(2, accountNo);

                int rows = ps.executeUpdate();

                if (rows == 0) {
                    con.rollback();
                    System.out.println("Account not found!");
                    return;
                }
            }

            try (PreparedStatement ps = con.prepareStatement(insertQuery)) {

                ps.setInt(1, accountNo);
                ps.setString(2, "DEPOSIT");
                ps.setDouble(3, amount);
                ps.executeUpdate();
            }

            con.commit();
            System.out.println("Deposit Successful!");

        } catch (SQLException e) {
            System.out.println("Deposit Failed: " + e.getMessage());
        }
    }

    // WITHDRAW MONEY
    static void withdrawMoney() {

        System.out.print("Enter Account Number: ");
        int accountNo = readInt();

        System.out.print("Enter Withdrawal Amount: ");
        double amount = readAmount();

        String updateQuery =
                "UPDATE accounts SET balance = balance - ? " +
                "WHERE account_no = ? AND balance >= ?";

        String insertQuery =
                "INSERT INTO transactions (account_no, transaction_type, amount) VALUES (?, ?, ?)";

        try (Connection con = getConnection()) {

            con.setAutoCommit(false);

            try (PreparedStatement ps = con.prepareStatement(updateQuery)) {

                ps.setDouble(1, amount);
                ps.setInt(2, accountNo);
                ps.setDouble(3, amount);

                int rows = ps.executeUpdate();

                if (rows == 0) {
                    con.rollback();
                    System.out.println(
                            "Account not found or insufficient balance!");
                    return;
                }
            }

            try (PreparedStatement ps = con.prepareStatement(insertQuery)) {

                ps.setInt(1, accountNo);
                ps.setString(2, "WITHDRAW");
                ps.setDouble(3, amount);
                ps.executeUpdate();
            }

            con.commit();
            System.out.println("Withdrawal Successful!");

        } catch (SQLException e) {
            System.out.println("Withdrawal Failed: " + e.getMessage());
        }
    }

    // CHECK BALANCE
    static void checkBalance() {

        System.out.print("Enter Account Number: ");
        int accountNo = readInt();

        String query = "SELECT name, balance FROM accounts WHERE account_no = ?";

        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(query)) {

            ps.setInt(1, accountNo);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    System.out.println("\nAccount Holder: " + rs.getString("name"));
                    System.out.println("Current Balance: Rs. "
                            + rs.getDouble("balance"));
                } else {
                    System.out.println("Account not found!");
                }
            }

        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    // VIEW ACCOUNT DETAILS
    static void viewAccountDetails() {

        System.out.print("Enter Account Number: ");
        int accountNo = readInt();

        String query = "SELECT * FROM accounts WHERE account_no = ?";

        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(query)) {

            ps.setInt(1, accountNo);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    System.out.println("\n===== ACCOUNT DETAILS =====");
                    System.out.println("Account Number: "
                            + rs.getInt("account_no"));
                    System.out.println("Name: "
                            + rs.getString("name"));
                    System.out.println("Balance: Rs. "
                            + rs.getDouble("balance"));
                } else {
                    System.out.println("Account not found!");
                }
            }

        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    // VIEW ALL ACCOUNTS
    static void viewAllAccounts() {

        String query = "SELECT * FROM accounts ORDER BY account_no";

        try (Connection con = getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(query)) {

            System.out.println("\n===== ALL ACCOUNTS =====");

            boolean found = false;

            while (rs.next()) {
                found = true;

                System.out.println("------------------------");
                System.out.println("Account Number: "
                        + rs.getInt("account_no"));
                System.out.println("Name: "
                        + rs.getString("name"));
                System.out.println("Balance: Rs. "
                        + rs.getDouble("balance"));
            }

            if (!found) {
                System.out.println("No accounts found.");
            }

        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    // TRANSFER MONEY
    static void transferMoney() {

        System.out.print("Enter Sender Account Number: ");
        int sender = readInt();

        System.out.print("Enter Receiver Account Number: ");
        int receiver = readInt();

        if (sender == receiver) {
            System.out.println("Sender and receiver cannot be same!");
            return;
        }

        System.out.print("Enter Transfer Amount: ");
        double amount = readAmount();

        String withdrawQuery =
                "UPDATE accounts SET balance = balance - ? " +
                "WHERE account_no = ? AND balance >= ?";

        String depositQuery =
                "UPDATE accounts SET balance = balance + ? WHERE account_no = ?";

        String transactionQuery =
                "INSERT INTO transactions (account_no, transaction_type, amount) " +
                "VALUES (?, ?, ?)";

        try (Connection con = getConnection()) {

            con.setAutoCommit(false);

            // Deduct from sender
            try (PreparedStatement ps = con.prepareStatement(withdrawQuery)) {

                ps.setDouble(1, amount);
                ps.setInt(2, sender);
                ps.setDouble(3, amount);

                int rows = ps.executeUpdate();

                if (rows == 0) {
                    con.rollback();
                    System.out.println(
                            "Sender account not found or insufficient balance!");
                    return;
                }
            }

            // Add to receiver
            try (PreparedStatement ps = con.prepareStatement(depositQuery)) {

                ps.setDouble(1, amount);
                ps.setInt(2, receiver);

                int rows = ps.executeUpdate();

                if (rows == 0) {
                    con.rollback();
                    System.out.println("Receiver account not found!");
                    return;
                }
            }

            // Sender transaction record
            try (PreparedStatement ps =
                    con.prepareStatement(transactionQuery)) {

                ps.setInt(1, sender);
                ps.setString(2, "TRANSFER OUT");
                ps.setDouble(3, amount);
                ps.executeUpdate();
            }

            // Receiver transaction record
            try (PreparedStatement ps =
                    con.prepareStatement(transactionQuery)) {

                ps.setInt(1, receiver);
                ps.setString(2, "TRANSFER IN");
                ps.setDouble(3, amount);
                ps.executeUpdate();
            }

            con.commit();
            System.out.println("Transfer Successful!");

        } catch (SQLException e) {
            System.out.println("Transfer Failed: " + e.getMessage());
        }
    }

    // TRANSACTION HISTORY
    static void transactionHistory() {

        System.out.print("Enter Account Number: ");
        int accountNo = readInt();

        String query =
                "SELECT * FROM transactions WHERE account_no = ? " +
                "ORDER BY transaction_id DESC";

        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(query)) {

            ps.setInt(1, accountNo);

            try (ResultSet rs = ps.executeQuery()) {

                System.out.println("\n===== TRANSACTION HISTORY =====");

                boolean found = false;

                while (rs.next()) {
                    found = true;

                    System.out.println("------------------------");
                    System.out.println("Transaction ID: "
                            + rs.getInt("transaction_id"));
                    System.out.println("Type: "
                            + rs.getString("transaction_type"));
                    System.out.println("Amount: Rs. "
                            + rs.getDouble("amount"));
                    System.out.println("Date: "
                            + rs.getTimestamp("transaction_date"));
                }

                if (!found) {
                    System.out.println("No transactions found.");
                }
            }

        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    // SEARCH ACCOUNT
    static void searchAccount() {

        System.out.print("Enter Account Number to Search: ");
        int accountNo = readInt();

        String query = "SELECT * FROM accounts WHERE account_no = ?";

        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(query)) {

            ps.setInt(1, accountNo);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    System.out.println("\n===== ACCOUNT FOUND =====");
                    System.out.println("Account Number: "
                            + rs.getInt("account_no"));
                    System.out.println("Account Holder: "
                            + rs.getString("name"));
                    System.out.println("Balance: Rs. "
                            + rs.getDouble("balance"));
                } else {
                    System.out.println("Account not found!");
                }
            }

        } catch (SQLException e) {
            System.out.println("Search Error: " + e.getMessage());
        }
    }

    // INTEGER INPUT VALIDATION
    static int readInt() {

        while (true) {
            String input = sc.nextLine().trim();

            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.print("Please enter a valid number: ");
            }
        }
    }

    // AMOUNT INPUT VALIDATION
    static double readAmount() {

        while (true) {
            String input = sc.nextLine().trim();

            try {
                double amount = Double.parseDouble(input);

                if (Double.isFinite(amount) && amount > 0) {
                    return amount;
                }

                System.out.print("Amount must be greater than 0: ");

            } catch (NumberFormatException e) {
                System.out.print("Enter a valid amount: ");
            }
        }
    }
}