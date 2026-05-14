package clothingstoreapp;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ColorDAO {

    private Connection getConnection() throws Exception {
        return DBConnection.getConnection();
    }

    public int getNextId() {
        int id = 1;

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT MAX(color_id) FROM color")) {

            if (rs.next()) {
                id = rs.getInt(1) + 1;
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return id;
    }

    public void addColor(Color c) {
        String query = "INSERT INTO color (color_id, color_name) VALUES (?, ?)";

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setInt(1, c.getColor_id());
            stmt.setString(2, c.getColor_name());
            stmt.executeUpdate();

            System.out.println("Color added!");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public List<Color> getAllColors() {
        List<Color> list = new ArrayList<>();
        String query = "SELECT * FROM color";

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                Color c = new Color(
                    rs.getInt("color_id"),
                    rs.getString("color_name")
                );
                list.add(c);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }

    public void updateColor(Color c) {
        String query = "UPDATE color SET color_name = ? WHERE color_id = ?";

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setString(1, c.getColor_name());
            stmt.setInt(2, c.getColor_id());
            stmt.executeUpdate();

            System.out.println("Color updated!");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void deleteColor(int id) {
        String query = "DELETE FROM color WHERE color_id = ?";

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setInt(1, id);
            stmt.executeUpdate();

            System.out.println("Color deleted!");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}