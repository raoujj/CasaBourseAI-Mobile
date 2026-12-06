/*
 * Projet : CasaBourse AI
 * Fichier : MoreFragment.java
 * Description : Fragment Plus / Paramètres offrant l'accès à l'historique des dividendes (F9)
 * Responsable(s) :
 * - Nom Prénom
 */
package com.casabourse.mobile.ui.settings;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.casabourse.mobile.R;
import com.google.android.material.card.MaterialCardView;

public class MoreFragment extends Fragment {

    private SettingsViewModel viewModel;
    private MaterialCardView cardDividends;

    public static MoreFragment newInstance() {
        return new MoreFragment();
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_more, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(this).get(SettingsViewModel.class);

        cardDividends = view.findViewById(R.id.card_dividends);
        if (cardDividends != null) {
            cardDividends.setOnClickListener(v -> {
                Intent intent = new Intent(requireContext(), DividendsActivity.class);
                intent.putExtra(DividendsActivity.EXTRA_SELECTED_YEAR, 2026);
                startActivity(intent);
            });
        }
    }
}