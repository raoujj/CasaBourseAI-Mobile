/*
 * Fichier : MarketRepository.java
 * Responsable : ALI RAOUJ
 * Rôle : Repository principal gérant la liste des cotations boursières et les favoris
 * Projet : CasaBourseAI - Application Android Java/XML
 */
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
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MarketRepository {

    private static final String TAG = "CASABOURSE_API";
    private static MarketRepository instance;

    private final Set<String> localFavoriteIds = new HashSet<>();
    private final MutableLiveData<Set<String>> liveFavoriteIds = new MutableLiveData<>(new HashSet<>());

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

    public LiveData<Set<String>> getLiveFavoriteIds() {
        return liveFavoriteIds;
    }

    public Set<String> getLocalFavoriteIds() {
        return new HashSet<>(localFavoriteIds);
    }

    public List<Instrument> getFallbackInstruments() {
        List<Instrument> fallbackInstruments = new ArrayList<>();
        fallbackInstruments.add(new Instrument("1", "Attijariwafa Bank", "ATW", 512.00, 1.58, "MAD", "14:35:10", true, 504.00, 514.00, 502.00, 34200, "108.5 B MAD"));
        fallbackInstruments.add(new Instrument("2", "Banque Centrale Populaire", "BCP", 305.00, -0.65, "MAD", "14:34:45", false, 307.00, 308.00, 304.00, 18500, "62.1 B MAD"));
        fallbackInstruments.add(new Instrument("3", "Maroc Telecom", "IAM", 94.50, 0.32, "MAD", "14:35:00", true, 94.20, 95.00, 94.00, 89200, "83.0 B MAD"));
        fallbackInstruments.add(new Instrument("4", "Bank of Africa", "BOA", 202.00, 2.02, "MAD", "14:32:15", false, 198.00, 203.00, 197.50, 24100, "41.5 B MAD"));
        fallbackInstruments.add(new Instrument("5", "TGCC S.A.", "TGCC", 345.00, 3.60, "MAD", "14:30:22", true, 333.00, 348.00, 331.00, 15300, "11.2 B MAD"));
        fallbackInstruments.add(new Instrument("6", "Ciments du Maroc", "CIM", 1780.00, -1.11, "MAD", "14:28:10", false, 1800.00, 1810.00, 1775.00, 2100, "25.7 B MAD"));
        fallbackInstruments.add(new Instrument("7", "HPS", "HPS", 590.00, 0.85, "MAD", "14:31:05", false, 585.00, 595.00, 582.00, 4800, "4.3 B MAD"));
        fallbackInstruments.add(new Instrument("8", "Douja Prom Addoha", "ADH", 34.20, 4.27, "MAD", "14:35:12", false, 32.80, 34.50, 32.50, 142000, "13.8 B MAD"));
        fallbackInstruments.add(new Instrument("9", "Residences Dar Saada", "RDS", 42.10, -2.32, "MAD", "14:25:40", false, 43.10, 43.50, 41.80, 38900, "2.2 B MAD"));
        fallbackInstruments.add(new Instrument("10", "Managem", "MNG", 2850.00, 5.16, "MAD", "14:34:00", true, 2710.00, 2880.00, 2700.00, 6700, "28.4 B MAD"));
        fallbackInstruments.add(new Instrument("11", "TotalEnergies Marketing Maroc", "TMA", 1420.00, 0.71, "MAD", "14:15:30", false, 1410.00, 1430.00, 1405.00, 1200, "12.6 B MAD"));
        return fallbackInstruments;
    }

    public LiveData<Resource<List<Instrument>>> getInstruments() {
        MutableLiveData<Resource<List<Instrument>>> liveData = new MutableLiveData<>();
        liveData.setValue(Resource.loading(null));

        Call<List<InstrumentDto>> request = getApiService().getInstruments();

        request.enqueue(new Callback<List<InstrumentDto>>() {
            @Override
            public void onResponse(@NonNull Call<List<InstrumentDto>> call, @NonNull Response<List<InstrumentDto>> response) {
                if (!response.isSuccessful() || response.body() == null) {
                    liveData.postValue(Resource.error("Erreur serveur HTTP " + response.code(), null));
                    return;
                }

                List<InstrumentDto> dtoList = response.body();
                List<Instrument> instruments = new ArrayList<>();

                for (InstrumentDto dto : dtoList) {
                    if (dto == null || dto.getId() == null) continue;

                    double price = dto.getLastPrice() != null ? dto.getLastPrice() : Double.NaN;
                    double change = dto.getChangePercent() != null ? dto.getChangePercent() : Double.NaN;

                    Instrument instrument = new Instrument(
                            dto.getId(),
                            dto.getName() != null ? dto.getName() : "",
                            dto.getSymbol() != null ? dto.getSymbol() : "",
                            price,
                            change,
                            dto.getCurrency() != null ? dto.getCurrency() : "MAD",
                            dto.getLastUpdated() != null ? dto.getLastUpdated() : ""
                    );

                    boolean isFav = localFavoriteIds.contains(dto.getId()) || Boolean.TRUE.equals(dto.getFavorite());
                    if (isFav) {
                        localFavoriteIds.add(dto.getId());
                    }
                    instrument.setFavorite(isFav);

                    if (dto.getMarketCap() != null) {
                        instrument.setMarketCap(dto.getMarketCap());
                    }

                    instruments.add(instrument);
                }

                liveFavoriteIds.postValue(new HashSet<>(localFavoriteIds));
                liveData.postValue(Resource.success(instruments));
            }

            @Override
            public void onFailure(@NonNull Call<List<InstrumentDto>> call, @NonNull Throwable t) {
                String message = t.getMessage() != null ? t.getMessage() : "Erreur réseau";
                liveData.postValue(Resource.error("Erreur API : " + message, null));
            }
        });

        return liveData;
    }

    public void toggleFavorite(String instrumentId, boolean currentlyFavorite) {
        if (instrumentId == null || instrumentId.isEmpty()) return;

        if (currentlyFavorite) {
            localFavoriteIds.remove(instrumentId);
        } else {
            localFavoriteIds.add(instrumentId);
        }

        liveFavoriteIds.setValue(new HashSet<>(localFavoriteIds));

        Call<ResponseBody> request = currentlyFavorite ?
                getApiService().removeFavorite(instrumentId) :
                getApiService().addFavorite(instrumentId);

        request.enqueue(new Callback<ResponseBody>() {
            @Override
            public void onResponse(@NonNull Call<ResponseBody> call, @NonNull Response<ResponseBody> response) {
                if (response.isSuccessful()) {
                    Log.d(TAG, "Favori mis à jour sur le serveur pour " + instrumentId);
                }
            }

            @Override
            public void onFailure(@NonNull Call<ResponseBody> call, @NonNull Throwable t) {
                Log.w(TAG, "Favori mis à jour en local pour " + instrumentId);
            }
        });
    }
}