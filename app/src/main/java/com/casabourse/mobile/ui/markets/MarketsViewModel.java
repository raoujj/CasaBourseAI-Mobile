/*
 * Fichier : MarketsViewModel.java
 * Responsable : ALI RAOUJ
 * Rôle : ViewModel gérant le filtrage réactif et la recherche de la liste des marchés
 * Projet : CasaBourseAI - Application Android Java/XML
 */
package com.casabourse.mobile.ui.markets;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.casabourse.mobile.common.Resource;
import com.casabourse.mobile.data.model.Instrument;
import com.casabourse.mobile.data.repository.MarketRepository;

import java.util.ArrayList;
import java.util.List;

public class MarketsViewModel extends ViewModel {

    public enum FilterType {
        ALL,
        GAINERS,
        LOSERS
    }

    private final MarketRepository repository;
    private final MediatorLiveData<Resource<List<Instrument>>> filteredInstruments = new MediatorLiveData<>();
    private final MutableLiveData<String> searchQuery = new MutableLiveData<>("");
    private final MutableLiveData<FilterType> currentFilter = new MutableLiveData<>(FilterType.ALL);
    private LiveData<Resource<List<Instrument>>> repositorySource;

    public MarketsViewModel() {
        this.repository = MarketRepository.getInstance();

        filteredInstruments.addSource(searchQuery, query -> {
            if (repositorySource != null && repositorySource.getValue() != null) {
                applyFilterAndSearch(repositorySource.getValue());
            }
        });

        filteredInstruments.addSource(currentFilter, filter -> {
            if (repositorySource != null && repositorySource.getValue() != null) {
                applyFilterAndSearch(repositorySource.getValue());
            }
        });

        loadInstruments();
    }

    public void loadInstruments() {
        if (repositorySource != null) {
            filteredInstruments.removeSource(repositorySource);
        }

        repositorySource = repository.getInstruments();

        filteredInstruments.addSource(repositorySource, resource -> {
            applyFilterAndSearch(resource);
        });
    }

    private void applyFilterAndSearch(Resource<List<Instrument>> resource) {
        if (resource == null) return;

        if (resource.status != Resource.Status.SUCCESS || resource.data == null) {
            filteredInstruments.setValue(resource);
            return;
        }

        String query = searchQuery.getValue() != null ? searchQuery.getValue().trim().toLowerCase() : "";
        FilterType filter = currentFilter.getValue() != null ? currentFilter.getValue() : FilterType.ALL;

        List<Instrument> filteredList = new ArrayList<>();
        for (Instrument inst : resource.data) {
            boolean matchesSearch = query.isEmpty() ||
                    inst.getSymbol().toLowerCase().contains(query) ||
                    inst.getName().toLowerCase().contains(query);

            boolean matchesFilter = true;
            if (filter == FilterType.GAINERS) {
                matchesFilter = inst.getChangePercent() > 0;
            } else if (filter == FilterType.LOSERS) {
                matchesFilter = inst.getChangePercent() < 0;
            }

            if (matchesSearch && matchesFilter) {
                filteredList.add(inst);
            }
        }

        filteredInstruments.setValue(Resource.success(filteredList));
    }

    public LiveData<Resource<List<Instrument>>> getInstruments() {
        return filteredInstruments;
    }

    public void setSearchQuery(String query) {
        searchQuery.setValue(query);
    }

    public void setFilter(FilterType filter) {
        currentFilter.setValue(filter);
    }

    public void toggleFavorite(Instrument instrument) {
        if (instrument != null) {
            repository.toggleFavorite(instrument.getId(), instrument.isFavorite());
            loadInstruments();
        }
    }
}