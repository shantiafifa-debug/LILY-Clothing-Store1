package clothingstoreapp;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CustomerDAO {

    private Connection getConnection() throws Exception {
        return DBConnection.getConnection();
    }

    public int getNextId() {
        int id = 1;

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT MAX(customer_id) FROM customer")) {

            if (rs.next()) {
                id = rs.getInt(1) + 1;
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return id;
    }

    public void addCustomer(Customer c) {
        String query = "INSERT INTO customer (customer_id, first_name, last_name, email, phone_number, password, address) VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setInt(1, c.getCustomer_id());
            stmt.setString(2, c.getFirst_name());
            stmt.setString(3, c.getLast_name());
            stmt.setString(4, c.getEmail());
            stmt.setString(5, c.getPhone_number());
            stmt.setString(6, c.getPassword());
            stmt.setString(7, c.getAddress());

            stmt.executeUpdate();
            System.out.println("Customer added!");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public List<Customer> getAllCustomers() {
        List<Customer> list = new ArrayList<>();
        String query = "SELECT * FROM customer";

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                Customer c = new Customer(
                    rs.getInt("customer_id"),
                    rs.getString("first_name"),
                    rs.getString("last_name"),
                    rs.getString("email"),
                    rs.getString("phone_number"),
                    rs.getString("password"),
                    rs.getString("address")
                );
                list.add(c);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }

    public void updateCustomer(Customer c) {
        String query = "UPDATE customer SET first_name = ?, last_name = ?, email = ?, phone_number = ?, password = ?, address = ? WHERE customer_id = ?";

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setString(1, c.getFirst_name());
            stmt.setString(2, c.getLast_name());
            stmt.setString(3, c.getEmail());
            stmt.setString(4, c.getPhone_number());
            stmt.setString(5, c.getPassword());
            stmt.setString(6, c.getAddress());
            stmt.setInt(7, c.getCustomer_id());

            stmt.executeUpdate();
            System.out.println("Customer updated!");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void deleteCustomer(int id) {
        String query = "DELETE FROM customer WHERE customer_id = ?";

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setInt(1, id);
            stmt.executeUpdate();
            System.out.println("Customer deleted!");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}