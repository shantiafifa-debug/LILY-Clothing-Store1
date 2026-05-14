package clothingstoreapp;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class WishlistDAO {

    private Connection getConnection() throws Exception {
        return DBConnection.getConnection();
    }

    public int getNextId() {
        int id = 1;

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT MAX(wishlist_id) FROM wishlist")) {

            if (rs.next()) {
                id = rs.getInt(1) + 1;
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return id;
    }

    public void addWishlist(Wishlist w) {
        String query = "INSERT INTO wishlist (wishlist_id, created_at, customer_id) VALUES (?, ?, ?)";

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setInt(1, w.getWishlist_id());
            stmt.setTimestamp(2, w.getCreated_at());
            stmt.setInt(3, w.getCustomer_id());

            stmt.executeUpdate();
            System.out.println("Wishlist added!");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public List<Wishlist> getAllWishlists() {
        List<Wishlist> list = new ArrayList<>();
        String query = "SELECT * FROM wishlist";

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                Wishlist w = new Wishlist(
                    rs.getInt("wishlist_id"),
                    rs.getTimestamp("created_at"),
                    rs.getInt("customer_id")
                );
                list.add(w);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }

    public void deleteWishlist(int id) {
        String query = "DELETE FROM wishlist WHERE wishlist_id = ?";

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setInt(1, id);
            stmt.executeUpdate();
            System.out.println("Wishlist deleted!");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}