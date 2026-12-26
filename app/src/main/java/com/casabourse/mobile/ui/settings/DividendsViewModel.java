/*
 * Projet : CasaBourse AI
 * Fichier : DividendsViewModel.java
 * Description : ViewModel gérant les requêtes de dividendes par année (F9)
 * Responsable(s) :
 * - Nom Prénom
 */
package com.casabourse.mobile.ui.settings;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.ViewModel;

import com.casabourse.mobile.common.Resource;
import com.casabourse.mobile.data.remote.dto.DividendDto;
import com.casabourse.mobile.data.repository.DividendsRepository;

import java.util.List;

public class DividendsViewModel extends ViewModel {

    private final DividendsRepository repository;

    public DividendsViewModel() {
        this.repository = new DividendsRepository();
    }

    public LiveData<Resource<List<DividendDto>>> getDividendsByYear(int year) {
        return repository.getDividendsByYear(year);
    }
}