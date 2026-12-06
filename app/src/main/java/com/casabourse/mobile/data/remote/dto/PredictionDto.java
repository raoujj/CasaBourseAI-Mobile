/*
 * Projet : CasaBourse AI
 * Fichier : PredictionDto.java
 * Description : DTO correspondant à l'endpoint GET /api/v1/instruments/{id}/predictions/latest d'ASP.NET Core
 * Responsable(s) :
 * - Nom Prénom
 */
package com.casabourse.mobile.data.remote.dto;

import com.google.gson.annotations.SerializedName;

public class PredictionDto {

    @SerializedName("predictedPrice")
    private Double predictedPrice;

    @SerializedName("predictedChangePercent")
    private Double predictedChangePercent;

    @SerializedName("generatedAt")
    private String generatedAt;

    @SerializedName("targetWeek")
    private String targetWeek;

    @SerializedName("modelName")
    private String modelName;

    @SerializedName("modelVersion")
    private String modelVersion;

    @SerializedName("status")
    private String status;

    public PredictionDto() {}

    public Double getPredictedPrice() { return predictedPrice; }
    public Double getPredictedChangePercent() { return predictedChangePercent; }
    public String getGeneratedAt() { return generatedAt; }
    public String getTargetWeek() { return targetWeek; }
    public String getModelName() { return modelName; }
    public String getModelVersion() { return modelVersion; }
    public String getStatus() { return status; }
}