package clothingstoreapp;

public class CartItem {

    private int cart_item_id;
    private int quantity;
    private int cart_id;
    private int product_variant_id;

    public CartItem(int cart_item_id, int quantity, int cart_id, int product_variant_id) {
        this.cart_item_id = cart_item_id;
        this.quantity = quantity;
        this.cart_id = cart_id;
        this.product_variant_id = product_variant_id;
    }

    public CartItem() {
    }

    public int getCart_item_id() {
        return cart_item_id;
    }

    public void setCart_item_id(int cart_item_id) {
        this.cart_item_id = cart_item_id;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public int getCart_id() {
        return cart_id;
    }

    public void setCart_id(int cart_id) {
        this.cart_id = cart_id;
    }

    public int getProduct_variant_id() {
        return product_variant_id;
    }

    public void setProduct_variant_id(int product_variant_id) {
        this.product_variant_id = product_variant_id;
    }
}