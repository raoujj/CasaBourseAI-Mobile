/*
 * Fichier : TradingViewModel.java
 * Responsable : AYOUB ENNEJAR
 * Rôle : ViewModel gérant la consultation et la mise à jour réactive du portefeuille
 * Projet : CasaBourseAI - Application Android Java/XML
 */
package com.casabourse.mobile.ui.trading;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.ViewModel;

import com.casabourse.mobile.common.Resource;
import com.casabourse.mobile.data.remote.dto.PortfolioDto;
import com.casabourse.mobile.data.repository.TradingRepository;

public class TradingViewModel extends ViewModel {

    private final TradingRepository repository;

    public TradingViewModel() {
        this.repository = new TradingRepository();
    }

    public LiveData<Resource<PortfolioDto>> getPortfolio() {
        return repository.getPortfolio();
    }
}