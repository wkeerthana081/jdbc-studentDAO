import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

class Product {
    private int productId;
    private String productName;
    private String category;
    private double price;
    private int stockQuantity;

    public Product() {
    }

    public Product(int productId, String productName, String category, double price, int stockQuantity) {
        this.productId = productId;
        this.productName = productName;
        this.category = category;
        this.price = price;
        this.stockQuantity = stockQuantity;
    }

    public int getProductId() {
        return productId;
    }

    public void setProductId(int productId) {
        this.productId = productId;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public int getStockQuantity() {
        return stockQuantity;
    }

    public void setStockQuantity(int stockQuantity) {
        this.stockQuantity = stockQuantity;
    }

    @Override
    public String toString() {
        return "ID: " + productId +
               " | Name: " + productName +
               " | Category: " + category +
               " | Price: " + price +
               " | Stock: " + stockQuantity;
    }
}

interface ProductOperations {
    void addProduct(Product product);
    List<Product> viewProducts();
    Product searchProduct(int productId);
    void updateProduct(Product product);
    void deleteProduct(int productId);
    List<Product> displayLowStockProducts(int threshold);
}

class ProductDBConnection {
    private static final String URL = "jdbc:mysql://localhost:3306/task4";
    private static final String USER = "root";
    private static final String PASSWORD = "keerthu@8889";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}

class ProductDAO implements ProductOperations {

    @Override
    public void addProduct(Product product) {
        String sql = "INSERT INTO products (productId, productName, category, price, stockQuantity) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = ProductDBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, product.getProductId());
            ps.setString(2, product.getProductName());
            ps.setString(3, product.getCategory());
            ps.setDouble(4, product.getPrice());
            ps.setInt(5, product.getStockQuantity());
            ps.executeUpdate();
            System.out.println("Added product ID: " + product.getProductId());
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public List<Product> viewProducts() {
        List<Product> list = new ArrayList<>();
        String sql = "SELECT productId, productName, category, price, stockQuantity FROM products";
        try (Connection conn = ProductDBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    @Override
    public Product searchProduct(int productId) {
        String sql = "SELECT productId, productName, category, price, stockQuantity FROM products WHERE productId = ?";
        try (Connection conn = ProductDBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, productId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public void updateProduct(Product product) {
        String sql = "UPDATE products SET productName = ?, category = ?, price = ?, stockQuantity = ? WHERE productId = ?";
        try (Connection conn = ProductDBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, product.getProductName());
            ps.setString(2, product.getCategory());
            ps.setDouble(3, product.getPrice());
            ps.setInt(4, product.getStockQuantity());
            ps.setInt(5, product.getProductId());
            int rows = ps.executeUpdate();
            if (rows > 0) {
                System.out.println("Updated product ID: " + product.getProductId());
            } else {
                System.out.println("Product not found: " + product.getProductId());
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void deleteProduct(int productId) {
        String sql = "DELETE FROM products WHERE productId = ?";
        try (Connection conn = ProductDBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, productId);
            int rows = ps.executeUpdate();
            if (rows > 0) {
                System.out.println("Deleted product ID: " + productId);
            } else {
                System.out.println("Product not found: " + productId);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public List<Product> displayLowStockProducts(int threshold) {
        List<Product> lowStock = new ArrayList<>();
        String sql = "SELECT productId, productName, category, price, stockQuantity FROM products WHERE stockQuantity <= ?";
        try (Connection conn = ProductDBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, threshold);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lowStock.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lowStock;
    }

    private Product mapRow(ResultSet rs) throws SQLException {
        return new Product(
            rs.getInt("productId"),
            rs.getString("productName"),
            rs.getString("category"),
            rs.getDouble("price"),
            rs.getInt("stockQuantity")
        );
    }
}

public class task5 {
    public static void main(String[] args) {
        ProductOperations dao = new ProductDAO();

        dao.addProduct(new Product(1, "Laptop", "Electronics", 55000.0, 12));
        dao.addProduct(new Product(2, "Mouse", "Accessories", 600.0, 3));
        dao.addProduct(new Product(3, "Keyboard", "Accessories", 1200.0, 20));

        System.out.println("\n--- All Products ---");
        for (Product p : dao.viewProducts()) {
            System.out.println(p);
        }

        System.out.println("\n--- Search Product ID 2 ---");
        Product found = dao.searchProduct(2);
        System.out.println(found != null ? found : "Not found");

        System.out.println("\n--- Update Product ID 2 ---");
        dao.updateProduct(new Product(2, "Wireless Mouse", "Accessories", 750.0, 4));

        System.out.println("\n--- Low Stock (<= 5) ---");
        for (Product p : dao.displayLowStockProducts(5)) {
            System.out.println(p);
        }

        System.out.println("\n--- Delete Product ID 3 ---");
        dao.deleteProduct(3);

        System.out.println("\n--- Final Products ---");
        for (Product p : dao.viewProducts()) {
            System.out.println(p);
        }
    }
}