/*
 * Projet : CasaBourse AI
 * Fichier : NewsDto.java
 * Description : DTO correspondant à l'endpoint GET /api/v1/news d'ASP.NET Core
 * Responsable(s) :
 * - Nom Prénom
 */
package com.casabourse.mobile.data.remote.dto;

import com.google.gson.annotations.SerializedName;

public class NewsDto {

    @SerializedName("id")
    private String id;

    @SerializedName("title")
    private String title;

    @SerializedName("source")
    private String source;

    @SerializedName("timestamp")
    private String timestamp;

    @SerializedName("snippet")
    private String snippet;

    @SerializedName("content")
    private String content;

    @SerializedName("category")
    private String category;

    public NewsDto() {}

    public String getId() { return id; }
    public String getTitle() { return title; }
    public String getSource() { return source; }
    public String getTimestamp() { return timestamp; }
    public String getSnippet() { return snippet; }
    public String getContent() { return content; }
    public String getCategory() { return category; }
}