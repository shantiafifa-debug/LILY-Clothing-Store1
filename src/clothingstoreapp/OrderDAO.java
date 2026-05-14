package clothingstoreapp;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class OrderDAO {

    private Connection getConnection() throws Exception {
        return DBConnection.getConnection();
    }

    public int getNextId() {
        int id = 1;

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT MAX(order_id) FROM orders")) {

            if (rs.next()) {
                id = rs.getInt(1) + 1;
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return id;
    }

    // ADD
    public void addOrder(Order o) {
        String query = "INSERT INTO orders (order_id, order_date, total_amount, order_status, shipping_address, customer_id) VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setInt(1, o.getOrder_id());
            stmt.setTimestamp(2, o.getOrder_date());
            stmt.setDouble(3, o.getTotal_amount());
            stmt.setString(4, o.getOrder_status());
            stmt.setString(5, o.getShipping_address());
            stmt.setInt(6, o.getCustomer_id());

            stmt.executeUpdate();
            System.out.println("Order added!");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // GET ALL
    public List<Order> getAllOrders() {
        List<Order> list = new ArrayList<>();
        String query = "SELECT * FROM orders";

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                Order o = new Order(
                    rs.getInt("order_id"),
                    rs.getTimestamp("order_date"),
                    rs.getDouble("total_amount"),
                    rs.getString("order_status"),
                    rs.getString("shipping_address"),
                    rs.getInt("customer_id")
                );
                list.add(o);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }

    // UPDATE STATUS
    public void updateOrderStatus(int id, String status) {
        String query = "UPDATE orders SET order_status = ? WHERE order_id = ?";

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setString(1, status);
            stmt.setInt(2, id);

            stmt.executeUpdate();
            System.out.println("Order updated!");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // DELETE
    public void deleteOrder(int id) {
        String query = "DELETE FROM orders WHERE order_id = ?";

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setInt(1, id);
            stmt.executeUpdate();
            System.out.println("Order deleted!");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}