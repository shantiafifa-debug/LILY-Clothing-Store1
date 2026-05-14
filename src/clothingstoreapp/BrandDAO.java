package clothingstoreapp;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BrandDAO {

   private Connection getConnection() throws Exception {
    return DBConnection.getConnection();
}
public int getNextId() {
    int id = 1;

    try (Connection conn = getConnection();
         Statement stmt = conn.createStatement();
         ResultSet rs = stmt.executeQuery("SELECT MAX(brand_id) FROM brand")) {

        if (rs.next()) {
            id = rs.getInt(1) + 1;
        }

    } catch (Exception e) {
        e.printStackTrace();
    }

    return id;
}
    // ADD
    public void addBrand(Brand brand) {
        String query = "INSERT INTO brand (brand_id, brand_name) VALUES (?, ?)";

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setInt(1, brand.getBrand_id());
            stmt.setString(2, brand.getBrand_name());

            stmt.executeUpdate();
            System.out.println("Brand added!");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // GET ALL
    public List<Brand> getAllBrands() {
        List<Brand> list = new ArrayList<>();
        String query = "SELECT * FROM brand";

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                Brand b = new Brand(
                        rs.getInt("brand_id"),
                        rs.getString("brand_name")
                );
                list.add(b);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }

    // UPDATE
    public void updateBrand(Brand brand) {
        String query = "UPDATE brand SET brand_name = ? WHERE brand_id = ?";

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setString(1, brand.getBrand_name());
            stmt.setInt(2, brand.getBrand_id());

            stmt.executeUpdate();
            System.out.println("Brand updated!");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // DELETE
    public void deleteBrand(int id) {
        String query = "DELETE FROM brand WHERE brand_id = ?";

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setInt(1, id);
            stmt.executeUpdate();

            System.out.println("Brand deleted!");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}