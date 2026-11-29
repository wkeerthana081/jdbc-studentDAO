import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

class Department {
    private int deptId;
    private String deptName;

    public Department() {
    }

    public Department(int deptId, String deptName) {
        this.deptId = deptId;
        this.deptName = deptName;
    }

    public int getDeptId() {
        return deptId;
    }

    public void setDeptId(int deptId) {
        this.deptId = deptId;
    }

    public String getDeptName() {
        return deptName;
    }

    public void setDeptName(String deptName) {
        this.deptName = deptName;
    }
}

class Employee {
    private int empId;
    private String empName;
    private String role;
    private double salary;
    private int deptId;

    public Employee() {
    }

    public Employee(int empId, String empName, String role, double salary, int deptId) {
        this.empId = empId;
        this.empName = empName;
        this.role = role;
        this.salary = salary;
        this.deptId = deptId;
    }

    public int getEmpId() {
        return empId;
    }

    public void setEmpId(int empId) {
        this.empId = empId;
    }

    public String getEmpName() {
        return empName;
    }

    public void setEmpName(String empName) {
        this.empName = empName;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public double getSalary() {
        return salary;
    }

    public void setSalary(double salary) {
        this.salary = salary;
    }

    public int getDeptId() {
        return deptId;
    }

    public void setDeptId(int deptId) {
        this.deptId = deptId;
    }

    public double calculateBonus() {
        return salary * 0.05;
    }
}

class Developer extends Employee {
    public Developer() {
        super();
    }

    public Developer(int empId, String empName, double salary, int deptId) {
        super(empId, empName, "Developer", salary, deptId);
    }

    @Override
    public double calculateBonus() {
        return getSalary() * 0.15;
    }
}

class Tester extends Employee {
    public Tester() {
        super();
    }

    public Tester(int empId, String empName, double salary, int deptId) {
        super(empId, empName, "Tester", salary, deptId);
    }

    @Override
    public double calculateBonus() {
        return getSalary() * 0.10;
    }
}

class Manager extends Employee {
    public Manager() {
        super();
    }

    public Manager(int empId, String empName, double salary, int deptId) {
        super(empId, empName, "Manager", salary, deptId);
    }

    @Override
    public double calculateBonus() {
        return getSalary() * 0.20;
    }
}

class EmployeeDAO {
    private static final String URL = "jdbc:mysql://localhost:3306/company_db";
    private static final String USER = "root";
    private static final String PASSWORD = "keerthu@8889";

    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    private Employee createEmployeeInstance(int empId, String empName, String role, double salary, int deptId) {
        if ("Developer".equalsIgnoreCase(role)) {
            return new Developer(empId, empName, salary, deptId);
        } else if ("Tester".equalsIgnoreCase(role)) {
            return new Tester(empId, empName, salary, deptId);
        } else if ("Manager".equalsIgnoreCase(role)) {
            return new Manager(empId, empName, salary, deptId);
        }
        return new Employee(empId, empName, role, salary, deptId);
    }

    public void insertEmployee(Employee emp) {
        String sql = "INSERT INTO employees (emp_name, role, salary, dept_id) VALUES (?, ?, ?, ?)";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setString(1, emp.getEmpName());
            pstmt.setString(2, emp.getRole());
            pstmt.setDouble(3, emp.getSalary());
            pstmt.setInt(4, emp.getDeptId());
            pstmt.executeUpdate();
            try (ResultSet rs = pstmt.getGeneratedKeys()) {
                if (rs.next()) {
                    emp.setEmpId(rs.getInt(1));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void displayEmployeesDepartmentWise() {
        String sql = "SELECT d.dept_name, e.emp_id, e.emp_name, e.role, e.salary " +
                     "FROM departments d " +
                     "LEFT JOIN employees e ON d.dept_id = e.dept_id " +
                     "ORDER BY d.dept_name, e.emp_id";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            String currentDept = "";
            while (rs.next()) {
                String deptName = rs.getString("dept_name");
                if (!deptName.equals(currentDept)) {
                    currentDept = deptName;
                    System.out.println("\nDepartment: " + currentDept);
                }
                int empId = rs.getInt("emp_id");
                if (empId != 0) {
                    System.out.printf("  ID: %d | Name: %s | Role: %s | Salary: %.2f%n",
                            empId, rs.getString("emp_name"), rs.getString("role"), rs.getDouble("salary"));
                } else {
                    System.out.println("  (No employees)");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public Employee searchEmployeeById(int empId) {
        String sql = "SELECT emp_id, emp_name, role, salary, dept_id FROM employees WHERE emp_id = ?";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, empId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return createEmployeeInstance(
                            rs.getInt("emp_id"),
                            rs.getString("emp_name"),
                            rs.getString("role"),
                            rs.getDouble("salary"),
                            rs.getInt("dept_id")
                    );
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public void displayEmployeeNamesWithDepartmentUsingJoin() {
        String sql = "SELECT e.emp_name, d.dept_name " +
                     "FROM employees e " +
                     "JOIN departments d ON e.dept_id = d.dept_id";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                System.out.println("Employee: " + rs.getString("emp_name") + " | Department: " + rs.getString("dept_name"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public List<Employee> getAllEmployeesForBonus() {
        List<Employee> list = new ArrayList<>();
        String sql = "SELECT emp_id, emp_name, role, salary, dept_id FROM employees";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                list.add(createEmployeeInstance(
                        rs.getInt("emp_id"),
                        rs.getString("emp_name"),
                        rs.getString("role"),
                        rs.getDouble("salary"),
                        rs.getInt("dept_id")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }
}

public class EmployeeDepartmentManagement {
    public static void main(String[] args) {
        EmployeeDAO dao = new EmployeeDAO();

        Employee e1 = new Developer(0, "Karthik", 75000.0, 1);
        Employee e2 = new Tester(0, "Divya", 55000.0, 2);
        Employee e3 = new Manager(0, "Suresh", 110000.0, 3);

        dao.insertEmployee(e1);
        dao.insertEmployee(e2);
        dao.insertEmployee(e3);

        System.out.println("--- Employees Department-Wise ---");
        dao.displayEmployeesDepartmentWise();

        System.out.println("\n--- Search Employee by ID (1) ---");
        Employee found = dao.searchEmployeeById(1);
        if (found != null) {
            System.out.println("Found: " + found.getEmpName() + " (" + found.getRole() + ")");
        }

        System.out.println("\n--- Employee Names with Department Names (JOIN) ---");
        dao.displayEmployeeNamesWithDepartmentUsingJoin();

        System.out.println("\n--- Employee Bonuses (Polymorphism) ---");
        for (Employee emp : dao.getAllEmployeesForBonus()) {
            System.out.printf("Name: %s | Role: %s | Bonus: %.2f%n",
                    emp.getEmpName(), emp.getRole(), emp.calculateBonus());
        }
    }
}