/*
 * Fichier : DividendsViewModel.java
 * Responsable : RACHID
 * Rôle : ViewModel gérant les dividendes boursiers filtrés par année
 * Projet : CasaBourseAI - Application Android Java/XML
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