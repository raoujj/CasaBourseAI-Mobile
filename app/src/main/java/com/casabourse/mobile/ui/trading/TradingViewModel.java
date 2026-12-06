/*
 * Projet : CasaBourse AI
 * Fichier : TradingViewModel.java
 * Description : ViewModel gérant les données du portefeuille de trading connecté à l'API C# ASP.NET Core
 * Responsable(s) :
 * - Nom Prénom
 */
package com.casabourse.mobile.ui.trading;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.Transformations;
import androidx.lifecycle.ViewModel;

import com.casabourse.mobile.common.Resource;
import com.casabourse.mobile.data.model.PortfolioSummary;
import com.casabourse.mobile.data.remote.dto.PortfolioDto;
import com.casabourse.mobile.data.repository.TradingRepository;

public class TradingViewModel extends ViewModel {

    private final TradingRepository repository;

    public TradingViewModel() {
        this.repository = new TradingRepository();
    }

    public LiveData<Resource<PortfolioSummary>> getPortfolioSummary() {
        return Transformations.map(repository.getPortfolio(), resource -> {
            if (resource == null) return Resource.loading(null);

            if (resource.status == Resource.Status.SUCCESS && resource.data != null) {
                PortfolioDto dto = resource.data;
                PortfolioSummary summary = new PortfolioSummary(
                        dto.getTotalValue() != null ? dto.getTotalValue() : 0.0,
                        dto.getInvestedValue() != null ? dto.getInvestedValue() : 0.0,
                        dto.getCashBalance() != null ? dto.getCashBalance() : 0.0,
                        dto.getDailyPnl() != null ? dto.getDailyPnl() : 0.0,
                        dto.getDailyPnlPercent() != null ? dto.getDailyPnlPercent() : 0.0,
                        dto.getCurrency() != null ? dto.getCurrency() : "MAD"
                );
                return Resource.success(summary);
            } else if (resource.status == Resource.Status.ERROR) {
                return Resource.error(resource.message != null ? resource.message : "Erreur de chargement du portefeuille", null);
            } else {
                return Resource.loading(null);
            }
        });
    }
}