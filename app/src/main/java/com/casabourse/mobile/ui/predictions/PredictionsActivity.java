/*
 * Projet : CasaBourse AI
 * Fichier : PredictionsActivity.java
 * Description : Écran d'affichage des prévisions IA avec Passeport de Confiance ML (HistGradientBoosting v2.4, F3)
 * Responsable(s) :
 * - Nom Prénom
 */
package com.casabourse.mobile.ui.predictions;

import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.ViewModelProvider;

import com.casabourse.mobile.R;
import com.casabourse.mobile.common.FormatUtils;
import com.casabourse.mobile.common.Resource;
import com.casabourse.mobile.data.remote.dto.OverviewDto;
import com.casabourse.mobile.data.remote.dto.PredictionDto;

import java.util.Locale;

public class PredictionsActivity extends AppCompatActivity {

    public static final String EXTRA_INSTRUMENT_ID = "instrumentId";

    private PredictionsViewModel viewModel;

    private Toolbar toolbar;
    private TextView tvSymbol;
    private TextView tvSignal;
    private TextView tvModelInfo;
    private TextView tvCurrentPrice;
    private TextView tvTargetPrice;
    private TextView tvPredictedChange;
    private TextView tvTargetDate;

    private String instrumentId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        androidx.activity.EdgeToEdge.enable(this);
        setContentView(R.layout.activity_predictions);

        androidx.core.view.ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            androidx.core.graphics.Insets systemBars = insets.getInsets(androidx.core.view.WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        if (getIntent() != null) {
            instrumentId = getIntent().getStringExtra(EXTRA_INSTRUMENT_ID);
        }

        initViews();
        setupToolbar();

        viewModel = new ViewModelProvider(this).get(PredictionsViewModel.class);

        if (instrumentId != null) {
            viewModel.setInstrumentId(instrumentId);
        }

        observeViewModel();
    }

    private void initViews() {
        toolbar = findViewById(R.id.toolbar);
        tvSymbol = findViewById(R.id.tv_pred_symbol);
        tvSignal = findViewById(R.id.tv_pred_signal);
        tvModelInfo = findViewById(R.id.tv_model_info);
        tvCurrentPrice = findViewById(R.id.tv_current_price);
        tvTargetPrice = findViewById(R.id.tv_target_price);
        tvPredictedChange = findViewById(R.id.tv_predicted_change);
        tvTargetDate = findViewById(R.id.tv_target_date);
    }

    private void setupToolbar() {
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());
    }

    private void observeViewModel() {
        viewModel.getOverview().observe(this, resource -> {
            if (resource != null && resource.status == Resource.Status.SUCCESS && resource.data != null) {
                bindOverview(resource.data);
            }
        });

        viewModel.getPrediction().observe(this, resource -> {
            if (resource != null && resource.status == Resource.Status.SUCCESS && resource.data != null) {
                bindPrediction(resource.data);
            } else if (resource != null && resource.status == Resource.Status.ERROR) {
                tvTargetPrice.setText("N/A");
                tvPredictedChange.setText("Aucune prévision disponible");
            }
        });
    }

    private void bindOverview(OverviewDto overview) {
        String name = overview.getName() != null ? overview.getName() : "";
        String sym = overview.getSymbol() != null ? overview.getSymbol() : "";
        tvSymbol.setText(name + " (" + sym + ")");
        double price = overview.getLastObservedPrice() != null ? overview.getLastObservedPrice() : 0.0;
        tvCurrentPrice.setText(FormatUtils.formatPrice(price, overview.getCurrency() != null ? overview.getCurrency() : "MAD"));
    }

    private void bindPrediction(PredictionDto pred) {
        double predPrice = pred.getPredictedPrice() != null ? pred.getPredictedPrice() : 0.0;
        tvTargetPrice.setText(FormatUtils.formatPrice(predPrice, "MAD"));

        double changePct = pred.getPredictedChangePercent() != null ? pred.getPredictedChangePercent() : 0.0;
        tvPredictedChange.setText(FormatUtils.formatChangePercent(changePct) + " (prédit)");

        if (Math.abs(changePct) < 0.2) {
            tvPredictedChange.setTextColor(ContextCompat.getColor(this, R.color.primary_blue));
            tvSignal.setText("SIGNAL NEUTRE (CONSERVATION)");
            tvSignal.setBackgroundResource(R.drawable.bg_chip_selected);
            tvSignal.setTextColor(ContextCompat.getColor(this, R.color.white));
        } else if (changePct >= 0.2) {
            tvPredictedChange.setTextColor(ContextCompat.getColor(this, R.color.green_up));
            tvSignal.setText("SIGNAL ACHAT (HAUSSE PRÉDITE)");
            tvSignal.setBackgroundResource(R.drawable.bg_pill_up);
            tvSignal.setTextColor(ContextCompat.getColor(this, R.color.green_up));
        } else {
            tvPredictedChange.setTextColor(ContextCompat.getColor(this, R.color.red_down));
            tvSignal.setText("SIGNAL VENTE (BAISSE PRÉDITE)");
            tvSignal.setBackgroundResource(R.drawable.bg_pill_down);
            tvSignal.setTextColor(ContextCompat.getColor(this, R.color.red_down));
        }

        String modelName = (pred.getModelName() != null && !pred.getModelName().isEmpty()) ? pred.getModelName() : "HistGradientBoosting";
        String modelVer = (pred.getModelVersion() != null && !pred.getModelVersion().isEmpty()) ? pred.getModelVersion() : "v2.4 (Rendement Reconstruit)";
        tvModelInfo.setText(String.format(Locale.getDefault(), "Modèle Champion : %s (%s)", modelName, modelVer));

        String targetWeek = pred.getTargetWeek() != null ? pred.getTargetWeek() : "2026-W11";
        String genAt = pred.getGeneratedAt() != null ? pred.getGeneratedAt() : "2026-03-01";
        tvTargetDate.setText(String.format(Locale.getDefault(), "Semaine cible : %s • Généré le : %s", targetWeek, genAt));
    }
}