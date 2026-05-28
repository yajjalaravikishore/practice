package com.pharmacy.dto;

import java.util.List;

public class CartSummaryDTO {

    private Long patientId;
    private int totalItems;
    private List<CartResponseDTO> items;

    // Cart Breakdown (right panel in UI)
    private double cartTotal;        // sum of all lineTotals
    private double discountOnMrp;    // sum of all lineSavings
    private double subsidisedDelivery;
    private double handlingFee;
    private double platformFee;
    private double toPay;
    private double totalSaved;
private int quantity;

    public int getQuantity() {
	return quantity;
}
public void setQuantity(int quantity) {
	this.quantity = quantity;
}
	public Long getPatientId() { return patientId; }
    public void setPatientId(Long patientId) { this.patientId = patientId; }

    public int getTotalItems() { return totalItems; }
    public void setTotalItems(int totalItems) { this.totalItems = totalItems; }

    public List<CartResponseDTO> getItems() { return items; }
    public void setItems(List<CartResponseDTO> items) { this.items = items; }

    public double getCartTotal() { return cartTotal; }
    public void setCartTotal(double cartTotal) { this.cartTotal = cartTotal; }

    public double getDiscountOnMrp() { return discountOnMrp; }
    public void setDiscountOnMrp(double discountOnMrp) { this.discountOnMrp = discountOnMrp; }

    public double getSubsidisedDelivery() { return subsidisedDelivery; }
    public void setSubsidisedDelivery(double subsidisedDelivery) { this.subsidisedDelivery = subsidisedDelivery; }

    public double getHandlingFee() { return handlingFee; }
    public void setHandlingFee(double handlingFee) { this.handlingFee = handlingFee; }

    public double getPlatformFee() { return platformFee; }
    public void setPlatformFee(double platformFee) { this.platformFee = platformFee; }

    public double getToPay() { return toPay; }
    public void setToPay(double toPay) { this.toPay = toPay; }

    public double getTotalSaved() { return totalSaved; }
    public void setTotalSaved(double totalSaved) { this.totalSaved = totalSaved; }
}