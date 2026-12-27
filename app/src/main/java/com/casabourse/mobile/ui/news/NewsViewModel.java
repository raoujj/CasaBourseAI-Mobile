/*
 * Fichier : NewsViewModel.java
 * Responsable : RACHID
 * Rôle : ViewModel gérant le chargement du flux d'actualités financières
 * Projet : CasaBourseAI - Application Android Java/XML
 */
package com.casabourse.mobile.ui.news;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.Transformations;
import androidx.lifecycle.ViewModel;

import com.casabourse.mobile.common.Resource;
import com.casabourse.mobile.data.model.NewsArticle;
import com.casabourse.mobile.data.remote.dto.NewsDto;
import com.casabourse.mobile.data.repository.NewsRepository;

import java.util.ArrayList;
import java.util.List;

public class NewsViewModel extends ViewModel {

    private final NewsRepository repository;

    public NewsViewModel() {
        this.repository = new NewsRepository();
    }

    public LiveData<Resource<List<NewsArticle>>> getNews() {
        return Transformations.map(repository.getNews(), resource -> {
            if (resource == null) return Resource.loading(null);

            if (resource.status == Resource.Status.SUCCESS && resource.data != null) {
                List<NewsArticle> articles = new ArrayList<>();
                for (NewsDto dto : resource.data) {
                    articles.add(new NewsArticle(
                            dto.getId(),
                            dto.getTitle() != null ? dto.getTitle() : "",
                            dto.getSource() != null ? dto.getSource() : "",
                            dto.getTimestamp() != null ? dto.getTimestamp() : "",
                            dto.getSnippet() != null ? dto.getSnippet() : "",
                            dto.getCategory() != null ? dto.getCategory() : "Bourse"
                    ));
                }
                return Resource.success(articles);
            } else if (resource.status == Resource.Status.ERROR) {
                return Resource.error(resource.message != null ? resource.message : "Erreur réseau", null);
            } else {
                return Resource.loading(null);
            }
        });
    }
}