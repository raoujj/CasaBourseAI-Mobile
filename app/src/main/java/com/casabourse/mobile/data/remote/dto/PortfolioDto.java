/*
 * Fichier : PortfolioDto.java
 * Responsable : RACHID
 * Rôle : DTO correspondant à l'endpoint GET /api/v1/portfolio d'ASP.NET Core
 * Projet : CasaBourseAI - Application Android Java/XML
 */
package com.casabourse.mobile.data.remote.dto;

import com.google.gson.annotations.SerializedName;

import java.util.List;

public class PortfolioDto {

    @SerializedName("totalValue")
    private Double totalValue;

    @SerializedName("investedValue")
    private Double investedValue;

    @SerializedName("cashBalance")
    private Double cashBalance;

    @SerializedName("cash")
    private Double cash;

    @SerializedName("dailyPnl")
    private Double dailyPnl;

    @SerializedName("dailyPnlPercent")
    private Double dailyPnlPercent;

    @SerializedName("currency")
    private String currency;

    @SerializedName("positions")
    private List<PortfolioPositionDto> positions;

    public PortfolioDto() {}

    public Double getTotalValue() { return totalValue != null ? totalValue : (cashBalance != null ? cashBalance : 0.0); }
    public Double getInvestedValue() { return investedValue != null ? investedValue : 0.0; }
    public Double getCashBalance() { return cashBalance != null ? cashBalance : (cash != null ? cash : 100000.0); }
    public Double getDailyPnl() { return dailyPnl != null ? dailyPnl : 0.0; }
    public Double getDailyPnlPercent() { return dailyPnlPercent != null ? dailyPnlPercent : 0.0; }
    public String getCurrency() { return currency != null ? currency : "MAD"; }
    public List<PortfolioPositionDto> getPositions() { return positions; }
}