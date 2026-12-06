/*
 * Projet : CasaBourse AI
 * Fichier : FavoritesRepository.java
 * Description : Repository gérant la liste et la modification des favoris utilisateur auprès de l'API C#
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
import com.casabourse.mobile.data.remote.dto.InstrumentDto;

import java.util.List;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class FavoritesRepository {

    private final ApiService apiService;

    public FavoritesRepository() {
        this.apiService = NetworkClient.getApiService();
    }

    public LiveData<Resource<List<InstrumentDto>>> getFavorites() {
        MutableLiveData<Resource<List<InstrumentDto>>> result = new MutableLiveData<>();
        result.setValue(Resource.loading(null));

        apiService.getFavorites().enqueue(new Callback<List<InstrumentDto>>() {
            @Override
            public void onResponse(@NonNull Call<List<InstrumentDto>> call, @NonNull Response<List<InstrumentDto>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    if (response.body().isEmpty()) {
                        result.setValue(Resource.error("Aucune valeur favorite enregistrée", null));
                    } else {
                        result.setValue(Resource.success(response.body()));
                    }
                } else {
                    result.setValue(Resource.error("Erreur serveur (HTTP " + response.code() + ")", null));
                }
            }

            @Override
            public void onFailure(@NonNull Call<List<InstrumentDto>> call, @NonNull Throwable t) {
                result.setValue(Resource.error("Serveur indisponible : " + t.getMessage(), null));
            }
        });

        return result;
    }

    public LiveData<Resource<Boolean>> toggleFavorite(String instrumentId, boolean currentlyFavorite) {
        MutableLiveData<Resource<Boolean>> result = new MutableLiveData<>();
        result.setValue(Resource.loading(null));

        Call<ResponseBody> call = currentlyFavorite ?
                apiService.removeFavorite(instrumentId) :
                apiService.addFavorite(instrumentId);

        call.enqueue(new Callback<ResponseBody>() {
            @Override
            public void onResponse(@NonNull Call<ResponseBody> c, @NonNull Response<ResponseBody> response) {
                if (response.isSuccessful()) {
                    result.setValue(Resource.success(!currentlyFavorite));
                } else {
                    result.setValue(Resource.error("Impossible de modifier les favoris sur le serveur", null));
                }
            }

            @Override
            public void onFailure(@NonNull Call<ResponseBody> c, @NonNull Throwable t) {
                result.setValue(Resource.error("Échec de connexion : " + t.getMessage(), null));
            }
        });

        return result;
    }
}