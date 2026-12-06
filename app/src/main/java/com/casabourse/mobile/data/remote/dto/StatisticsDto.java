/*
 * Projet : CasaBourse AI
 * Fichier : StatisticsDto.java
 * Description : DTO correspondant à l'endpoint GET /api/v1/instruments/{id}/statistics d'ASP.NET Core
 * Responsable(s) :
 * - Nom Prénom
 */
package com.casabourse.mobile.data.remote.dto;

import com.google.gson.annotations.SerializedName;

public class StatisticsDto {

    @SerializedName("minimum")
    private Double minimum;

    @SerializedName("maximum")
    private Double maximum;

    @SerializedName("mean")
    private Double mean;

    @SerializedName("standardDeviation")
    private Double standardDeviation;

    @SerializedName("coefficientOfVariation")
    private Double coefficientOfVariation;

    @SerializedName("observationsCount")
    private Integer observationsCount;

    @SerializedName("positiveWeeksPercent")
    private Double positiveWeeksPercent;

    @SerializedName("bestWeeklyReturn")
    private Double bestWeeklyReturn;

    @SerializedName("worstWeeklyReturn")
    private Double worstWeeklyReturn;

    @SerializedName("movingAverage4")
    private Double movingAverage4;

    @SerializedName("movingAverage12")
    private Double movingAverage12;

    @SerializedName("rsi14")
    private Double rsi14;

    @SerializedName("weeklyVolume")
    private Double weeklyVolume;

    @SerializedName("tradedSessions")
    private Integer tradedSessions;

    public StatisticsDto() {}

    public Double getMinimum() { return minimum; }
    public Double getMaximum() { return maximum; }
    public Double getMean() { return mean; }
    public Double getStandardDeviation() { return standardDeviation; }
    public Double getCoefficientOfVariation() { return coefficientOfVariation; }
    public Integer getObservationsCount() { return observationsCount; }
    public Double getPositiveWeeksPercent() { return positiveWeeksPercent; }
    public Double getBestWeeklyReturn() { return bestWeeklyReturn; }
    public Double getWorstWeeklyReturn() { return worstWeeklyReturn; }
    public Double getMovingAverage4() { return movingAverage4; }
    public Double getMovingAverage12() { return movingAverage12; }
    public Double getRsi14() { return rsi14; }
    public Double getWeeklyVolume() { return weeklyVolume; }
    public Integer getTradedSessions() { return tradedSessions; }
}