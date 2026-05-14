package clothingstoreapp;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SizeDAO {

    private Connection getConnection() throws Exception {
        return DBConnection.getConnection();
    }

    public int getNextId() {
        int id = 1;

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT MAX(size_id) FROM size")) {

            if (rs.next()) {
                id = rs.getInt(1) + 1;
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return id;
    }

    public void addSize(Size s) {
        String query = "INSERT INTO size (size_id, size_name) VALUES (?, ?)";

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setInt(1, s.getSize_id());
            stmt.setString(2, s.getSize_name());
            stmt.executeUpdate();

            System.out.println("Size added!");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public List<Size> getAllSizes() {
        List<Size> list = new ArrayList<>();
        String query = "SELECT * FROM size";

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                Size s = new Size(
                    rs.getInt("size_id"),
                    rs.getString("size_name")
                );
                list.add(s);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }

    public void updateSize(Size s) {
        String query = "UPDATE size SET size_name = ? WHERE size_id = ?";

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setString(1, s.getSize_name());
            stmt.setInt(2, s.getSize_id());
            stmt.executeUpdate();

            System.out.println("Size updated!");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void deleteSize(int id) {
        String query = "DELETE FROM size WHERE size_id = ?";

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setInt(1, id);
            stmt.executeUpdate();

            System.out.println("Size deleted!");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}