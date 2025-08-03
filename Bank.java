import java.sql.*;
import java.util.Scanner;

public class Bank {

    static final String DB_URL = "jdbc:mysql://localhost:3306/bank";
    static final String DB_USER = "root"; 
    static final String DB_PASSWORD = "Somu@2003";
    static Connection conn;
    static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
            System.out.println("Connected to database.");

            while (true) {
                System.out.println("\n=== BANK MENU ===");
                System.out.println("1. Create Account");
                System.out.println("2. Fetch Account Details");
                System.out.println("3. Deposit");
                System.out.println("4. Withdraw");
                System.out.println("5. Transaction History");
                System.out.println("6. Exit");
                System.out.print("Choose an option: ");
                int choice = sc.nextInt();

                switch (choice) {
                    case 1 -> createAccount();
                    case 2 -> fetchAccount();
                    case 3 -> depositMoney();
                    case 4 -> withdrawMoney();
                    case 5 -> transactionHistory();
                    case 6 -> {
                        System.out.println("Thank you!");
                        conn.close();
                        return;
                    }
                    default -> System.out.println("Invalid choice. Try again.");
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    static void createAccount() throws SQLException {
        System.out.print("Enter account number: ");
        int accNo = sc.nextInt();
        sc.nextLine();
        System.out.print("Enter account holder name: ");
        String name = sc.nextLine();
        System.out.print("Enter initial balance: ");
        double balance = sc.nextDouble();

        String query = "INSERT INTO accounts (account_number, holder_name, balance) VALUES (?, ?, ?)";
        PreparedStatement ps = conn.prepareStatement(query);
        ps.setInt(1, accNo);
        ps.setString(2, name);
        ps.setDouble(3, balance);

        int rows = ps.executeUpdate();
        if (rows > 0) {
            System.out.println("Account created successfully.");
        }
    }

    static void fetchAccount() throws SQLException {
        System.out.print("Enter account number: ");
        int accNo = sc.nextInt();

        String query = "SELECT * FROM accounts WHERE account_number = ?";
        PreparedStatement ps = conn.prepareStatement(query);
        ps.setInt(1, accNo);
        ResultSet rs = ps.executeQuery();

        if (rs.next()) {
            System.out.println("Account No: " + rs.getInt("account_number"));
            System.out.println("Holder Name: " + rs.getString("holder_name"));
            System.out.println("Balance: ₹" + rs.getDouble("balance"));
        } else {
            System.out.println("Account not found.");
        }
    }

    static void depositMoney() throws SQLException {
        System.out.print("Enter account number: ");
        int accNo = sc.nextInt();
        System.out.print("Enter amount to deposit: ");
        double amount = sc.nextDouble();

        conn.setAutoCommit(false);
        try {
            PreparedStatement ps1 = conn.prepareStatement("UPDATE accounts SET balance = balance + ? WHERE account_number = ?");
            ps1.setDouble(1, amount);
            ps1.setInt(2, accNo);

            int rows = ps1.executeUpdate();
            if (rows > 0) {
                PreparedStatement ps2 = conn.prepareStatement("INSERT INTO transactions (account_number, type, amount) VALUES (?, 'Deposit', ?)");
                ps2.setInt(1, accNo);
                ps2.setDouble(2, amount);
                ps2.executeUpdate();

                conn.commit();
                showBalance(accNo);
            } else {
                System.out.println("Account not found.");
                conn.rollback();
            }
        } catch (Exception e) {
            conn.rollback();
            e.printStackTrace();
        } finally {
            conn.setAutoCommit(true);
        }
    }

    static void withdrawMoney() throws SQLException {
        System.out.print("Enter account number: ");
        int accNo = sc.nextInt();
        System.out.print("Enter amount to withdraw: ");
        double amount = sc.nextDouble();

        conn.setAutoCommit(false);
        try {
            PreparedStatement check = conn.prepareStatement("SELECT balance FROM accounts WHERE account_number = ?");
            check.setInt(1, accNo);
            ResultSet rs = check.executeQuery();

            if (rs.next()) {
                double currentBalance = rs.getDouble("balance");
                if (currentBalance >= amount) {
                    PreparedStatement ps1 = conn.prepareStatement("UPDATE accounts SET balance = balance - ? WHERE account_number = ?");
                    ps1.setDouble(1, amount);
                    ps1.setInt(2, accNo);
                    ps1.executeUpdate();

                    PreparedStatement ps2 = conn.prepareStatement("INSERT INTO transactions (account_number, type, amount) VALUES (?, 'Withdraw', ?)");
                    ps2.setInt(1, accNo);
                    ps2.setDouble(2, amount);
                    ps2.executeUpdate();

                    conn.commit();
                    showBalance(accNo);
                } else {
                    System.out.println("Insufficient balance.");
                    conn.rollback();
                }
            } else {
                System.out.println("Account not found.");
                conn.rollback();
            }
        } catch (Exception e) {
            conn.rollback();
            e.printStackTrace();
        } finally {
            conn.setAutoCommit(true);
        }
    }

    static void transactionHistory() throws SQLException {
        System.out.print("Enter account number: ");
        int accNo = sc.nextInt();

        String query = "SELECT * FROM transactions WHERE account_number = ? ORDER BY timestamp DESC";
        PreparedStatement ps = conn.prepareStatement(query);
        ps.setInt(1, accNo);
        ResultSet rs = ps.executeQuery();

        System.out.println("\n--- Transaction History ---");
        while (rs.next()) {
            System.out.printf("%s: ₹%.2f [%s]\n", rs.getString("type"), rs.getDouble("amount"), rs.getTimestamp("timestamp"));
        }
    }

    static void showBalance(int accNo) throws SQLException {
        String query = "SELECT balance FROM accounts WHERE account_number = ?";
        PreparedStatement ps = conn.prepareStatement(query);
        ps.setInt(1, accNo);
        ResultSet rs = ps.executeQuery();
        if (rs.next()) {
            System.out.println("Available Balance: ₹" + rs.getDouble("balance"));
        }
    }
}
