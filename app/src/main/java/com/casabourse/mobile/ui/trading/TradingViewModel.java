/*
 * Projet : CasaBourse AI
 * Fichier : TradingViewModel.java
 * Description : ViewModel gérant les données du portefeuille de trading connecté à l'API C# ASP.NET Core (F5)
 * Responsable(s) :
 * - Nom Prénom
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