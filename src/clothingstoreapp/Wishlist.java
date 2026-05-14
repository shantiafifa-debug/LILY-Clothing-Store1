package clothingstoreapp;

import java.sql.Timestamp;

public class Wishlist {

    private int wishlist_id;
    private Timestamp created_at;
    private int customer_id;

    public Wishlist(int wishlist_id, Timestamp created_at, int customer_id) {
        this.wishlist_id = wishlist_id;
        this.created_at = created_at;
        this.customer_id = customer_id;
    }

    public Wishlist() {
    }

    public int getWishlist_id() {
        return wishlist_id;
    }

    public void setWishlist_id(int wishlist_id) {
        this.wishlist_id = wishlist_id;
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