package com.pharmacy.dto;

public class CartItemDTO {

    private Long productId;   // required
    private Long patientId;   // required
    private int quantity;     // required (min 1)

    public Long getProductId() { return productId; }
    public void setProductId(Long productId) { this.productId = productId; }

    public Long getPatientId() { return patientId; }
    public void setPatientId(Long patientId) { this.patientId = patientId; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
}