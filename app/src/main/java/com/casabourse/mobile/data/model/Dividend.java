/*
 * Projet : CasaBourse AI
 * Fichier : Dividend.java
 * Description : Modèle de données représentant un dividende versé par une société cotée
 * Responsable(s) :
 * - Nom Prénom
 */
package com.casabourse.mobile.data.model;

import java.io.Serializable;

public class Dividend implements Serializable {
    private String id;
    private String instrumentId;
    private String symbol;
    private String name;
    private double amountPerShare;
    private int year;
    private String detachmentDate;
    private String paymentDate;

    public Dividend(String id, String instrumentId, String symbol, String name, double amountPerShare, int year, String detachmentDate, String paymentDate) {
        this.id = id;
        this.instrumentId = instrumentId;
        this.symbol = symbol;
        this.name = name;
        this.amountPerShare = amountPerShare;
        this.year = year;
        this.detachmentDate = detachmentDate;
        this.paymentDate = paymentDate;
    }

    public String getId() { return id; }
    public String getInstrumentId() { return instrumentId; }
    public String getSymbol() { return symbol; }
    public String getName() { return name; }
    public double getAmountPerShare() { return amountPerShare; }
    public int getYear() { return year; }
    public String getDetachmentDate() { return detachmentDate; }
    public String getPaymentDate() { return paymentDate; }
}