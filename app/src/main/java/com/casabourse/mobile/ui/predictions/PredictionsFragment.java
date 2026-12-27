/*
 * Fichier : PredictionsFragment.java
 * Responsable : AYOUB ENNEJAR
 * Rôle : Fragment réutilisable des prédictions IA d'une action
 * Projet : CasaBourseAI - Application Android Java/XML
 */
package com.casabourse.mobile.ui.predictions;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.casabourse.mobile.R;
import com.casabourse.mobile.common.FormatUtils;
import com.casabourse.mobile.data.remote.dto.PredictionDto;

public class PredictionsFragment extends Fragment {

    private static final String ARG_INSTRUMENT_ID = "instrument_id";

    private PredictionsViewModel viewModel;

    private ImageView btnBack;
    private TextView tvSymbol;
    private TextView tvSignalBadge;
    private TextView tvModelVersion;

    private TextView tvTargetPrice;
    private TextView tvExpectedReturn;
    private ProgressBar pbConfidence;
    private TextView tvConfidenceScore;
    private TextView tvRationale;

    public static PredictionsFragment newInstance(String instrumentId) {
        PredictionsFragment fragment = new PredictionsFragment();
        Bundle args = new Bundle();
        args.putString(ARG_INSTRUMENT_ID, instrumentId);
        fragment.setArguments(args);
        return fragment;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_predictions, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(this).get(PredictionsViewModel.class);

        initViews(view);

        btnBack.setOnClickListener(v -> {
            if (getParentFragmentManager() != null) {
                getParentFragmentManager().popBackStack();
            }
        });

        if (getArguments() != null) {
            String instrumentId = getArguments().getString(ARG_INSTRUMENT_ID);
            viewModel.setInstrumentId(instrumentId);
        }

        observeViewModel();
    }

    private void initViews(View view) {
        btnBack = view.findViewById(R.id.btn_back_pred);
        tvSymbol = view.findViewById(R.id.tv_instrument_symbol_pred);
        tvSignalBadge = view.findViewById(R.id.tv_signal_badge);
        tvModelVersion = view.findViewById(R.id.tv_model_version);

        tvTargetPrice = view.findViewById(R.id.tv_target_price);
        tvExpectedReturn = view.findViewById(R.id.tv_expected_return);
        pbConfidence = view.findViewById(R.id.pb_confidence);
        tvConfidenceScore = view.findViewById(R.id.tv_confidence_score);
        tvRationale = view.findViewById(R.id.tv_rationale);
    }

    private void observeViewModel() {
        viewModel.getOverview().observe(getViewLifecycleOwner(), resource -> {
            if (resource != null && resource.data != null) {
                tvSymbol.setText(resource.data.getName() + " (" + resource.data.getSymbol() + ")");
            }
        });

        viewModel.getPrediction().observe(getViewLifecycleOwner(), resource -> {
            if (resource != null && resource.data != null) {
                bindPrediction(resource.data);
            }
        });
    }

    private void bindPrediction(PredictionDto pred) {
        double predPrice = pred.getPredictedPrice() != null ? pred.getPredictedPrice() : 0.0;
        tvTargetPrice.setText(FormatUtils.formatPrice(predPrice, "MAD"));

        double changePct = pred.getPredictedChangePercent() != null ? pred.getPredictedChangePercent() : 0.0;
        tvExpectedReturn.setText(FormatUtils.formatChangePercent(changePct));

        if (changePct >= 0) {
            tvSignalBadge.setBackgroundResource(R.drawable.bg_pill_up);
            tvSignalBadge.setTextColor(ContextCompat.getColor(requireContext(), R.color.green_up));
            tvExpectedReturn.setTextColor(ContextCompat.getColor(requireContext(), R.color.green_up));
            tvSignalBadge.setText("HAUSSE");
        } else {
            tvSignalBadge.setBackgroundResource(R.drawable.bg_pill_down);
            tvSignalBadge.setTextColor(ContextCompat.getColor(requireContext(), R.color.red_down));
            tvExpectedReturn.setTextColor(ContextCompat.getColor(requireContext(), R.color.red_down));
            tvSignalBadge.setText("BAISSE");
        }

        tvModelVersion.setText("Modèle : " + (pred.getModelName() != null ? pred.getModelName() : "ML Engine") + " (" + (pred.getModelVersion() != null ? pred.getModelVersion() : "v1") + ")");
        tvRationale.setText("Semaine cible : " + (pred.getTargetWeek() != null ? pred.getTargetWeek() : "N/A") + " (Prévision issue du modèle PyTorch C# ASP.NET Core)");
        pbConfidence.setProgress(85);
        tvConfidenceScore.setText("85%");
    }
}