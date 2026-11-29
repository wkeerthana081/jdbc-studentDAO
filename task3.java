import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

class BankAccount {
    private int accountId;
    private String customerName;
    private String accountType;
    private double balance;

    public BankAccount() {
    }

    public BankAccount(int accountId, String customerName, String accountType, double balance) {
        this.accountId = accountId;
        this.customerName = customerName;
        this.accountType = accountType;
        this.balance = balance;
    }

    public int getAccountId() {
        return accountId;
    }

    public void setAccountId(int accountId) {
        this.accountId = accountId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public String getAccountType() {
        return accountType;
    }

    public void setAccountType(String accountType) {
        this.accountType = accountType;
    }

    public double getBalance() {
        return balance;
    }

    public void setBalance(double balance) {
        this.balance = balance;
    }

    public double calculateInterest() {
        return 0.0;
    }

    public void displayAccountInfo() {
        System.out.println(
            "Account ID: " + accountId +
            " | Customer Name: " + customerName +
            " | Account Type: " + accountType +
            " | Balance: " + balance +
            " | Interest: " + calculateInterest()
        );
    }
}

class SavingsAccount extends BankAccount {
    private static final double INTEREST_RATE = 0.04; // 4%

    public SavingsAccount() {
        setAccountType("Savings");
    }

    public SavingsAccount(int accountId, String customerName, double balance) {
        super(accountId, customerName, "Savings", balance);
    }

    @Override
    public double calculateInterest() {
        return getBalance() * INTEREST_RATE;
    }
}

class CurrentAccount extends BankAccount {
    private static final double INTEREST_RATE = 0.01; // 1%

    public CurrentAccount() {
        setAccountType("Current");
    }

    public CurrentAccount(int accountId, String customerName, double balance) {
        super(accountId, customerName, "Current", balance);
    }

    @Override
    public double calculateInterest() {
        return getBalance() * INTEREST_RATE;
    }
}

class BankDBConnection {
    private static final String URL = "jdbc:mysql://localhost:3306/employeeM";
    private static final String USER = "root";
    private static final String PASSWORD = "keerthu@8889";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}

class BankAccountDAO {

    // 8. Insert account details into MySQL
    public void insertAccount(BankAccount account) {
        String sql = "INSERT INTO bank_accounts (accountId, customerName, accountType, balance) VALUES (?, ?, ?, ?)";

        try (Connection conn = BankDBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, account.getAccountId());
            ps.setString(2, account.getCustomerName());
            ps.setString(3, account.getAccountType());
            ps.setDouble(4, account.getBalance());

            ps.executeUpdate();
            System.out.println("Inserted account ID: " + account.getAccountId());
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // 9 & 12. Retrieve account details using account ID and display
    public BankAccount getAccountById(int accountId) {
        String sql = "SELECT accountId, customerName, accountType, balance FROM bank_accounts WHERE accountId = ?";

        try (Connection conn = BankDBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, accountId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String type = rs.getString("accountType");
                    String name = rs.getString("customerName");
                    double balance = rs.getDouble("balance");

                    BankAccount acc;
                    if ("Savings".equalsIgnoreCase(type)) {
                        acc = new SavingsAccount(accountId, name, balance);
                    } else if ("Current".equalsIgnoreCase(type)) {
                        acc = new CurrentAccount(accountId, name, balance);
                    } else {
                        acc = new BankAccount(accountId, name, type, balance);
                    }
                    acc.displayAccountInfo();
                    return acc;
                } else {
                    System.out.println("Account not found with ID: " + accountId);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    // Helper to update balance in database
    private void updateBalanceInDB(int accountId, double newBalance) {
        String sql = "UPDATE bank_accounts SET balance = ? WHERE accountId = ?";

        try (Connection conn = BankDBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setDouble(1, newBalance);
            ps.setInt(2, accountId);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // 10 & 11. Deposit operation + update balance in MySQL
    public void deposit(int accountId, double amount) {
        if (amount <= 0) {
            System.out.println("Deposit amount must be positive.");
            return;
        }

        String selectSql = "SELECT balance FROM bank_accounts WHERE accountId = ?";
        try (Connection conn = BankDBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(selectSql)) {

            ps.setInt(1, accountId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    double updatedBalance = rs.getDouble("balance") + amount;
                    updateBalanceInDB(accountId, updatedBalance);
                    System.out.println("Deposited " + amount + " to ID " + accountId + ". New balance: " + updatedBalance);
                } else {
                    System.out.println("Account not found with ID: " + accountId);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // 10 & 11. Withdrawal operation + update balance in MySQL
    public void withdraw(int accountId, double amount) {
        if (amount <= 0) {
            System.out.println("Withdrawal amount must be positive.");
            return;
        }

        String selectSql = "SELECT balance FROM bank_accounts WHERE accountId = ?";
        try (Connection conn = BankDBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(selectSql)) {

            ps.setInt(1, accountId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    double currentBalance = rs.getDouble("balance");
                    if (currentBalance < amount) {
                        System.out.println("Insufficient balance in account ID: " + accountId);
                        return;
                    }
                    double updatedBalance = currentBalance - amount;
                    updateBalanceInDB(accountId, updatedBalance);
                    System.out.println("Withdrew " + amount + " from ID " + accountId + ". New balance: " + updatedBalance);
                } else {
                    System.out.println("Account not found with ID: " + accountId);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}

public class task3 {
    public static void main(String[] args) {
        BankAccountDAO dao = new BankAccountDAO();

        BankAccount sAcc = new SavingsAccount(201, "Keerthu", 10000.0);
        BankAccount cAcc = new CurrentAccount(202, "Bhavesh", 25000.0);

        dao.insertAccount(sAcc);
        dao.insertAccount(cAcc);

        System.out.println("\n--- Account Details ---");
        dao.getAccountById(201);
        dao.getAccountById(202);

        System.out.println("\n--- Transactions ---");
        dao.deposit(201, 2500.0);
        dao.withdraw(202, 5000.0);

        System.out.println("\n--- Updated Account Details ---");
        dao.getAccountById(201);
        dao.getAccountById(202);
    }
}
