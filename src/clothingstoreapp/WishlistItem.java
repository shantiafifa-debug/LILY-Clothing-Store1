package clothingstoreapp;

import java.sql.Timestamp;

public class WishlistItem {

    private int wishlist_item_id;
    private Timestamp added_at;
    private int wishlist_id;
    private int product_variant_id;

    public WishlistItem(int wishlist_item_id, Timestamp added_at, int wishlist_id, int product_variant_id) {
        this.wishlist_item_id = wishlist_item_id;
        this.added_at = added_at;
        this.wishlist_id = wishlist_id;
        this.product_variant_id = product_variant_id;
    }

    public WishlistItem() {
    }

    public int getWishlist_item_id() {
        return wishlist_item_id;
    }

    public void setWishlist_item_id(int wishlist_item_id) {
        this.wishlist_item_id = wishlist_item_id;
    }

    public Timestamp getAdded_at() {
        return added_at;
    }

    public void setAdded_at(Timestamp added_at) {
        this.added_at = added_at;
    }

    public int getWishlist_id() {
        return wishlist_id;
    }

    public void setWishlist_id(int wishlist_id) {
        this.wishlist_id = wishlist_id;
    }

    public int getProduct_variant_id() {
        return product_variant_id;
    }

    public void setProduct_variant_id(int product_variant_id) {
        this.product_variant_id = product_variant_id;
    }
}