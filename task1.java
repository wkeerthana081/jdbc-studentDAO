import java.sql.DriverManager;
import java.sql.*;


class Student{
    private int studentId;
    private String studentName;
    private int age;
    private String department;
    private String email;

    public Student(int studentId, String studentName, int age, String department, String email){
        this.studentId = studentId;
        this.studentName = studentName;
        this.age = age;
        this.department = department;
        this.email = email;
    }
    public int getStudentId(){
        return studentId;
    }
    public void setStudentId(int studentID){
        this.studentId = studentId;
    }
    public String getStudentName(){
        return studentName;
    }
    public void setStudentName(String studentName){
        this.studentName = studentName;
    }
    public int getAge(){
        return age;
    }
    public void setage(int age){
        this.age = age;
    }
    public String getdepartment(){
        return department;
    }
    public void setdepartment(String department){
        this.department = department;
    }
    public String getemail(){
        return email;
    }
    public void setemail(String email){
        this.email = email;
    }

}
class DBConnection {
    public static Connection getConnection() throws SQLException {
        String url = "jdbc:mysql://localhost:3306/StdManage";
        String username = "root";
        String password = "keerthu@8889";
        return DriverManager.getConnection(url, username, password);
    }
}
class StudentDAO{
    public void insertStudent(Student student) {
        String query = "INSERT INTO students (studentId, studentName, age, department, email) VALUES (?, ?, ?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(query)) {

            ps.setInt(1, student.getStudentId());
            ps.setString(2, student.getStudentName());
            ps.setInt(3, student.getAge());
            ps.setString(4, student.getdepartment());
            ps.setString(5, student.getemail());

            ps.executeUpdate();
            System.out.println("Inserted!");
        } 
        catch (SQLException e) {
            e.printStackTrace();
        }
    }
    public void displayAllStudents() {
        String sql = "SELECT studentId, studentName, age, department, email FROM students";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            System.out.println("\n--- Students List ---");
            while (rs.next()) {
                int studentId = rs.getInt("studentId");
                String studentName = rs.getString("studentName");
                int age = rs.getInt("age");
                String department = rs.getString("department");
                String email = rs.getString("email");

                System.out.println(
                    "ID: " + studentId +
                    ", Name: " + studentName +
                    ", Age: " + age +
                    ", Dept: " + department +
                    ", Email: " + email
                );
            }
        } catch (SQLException e) {
            System.out.println("Error retrieving students:");
            e.printStackTrace();
        }
    }
}

public class task1{
    public static void main(String[] args){
        StudentDAO st = new StudentDAO();

        Student s1 = new Student(1, "keerthu", 20, "CSE", "keer@gmail.com");
        Student s2 = new Student(2, "Bhavesh", 21, "Ece", "Bhavi@gmail.com");
        st.insertStudent(s1);
        st.insertStudent(s2);

        st.displayAllStudents();
    }
}