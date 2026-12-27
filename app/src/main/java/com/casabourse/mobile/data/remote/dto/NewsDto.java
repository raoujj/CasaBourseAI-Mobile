/*
 * Fichier : NewsDto.java
 * Responsable : RACHID
 * Rôle : DTO correspondant aux endpoints GET /api/v1/news d'ASP.NET Core
 * Projet : CasaBourseAI - Application Android Java/XML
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