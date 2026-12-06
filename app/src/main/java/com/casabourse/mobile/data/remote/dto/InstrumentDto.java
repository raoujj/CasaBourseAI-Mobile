/*
 * Projet : CasaBourse AI
 * Fichier : InstrumentDto.java
 * Description : DTO correspondant à l'endpoint GET /api/v1/instruments d'ASP.NET Core
 * Responsable(s) :
 * - Nom Prénom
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

    public String getId() { return id; }
    public String getSymbol() { return symbol; }
    public String getName() { return name; }
    public Double getLastPrice() { return lastPrice; }
    public Double getChangePercent() { return changePercent; }
    public String getCurrency() { return currency; }
    public String getLastUpdated() { return lastUpdated; }
    public Boolean getFavorite() { return isFavorite != null ? isFavorite : false; }
    public String getMarketCap() { return marketCap; }
}