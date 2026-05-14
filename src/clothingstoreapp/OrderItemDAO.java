package clothingstoreapp;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class OrderItemDAO {

    private Connection getConnection() throws Exception {
        return DBConnection.getConnection();
    }

    public int getNextId() {
        int id = 1;

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT MAX(order_item_id) FROM order_item")) {

            if (rs.next()) {
                id = rs.getInt(1) + 1;
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return id;
    }

    public void addOrderItem(OrderItem oi) {
        String query = "INSERT INTO order_item (order_item_id, quantity, unit_price, order_id, product_variant_id) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setInt(1, oi.getOrder_item_id());
            stmt.setInt(2, oi.getQuantity());
            stmt.setDouble(3, oi.getUnit_price());
            stmt.setInt(4, oi.getOrder_id());
            stmt.setInt(5, oi.getProduct_variant_id());

            stmt.executeUpdate();
            System.out.println("Order item added!");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public List<OrderItem> getAllOrderItems() {
        List<OrderItem> list = new ArrayList<>();
        String query = "SELECT * FROM order_item";

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                OrderItem oi = new OrderItem(
                    rs.getInt("order_item_id"),
                    rs.getInt("quantity"),
                    rs.getDouble("unit_price"),
                    rs.getInt("order_id"),
                    rs.getInt("product_variant_id")
                );
                list.add(oi);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }

    public void updateOrderItem(OrderItem oi) {
        String query = "UPDATE order_item SET quantity = ?, unit_price = ?, order_id = ?, product_variant_id = ? WHERE order_item_id = ?";

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setInt(1, oi.getQuantity());
            stmt.setDouble(2, oi.getUnit_price());
            stmt.setInt(3, oi.getOrder_id());
            stmt.setInt(4, oi.getProduct_variant_id());
            stmt.setInt(5, oi.getOrder_item_id());

            stmt.executeUpdate();
            System.out.println("Order item updated!");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void deleteOrderItem(int id) {
        String query = "DELETE FROM order_item WHERE order_item_id = ?";

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setInt(1, id);
            stmt.executeUpdate();
            System.out.println("Order item deleted!");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}