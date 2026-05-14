package clothingstoreapp;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class WishlistItemDAO {

    private Connection getConnection() throws Exception {
        return DBConnection.getConnection();
    }

    public int getNextId() {
        int id = 1;

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT MAX(wishlist_item_id) FROM wishlist_item")) {

            if (rs.next()) {
                id = rs.getInt(1) + 1;
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return id;
    }

    public void addWishlistItem(WishlistItem w) {
        String query = "INSERT INTO wishlist_item (wishlist_item_id, added_at, wishlist_id, product_variant_id) VALUES (?, ?, ?, ?)";

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setInt(1, w.getWishlist_item_id());
            stmt.setTimestamp(2, w.getAdded_at());
            stmt.setInt(3, w.getWishlist_id());
            stmt.setInt(4, w.getProduct_variant_id());

            stmt.executeUpdate();
            System.out.println("Wishlist item added!");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public List<WishlistItem> getAllWishlistItems() {
        List<WishlistItem> list = new ArrayList<>();
        String query = "SELECT * FROM wishlist_item";

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                WishlistItem w = new WishlistItem(
                    rs.getInt("wishlist_item_id"),
                    rs.getTimestamp("added_at"),
                    rs.getInt("wishlist_id"),
                    rs.getInt("product_variant_id")
                );
                list.add(w);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }

    public void deleteWishlistItem(int id) {
        String query = "DELETE FROM wishlist_item WHERE wishlist_item_id = ?";

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setInt(1, id);
            stmt.executeUpdate();
            System.out.println("Wishlist item deleted!");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}