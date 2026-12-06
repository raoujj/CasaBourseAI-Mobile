/*
 * Projet : CasaBourse AI
 * Fichier : TradeOrderDto.java
 * Description : DTO correspondant aux endpoints GET/POST /api/v1/trade-orders d'ASP.NET Core
 * Responsable(s) :
 * - Nom Prénom
 */
package com.casabourse.mobile.data.remote.dto;

import com.google.gson.annotations.SerializedName;

public class TradeOrderDto {

    @SerializedName("id")
    private String id;

    @SerializedName("instrumentId")
    private String instrumentId;

    @SerializedName("symbol")
    private String symbol;

    @SerializedName("name")
    private String name;

    @SerializedName("orderType")
    private String orderType; // "ACHAT" / "VENTE"

    @SerializedName("quantity")
    private Integer quantity;

    @SerializedName("price")
    private Double price;

    @SerializedName("totalAmount")
    private Double totalAmount;

    @SerializedName("timestamp")
    private String timestamp;

    @SerializedName("status")
    private String status;

    public TradeOrderDto() {}

    public TradeOrderDto(String instrumentId, String orderType, Integer quantity, Double price) {
        this.instrumentId = instrumentId;
        this.orderType = orderType;
        this.quantity = quantity;
        this.price = price;
    }

    public String getId() { return id; }
    public String getInstrumentId() { return instrumentId; }
    public String getSymbol() { return symbol; }
    public String getName() { return name; }
    public String getOrderType() { return orderType; }
    public Integer getQuantity() { return quantity; }
    public Double getPrice() { return price; }
    public Double getTotalAmount() { return totalAmount; }
    public String getTimestamp() { return timestamp; }
    public String getStatus() { return status; }
}