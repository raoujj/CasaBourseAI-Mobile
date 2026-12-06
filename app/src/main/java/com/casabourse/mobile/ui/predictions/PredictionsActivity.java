/*
 * Projet : CasaBourse AI
 * Fichier : PredictionsActivity.java
 * Description : Écran d'affichage des prévisions algorithmiques connectées à l'API C# ASP.NET Core (F3)
 * Responsable(s) :
 * - Nom Prénom
 */
package com.casabourse.mobile.ui.predictions;

import android.content.res.ColorStateList;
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
                tvPredictedChange.setText("Aucune prévision disponible pour cet instrument");
            }
        });
    }

    private void bindOverview(OverviewDto overview) {
        tvSymbol.setText((overview.getName() != null ? overview.getName() : "") + " (" + (overview.getSymbol() != null ? overview.getSymbol() : "") + ")");
        double price = overview.getLastObservedPrice() != null ? overview.getLastObservedPrice() : 0.0;
        tvCurrentPrice.setText(FormatUtils.formatPrice(price, overview.getCurrency() != null ? overview.getCurrency() : "MAD"));
    }

    private void bindPrediction(PredictionDto pred) {
        double predPrice = pred.getPredictedPrice() != null ? pred.getPredictedPrice() : 0.0;
        tvTargetPrice.setText(FormatUtils.formatPrice(predPrice, "MAD"));

        double changePct = pred.getPredictedChangePercent() != null ? pred.getPredictedChangePercent() : 0.0;
        tvPredictedChange.setText(FormatUtils.formatChangePercent(changePct) + " (prédit)");

        if (changePct >= 0) {
            tvPredictedChange.setTextColor(ContextCompat.getColor(this, R.color.green_up));
            tvSignal.setText("HAUSSE PRÉDITE");
            tvSignal.setBackgroundResource(R.drawable.bg_pill_up);
            tvSignal.setTextColor(ContextCompat.getColor(this, R.color.green_up));
        } else {
            tvPredictedChange.setTextColor(ContextCompat.getColor(this, R.color.red_down));
            tvSignal.setText("BAISSE PRÉDITE");
            tvSignal.setBackgroundResource(R.drawable.bg_pill_down);
            tvSignal.setTextColor(ContextCompat.getColor(this, R.color.red_down));
        }

        String modelStr = "Modèle : " + (pred.getModelName() != null ? pred.getModelName() : "ML Engine") +
                " (" + (pred.getModelVersion() != null ? pred.getModelVersion() : "v1.0") + ")";
        tvModelInfo.setText(modelStr);

        tvTargetDate.setText("Semaine cible : " + (pred.getTargetWeek() != null ? pred.getTargetWeek() : "N/A") +
                " (Généré le : " + (pred.getGeneratedAt() != null ? pred.getGeneratedAt() : "N/A") + ")");
    }
}