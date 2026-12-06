/*
 * Projet : CasaBourse AI
 * Fichier : NewsRepository.java
 * Description : Repository gérant les appels API Retrofit pour le fil d'actualités financières
 * Responsable(s) :
 * - Nom Prénom
 */
package com.casabourse.mobile.data.repository;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.casabourse.mobile.common.Resource;
import com.casabourse.mobile.data.remote.ApiService;
import com.casabourse.mobile.data.remote.NetworkClient;
import com.casabourse.mobile.data.remote.dto.NewsDto;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class NewsRepository {

    private final ApiService apiService;

    public NewsRepository() {
        this.apiService = NetworkClient.getApiService();
    }

    public LiveData<Resource<List<NewsDto>>> getNews() {
        MutableLiveData<Resource<List<NewsDto>>> result = new MutableLiveData<>();
        result.setValue(Resource.loading(null));

        apiService.getNews().enqueue(new Callback<List<NewsDto>>() {
            @Override
            public void onResponse(@NonNull Call<List<NewsDto>> call, @NonNull Response<List<NewsDto>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    if (response.body().isEmpty()) {
                        result.setValue(Resource.error("Aucune actualité disponible", null));
                    } else {
                        result.setValue(Resource.success(response.body()));
                    }
                } else {
                    result.setValue(Resource.error("Erreur serveur (HTTP " + response.code() + ")", null));
                }
            }

            @Override
            public void onFailure(@NonNull Call<List<NewsDto>> call, @NonNull Throwable t) {
                result.setValue(Resource.error("Serveur indisponible : " + t.getMessage(), null));
            }
        });

        return result;
    }

    public LiveData<Resource<NewsDto>> getNewsById(String id) {
        MutableLiveData<Resource<NewsDto>> result = new MutableLiveData<>();
        result.setValue(Resource.loading(null));

        apiService.getNewsById(id).enqueue(new Callback<NewsDto>() {
            @Override
            public void onResponse(@NonNull Call<NewsDto> call, @NonNull Response<NewsDto> response) {
                if (response.isSuccessful() && response.body() != null) {
                    result.setValue(Resource.success(response.body()));
                } else {
                    result.setValue(Resource.error("Actualité non trouvée", null));
                }
            }

            @Override
            public void onFailure(@NonNull Call<NewsDto> call, @NonNull Throwable t) {
                result.setValue(Resource.error("Serveur indisponible : " + t.getMessage(), null));
            }
        });

        return result;
    }
}