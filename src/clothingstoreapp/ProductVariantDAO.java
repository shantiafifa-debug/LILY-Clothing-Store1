package clothingstoreapp;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProductVariantDAO {

    private Connection getConnection() throws Exception {
        return DBConnection.getConnection();
    }

    public int getNextId() {
        int id = 1;

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT MAX(variant_id) FROM product_variant")) {

            if (rs.next()) {
                id = rs.getInt(1) + 1;
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return id;
    }

    public void addProductVariant(ProductVariant pv) {
        String query = "INSERT INTO product_variant (variant_id, stock_quantity, variant_price, size_id, color_id, product_id) VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setInt(1, pv.getVariant_id());
            stmt.setInt(2, pv.getStock_quantity());
            stmt.setDouble(3, pv.getVariant_price());
            stmt.setInt(4, pv.getSize_id());
            stmt.setInt(5, pv.getColor_id());
            stmt.setInt(6, pv.getProduct_id());

            stmt.executeUpdate();
            System.out.println("Product variant added!");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public List<ProductVariant> getAllProductVariants() {
        List<ProductVariant> list = new ArrayList<>();
        String query = "SELECT * FROM product_variant";

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                ProductVariant pv = new ProductVariant(
                    rs.getInt("variant_id"),
                    rs.getInt("stock_quantity"),
                    rs.getDouble("variant_price"),
                    rs.getInt("size_id"),
                    rs.getInt("color_id"),
                    rs.getInt("product_id")
                );
                list.add(pv);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }

    public void updateProductVariant(ProductVariant pv) {
        String query = "UPDATE product_variant SET stock_quantity = ?, variant_price = ?, size_id = ?, color_id = ?, product_id = ? WHERE variant_id = ?";

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setInt(1, pv.getStock_quantity());
            stmt.setDouble(2, pv.getVariant_price());
            stmt.setInt(3, pv.getSize_id());
            stmt.setInt(4, pv.getColor_id());
            stmt.setInt(5, pv.getProduct_id());
            stmt.setInt(6, pv.getVariant_id());

            stmt.executeUpdate();
            System.out.println("Product variant updated!");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void deleteProductVariant(int id) {
        String query = "DELETE FROM product_variant WHERE variant_id = ?";

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setInt(1, id);
            stmt.executeUpdate();
            System.out.println("Product variant deleted!");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}