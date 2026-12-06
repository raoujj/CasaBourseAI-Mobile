/*
 * Projet : CasaBourse AI
 * Fichier : StockDetailsViewModel.java
 * Description : ViewModel gérant les données de la fiche détaillée exclusivement chargées via l'API C# ASP.NET Core
 * Responsable(s) :
 * - Nom Prénom
 */
package com.casabourse.mobile.ui.details;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;
import androidx.lifecycle.ViewModel;

import com.casabourse.mobile.common.Resource;
import com.casabourse.mobile.data.remote.dto.OverviewDto;
import com.casabourse.mobile.data.remote.dto.PredictionDto;
import com.casabourse.mobile.data.remote.dto.PredictionEvaluationDto;
import com.casabourse.mobile.data.remote.dto.PriceHistoryDto;
import com.casabourse.mobile.data.remote.dto.StatisticsDto;
import com.casabourse.mobile.data.repository.PredictionRepository;
import com.casabourse.mobile.data.repository.StockDetailsRepository;

import java.util.List;

public class StockDetailsViewModel extends ViewModel {

    private final StockDetailsRepository stockRepository;
    private final PredictionRepository predictionRepository;

    private final MutableLiveData<String> instrumentIdLiveData = new MutableLiveData<>();

    private final LiveData<Resource<OverviewDto>> overviewResource;
    private final LiveData<Resource<List<PriceHistoryDto>>> priceHistoryResource;
    private final LiveData<Resource<StatisticsDto>> statisticsResource;
    private final LiveData<Resource<PredictionDto>> predictionResource;
    private final LiveData<Resource<List<PredictionEvaluationDto>>> evaluationsResource;

    public StockDetailsViewModel() {
        this.stockRepository = new StockDetailsRepository();
        this.predictionRepository = new PredictionRepository();

        overviewResource = Transformations.switchMap(instrumentIdLiveData, id ->
                stockRepository.getOverview(id)
        );

        priceHistoryResource = Transformations.switchMap(instrumentIdLiveData, id ->
                stockRepository.getPriceHistory(id, "WEEKLY")
        );

        statisticsResource = Transformations.switchMap(instrumentIdLiveData, id ->
                stockRepository.getStatistics(id, "WEEKLY")
        );

        predictionResource = Transformations.switchMap(instrumentIdLiveData, id ->
                predictionRepository.getLatestPrediction(id, "WEEKLY")
        );

        evaluationsResource = Transformations.switchMap(instrumentIdLiveData, id ->
                stockRepository.getPredictionEvaluations(id, "WEEKLY")
        );
    }

    public void setInstrumentId(String id) {
        if (id != null && !id.equals(instrumentIdLiveData.getValue())) {
            instrumentIdLiveData.setValue(id);
        }
    }

    public void retry() {
        String currentId = instrumentIdLiveData.getValue();
        if (currentId != null) {
            instrumentIdLiveData.setValue(currentId);
        }
    }

    public LiveData<Resource<OverviewDto>> getOverview() { return overviewResource; }
    public LiveData<Resource<List<PriceHistoryDto>>> getPriceHistory() { return priceHistoryResource; }
    public LiveData<Resource<StatisticsDto>> getStatistics() { return statisticsResource; }
    public LiveData<Resource<PredictionDto>> getPrediction() { return predictionResource; }
    public LiveData<Resource<List<PredictionEvaluationDto>>> getEvaluations() { return evaluationsResource; }
}