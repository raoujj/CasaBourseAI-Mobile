/*
 * Fichier : FavoritesViewModel.java
 * Responsable : AYOUB ENNEJAR
 * Rôle : ViewModel gérant la liste des favoris et la bascule dynamique d'étoile
 * Projet : CasaBourseAI - Application Android Java/XML
 */
package com.casabourse.mobile.ui.favorites;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.Transformations;
import androidx.lifecycle.ViewModel;

import com.casabourse.mobile.common.Resource;
import com.casabourse.mobile.data.model.Instrument;
import com.casabourse.mobile.data.remote.dto.InstrumentDto;
import com.casabourse.mobile.data.repository.FavoritesRepository;

import java.util.ArrayList;
import java.util.List;

public class FavoritesViewModel extends ViewModel {

    private final FavoritesRepository repository;

    public FavoritesViewModel() {
        this.repository = new FavoritesRepository();
    }

    public LiveData<Resource<List<Instrument>>> getFavorites() {
        return Transformations.map(repository.getFavorites(), resource -> {
            if (resource == null) return Resource.loading(null);

            if (resource.status == Resource.Status.SUCCESS && resource.data != null) {
                List<Instrument> list = new ArrayList<>();
                for (InstrumentDto dto : resource.data) {
                    Instrument inst = new Instrument(
                            dto.getId(),
                            dto.getName() != null ? dto.getName() : "",
                            dto.getSymbol() != null ? dto.getSymbol() : "",
                            dto.getLastPrice() != null ? dto.getLastPrice() : 0.0,
                            dto.getChangePercent() != null ? dto.getChangePercent() : 0.0,
                            dto.getCurrency() != null ? dto.getCurrency() : "MAD",
                            dto.getLastUpdated() != null ? dto.getLastUpdated() : ""
                    );
                    inst.setFavorite(true);
                    if (dto.getMarketCap() != null) inst.setMarketCap(dto.getMarketCap());
                    list.add(inst);
                }
                return Resource.success(list);
            } else if (resource.status == Resource.Status.ERROR) {
                return Resource.error(resource.message != null ? resource.message : "Erreur de chargement", null);
            } else {
                return Resource.loading(null);
            }
        });
    }

    public void toggleFavorite(Instrument instrument) {
        if (instrument != null) {
            repository.toggleFavorite(instrument.getId(), instrument.isFavorite());
        }
    }
}