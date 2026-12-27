/*
 * Fichier : NewsDetailsViewModel.java
 * Responsable : RACHID
 * Rôle : ViewModel gérant la récupération d'un article financier par identifiant
 * Projet : CasaBourseAI - Application Android Java/XML
 */
package com.casabourse.mobile.ui.news;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.ViewModel;

import com.casabourse.mobile.common.Resource;
import com.casabourse.mobile.data.remote.dto.NewsDto;
import com.casabourse.mobile.data.repository.NewsRepository;

public class NewsDetailsViewModel extends ViewModel {

    private final NewsRepository repository;

    public NewsDetailsViewModel() {
        this.repository = new NewsRepository();
    }

    public LiveData<Resource<NewsDto>> getNewsById(String articleId) {
        return repository.getNewsById(articleId);
    }
}