package clothingstoreapp;

public class Product {

    private int product_id;
    private String product_name;
    private String description;
    private double base_price;
    private String image_url;
    private int category_id;
    private int brand_id;

    public Product(int product_id, String product_name, String description, double base_price, String image_url, int category_id, int brand_id) {
        this.product_id = product_id;
        this.product_name = product_name;
        this.description = description;
        this.base_price = base_price;
        this.image_url = image_url;
        this.category_id = category_id;
        this.brand_id = brand_id;
    }

    public Product() {
    }

    public int getProduct_id() {
        return product_id;
    }

    public void setProduct_id(int product_id) {
        this.product_id = product_id;
    }

    public String getProduct_name() {
        return product_name;
    }

    public void setProduct_name(String product_name) {
        this.product_name = product_name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public double getBase_price() {
        return base_price;
    }

    public void setBase_price(double base_price) {
        this.base_price = base_price;
    }

    public String getImage_url() {
        return image_url;
    }

    public void setImage_url(String image_url) {
        this.image_url = image_url;
    }

    public int getCategory_id() {
        return category_id;
    }

    public void setCategory_id(int category_id) {
        this.category_id = category_id;
    }

    public int getBrand_id() {
        return brand_id;
    }

    public void setBrand_id(int brand_id) {
        this.brand_id = brand_id;
    }
}