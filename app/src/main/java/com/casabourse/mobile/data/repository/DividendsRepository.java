/*
 * Projet : CasaBourse AI
 * Fichier : DividendsRepository.java
 * Description : Repository gérant les requêtes de dividendes par année vers l'API C# ASP.NET Core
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
import com.casabourse.mobile.data.remote.dto.DividendDto;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class DividendsRepository {

    private final ApiService apiService;

    public DividendsRepository() {

        this.apiService = NetworkClient.getApiService();
    }

    public LiveData<Resource<List<DividendDto>>> getDividendsByYear(int year) {

        MutableLiveData<Resource<List<DividendDto>>> result = new MutableLiveData<>();

        result.setValue(Resource.loading(null));

        apiService.getDividends(year).enqueue(new Callback<List<DividendDto>>() {

            @Override
            public void onResponse(@NonNull Call<List<DividendDto>> call, @NonNull Response<List<DividendDto>> response) {

                if (response.isSuccessful() && response.body() != null) {
                    if (response.body().isEmpty()) {
                        result.setValue(Resource.error("Aucun dividende trouvé pour l'année " + year, null));
                    } else {
                        result.setValue(Resource.success(response.body()));
                    }
                } else {
                    result.setValue(Resource.error("Erreur serveur (HTTP " + response.code() + ")", null));
                }
            }

            @Override
            public void onFailure(@NonNull Call<List<DividendDto>> call, @NonNull Throwable t) {
                result.setValue(Resource.error("Serveur indisponible : " + t.getMessage(), null));
            }
        });

        return result;
    }
}