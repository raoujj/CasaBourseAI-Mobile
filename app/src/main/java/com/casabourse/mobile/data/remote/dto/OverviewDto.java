/*
 * Projet : CasaBourse AI
 * Fichier : OverviewDto.java
 * Description : DTO correspondant à l'endpoint GET /api/v1/instruments/{id}/overview d'ASP.NET Core
 * Responsable(s) :
 * - Nom Prénom
 */
package com.casabourse.mobile.data.remote.dto;

import com.google.gson.annotations.SerializedName;

public class OverviewDto {

    @SerializedName("instrumentId")
    private String instrumentId;

    @SerializedName("symbol")
    private String symbol;

    @SerializedName("name")
    private String name;

    @SerializedName("currency")
    private String currency;

    @SerializedName("lastObservedPrice")
    private Double lastObservedPrice;

    @SerializedName("lastObservedDate")
    private String lastObservedDate;

    @SerializedName("changePercent")
    private Double changePercent;

    @SerializedName("frequency")
    private String frequency;

    @SerializedName("source")
    private String source;

    public OverviewDto() {}

    public String getInstrumentId() { return instrumentId; }
    public String getSymbol() { return symbol; }
    public String getName() { return name; }
    public String getCurrency() { return currency; }
    public Double getLastObservedPrice() { return lastObservedPrice; }
    public String getLastObservedDate() { return lastObservedDate; }
    public Double getChangePercent() { return changePercent; }
    public String getFrequency() { return frequency; }
    public String getSource() { return source; }
}