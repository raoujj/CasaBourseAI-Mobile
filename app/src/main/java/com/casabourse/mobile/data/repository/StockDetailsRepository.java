/*
 * Fichier : StockDetailsRepository.java
 * Responsable : ALI RAOUJ
 * Rôle : Repository d'accès aux détails, à l'historique de cours et aux statistiques d'une action
 * Projet : CasaBourseAI - Application Android Java/XML
 */
package com.casabourse.mobile.data.repository;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.casabourse.mobile.common.Resource;
import com.casabourse.mobile.data.remote.ApiService;
import com.casabourse.mobile.data.remote.NetworkClient;
import com.casabourse.mobile.data.remote.dto.OverviewDto;
import com.casabourse.mobile.data.remote.dto.PredictionEvaluationDto;
import com.casabourse.mobile.data.remote.dto.PriceHistoryDto;
import com.casabourse.mobile.data.remote.dto.StatisticsDto;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class StockDetailsRepository {

    private final ApiService apiService;

    public StockDetailsRepository() {
        this.apiService = NetworkClient.getApiService();
    }

    public LiveData<Resource<OverviewDto>> getOverview(String id) {
        MutableLiveData<Resource<OverviewDto>> result = new MutableLiveData<>();
        result.setValue(Resource.loading(null));

        apiService.getInstrumentOverview(id).enqueue(new Callback<OverviewDto>() {
            @Override
            public void onResponse(@NonNull Call<OverviewDto> call, @NonNull Response<OverviewDto> response) {
                if (response.isSuccessful() && response.body() != null) {
                    result.setValue(Resource.success(response.body()));
                } else if (response.code() == 404) {
                    result.setValue(Resource.error("Instrument non trouvé (HTTP 404)", null));
                } else {
                    result.setValue(Resource.error("Erreur serveur (HTTP " + response.code() + ")", null));
                }
            }

            @Override
            public void onFailure(@NonNull Call<OverviewDto> call, @NonNull Throwable t) {
                result.setValue(Resource.error("Impossible de contacter le serveur C# : " + t.getMessage(), null));
            }
        });

        return result;
    }

    public LiveData<Resource<List<PriceHistoryDto>>> getPriceHistory(String id, String frequency) {
        MutableLiveData<Resource<List<PriceHistoryDto>>> result = new MutableLiveData<>();
        result.setValue(Resource.loading(null));

        apiService.getPriceHistory(id, frequency).enqueue(new Callback<List<PriceHistoryDto>>() {
            @Override
            public void onResponse(@NonNull Call<List<PriceHistoryDto>> call, @NonNull Response<List<PriceHistoryDto>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    if (response.body().isEmpty()) {
                        result.setValue(Resource.error("Historique indisponible pour cet instrument", null));
                    } else {
                        result.setValue(Resource.success(response.body()));
                    }
                } else {
                    result.setValue(Resource.error("Erreur historique (HTTP " + response.code() + ")", null));
                }
            }

            @Override
            public void onFailure(@NonNull Call<List<PriceHistoryDto>> call, @NonNull Throwable t) {
                result.setValue(Resource.error("Échec réseau lors de la récupération de l'historique : " + t.getMessage(), null));
            }
        });

        return result;
    }

    public LiveData<Resource<StatisticsDto>> getStatistics(String id, String frequency) {
        MutableLiveData<Resource<StatisticsDto>> result = new MutableLiveData<>();
        result.setValue(Resource.loading(null));

        apiService.getInstrumentStatistics(id, frequency).enqueue(new Callback<StatisticsDto>() {
            @Override
            public void onResponse(@NonNull Call<StatisticsDto> call, @NonNull Response<StatisticsDto> response) {
                if (response.isSuccessful() && response.body() != null) {
                    result.setValue(Resource.success(response.body()));
                } else {
                    result.setValue(Resource.error("Statistiques indisponibles (HTTP " + response.code() + ")", null));
                }
            }

            @Override
            public void onFailure(@NonNull Call<StatisticsDto> call, @NonNull Throwable t) {
                result.setValue(Resource.error("Erreur réseau statistiques : " + t.getMessage(), null));
            }
        });

        return result;
    }

    public LiveData<Resource<List<PredictionEvaluationDto>>> getPredictionEvaluations(String id, String frequency) {
        MutableLiveData<Resource<List<PredictionEvaluationDto>>> result = new MutableLiveData<>();
        result.setValue(Resource.loading(null));

        apiService.getPredictionEvaluations(id, frequency).enqueue(new Callback<List<PredictionEvaluationDto>>() {
            @Override
            public void onResponse(@NonNull Call<List<PredictionEvaluationDto>> call, @NonNull Response<List<PredictionEvaluationDto>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    result.setValue(Resource.success(response.body()));
                } else {
                    result.setValue(Resource.error("Aucune évaluation disponible", null));
                }
            }

            @Override
            public void onFailure(@NonNull Call<List<PredictionEvaluationDto>> call, @NonNull Throwable t) {
                result.setValue(Resource.error("Erreur réseau évaluations : " + t.getMessage(), null));
            }
        });

        return result;
    }
}