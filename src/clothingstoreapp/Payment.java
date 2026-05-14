package clothingstoreapp;

import java.sql.Timestamp;

public class Payment {

    private int payment_id;
    private String payment_method;
    private Timestamp payment_date;
    private String payment_status;
    private double amount_paid;
    private int order_id;

    public Payment(int payment_id, String payment_method, Timestamp payment_date,
                   String payment_status, double amount_paid, int order_id) {
        this.payment_id = payment_id;
        this.payment_method = payment_method;
        this.payment_date = payment_date;
        this.payment_status = payment_status;
        this.amount_paid = amount_paid;
        this.order_id = order_id;
    }

    public Payment() {
    }

    public int getPayment_id() {
        return payment_id;
    }

    public void setPayment_id(int payment_id) {
        this.payment_id = payment_id;
    }

    public String getPayment_method() {
        return payment_method;
    }

    public void setPayment_method(String payment_method) {
        this.payment_method = payment_method;
    }

    public Timestamp getPayment_date() {
        return payment_date;
    }

    public void setPayment_date(Timestamp payment_date) {
        this.payment_date = payment_date;
    }

    public String getPayment_status() {
        return payment_status;
    }

    public void setPayment_status(String payment_status) {
        this.payment_status = payment_status;
    }

    public double getAmount_paid() {
        return amount_paid;
    }

    public void setAmount_paid(double amount_paid) {
        this.amount_paid = amount_paid;
    }

    public int getOrder_id() {
        return order_id;
    }

    public void setOrder_id(int order_id) {
        this.order_id = order_id;
    }
}