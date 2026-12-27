/*
 * Fichier : Prediction.java
 * Responsable : RACHID
 * Rôle : Modèle de prédiction algorithmique ML (signal, cible, horizon, modèle)
 * Projet : CasaBourseAI - Application Android Java/XML
 */
package com.casabourse.mobile.data.model;

import java.io.Serializable;

public class Prediction implements Serializable {
    private String instrumentId;
    private String symbol;
    private String name;
    private double currentPrice;
    private double targetPrice;
    private double confidenceScore; // e.g. 87.5%
    private String signal; // "ACHAT FORT", "CONSERVATION", "VENTE"
    private String timeHorizon; // "30 jours"
    private String rationale;
    private String modelVersion;

    public Prediction(String instrumentId, String symbol, String name, double currentPrice, double targetPrice, double confidenceScore, String signal, String timeHorizon, String rationale, String modelVersion) {
        this.instrumentId = instrumentId;
        this.symbol = symbol;
        this.name = name;
        this.currentPrice = currentPrice;
        this.targetPrice = targetPrice;
        this.confidenceScore = confidenceScore;
        this.signal = signal;
        this.timeHorizon = timeHorizon;
        this.rationale = rationale;
        this.modelVersion = modelVersion;
    }

    public String getInstrumentId() { return instrumentId; }
    public String getSymbol() { return symbol; }
    public String getName() { return name; }
    public double getCurrentPrice() { return currentPrice; }
    public double getTargetPrice() { return targetPrice; }
    public double getConfidenceScore() { return confidenceScore; }
    public String getSignal() { return signal; }
    public String getTimeHorizon() { return timeHorizon; }
    public String getRationale() { return rationale; }
    public String getModelVersion() { return modelVersion; }

    public double getExpectedReturnPercent() {
        if (currentPrice == 0) return 0;
        return ((targetPrice - currentPrice) / currentPrice) * 100.0;
    }
}