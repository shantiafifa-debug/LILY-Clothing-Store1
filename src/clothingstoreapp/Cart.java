package clothingstoreapp;

import java.sql.Timestamp;

public class Cart {

    private int cart_id;
    private Timestamp created_at;
    private int customer_id;

    public Cart(int cart_id, Timestamp created_at, int customer_id) {
        this.cart_id = cart_id;
        this.created_at = created_at;
        this.customer_id = customer_id;
    }

    public Cart() {
    }

    public int getCart_id() {
        return cart_id;
    }

    public void setCart_id(int cart_id) {
        this.cart_id = cart_id;
    }

    public Timestamp getCreated_at() {
        return created_at;
    }

    public void setCreated_at(Timestamp created_at) {
        this.created_at = created_at;
    }

    public int getCustomer_id() {
        return customer_id;
    }

    public void setCustomer_id(int customer_id) {
        this.customer_id = customer_id;
    }
}
