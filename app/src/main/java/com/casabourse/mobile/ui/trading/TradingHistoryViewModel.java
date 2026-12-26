/*
 * Projet : CasaBourse AI
 * Fichier : TradingHistoryViewModel.java
 * Description : ViewModel gérant la liste d'historique des ordres simulés (F7)
 * Responsable(s) :
 * - Nom Prénom
 */
package com.casabourse.mobile.ui.trading;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.ViewModel;

import com.casabourse.mobile.common.Resource;
import com.casabourse.mobile.data.remote.dto.TradeOrderDto;
import com.casabourse.mobile.data.repository.TradingRepository;

import java.util.List;

public class TradingHistoryViewModel extends ViewModel {

    private final TradingRepository repository;

    public TradingHistoryViewModel() {
        this.repository = new TradingRepository();
    }

    public LiveData<Resource<List<TradeOrderDto>>> getTradeOrders() {
        return repository.getTradeOrders();
    }
}