/*
 * Projet : CasaBourse AI
 * Fichier : TradingRepository.java
 * Description : Repository gérant les requêtes de portefeuille et de soumission d'ordres vers l'API ASP.NET Core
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
import com.casabourse.mobile.data.remote.dto.PortfolioDto;
import com.casabourse.mobile.data.remote.dto.TradeOrderDto;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class TradingRepository {

    private final ApiService apiService;

    public TradingRepository() {
        this.apiService = NetworkClient.getApiService();
    }

    public LiveData<Resource<PortfolioDto>> getPortfolio() {
        MutableLiveData<Resource<PortfolioDto>> result = new MutableLiveData<>();
        result.setValue(Resource.loading(null));

        apiService.getPortfolio().enqueue(new Callback<PortfolioDto>() {
            @Override
            public void onResponse(@NonNull Call<PortfolioDto> call, @NonNull Response<PortfolioDto> response) {
                if (response.isSuccessful() && response.body() != null) {
                    result.setValue(Resource.success(response.body()));
                } else {
                    result.setValue(Resource.error("Portefeuille indisponible (HTTP " + response.code() + ")", null));
                }
            }

            @Override
            public void onFailure(@NonNull Call<PortfolioDto> call, @NonNull Throwable t) {
                result.setValue(Resource.error("Serveur indisponible : " + t.getMessage(), null));
            }
        });

        return result;
    }

    public LiveData<Resource<List<TradeOrderDto>>> getTradeOrders() {
        MutableLiveData<Resource<List<TradeOrderDto>>> result = new MutableLiveData<>();
        result.setValue(Resource.loading(null));

        apiService.getTradeOrders().enqueue(new Callback<List<TradeOrderDto>>() {
            @Override
            public void onResponse(@NonNull Call<List<TradeOrderDto>> call, @NonNull Response<List<TradeOrderDto>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    if (response.body().isEmpty()) {
                        result.setValue(Resource.error("Aucune transaction enregistrée", null));
                    } else {
                        result.setValue(Resource.success(response.body()));
                    }
                } else {
                    result.setValue(Resource.error("Historique indisponible (HTTP " + response.code() + ")", null));
                }
            }

            @Override
            public void onFailure(@NonNull Call<List<TradeOrderDto>> call, @NonNull Throwable t) {
                result.setValue(Resource.error("Serveur indisponible : " + t.getMessage(), null));
            }
        });

        return result;
    }

    public LiveData<Resource<TradeOrderDto>> submitTradeOrder(String instrumentId, String orderType, int quantity, double price) {
        MutableLiveData<Resource<TradeOrderDto>> result = new MutableLiveData<>();
        result.setValue(Resource.loading(null));

        TradeOrderDto request = new TradeOrderDto(instrumentId, orderType, quantity, price);

        apiService.createTradeOrder(request).enqueue(new Callback<TradeOrderDto>() {
            @Override
            public void onResponse(@NonNull Call<TradeOrderDto> call, @NonNull Response<TradeOrderDto> response) {
                if (response.isSuccessful() && response.body() != null) {
                    result.setValue(Resource.success(response.body()));
                } else {
                    result.setValue(Resource.error("Ordre refusé par le serveur C# (HTTP " + response.code() + ")", null));
                }
            }

            @Override
            public void onFailure(@NonNull Call<TradeOrderDto> call, @NonNull Throwable t) {
                result.setValue(Resource.error("Serveur indisponible : Ordre non transmis", null));
            }
        });

        return result;
    }
}