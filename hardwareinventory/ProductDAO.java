package hardwareinventory;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ProductDAO {

    public boolean addProduct(Product product) {
        String sql = """
        INSERT INTO Products 
        (SKU, ProductName, Category, Manufacturer, 
        Model, Specifications, Price, Quantity) 
        VALUES (?, ?, ?, ?, ?, ?, ?, ?)
         """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, product.getSKU());
            statement.setString(2, product.getProductName());
            statement.setString(3, product.getCategory());
            statement.setString(4, product.getManufacturer());
            statement.setString(5, product.getModel());
            statement.setString(6, product.getSpecifications());
            statement.setDouble(7, product.getPrice());
            statement.setInt(8, product.getQuantity());

            int rowsAffected = statement.executeUpdate();
            return rowsAffected > 0;

        } catch (SQLException e) {
            System.err.println("Error adding product: " + e.getMessage());
            return false;
        }
    }

    public boolean updateProduct(Product product) {
        String sql = """
        UPDATE Products 
        SET SKU = ?, 
        ProductName = ?, 
        Category = ?, 
        Manufacturer = ?, 
        Model = ?, 
        Specifications = ?, 
        Price = ?, 
        Quantity = ? 
        WHERE ProductID = ?
         """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, product.getSKU());
            statement.setString(2, product.getProductName());
            statement.setString(3, product.getCategory());
            statement.setString(4, product.getManufacturer());
            statement.setString(5, product.getModel());
            statement.setString(6, product.getSpecifications());
            statement.setDouble(7, product.getPrice());
            statement.setInt(8, product.getQuantity());
            statement.setInt(9, product.getProductID());

            int rowsAffected = statement.executeUpdate();

            return rowsAffected > 0;

        } catch (SQLException e) {

            System.err.println("Error updating product: " + e.getMessage());

            return false;
        }
    }

    public boolean deleteProduct(int productID) {

        String sql = "DELETE FROM Products WHERE ProductID = ?";

        try (Connection connection = DatabaseConnection.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, productID);

            int rowsAffected = statement.executeUpdate();

            return rowsAffected > 0;

        } catch (SQLException e) {

            System.err.println("Error deleting product: " + e.getMessage());

            return false;
        }
    }

    public boolean skuExists(String sku) throws SQLException {

        String sql = "SELECT COUNT(*) FROM Products WHERE SKU = ?";

        try (Connection connection = DatabaseConnection.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, sku);

            try (ResultSet resultSet = statement.executeQuery()) {

                if (resultSet.next()) {
                    return resultSet.getInt(1) > 0;
                }
            }
        }
        return false;
    }

    public boolean skuExistsForAnotherProduct(String sku, int productID) throws SQLException {

        String sql = "SELECT COUNT(*) FROM Products WHERE SKU = ? AND ProductID <> ?";

        try (Connection connection = DatabaseConnection.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, sku);
            statement.setInt(2, productID);

            try (ResultSet resultSet = statement.executeQuery()) {

                if (resultSet.next()) {
                    return resultSet.getInt(1) > 0;
                }
            }
        }

        return false;
    }

    public List<Product> getAllProducts() {
        List<Product> products = new ArrayList<>();

        String sql = "SELECT * FROM Products";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {

                Product product = new Product(
                        resultSet.getInt("productID"),
                        resultSet.getString("sku"),
                        resultSet.getString("productName"),
                        resultSet.getString("category"),
                        resultSet.getString("manufacturer"),
                        resultSet.getString("model"),
                        resultSet.getString("specifications"),
                        resultSet.getDouble("price"),
                        resultSet.getInt("quantity")
                );
                products.add(product);
            }

        } catch (SQLException e) {

            System.out.println("Error retrieving products from the database.");
            e.printStackTrace();
        }

        return products;
    }

    public DashboardStatistics getDashboardStatistics() throws SQLException {

        String sql = """
            SELECT
                COUNT(*) AS TotalProducts,
                COALESCE(SUM(Quantity), 0) AS TotalUnits,
                COALESCE(SUM(Price * Quantity), 0) AS InventoryValue,
                SUM(CASE WHEN Quantity > 0 AND Quantity < 5 THEN 1 ELSE 0 END) AS LowStock,
                SUM(CASE WHEN Quantity = 0 THEN 1 ELSE 0 END) AS OutOfStock
            FROM Products
            """;

        try (Connection connection = DatabaseConnection.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql);
            ResultSet resultSet = statement.executeQuery()) {

            if (resultSet.next()) {

                return new DashboardStatistics(
                    resultSet.getInt("TotalProducts"),
                    resultSet.getInt("TotalUnits"),
                    resultSet.getDouble("InventoryValue"),
                    resultSet.getInt("LowStock"),
                    resultSet.getInt("OutOfStock")
                );
            }
        }
        return new DashboardStatistics(0, 0, 0.0, 0, 0);
    }
    
    public List<Product> getLowStockProducts() throws SQLException {

        List<Product> products = new ArrayList<>();

        String sql = """
            SELECT *
            FROM Products
            WHERE Quantity < 5
            ORDER BY Quantity ASC
            """;

        try (Connection connection = DatabaseConnection.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql);
            ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {

                Product product = new Product(
                    resultSet.getInt("ProductID"),
                    resultSet.getString("SKU"),
                    resultSet.getString("ProductName"),
                    resultSet.getString("Category"),
                    resultSet.getString("Manufacturer"),
                    resultSet.getString("Model"),
                    resultSet.getString("Specifications"),
                    resultSet.getDouble("Price"),
                    resultSet.getInt("Quantity")
                );

                products.add(product);
            }
        }

        return products;
    }

}