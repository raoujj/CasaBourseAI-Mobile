/*
 * Projet : CasaBourse AI
 * Fichier : TradingRepository.java
 * Description : Repository gérant les requêtes réelles du backend ASP.NET Core pour le Trading avec extraction propre du champ "error" JSON (F5, F6, F7)
 * Responsable(s) :
 * - Nom Prénom
 */
package com.casabourse.mobile.data.repository;

import android.util.Log;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.casabourse.mobile.common.Resource;
import com.casabourse.mobile.data.remote.ApiService;
import com.casabourse.mobile.data.remote.NetworkClient;
import com.casabourse.mobile.data.remote.dto.PortfolioDto;
import com.casabourse.mobile.data.remote.dto.TradeOrderDto;
import com.google.gson.Gson;
import com.google.gson.JsonObject;

import java.util.List;
import java.util.UUID;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class TradingRepository {

    private static final String TAG = "CASABOURSE_TRADING";
    private final ApiService apiService;
    private final Gson gson = new Gson();

    public TradingRepository() {
        this.apiService = NetworkClient.getApiService();
    }

    public LiveData<Resource<PortfolioDto>> getPortfolio() {
        MutableLiveData<Resource<PortfolioDto>> result = new MutableLiveData<>();
        result.setValue(Resource.loading(null));

        Call<PortfolioDto> call = apiService.getPortfolio();
        call.enqueue(new Callback<PortfolioDto>() {
            @Override
            public void onResponse(@NonNull Call<PortfolioDto> c, @NonNull Response<PortfolioDto> response) {
                if (response.isSuccessful() && response.body() != null) {
                    result.setValue(Resource.success(response.body()));
                } else {
                    result.setValue(Resource.error("Impossible de récupérer le portefeuille (HTTP " + response.code() + ")", null));
                }
            }

            @Override
            public void onFailure(@NonNull Call<PortfolioDto> c, @NonNull Throwable t) {
                result.setValue(Resource.error("Serveur indisponible : " + t.getMessage(), null));
            }
        });

        return result;
    }

    public LiveData<Resource<List<TradeOrderDto>>> getTradeOrders() {
        MutableLiveData<Resource<List<TradeOrderDto>>> result = new MutableLiveData<>();
        result.setValue(Resource.loading(null));

        Call<List<TradeOrderDto>> call = apiService.getTradeOrders();
        call.enqueue(new Callback<List<TradeOrderDto>>() {
            @Override
            public void onResponse(@NonNull Call<List<TradeOrderDto>> c, @NonNull Response<List<TradeOrderDto>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    result.setValue(Resource.success(response.body()));
                } else {
                    result.setValue(Resource.error("Impossible de récupérer l'historique (HTTP " + response.code() + ")", null));
                }
            }

            @Override
            public void onFailure(@NonNull Call<List<TradeOrderDto>> c, @NonNull Throwable t) {
                result.setValue(Resource.error("Serveur indisponible : " + t.getMessage(), null));
            }
        });

        return result;
    }

    public LiveData<Resource<TradeOrderDto>> submitTradeOrder(String instrumentId, String orderType, int quantity) {
        MutableLiveData<Resource<TradeOrderDto>> result = new MutableLiveData<>();
        result.setValue(Resource.loading(null));

        TradeOrderDto requestBody = new TradeOrderDto(instrumentId, orderType, quantity, null);
        String idempotencyKey = UUID.randomUUID().toString();

        Call<TradeOrderDto> call = apiService.createTradeOrder(idempotencyKey, requestBody);
        call.enqueue(new Callback<TradeOrderDto>() {
            @Override
            public void onResponse(@NonNull Call<TradeOrderDto> c, @NonNull Response<TradeOrderDto> response) {
                if (response.isSuccessful() && response.body() != null) {
                    result.setValue(Resource.success(response.body()));
                } else {
                    String errorMsg = "Ordre refusé par le serveur (HTTP " + response.code() + ")";
                    if (response.errorBody() != null) {
                        try (ResponseBody errBody = response.errorBody()) {
                            String errStr = errBody.string();
                            if (errStr != null && !errStr.isEmpty()) {
                                try {
                                    JsonObject jsonObj = gson.fromJson(errStr, JsonObject.class);
                                    if (jsonObj != null && jsonObj.has("error")) {
                                        errorMsg = jsonObj.get("error").getAsString();
                                    } else {
                                        errorMsg = errStr;
                                    }
                                } catch (Exception e) {
                                    errorMsg = errStr;
                                }
                            }
                        } catch (Exception ignored) {}
                    }
                    Log.e(TAG, "POST Trade Order Erreur / Refus : " + errorMsg);
                    result.setValue(Resource.error(errorMsg, null));
                }
            }

            @Override
            public void onFailure(@NonNull Call<TradeOrderDto> c, @NonNull Throwable t) {
                result.setValue(Resource.error("Échec de connexion au serveur : " + t.getMessage(), null));
            }
        });

        return result;
    }
}