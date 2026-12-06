/*
 * Projet : CasaBourse AI
 * Fichier : PredictionRepository.java
 * Description : Repository gérant les requêtes asynchrones Retrofit vers l'API ASP.NET Core pour les prédictions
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
import com.casabourse.mobile.data.remote.dto.PredictionDto;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class PredictionRepository {

    private final ApiService apiService;

    public PredictionRepository() {
        this.apiService = NetworkClient.getApiService();
    }

    public LiveData<Resource<PredictionDto>> getLatestPrediction(String id, String frequency) {
        MutableLiveData<Resource<PredictionDto>> result = new MutableLiveData<>();
        result.setValue(Resource.loading(null));

        apiService.getLatestPrediction(id, frequency).enqueue(new Callback<PredictionDto>() {
            @Override
            public void onResponse(@NonNull Call<PredictionDto> call, @NonNull Response<PredictionDto> response) {
                if (response.isSuccessful() && response.body() != null) {
                    result.setValue(Resource.success(response.body()));
                } else {
                    result.setValue(Resource.error("Aucune prévision disponible pour cet instrument", null));
                }
            }

            @Override
            public void onFailure(@NonNull Call<PredictionDto> call, @NonNull Throwable t) {
                result.setValue(Resource.error("Échec de connexion au service de prévision : " + t.getMessage(), null));
            }
        });

        return result;
    }
}