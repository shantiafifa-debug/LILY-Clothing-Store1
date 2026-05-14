package clothingstoreapp;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CategoryDAO {

    private Connection getConnection() throws Exception {
        return DBConnection.getConnection();
    }

    // 🔥 دالة تجيب ID جديد
    public int getNextId() {
        int id = 1;

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT MAX(category_id) FROM category")) {

            if (rs.next()) {
                id = rs.getInt(1) + 1;
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return id;
    }

    // ADD
    public void addCategory(Category c) {
        String query = "INSERT INTO category (category_id, category_name) VALUES (?, ?)";

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setInt(1, c.getCategory_id());
            stmt.setString(2, c.getCategory_name());

            stmt.executeUpdate();
            System.out.println("Category added!");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // GET ALL
    public List<Category> getAllCategories() {
        List<Category> list = new ArrayList<>();
        String query = "SELECT * FROM category";

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                Category c = new Category(
                        rs.getInt("category_id"),
                        rs.getString("category_name")
                );
                list.add(c);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }

    // UPDATE
    public void updateCategory(Category c) {
        String query = "UPDATE category SET category_name = ? WHERE category_id = ?";

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setString(1, c.getCategory_name());
            stmt.setInt(2, c.getCategory_id());

            stmt.executeUpdate();
            System.out.println("Category updated!");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // DELETE
    public void deleteCategory(int id) {
        String query = "DELETE FROM category WHERE category_id = ?";

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setInt(1, id);
            stmt.executeUpdate();

            System.out.println("Category deleted!");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}