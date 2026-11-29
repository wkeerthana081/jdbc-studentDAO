import java.sql.*;
import java.util.ArrayList;
import java.util.List;

abstract class LibraryMember {
    private int memberId;
    private String memberName;
    private String memberType;

    public LibraryMember() {
    }

    public LibraryMember(int memberId, String memberName, String memberType) {
        this.memberId = memberId;
        this.memberName = memberName;
        this.memberType = memberType;
    }

    public int getMemberId() {
        return memberId;
    }

    public void setMemberId(int memberId) {
        this.memberId = memberId;
    }

    public String getMemberName() {
        return memberName;
    }

    public void setMemberName(String memberName) {
        this.memberName = memberName;
    }

    public String getMemberType() {
        return memberType;
    }

    public void setMemberType(String memberType) {
        this.memberType = memberType;
    }

    public abstract int calculateBorrowLimit();
}

class StudentMember extends LibraryMember {
    public StudentMember() {
        setMemberType("Student");
    }

    public StudentMember(int memberId, String memberName) {
        super(memberId, memberName, "Student");
    }

    @Override
    public int calculateBorrowLimit() {
        return 3;
    }
}

class FacultyMember extends LibraryMember {
    public FacultyMember() {
        setMemberType("Faculty");
    }

    public FacultyMember(int memberId, String memberName) {
        super(memberId, memberName, "Faculty");
    }

    @Override
    public int calculateBorrowLimit() {
        return 10;
    }
}

class Book {
    private int bookId;
    private String bookName;
    private String author;
    private int availableCopies;

    public Book() {
    }

    public Book(int bookId, String bookName, String author, int availableCopies) {
        this.bookId = bookId;
        this.bookName = bookName;
        this.author = author;
        this.availableCopies = availableCopies;
    }

    public int getBookId() {
        return bookId;
    }

    public void setBookId(int bookId) {
        this.bookId = bookId;
    }

    public String getBookName() {
        return bookName;
    }

    public void setBookName(String bookName) {
        this.bookName = bookName;
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public int getAvailableCopies() {
        return availableCopies;
    }

    public void setAvailableCopies(int availableCopies) {
        this.availableCopies = availableCopies;
    }

    @Override
    public String toString() {
        return "Book ID: " + bookId +
               " | Title: " + bookName +
               " | Author: " + author +
               " | Available Copies: " + availableCopies;
    }
}

class LibraryDBConnection {
    private static final String URL = "jdbc:mysql://localhost:3306/task5";
    private static final String USER = "root";
    private static final String PASSWORD = "keerthu@8889";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}

class LibraryDAO {

    // 6. Insert and display book information
    public void insertBook(Book book) {
        String sql = "INSERT INTO books (bookId, bookName, author, availableCopies) VALUES (?, ?, ?, ?)";
        try (Connection conn = LibraryDBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, book.getBookId());
            ps.setString(2, book.getBookName());
            ps.setString(3, book.getAuthor());
            ps.setInt(4, book.getAvailableCopies());
            ps.executeUpdate();
            System.out.println("Inserted book -> " + book);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // 7. Register library members
    public void registerMember(LibraryMember member) {
        String sql = "INSERT INTO members (memberId, memberName, memberType) VALUES (?, ?, ?)";
        try (Connection conn = LibraryDBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, member.getMemberId());
            ps.setString(2, member.getMemberName());
            ps.setString(3, member.getMemberType());
            ps.executeUpdate();
            System.out.println(
                "Registered " + member.getMemberType() +
                " ID: " + member.getMemberId() +
                " | Name: " + member.getMemberName() +
                " | Borrow Limit: " + member.calculateBorrowLimit()
            );
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // 8. Search books using book ID
    public Book searchBookById(int bookId) {
        String sql = "SELECT bookId, bookName, author, availableCopies FROM books WHERE bookId = ?";
        try (Connection conn = LibraryDBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, bookId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Book(
                        rs.getInt("bookId"),
                        rs.getString("bookName"),
                        rs.getString("author"),
                        rs.getInt("availableCopies")
                    );
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    // 9. Update available copies when a book is issued or returned
    // Pass negative delta to issue (e.g. -1), positive delta to return (e.g. +1)
    public void updateAvailableCopies(int bookId, int delta) {
        String selectSql = "SELECT availableCopies FROM books WHERE bookId = ?";
        String updateSql = "UPDATE books SET availableCopies = ? WHERE bookId = ?";

        try (Connection conn = LibraryDBConnection.getConnection();
             PreparedStatement selectPs = conn.prepareStatement(selectSql)) {
            selectPs.setInt(1, bookId);
            try (ResultSet rs = selectPs.executeQuery()) {
                if (!rs.next()) {
                    System.out.println("Book not found with ID: " + bookId);
                    return;
                }
                int currentCopies = rs.getInt("availableCopies");
                int newCopies = currentCopies + delta;
                if (newCopies < 0) {
                    System.out.println("Not enough available copies for book ID: " + bookId);
                    return;
                }
                try (PreparedStatement updatePs = conn.prepareStatement(updateSql)) {
                    updatePs.setInt(1, newCopies);
                    updatePs.setInt(2, bookId);
                    updatePs.executeUpdate();
                    System.out.println("Updated available copies for book ID " + bookId + " to: " + newCopies);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void issueBook(int bookId) {
        updateAvailableCopies(bookId, -1);
    }

    public void returnBook(int bookId) {
        updateAvailableCopies(bookId, 1);
    }

    // 10. Display all available books
    public List<Book> displayAllAvailableBooks() {
        List<Book> books = new ArrayList<>();
        String sql = "SELECT bookId, bookName, author, availableCopies FROM books WHERE availableCopies > 0";
        try (Connection conn = LibraryDBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                books.add(new Book(
                    rs.getInt("bookId"),
                    rs.getString("bookName"),
                    rs.getString("author"),
                    rs.getInt("availableCopies")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return books;
    }
}

public class task5 {
    public static void main(String[] args) {
        LibraryDAO dao = new LibraryDAO();

        dao.insertBook(new Book(1, "Clean Code", "Robert C. Martin", 4));
        dao.insertBook(new Book(2, "Effective Java", "Joshua Bloch", 2));

        dao.registerMember(new StudentMember(101, "Keerthu"));
        dao.registerMember(new FacultyMember(201, "Dr. Rao"));

        System.out.println("\n--- Search Book ID 1 ---");
        Book found = dao.searchBookById(1);
        System.out.println(found != null ? found : "Book not found");

        System.out.println("\n--- Issue & Return Book ---");
        dao.issueBook(1);
        dao.returnBook(2);

        System.out.println("\n--- Available Books ---");
        for (Book b : dao.displayAllAvailableBooks()) {
            System.out.println(b);
        }
    }
}