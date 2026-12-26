/*
 * Projet : CasaBourse AI
 * Fichier : HeatmapViewModel.java
 * Description : ViewModel gérant la liste d'instruments et les calculs de Largeur du Marché pour la Heatmap
 * Responsable(s) :
 * - Nom Prénom
 */
package com.casabourse.mobile.ui.markets;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;
import androidx.lifecycle.ViewModel;

import com.casabourse.mobile.common.MarketBreadthCalculator;
import com.casabourse.mobile.common.Resource;
import com.casabourse.mobile.data.model.Instrument;
import com.casabourse.mobile.data.repository.MarketRepository;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class HeatmapViewModel extends ViewModel {

    public enum SortType { ALL, GAINERS, LOSERS, ALPHA }

    private final MarketRepository repository;
    private final MutableLiveData<SortType> sortTypeLiveData = new MutableLiveData<>(SortType.ALL);
    private final LiveData<Resource<List<Instrument>>> rawInstrumentsResource;
    private final LiveData<Resource<List<Instrument>>> sortedInstrumentsResource;
    private final LiveData<MarketBreadthCalculator.BreadthResult> breadthResultLiveData;

    public HeatmapViewModel() {
        this.repository = MarketRepository.getInstance();

        rawInstrumentsResource = repository.getInstruments();

        sortedInstrumentsResource = Transformations.map(rawInstrumentsResource, resource -> {
            if (resource == null || resource.data == null) return resource;

            List<Instrument> filtered = new ArrayList<>();
            SortType currentSort = sortTypeLiveData.getValue() != null ? sortTypeLiveData.getValue() : SortType.ALL;

            for (Instrument inst : resource.data) {
                double change = inst.getChangePercent();
                if (currentSort == SortType.GAINERS && change <= 0) continue;
                if (currentSort == SortType.LOSERS && change >= 0) continue;
                filtered.add(inst);
            }

            if (currentSort == SortType.ALPHA) {
                Collections.sort(filtered, (a, b) -> a.getSymbol().compareToIgnoreCase(b.getSymbol()));
            } else if (currentSort == SortType.GAINERS) {
                Collections.sort(filtered, (a, b) -> Double.compare(b.getChangePercent(), a.getChangePercent()));
            } else if (currentSort == SortType.LOSERS) {
                Collections.sort(filtered, (a, b) -> Double.compare(a.getChangePercent(), b.getChangePercent()));
            }

            return Resource.success(filtered);
        });

        breadthResultLiveData = Transformations.map(rawInstrumentsResource, resource -> {
            if (resource != null && resource.data != null) {
                return MarketBreadthCalculator.calculate(resource.data);
            }
            return MarketBreadthCalculator.calculate(Collections.emptyList());
        });
    }

    public void setSortType(SortType sortType) {
        sortTypeLiveData.setValue(sortType);
    }

    public LiveData<Resource<List<Instrument>>> getSortedInstruments() {
        return sortedInstrumentsResource;
    }

    public LiveData<MarketBreadthCalculator.BreadthResult> getBreadthResult() {
        return breadthResultLiveData;
    }
}