/*
 * Fichier : Instrument.java
 * Responsable : RACHID
 * Rôle : Modèle POCO représentatif d'une action cotée à la Bourse de Casablanca
 * Projet : CasaBourseAI - Application Android Java/XML
 */
package com.casabourse.mobile.data.model;

import java.io.Serializable;
import java.util.Objects;

public class Instrument implements Serializable {
    private String id;
    private String name;
    private String symbol;
    private double lastPrice;
    private double changePercent;
    private String currency;
    private String lastUpdated;
    private boolean isFavorite;
    private double openPrice;
    private double highPrice;
    private double lowPrice;
    private long volume;
    private String marketCap;

    public Instrument() {
    }

    public Instrument(String id, String name, String symbol, double lastPrice, double changePercent, String currency, String lastUpdated) {
        this.id = id;
        this.name = name;
        this.symbol = symbol;
        this.lastPrice = lastPrice;
        this.changePercent = changePercent;
        this.currency = currency;
        this.lastUpdated = lastUpdated;
        this.isFavorite = false;
        this.openPrice = lastPrice * (1.0 - (changePercent / 100.0));
        this.highPrice = Math.max(lastPrice, openPrice) * 1.01;
        this.lowPrice = Math.min(lastPrice, openPrice) * 0.99;
        this.volume = (long) (Math.random() * 50000 + 1000);
        this.marketCap = String.format("%.1f M MAD", lastPrice * 2.5);
    }

    public Instrument(String id, String name, String symbol, double lastPrice, double changePercent,
                      String currency, String lastUpdated, boolean isFavorite, double openPrice,
                      double highPrice, double lowPrice, long volume, String marketCap) {
        this.id = id;
        this.name = name;
        this.symbol = symbol;
        this.lastPrice = lastPrice;
        this.changePercent = changePercent;
        this.currency = currency;
        this.lastUpdated = lastUpdated;
        this.isFavorite = isFavorite;
        this.openPrice = openPrice;
        this.highPrice = highPrice;
        this.lowPrice = lowPrice;
        this.volume = volume;
        this.marketCap = marketCap;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getSymbol() {
        return symbol;
    }

    public void setSymbol(String symbol) {
        this.symbol = symbol;
    }

    public double getLastPrice() {
        return lastPrice;
    }

    public void setLastPrice(double lastPrice) {
        this.lastPrice = lastPrice;
    }

    public double getChangePercent() {
        return changePercent;
    }

    public void setChangePercent(double changePercent) {
        this.changePercent = changePercent;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public String getLastUpdated() {
        return lastUpdated;
    }

    public void setLastUpdated(String lastUpdated) {
        this.lastUpdated = lastUpdated;
    }

    public boolean isFavorite() {
        return isFavorite;
    }

    public void setFavorite(boolean favorite) {
        isFavorite = favorite;
    }

    public double getOpenPrice() {
        return openPrice;
    }

    public void setOpenPrice(double openPrice) {
        this.openPrice = openPrice;
    }

    public double getHighPrice() {
        return highPrice;
    }

    public void setHighPrice(double highPrice) {
        this.highPrice = highPrice;
    }

    public double getLowPrice() {
        return lowPrice;
    }

    public void setLowPrice(double lowPrice) {
        this.lowPrice = lowPrice;
    }

    public long getVolume() {
        return volume;
    }

    public void setVolume(long volume) {
        this.volume = volume;
    }

    public String getMarketCap() {
        return marketCap;
    }

    public void setMarketCap(String marketCap) {
        this.marketCap = marketCap;
    }

    public boolean isPositive() {
        return changePercent >= 0;
    }

    public double getChangeAmount() {
        return lastPrice * (changePercent / 100.0);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Instrument that = (Instrument) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}