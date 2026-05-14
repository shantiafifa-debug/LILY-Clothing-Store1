package clothingstoreapp;

import java.util.List;

public class ClothingStoreApp {

    public static void main(String[] args) {

        BrandDAO dao = new BrandDAO();

        Brand b1 = new Brand(2, "Adidas");
        dao.addBrand(b1);

        List<Brand> brands = dao.getAllBrands();

        System.out.println("All Brands:");
        for (Brand b : brands) {
            System.out.println(b.getBrand_id() + " - " + b.getBrand_name());
        }

        Brand updated = new Brand(2, "Adidas Updated");
        dao.updateBrand(updated);
    }
}