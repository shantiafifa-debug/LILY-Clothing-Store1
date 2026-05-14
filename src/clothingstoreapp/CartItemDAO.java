package clothingstoreapp;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CartItemDAO {

    private Connection getConnection() throws Exception {
        return DBConnection.getConnection();
    }

    public int getNextId() {
        int id = 1;

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT MAX(cart_item_id) FROM cart_item")) {

            if (rs.next()) {
                id = rs.getInt(1) + 1;
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return id;
    }

    public void addCartItem(CartItem ci) {
        String query = "INSERT INTO cart_item (cart_item_id, quantity, cart_id, product_variant_id) VALUES (?, ?, ?, ?)";

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setInt(1, ci.getCart_item_id());
            stmt.setInt(2, ci.getQuantity());
            stmt.setInt(3, ci.getCart_id());
            stmt.setInt(4, ci.getProduct_variant_id());

            stmt.executeUpdate();
            System.out.println("Cart item added!");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public List<CartItem> getAllCartItems() {
        List<CartItem> list = new ArrayList<>();
        String query = "SELECT * FROM cart_item";

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                CartItem ci = new CartItem(
                    rs.getInt("cart_item_id"),
                    rs.getInt("quantity"),
                    rs.getInt("cart_id"),
                    rs.getInt("product_variant_id")
                );
                list.add(ci);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }

    public void updateCartItem(CartItem ci) {
        String query = "UPDATE cart_item SET quantity = ?, cart_id = ?, product_variant_id = ? WHERE cart_item_id = ?";

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setInt(1, ci.getQuantity());
            stmt.setInt(2, ci.getCart_id());
            stmt.setInt(3, ci.getProduct_variant_id());
            stmt.setInt(4, ci.getCart_item_id());

            stmt.executeUpdate();
            System.out.println("Cart item updated!");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void deleteCartItem(int id) {
        String query = "DELETE FROM cart_item WHERE cart_item_id = ?";

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setInt(1, id);
            stmt.executeUpdate();
            System.out.println("Cart item deleted!");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}