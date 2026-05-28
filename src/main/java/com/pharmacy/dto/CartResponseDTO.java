package com.pharmacy.dto;

import java.time.LocalDateTime;

public class CartResponseDTO {

    private Long cartId;
    private Long patientId;

    // Product info
    private Long productId;
    private String productName;
    private String picture1Url;

    // Pricing
    private double mrp;             // productOldPrice  (MRP 140)
    private double price;           // current price    ($88)
    private double discountPercent; // 38%
    private int quantity;

    // Per-line totals
    private double lineTotal;       // price * quantity
    private double lineSaving;      // (mrp - price) * quantity

    private LocalDateTime addedAt;

    // ── Cart Summary fields (populated in getCart response) ─────────────────
    private double cartTotal;
    private double totalSaving;
    private double deliveryCharges;
    private double handlingFee;
    private double platformFee;
    private double toPay;

    // Getters & Setters
    public Long getCartId() { return cartId; }
    public void setCartId(Long cartId) { this.cartId = cartId; }

    public Long getPatientId() { return patientId; }
    public void setPatientId(Long patientId) { this.patientId = patientId; }

    public Long getProductId() { return productId; }
    public void setProductId(Long productId) { this.productId = productId; }

    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }

    public String getPicture1Url() { return picture1Url; }
    public void setPicture1Url(String picture1Url) { this.picture1Url = picture1Url; }

    public double getMrp() { return mrp; }
    public void setMrp(double mrp) { this.mrp = mrp; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    public double getDiscountPercent() { return discountPercent; }
    public void setDiscountPercent(double discountPercent) { this.discountPercent = discountPercent; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public double getLineTotal() { return lineTotal; }
    public void setLineTotal(double lineTotal) { this.lineTotal = lineTotal; }

    public double getLineSaving() { return lineSaving; }
    public void setLineSaving(double lineSaving) { this.lineSaving = lineSaving; }

    public LocalDateTime getAddedAt() { return addedAt; }
    public void setAddedAt(LocalDateTime addedAt) { this.addedAt = addedAt; }

    public double getCartTotal() { return cartTotal; }
    public void setCartTotal(double cartTotal) { this.cartTotal = cartTotal; }

    public double getTotalSaving() { return totalSaving; }
    public void setTotalSaving(double totalSaving) { this.totalSaving = totalSaving; }

    public double getDeliveryCharges() { return deliveryCharges; }
    public void setDeliveryCharges(double deliveryCharges) { this.deliveryCharges = deliveryCharges; }

    public double getHandlingFee() { return handlingFee; }
    public void setHandlingFee(double handlingFee) { this.handlingFee = handlingFee; }

    public double getPlatformFee() { return platformFee; }
    public void setPlatformFee(double platformFee) { this.platformFee = platformFee; }

    public double getToPay() { return toPay; }
    public void setToPay(double toPay) { this.toPay = toPay; }
}