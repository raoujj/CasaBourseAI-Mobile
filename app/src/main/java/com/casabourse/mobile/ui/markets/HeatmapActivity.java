/*
 * Projet : CasaBourse AI
 * Fichier : HeatmapActivity.java
 * Description : Activité autonome affichant la Carte de Chaleur et le baromètre de Largeur du Marché (Market Heatmap - Phase 2)
 * Responsable(s) :
 * - Nom Prénom
 */
package com.casabourse.mobile.ui.markets;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.GridView;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.ViewModelProvider;

import com.casabourse.mobile.R;
import com.casabourse.mobile.common.FormatUtils;
import com.casabourse.mobile.common.Resource;
import com.casabourse.mobile.data.model.Instrument;
import com.casabourse.mobile.ui.details.StockDetailsActivity;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class HeatmapActivity extends AppCompatActivity {

    private HeatmapViewModel viewModel;

    private Toolbar toolbar;
    private TextView tvGainers;
    private TextView tvLosers;
    private TextView tvMedian;
    private TextView tvExtremes;

    private TextView chipAll;
    private TextView chipGainers;
    private TextView chipLosers;
    private TextView chipAlpha;

    private GridView gvHeatmap;
    private ProgressBar pbLoading;
    private TextView tvEmpty;

    private HeatmapAdapter adapter;
    private final List<Instrument> instrumentsList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        androidx.activity.EdgeToEdge.enable(this);
        setContentView(R.layout.activity_heatmap);

        androidx.core.view.ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            androidx.core.graphics.Insets systemBars = insets.getInsets(androidx.core.view.WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        viewModel = new ViewModelProvider(this).get(HeatmapViewModel.class);

        initViews();
        setupToolbar();
        setupGridView();
        setupListeners();
        observeViewModel();
    }

    private void initViews() {
        toolbar = findViewById(R.id.toolbar);
        tvGainers = findViewById(R.id.tv_breadth_gainers);
        tvLosers = findViewById(R.id.tv_breadth_losers);
        tvMedian = findViewById(R.id.tv_breadth_median);
        tvExtremes = findViewById(R.id.tv_breadth_extremes);

        chipAll = findViewById(R.id.chip_heatmap_all);
        chipGainers = findViewById(R.id.chip_heatmap_gainers);
        chipLosers = findViewById(R.id.chip_heatmap_losers);
        chipAlpha = findViewById(R.id.chip_heatmap_alpha);

        gvHeatmap = findViewById(R.id.gv_heatmap);
        pbLoading = findViewById(R.id.pb_heatmap_loading);
        tvEmpty = findViewById(R.id.tv_heatmap_empty);
    }

    private void setupToolbar() {
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());
    }

    private void setupGridView() {
        adapter = new HeatmapAdapter(this, instrumentsList);
        gvHeatmap.setAdapter(adapter);

        gvHeatmap.setOnItemClickListener((parent, view, position, id) -> {
            Instrument instrument = instrumentsList.get(position);
            if (instrument != null) {
                Intent intent = new Intent(this, StockDetailsActivity.class);
                intent.putExtra(StockDetailsActivity.EXTRA_INSTRUMENT_ID, instrument.getId());
                intent.putExtra(StockDetailsActivity.EXTRA_SYMBOL, instrument.getSymbol());
                startActivity(intent);
            }
        });
    }

    private void setupListeners() {
        chipAll.setOnClickListener(v -> selectChip(chipAll, HeatmapViewModel.SortType.ALL));
        chipGainers.setOnClickListener(v -> selectChip(chipGainers, HeatmapViewModel.SortType.GAINERS));
        chipLosers.setOnClickListener(v -> selectChip(chipLosers, HeatmapViewModel.SortType.LOSERS));
        chipAlpha.setOnClickListener(v -> selectChip(chipAlpha, HeatmapViewModel.SortType.ALPHA));
    }

    private void selectChip(TextView selectedChip, HeatmapViewModel.SortType sortType) {
        resetChip(chipAll);
        resetChip(chipGainers);
        resetChip(chipLosers);
        resetChip(chipAlpha);

        selectedChip.setBackgroundResource(R.drawable.bg_chip_selected);
        selectedChip.setTextColor(ContextCompat.getColor(this, R.color.text_primary));
        selectedChip.setTypeface(null, android.graphics.Typeface.BOLD);

        viewModel.setSortType(sortType);
    }

    private void resetChip(TextView chip) {
        chip.setBackgroundResource(R.drawable.bg_chip_unselected);
        chip.setTextColor(ContextCompat.getColor(this, R.color.text_secondary));
        chip.setTypeface(null, android.graphics.Typeface.NORMAL);
    }

    private void observeViewModel() {
        viewModel.getSortedInstruments().observe(this, resource -> {
            if (resource == null) return;

            if (resource.status == Resource.Status.LOADING) {
                pbLoading.setVisibility(View.VISIBLE);
                tvEmpty.setVisibility(View.GONE);
            } else if (resource.status == Resource.Status.SUCCESS && resource.data != null) {
                pbLoading.setVisibility(View.GONE);
                instrumentsList.clear();
                instrumentsList.addAll(resource.data);
                adapter.notifyDataSetChanged();

                if (instrumentsList.isEmpty()) {
                    tvEmpty.setVisibility(View.VISIBLE);
                    gvHeatmap.setVisibility(View.GONE);
                } else {
                    tvEmpty.setVisibility(View.GONE);
                    gvHeatmap.setVisibility(View.VISIBLE);
                }
            } else if (resource.status == Resource.Status.ERROR) {
                pbLoading.setVisibility(View.GONE);
                tvEmpty.setVisibility(View.VISIBLE);
                tvEmpty.setText("Erreur de chargement des cotations");
            }
        });

        viewModel.getBreadthResult().observe(this, result -> {
            if (result == null || result.totalCount == 0) return;

            tvGainers.setText(String.format(Locale.getDefault(), "Hausses : %.1f%% (%d)", result.gainerPercent, result.gainerCount));
            tvLosers.setText(String.format(Locale.getDefault(), "Baisses : %.1f%% (%d)", result.loserPercent, result.loserCount));
            tvMedian.setText("Médiane : " + FormatUtils.formatChangePercent(result.medianChangePercent));

            String topGainerStr = result.topGainer != null ? result.topGainer.getSymbol() + " (" + FormatUtils.formatChangePercent(result.topGainer.getChangePercent()) + ")" : "N/A";
            String topLoserStr = result.topLoser != null ? result.topLoser.getSymbol() + " (" + FormatUtils.formatChangePercent(result.topLoser.getChangePercent()) + ")" : "N/A";
            tvExtremes.setText(String.format(Locale.getDefault(), "Plus forte hausse : %s • Plus forte baisse : %s • Total : %d actions cotées", topGainerStr, topLoserStr, result.totalCount));
        });
    }
}