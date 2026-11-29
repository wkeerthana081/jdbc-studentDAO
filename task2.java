import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

class Employee {
    private int employeeId;
    private String employeeName;
    private String designation;
    private double salary;
    private String department;

    public Employee() {
    }

    public Employee(int employeeId, String employeeName, String designation, double salary, String department) {
        this.employeeId = employeeId;
        this.employeeName = employeeName;
        this.designation = designation;
        this.salary = salary;
        this.department = department;
    }

    public int getEmployeeId() {
        return employeeId;
    }

    public void setEmployeeId(int employeeId) {
        this.employeeId = employeeId;
    }

    public String getEmployeeName() {
        return employeeName;
    }

    public void setEmployeeName(String employeeName) {
        this.employeeName = employeeName;
    }

    public String getDesignation() {
        return designation;
    }

    public void setDesignation(String designation) {
        this.designation = designation;
    }

    public double getSalary() {
        return salary;
    }

    public void setSalary(double salary) {
        this.salary = salary;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }
}

class EmployeeDBConnection {
    private static final String URL = "jdbc:mysql://localhost:3306/employeeM";
    private static final String USER = "root";
    private static final String PASSWORD = "keerthu@8889";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}

class EmployeeDAO {

    public void insertEmployee(Employee emp) {
        String sql = "INSERT INTO employeeDetails (employeeId, employeeName, designation, salary, department) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = EmployeeDBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, emp.getEmployeeId());
            ps.setString(2, emp.getEmployeeName());
            ps.setString(3, emp.getDesignation());
            ps.setDouble(4, emp.getSalary());
            ps.setString(5, emp.getDepartment());

            ps.executeUpdate();
            System.out.println("Inserted employee ID: " + emp.getEmployeeId());
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void searchEmployeeById(int employeeId) {
        String sql = "SELECT employeeId, employeeName, designation, salary, department FROM employeeDetails WHERE employeeId = ?";

        try (Connection conn = EmployeeDBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, employeeId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    printEmployee(rs);
                } else {
                    System.out.println("Employee not found: " + employeeId);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void updateSalary(int employeeId, double newSalary) {
        String sql = "UPDATE employeeDetails SET salary = ? WHERE employeeId = ?";

        try (Connection conn = EmployeeDBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setDouble(1, newSalary);
            ps.setInt(2, employeeId);

            ps.executeUpdate();
            System.out.println("Updated salary for ID: " + employeeId);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void updateSalary(int employeeId, double percentageIncrement, boolean isPercentage) {
        String sql = isPercentage
                ? "UPDATE employeeDetails SET salary = salary + (salary * ? / 100.0) WHERE employeeId = ?"
                : "UPDATE employeeDetails SET salary = ? WHERE employeeId = ?";

        try (Connection conn = EmployeeDBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setDouble(1, percentageIncrement);
            ps.setInt(2, employeeId);

            ps.executeUpdate();
            System.out.println("Updated salary for ID: " + employeeId);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void displayAllEmployees() {
        String sql = "SELECT employeeId, employeeName, designation, salary, department FROM employeeDetails";

        try (Connection conn = EmployeeDBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            System.out.println("\n--- Employee Details ---");
            while (rs.next()) {
                printEmployee(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void printEmployee(ResultSet rs) throws SQLException {
        System.out.println(
            "ID: " + rs.getInt("employeeId") +
            " | Name: " + rs.getString("employeeName") +
            " | Designation: " + rs.getString("designation") +
            " | Salary: " + rs.getDouble("salary") +
            " | Department: " + rs.getString("department")
        );
    }
}

public class task2 {
    public static void main(String[] args) {
        EmployeeDAO dao = new EmployeeDAO();

        Employee e1 = new Employee(101, "Keerthu", "Developer", 45000.0, "IT");
        Employee e2 = new Employee(102, "Bhavesh", "Tester", 35000.0, "QA");

        dao.insertEmployee(e1);
        dao.insertEmployee(e2);

        dao.searchEmployeeById(101);
        dao.updateSalary(101, 50000.0);
        dao.updateSalary(102, 10.0, true);
        dao.displayAllEmployees();
    }
}