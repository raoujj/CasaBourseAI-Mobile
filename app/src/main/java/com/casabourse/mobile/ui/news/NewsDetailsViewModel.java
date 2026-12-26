/*
 * Projet : CasaBourse AI
 * Fichier : NewsDetailsViewModel.java
 * Description : ViewModel gérant la lecture complète d'un article financier (F8)
 * Responsable(s) :
 * - Nom Prénom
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