/*
 * Fichier : TradeOrder.java
 * Responsable : RACHID
 * Rôle : Modèle d'ordre de trading simulé avec montant BigDecimal
 * Projet : CasaBourseAI - Application Android Java/XML
 */
package com.casabourse.mobile.data.model;

import java.io.Serializable;
import java.math.BigDecimal;

public class TradeOrder implements Serializable {
    private String id;
    private String instrumentId;
    private String symbol;
    private String name;
    private String orderType; // "ACHAT" ou "VENTE"
    private int quantity;
    private double price;
    private BigDecimal totalAmount;
    private String timestamp;

    public TradeOrder() {
    }

    public TradeOrder(String id, String instrumentId, String symbol, String name, String orderType, int quantity, double price, String timestamp) {
        this.id = id;
        this.instrumentId = instrumentId;
        this.symbol = symbol;
        this.name = name;
        this.orderType = orderType;
        this.quantity = quantity;
        this.price = price;
        this.totalAmount = BigDecimal.valueOf(price).multiply(BigDecimal.valueOf(quantity));
        this.timestamp = timestamp;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getInstrumentId() { return instrumentId; }
    public void setInstrumentId(String instrumentId) { this.instrumentId = instrumentId; }

    public String getSymbol() { return symbol; }
    public void setSymbol(String symbol) { this.symbol = symbol; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getOrderType() { return orderType; }
    public void setOrderType(String orderType) { this.orderType = orderType; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    public BigDecimal getTotalAmount() { return totalAmount; }
    public void setTotalAmount(BigDecimal totalAmount) { this.totalAmount = totalAmount; }

    public String getTimestamp() { return timestamp; }
    public void setTimestamp(String timestamp) { this.timestamp = timestamp; }
}