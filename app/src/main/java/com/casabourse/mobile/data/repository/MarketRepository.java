
package com.casabourse.mobile.data.repository;

import android.util.Log;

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

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MarketRepository {

    private static final String TAG = "CASABOURSE_API";

    private static MarketRepository instance;

    private MarketRepository() {
    }

    public static synchronized MarketRepository getInstance() {
        if (instance == null) {
            instance = new MarketRepository();
        }
        return instance;
    }

    private ApiService getApiService() {
        return NetworkClient.getApiService();
    }

    // ==================================================
    // GET /api/v1/instruments
    // ==================================================

    public LiveData<Resource<List<Instrument>>> getInstruments() {

        MutableLiveData<Resource<List<Instrument>>> liveData =
                new MutableLiveData<>();

        liveData.setValue(Resource.loading(null));

        Log.d(TAG, "Chargement des instruments...");

        Call<List<InstrumentDto>> request =
                getApiService().getInstruments();

        Log.d(TAG, "URL : " + request.request().url());

        request.enqueue(new Callback<List<InstrumentDto>>() {

            @Override
            public void onResponse(
                    @NonNull Call<List<InstrumentDto>> call,
                    @NonNull Response<List<InstrumentDto>> response
            ) {

                Log.d(TAG, "Réponse HTTP : " + response.code());

                if (!response.isSuccessful()) {

                    Log.e(TAG,
                            "Erreur serveur HTTP " + response.code());

                    liveData.postValue(
                            Resource.error(
                                    "Erreur serveur HTTP " + response.code(),
                                    null
                            )
                    );
                    return;
                }

                List<InstrumentDto> dtoList = response.body();

                if (dtoList == null) {

                    Log.e(TAG, "Réponse JSON vide ou null");

                    liveData.postValue(
                            Resource.error(
                                    "Réponse vide du serveur",
                                    null
                            )
                    );
                    return;
                }

                Log.d(TAG,
                        "Instruments reçus : " + dtoList.size());

                List<Instrument> instruments = new ArrayList<>();

                try {

                    for (InstrumentDto dto : dtoList) {

                        if (dto == null || dto.getId() == null) {
                            continue;
                        }

                        // NaN signifie ici "donnée absente".
                        // Ne jamais convertir un prix absent en 0.
                        double price = dto.getLastPrice() != null
                                ? dto.getLastPrice()
                                : Double.NaN;

                        double change = dto.getChangePercent() != null
                                ? dto.getChangePercent()
                                : Double.NaN;

                        Instrument instrument = new Instrument(
                                dto.getId(),
                                dto.getName() != null
                                        ? dto.getName()
                                        : "",
                                dto.getSymbol() != null
                                        ? dto.getSymbol()
                                        : "",
                                price,
                                change,
                                dto.getCurrency() != null
                                        ? dto.getCurrency()
                                        : "MAD",
                                dto.getLastUpdated() != null
                                        ? dto.getLastUpdated()
                                        : ""
                        );

                        instrument.setFavorite(
                                Boolean.TRUE.equals(dto.getFavorite())
                        );

                        if (dto.getMarketCap() != null) {
                            instrument.setMarketCap(dto.getMarketCap());
                        }

                        instruments.add(instrument);
                    }

                } catch (RuntimeException e) {

                    Log.e(TAG,
                            "Erreur de traitement des instruments",
                            e);

                    liveData.postValue(
                            Resource.error(
                                    "Erreur de traitement des données : "
                                            + e.getMessage(),
                                    null
                            )
                    );
                    return;
                }

                if (instruments.isEmpty()) {

                    Log.w(TAG,
                            "Aucun instrument disponible");

                    liveData.postValue(
                            Resource.success(instruments)
                    );

                } else {

                    Log.d(TAG,
                            "Chargement réussi : "
                                    + instruments.size()
                                    + " instruments");

                    liveData.postValue(
                            Resource.success(instruments)
                    );
                }
            }

            @Override
            public void onFailure(
                    @NonNull Call<List<InstrumentDto>> call,
                    @NonNull Throwable t
            ) {

                Log.e(
                        TAG,
                        "Erreur Retrofit GET /instruments : "
                                + call.request().url(),
                        t
                );

                String message = t.getMessage();

                if (message == null || message.isEmpty()) {
                    message = "Erreur réseau inconnue";
                }

                liveData.postValue(
                        Resource.error(
                                "Erreur API : "
                                        + t.getClass().getSimpleName()
                                        + " - " + message,
                                null
                        )
                );
            }
        });

        return liveData;
    }

    // ==================================================
    // FAVORIS
    // POST   /api/v1/favorites/{instrumentId}
    // DELETE /api/v1/favorites/{instrumentId}
    // ==================================================

    public void toggleFavorite(
            String instrumentId,
            boolean currentlyFavorite
    ) {

        if (instrumentId == null || instrumentId.isEmpty()) {

            Log.e(TAG, "Identifiant instrument invalide");
            return;
        }

        ApiService apiService = getApiService();

        Call<ResponseBody> request = currentlyFavorite
                ? apiService.removeFavorite(instrumentId)
                : apiService.addFavorite(instrumentId);

        Log.d(TAG,
                "Requête favoris : " + request.request().url());

        request.enqueue(new Callback<ResponseBody>() {

            @Override
            public void onResponse(
                    @NonNull Call<ResponseBody> call,
                    @NonNull Response<ResponseBody> response
            ) {

                if (response.isSuccessful()) {

                    Log.d(TAG,
                            "Favori confirmé par le serveur");

                    // L'interface doit ensuite rafraîchir
                    // ses favoris depuis l'API.

                } else {

                    Log.e(TAG,
                            "Erreur favoris HTTP " + response.code());

                    if (response.code() == 401) {
                        Log.w(TAG,
                                "Utilisateur non authentifié : JWT requis");
                    }
                }
            }

            @Override
            public void onFailure(
                    @NonNull Call<ResponseBody> call,
                    @NonNull Throwable t
            ) {

                Log.e(
                        TAG,
                        "Erreur Retrofit favoris : "
                                + call.request().url(),
                        t
                );
            }
        });
    }
}
