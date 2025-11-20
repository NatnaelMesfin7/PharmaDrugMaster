package com.example.Pharma.Drug.Master.Dto;

public class CartItemDto {
    private Long drugId;
    private String name;
    private double pricePerUnit;
    private int quantity;
    private double subtotal; // calculated

    public CartItemDto() {}

    public CartItemDto(Long drugId, String name, double pricePerUnit, int quantity) {
        this.drugId = drugId;
        this.name = name;
        this.pricePerUnit = pricePerUnit;
        this.quantity = quantity;
        this.subtotal = pricePerUnit * quantity;
    }

    // getters & setters
    public Long getDrugId() { return drugId; }
    public void setDrugId(Long drugId) { this.drugId = drugId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public double getPricePerUnit() { return pricePerUnit; }
    public void setPricePerUnit(double pricePerUnit) { this.pricePerUnit = pricePerUnit; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { 
        this.quantity = quantity; 
        this.subtotal = this.pricePerUnit * quantity; // auto update subtotal
    }

    public double getSubtotal() { return subtotal; }
}
