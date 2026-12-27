/*
 * Projet : CasaBourse AI
 * Fichier : PortfolioPositionDto.java
 * Description : DTO représentant une position active dans le portefeuille (GET /api/v1/portfolio)
 * Responsable(s) :
 * - Nom Prénom
 */
package com.casabourse.mobile.data.remote.dto;

import com.google.gson.annotations.SerializedName;

public class PortfolioPositionDto {

    @SerializedName("instrumentId")
    private String instrumentId;

    @SerializedName("symbol")
    private String symbol;

    @SerializedName("name")
    private String name;

    @SerializedName("quantity")
    private Integer quantity;

    @SerializedName("averagePrice")
    private Double averagePrice;

    @SerializedName("lastPrice")
    private Double lastPrice;

    @SerializedName("marketValue")
    private Double marketValue;

    @SerializedName("pnl")
    private Double pnl;

    public PortfolioPositionDto() {}

    public String getInstrumentId() { return instrumentId; }
    public String getSymbol() { return symbol; }
    public String getName() { return name; }
    public Integer getQuantity() { return quantity; }
    public Double getAveragePrice() { return averagePrice; }
    public Double getLastPrice() { return lastPrice; }
    public Double getMarketValue() { return marketValue; }
    public Double getPnl() { return pnl; }
}