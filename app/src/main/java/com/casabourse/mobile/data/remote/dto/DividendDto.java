/*
 * Fichier : DividendDto.java
 * Responsable : RACHID
 * Rôle : DTO correspondant à l'endpoint GET /api/v1/dividends d'ASP.NET Core
 * Projet : CasaBourseAI - Application Android Java/XML
 */
package com.casabourse.mobile.data.remote.dto;

import com.google.gson.annotations.SerializedName;

public class DividendDto {

    @SerializedName("id")
    private String id;

    @SerializedName("instrumentId")
    private String instrumentId;

    @SerializedName("symbol")
    private String symbol;

    @SerializedName("name")
    private String name;

    @SerializedName("amountPerShare")
    private Double amountPerShare;

    @SerializedName("year")
    private Integer year;

    @SerializedName("detachmentDate")
    private String detachmentDate;

    @SerializedName("paymentDate")
    private String paymentDate;

    public DividendDto() {}

    public String getId() { return id; }
    public String getInstrumentId() { return instrumentId; }
    public String getSymbol() { return symbol; }
    public String getName() { return name; }
    public Double getAmountPerShare() { return amountPerShare; }
    public Integer getYear() { return year; }
    public String getDetachmentDate() { return detachmentDate; }
    public String getPaymentDate() { return paymentDate; }
}