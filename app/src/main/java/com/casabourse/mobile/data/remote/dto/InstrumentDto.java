/*
 * Fichier : InstrumentDto.java
 * Responsable : RACHID
 * Rôle : DTO correspondant à l'endpoint GET /api/v1/instruments d'ASP.NET Core
 * Projet : CasaBourseAI - Application Android Java/XML
 */
package com.casabourse.mobile.data.remote.dto;

import com.google.gson.annotations.SerializedName;

public class InstrumentDto {

    @SerializedName("id")
    private String id;

    @SerializedName("symbol")
    private String symbol;

    @SerializedName("name")
    private String name;

    @SerializedName("lastPrice")
    private Double lastPrice;

    @SerializedName("changePercent")
    private Double changePercent;

    @SerializedName("currency")
    private String currency;

    @SerializedName("lastUpdated")
    private String lastUpdated;

    @SerializedName("isFavorite")
    private Boolean isFavorite;

    @SerializedName("marketCap")
    private String marketCap;

    public InstrumentDto() {}

    public InstrumentDto(String id, String symbol, String name, Double lastPrice, Double changePercent, String currency, String lastUpdated, Boolean isFavorite, String marketCap) {
        this.id = id;
        this.symbol = symbol;
        this.name = name;
        this.lastPrice = lastPrice;
        this.changePercent = changePercent;
        this.currency = currency;
        this.lastUpdated = lastUpdated;
        this.isFavorite = isFavorite;
        this.marketCap = marketCap;
    }

    public String getId() { return id; }
    public String getSymbol() { return symbol; }
    public String getName() { return name; }
    public Double getLastPrice() { return lastPrice; }
    public Double getChangePercent() { return changePercent; }
    public String getCurrency() { return currency; }
    public String getLastUpdated() { return lastUpdated; }
    public Boolean getFavorite() { return isFavorite != null ? isFavorite : false; }
    public String getMarketCap() { return marketCap; }

    public void setId(String id) { this.id = id; }
    public void setSymbol(String symbol) { this.symbol = symbol; }
    public void setName(String name) { this.name = name; }
    public void setLastPrice(Double lastPrice) { this.lastPrice = lastPrice; }
    public void setChangePercent(Double changePercent) { this.changePercent = changePercent; }
    public void setCurrency(String currency) { this.currency = currency; }
    public void setLastUpdated(String lastUpdated) { this.lastUpdated = lastUpdated; }
    public void setFavorite(Boolean favorite) { isFavorite = favorite; }
    public void setMarketCap(String marketCap) { this.marketCap = marketCap; }
}