/*
 * Projet : CasaBourse AI
 * Fichier : PredictionEvaluationDto.java
 * Description : DTO correspondant à l'endpoint GET /api/v1/instruments/{id}/predictions/evaluations d'ASP.NET Core
 * Responsable(s) :
 * - Nom Prénom
 */
package com.casabourse.mobile.data.remote.dto;

import com.google.gson.annotations.SerializedName;

public class PredictionEvaluationDto {

    @SerializedName("predictionId")
    private String predictionId;

    @SerializedName("targetWeek")
    private String targetWeek;

    @SerializedName("generatedAt")
    private String generatedAt;

    @SerializedName("predictedPrice")
    private Double predictedPrice;

    @SerializedName("actualPrice")
    private Double actualPrice;

    @SerializedName("absoluteError")
    private Double absoluteError;

    @SerializedName("absolutePercentageError")
    private Double absolutePercentageError;

    @SerializedName("modelVersion")
    private String modelVersion;

    public PredictionEvaluationDto() {}

    public String getPredictionId() { return predictionId; }
    public String getTargetWeek() { return targetWeek; }
    public String getGeneratedAt() { return generatedAt; }
    public Double getPredictedPrice() { return predictedPrice; }
    public Double getActualPrice() { return actualPrice; }
    public Double getAbsoluteError() { return absoluteError; }
    public Double getAbsolutePercentageError() { return absolutePercentageError; }
    public String getModelVersion() { return modelVersion; }
}