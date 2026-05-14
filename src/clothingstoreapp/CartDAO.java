package clothingstoreapp;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CartDAO {

    private Connection getConnection() throws Exception {
        return DBConnection.getConnection();
    }

    public int getNextId() {
        int id = 1;

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT MAX(cart_id) FROM cart")) {

            if (rs.next()) {
                id = rs.getInt(1) + 1;
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return id;
    }

    public void addCart(Cart c) {
        String query = "INSERT INTO cart (cart_id, created_at, customer_id) VALUES (?, ?, ?)";

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setInt(1, c.getCart_id());
            stmt.setTimestamp(2, c.getCreated_at());
            stmt.setInt(3, c.getCustomer_id());

            stmt.executeUpdate();
            System.out.println("Cart added!");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public List<Cart> getAllCarts() {
        List<Cart> list = new ArrayList<>();
        String query = "SELECT * FROM cart";

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                Cart c = new Cart(
                    rs.getInt("cart_id"),
                    rs.getTimestamp("created_at"),
                    rs.getInt("customer_id")
                );
                list.add(c);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }

    public void deleteCart(int id) {
        String query = "DELETE FROM cart WHERE cart_id = ?";

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setInt(1, id);
            stmt.executeUpdate();
            System.out.println("Cart deleted!");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}