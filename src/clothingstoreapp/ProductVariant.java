package clothingstoreapp;

public class ProductVariant {

    private int variant_id;
    private int stock_quantity;
    private double variant_price;
    private int size_id;
    private int color_id;
    private int product_id;

    public ProductVariant(int variant_id, int stock_quantity, double variant_price, int size_id, int color_id, int product_id) {
        this.variant_id = variant_id;
        this.stock_quantity = stock_quantity;
        this.variant_price = variant_price;
        this.size_id = size_id;
        this.color_id = color_id;
        this.product_id = product_id;
    }

    public ProductVariant() {
    }

    public int getVariant_id() {
        return variant_id;
    }

    public void setVariant_id(int variant_id) {
        this.variant_id = variant_id;
    }

    public int getStock_quantity() {
        return stock_quantity;
    }

    public void setStock_quantity(int stock_quantity) {
        this.stock_quantity = stock_quantity;
    }

    public double getVariant_price() {
        return variant_price;
    }

    public void setVariant_price(double variant_price) {
        this.variant_price = variant_price;
    }

    public int getSize_id() {
        return size_id;
    }

    public void setSize_id(int size_id) {
        this.size_id = size_id;
    }

    public int getColor_id() {
        return color_id;
    }

    public void setColor_id(int color_id) {
        this.color_id = color_id;
    }

    public int getProduct_id() {
        return product_id;
    }

    public void setProduct_id(int product_id) {
        this.product_id = product_id;
    }
}
