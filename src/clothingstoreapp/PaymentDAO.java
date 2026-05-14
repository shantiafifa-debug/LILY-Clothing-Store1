package clothingstoreapp;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PaymentDAO {

    private Connection getConnection() throws Exception {
        return DBConnection.getConnection();
    }

    public int getNextId() {
        int id = 1;

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT MAX(payment_id) FROM payment")) {

            if (rs.next()) {
                id = rs.getInt(1) + 1;
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return id;
    }

    public void addPayment(Payment p) {
        String query = "INSERT INTO payment (payment_id, payment_method, payment_date, payment_status, amount_paid, order_id) VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setInt(1, p.getPayment_id());
            stmt.setString(2, p.getPayment_method());
            stmt.setTimestamp(3, p.getPayment_date());
            stmt.setString(4, p.getPayment_status());
            stmt.setDouble(5, p.getAmount_paid());
            stmt.setInt(6, p.getOrder_id());

            stmt.executeUpdate();
            System.out.println("Payment added!");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public List<Payment> getAllPayments() {
        List<Payment> list = new ArrayList<>();
        String query = "SELECT * FROM payment";

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                Payment p = new Payment(
                    rs.getInt("payment_id"),
                    rs.getString("payment_method"),
                    rs.getTimestamp("payment_date"),
                    rs.getString("payment_status"),
                    rs.getDouble("amount_paid"),
                    rs.getInt("order_id")
                );
                list.add(p);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }

    public void updatePayment(Payment p) {
        String query = "UPDATE payment SET payment_method = ?, payment_date = ?, payment_status = ?, amount_paid = ?, order_id = ? WHERE payment_id = ?";

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setString(1, p.getPayment_method());
            stmt.setTimestamp(2, p.getPayment_date());
            stmt.setString(3, p.getPayment_status());
            stmt.setDouble(4, p.getAmount_paid());
            stmt.setInt(5, p.getOrder_id());
            stmt.setInt(6, p.getPayment_id());

            stmt.executeUpdate();
            System.out.println("Payment updated!");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void deletePayment(int id) {
        String query = "DELETE FROM payment WHERE payment_id = ?";

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setInt(1, id);
            stmt.executeUpdate();
            System.out.println("Payment deleted!");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}