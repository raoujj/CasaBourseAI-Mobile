/*
 * Projet : CasaBourse AI
 * Fichier : PredictionsViewModel.java
 * Description : ViewModel gérant la récupération des prévisions algorithmiques en temps réel depuis l'API ASP.NET Core
 * Responsable(s) :
 * - Nom Prénom
 */
package com.casabourse.mobile.ui.predictions;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;
import androidx.lifecycle.ViewModel;

import com.casabourse.mobile.common.Resource;
import com.casabourse.mobile.data.remote.dto.OverviewDto;
import com.casabourse.mobile.data.remote.dto.PredictionDto;
import com.casabourse.mobile.data.repository.PredictionRepository;
import com.casabourse.mobile.data.repository.StockDetailsRepository;

public class PredictionsViewModel extends ViewModel {

    private final PredictionRepository predictionRepository;
    private final StockDetailsRepository stockRepository;

    private final MutableLiveData<String> instrumentIdLiveData = new MutableLiveData<>();

    private final LiveData<Resource<PredictionDto>> predictionResource;
    private final LiveData<Resource<OverviewDto>> overviewResource;

    public PredictionsViewModel() {
        this.predictionRepository = new PredictionRepository();
        this.stockRepository = new StockDetailsRepository();

        predictionResource = Transformations.switchMap(instrumentIdLiveData, id ->
                predictionRepository.getLatestPrediction(id, "WEEKLY")
        );

        overviewResource = Transformations.switchMap(instrumentIdLiveData, id ->
                stockRepository.getOverview(id)
        );
    }

    public void setInstrumentId(String id) {
        if (id != null && !id.equals(instrumentIdLiveData.getValue())) {
            instrumentIdLiveData.setValue(id);
        }
    }

    public LiveData<Resource<PredictionDto>> getPrediction() {
        return predictionResource;
    }

    public LiveData<Resource<OverviewDto>> getOverview() {
        return overviewResource;
    }
}