/*
 * Projet : CasaBourse AI
 * Fichier : PortfolioDto.java
 * Description : DTO correspondant à l'endpoint GET /api/v1/portfolio d'ASP.NET Core
 * Responsable(s) :
 * - Nom Prénom
 */
package com.casabourse.mobile.data.remote.dto;

import com.google.gson.annotations.SerializedName;

public class PortfolioDto {

    @SerializedName("totalValue")
    private Double totalValue;

    @SerializedName("investedValue")
    private Double investedValue;

    @SerializedName("cashBalance")
    private Double cashBalance;

    @SerializedName("dailyPnl")
    private Double dailyPnl;

    @SerializedName("dailyPnlPercent")
    private Double dailyPnlPercent;

    @SerializedName("currency")
    private String currency;

    public PortfolioDto() {}

    public Double getTotalValue() { return totalValue; }
    public Double getInvestedValue() { return investedValue; }
    public Double getCashBalance() { return cashBalance; }
    public Double getDailyPnl() { return dailyPnl; }
    public Double getDailyPnlPercent() { return dailyPnlPercent; }
    public String getCurrency() { return currency; }
}