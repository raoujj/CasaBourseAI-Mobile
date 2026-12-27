/*
 * Fichier : TradingHistoryViewModel.java
 * Responsable : AYOUB ENNEJAR
 * Rôle : ViewModel gérant la récupération de l'historique des transactions
 * Projet : CasaBourseAI - Application Android Java/XML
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