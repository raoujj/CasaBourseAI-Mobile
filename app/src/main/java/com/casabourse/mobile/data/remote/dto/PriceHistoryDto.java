/*
 * Fichier : PriceHistoryDto.java
 * Responsable : RACHID
 * Rôle : DTO correspondant à l'endpoint GET /api/v1/instruments/{id}/prices
 * Projet : CasaBourseAI - Application Android Java/XML
 */
package com.casabourse.mobile.data.remote.dto;

import com.google.gson.annotations.SerializedName;

public class PriceHistoryDto {

    @SerializedName("date")
    private String date;

    @SerializedName("lastPrice")
    private Double lastPrice;

    @SerializedName("volumeMad")
    private Double volumeMad;

    @SerializedName("quantity")
    private Long quantity;

    @SerializedName("dataStatus")
    private String dataStatus;

    public PriceHistoryDto() {}

    public String getDate() { return date; }
    public Double getLastPrice() { return lastPrice; }
    public Double getVolumeMad() { return volumeMad; }
    public Long getQuantity() { return quantity; }
    public String getDataStatus() { return dataStatus; }
}