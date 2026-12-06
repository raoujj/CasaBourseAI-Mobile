/*
 * Projet : CasaBourse AI
 * Fichier : NewsArticle.java
 * Description : Modèle de données pour une actualité financière du marché financier marocain
 * Responsable(s) :
 * - Nom Prénom
 */
package com.casabourse.mobile.data.model;

import java.io.Serializable;

public class NewsArticle implements Serializable {
    private String id;
    private String title;
    private String source;
    private String timestamp;
    private String snippet;
    private String category;

    public NewsArticle(String id, String title, String source, String timestamp, String snippet, String category) {
        this.id = id;
        this.title = title;
        this.source = source;
        this.timestamp = timestamp;
        this.snippet = snippet;
        this.category = category;
    }

    public String getId() { return id; }
    public String getTitle() { return title; }
    public String getSource() { return source; }
    public String getTimestamp() { return timestamp; }
    public String getSnippet() { return snippet; }
    public String getCategory() { return category; }
}