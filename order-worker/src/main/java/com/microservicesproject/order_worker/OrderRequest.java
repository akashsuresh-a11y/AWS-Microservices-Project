package com.microservicesproject.order_worker.dto;

public class OrderRequest {

    private String orderId;
    private String customerName;
    private String email;
    private String product;
    private Integer quantity;

    public OrderRequest() {
    }

    public OrderRequest(String orderId,
                        String customerName,
                        String email,
                        String product,
                        Integer quantity) {

        this.orderId = orderId;
        this.customerName = customerName;
        this.email = email;
        this.product = product;
        this.quantity = quantity;
    }

    public String getOrderId() {
        return orderId;
    }

    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getProduct() {
        return product;
    }

    public void setProduct(String product) {
        this.product = product;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }
}