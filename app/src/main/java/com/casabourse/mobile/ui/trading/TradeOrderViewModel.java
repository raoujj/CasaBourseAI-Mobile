/*
 * Projet : CasaBourse AI
 * Fichier : TradeOrderViewModel.java
 * Description : ViewModel gérant les données et l'exécution d'un ordre de trading (F6)
 * Responsable(s) :
 * - Nom Prénom
 */
package com.casabourse.mobile.ui.trading;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.ViewModel;

import com.casabourse.mobile.common.Resource;
import com.casabourse.mobile.data.remote.dto.OverviewDto;
import com.casabourse.mobile.data.remote.dto.PortfolioDto;
import com.casabourse.mobile.data.remote.dto.TradeOrderDto;
import com.casabourse.mobile.data.repository.StockDetailsRepository;
import com.casabourse.mobile.data.repository.TradingRepository;

public class TradeOrderViewModel extends ViewModel {

    private final StockDetailsRepository stockRepository;
    private final TradingRepository tradingRepository;

    public TradeOrderViewModel() {
        this.stockRepository = new StockDetailsRepository();
        this.tradingRepository = new TradingRepository();
    }

    public LiveData<Resource<OverviewDto>> getOverview(String instrumentId) {
        return stockRepository.getOverview(instrumentId);
    }

    public LiveData<Resource<PortfolioDto>> getPortfolio() {
        return tradingRepository.getPortfolio();
    }

    public LiveData<Resource<TradeOrderDto>> submitTradeOrder(String instrumentId, String orderType, int quantity) {
        return tradingRepository.submitTradeOrder(instrumentId, orderType, quantity);
    }
}