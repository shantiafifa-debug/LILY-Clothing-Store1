package clothingstoreapp;

public class OrderItem {

    private int order_item_id;
    private int quantity;
    private double unit_price;
    private int order_id;
    private int product_variant_id;

    public OrderItem(int order_item_id, int quantity, double unit_price, int order_id, int product_variant_id) {
        this.order_item_id = order_item_id;
        this.quantity = quantity;
        this.unit_price = unit_price;
        this.order_id = order_id;
        this.product_variant_id = product_variant_id;
    }

    public OrderItem() {
    }

    public int getOrder_item_id() {
        return order_item_id;
    }

    public void setOrder_item_id(int order_item_id) {
        this.order_item_id = order_item_id;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public double getUnit_price() {
        return unit_price;
    }

    public void setUnit_price(double unit_price) {
        this.unit_price = unit_price;
    }

    public int getOrder_id() {
        return order_id;
    }

    public void setOrder_id(int order_id) {
        this.order_id = order_id;
    }

    public int getProduct_variant_id() {
        return product_variant_id;
    }

    public void setProduct_variant_id(int product_variant_id) {
        this.product_variant_id = product_variant_id;
    }
}