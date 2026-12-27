/*
 * Fichier : PortfolioSummary.java
 * Responsable : RACHID
 * Rôle : Modèle du bilan financier récapitulatif du portefeuille
 * Projet : CasaBourseAI - Application Android Java/XML
 */
package com.casabourse.mobile.data.model;

import java.io.Serializable;

public class PortfolioSummary implements Serializable {
    private double totalValue;
    private double investedValue;
    private double cashBalance;
    private double dailyPnl;
    private double dailyPnlPercent;
    private String currency;

    public PortfolioSummary(double totalValue, double investedValue, double cashBalance, double dailyPnl, double dailyPnlPercent, String currency) {
        this.totalValue = totalValue;
        this.investedValue = investedValue;
        this.cashBalance = cashBalance;
        this.dailyPnl = dailyPnl;
        this.dailyPnlPercent = dailyPnlPercent;
        this.currency = currency;
    }

    public double getTotalValue() { return totalValue; }
    public double getInvestedValue() { return investedValue; }
    public double getCashBalance() { return cashBalance; }
    public double getDailyPnl() { return dailyPnl; }
    public double getDailyPnlPercent() { return dailyPnlPercent; }
    public String getCurrency() { return currency; }
}