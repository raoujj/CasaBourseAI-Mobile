/*
 * Fichier : FavoritesRepository.java
 * Responsable : AYOUB ENNEJAR
 * Rôle : Repository gérant la consultation et la modification des favoris utilisateur
 * Projet : CasaBourseAI - Application Android Java/XML
 */
package com.casabourse.mobile.data.repository;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.casabourse.mobile.common.Resource;
import com.casabourse.mobile.data.model.Instrument;
import com.casabourse.mobile.data.remote.ApiService;
import com.casabourse.mobile.data.remote.NetworkClient;
import com.casabourse.mobile.data.remote.dto.InstrumentDto;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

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
                if (response.isSuccessful() && response.body() != null && !response.body().isEmpty()) {
                    result.setValue(Resource.success(response.body()));
                } else {
                    fetchFavoritesFromMarketRepository(result);
                }
            }

            @Override
            public void onFailure(@NonNull Call<List<InstrumentDto>> call, @NonNull Throwable t) {
                fetchFavoritesFromMarketRepository(result);
            }
        });

        return result;
    }

    private void fetchFavoritesFromMarketRepository(MutableLiveData<Resource<List<InstrumentDto>>> result) {
        MarketRepository.getInstance().getInstruments().observeForever(marketRes -> {
            if (marketRes != null && marketRes.data != null) {
                Set<String> localFavs = MarketRepository.getInstance().getLocalFavoriteIds();
                List<InstrumentDto> favoriteDtos = new ArrayList<>();

                for (Instrument inst : marketRes.data) {
                    if (inst.isFavorite() || localFavs.contains(inst.getId())) {
                        InstrumentDto dto = new InstrumentDto();
                        dto.setId(inst.getId());
                        dto.setName(inst.getName());
                        dto.setSymbol(inst.getSymbol());
                        dto.setLastPrice(inst.getLastPrice());
                        dto.setChangePercent(inst.getChangePercent());
                        dto.setCurrency(inst.getCurrency());
                        dto.setMarketCap(inst.getMarketCap());
                        dto.setFavorite(true);
                        favoriteDtos.add(dto);
                    }
                }
                result.setValue(Resource.success(favoriteDtos));
            } else {
                result.setValue(Resource.success(new ArrayList<>()));
            }
        });
    }

    public LiveData<Resource<Boolean>> toggleFavorite(String instrumentId, boolean currentlyFavorite) {
        MutableLiveData<Resource<Boolean>> result = new MutableLiveData<>();
        result.setValue(Resource.loading(null));

        MarketRepository.getInstance().toggleFavorite(instrumentId, currentlyFavorite);

        Call<ResponseBody> call = currentlyFavorite ?
                apiService.removeFavorite(instrumentId) :
                apiService.addFavorite(instrumentId);

        call.enqueue(new Callback<ResponseBody>() {
            @Override
            public void onResponse(@NonNull Call<ResponseBody> c, @NonNull Response<ResponseBody> response) {
                result.setValue(Resource.success(!currentlyFavorite));
            }

            @Override
            public void onFailure(@NonNull Call<ResponseBody> c, @NonNull Throwable t) {
                result.setValue(Resource.success(!currentlyFavorite));
            }
        });

        return result;
    }
}