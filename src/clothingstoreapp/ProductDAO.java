package clothingstoreapp;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProductDAO {

    private Connection getConnection() throws Exception {
        return DBConnection.getConnection();
    }

    public int getNextId() {
        int id = 1;

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT MAX(product_id) FROM product")) {

            if (rs.next()) {
                id = rs.getInt(1) + 1;
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return id;
    }

    public void addProduct(Product p) {
        String query = "INSERT INTO product (product_id, product_name, description, base_price, image_url, category_id, brand_id) VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setInt(1, p.getProduct_id());
            stmt.setString(2, p.getProduct_name());
            stmt.setString(3, p.getDescription());
            stmt.setDouble(4, p.getBase_price());
            stmt.setString(5, p.getImage_url());
            stmt.setInt(6, p.getCategory_id());
            stmt.setInt(7, p.getBrand_id());

            stmt.executeUpdate();
            System.out.println("Product added!");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public List<Product> getAllProducts() {
        List<Product> list = new ArrayList<>();
        String query = "SELECT * FROM product";

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                Product p = new Product(
                    rs.getInt("product_id"),
                    rs.getString("product_name"),
                    rs.getString("description"),
                    rs.getDouble("base_price"),
                    rs.getString("image_url"),
                    rs.getInt("category_id"),
                    rs.getInt("brand_id")
                );
                list.add(p);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }

    public void updateProduct(Product p) {
        String query = "UPDATE product SET product_name = ?, description = ?, base_price = ?, image_url = ?, category_id = ?, brand_id = ? WHERE product_id = ?";

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setString(1, p.getProduct_name());
            stmt.setString(2, p.getDescription());
            stmt.setDouble(3, p.getBase_price());
            stmt.setString(4, p.getImage_url());
            stmt.setInt(5, p.getCategory_id());
            stmt.setInt(6, p.getBrand_id());
            stmt.setInt(7, p.getProduct_id());

            stmt.executeUpdate();
            System.out.println("Product updated!");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void deleteProduct(int id) {
        String query = "DELETE FROM product WHERE product_id = ?";

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setInt(1, id);
            stmt.executeUpdate();
            System.out.println("Product deleted!");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}