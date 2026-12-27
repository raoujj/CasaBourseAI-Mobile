/*
 * Projet : CasaBourse AI
 * Fichier : StockDetailsActivity.java
 * Description : Fiche détaillée connectée exclusivement au Backend C# ASP.NET Core via Retrofit et MPAndroidChart (F2)
 * Responsable(s) :
 * - Nom Prénom
 */
package com.casabourse.mobile.ui.details;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.ViewModelProvider;

import com.casabourse.mobile.R;
import com.casabourse.mobile.common.FormatUtils;
import com.casabourse.mobile.common.Resource;
import com.casabourse.mobile.data.remote.dto.OverviewDto;
import com.casabourse.mobile.data.remote.dto.PredictionDto;
import com.casabourse.mobile.data.remote.dto.PredictionEvaluationDto;
import com.casabourse.mobile.data.remote.dto.PriceHistoryDto;
import com.casabourse.mobile.data.remote.dto.StatisticsDto;
import com.casabourse.mobile.ui.predictions.PredictionsActivity;
import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.components.YAxis;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class StockDetailsActivity extends AppCompatActivity {

    private static final String TAG = "StockDetailsActivity";
    public static final String EXTRA_INSTRUMENT_ID = "instrumentId";
    public static final String EXTRA_SYMBOL = "symbol";

    private StockDetailsViewModel viewModel;

    private Toolbar toolbar;
    private ProgressBar pbLoading;
    private LinearLayout layoutError;
    private TextView tvErrorMsg;
    private View btnRetry;
    private ScrollView scrollDetails;

    // Header Views
    private TextView tvName;
    private TextView tvSourceFreq;
    private TextView tvPrice;
    private TextView tvChange;
    private ImageView ivChangeIcon;
    private LinearLayout pillChange;
    private TextView tvObsDate;

    // Chart
    private LineChart priceChart;
    private TextView tvChartEmpty;

    // Prediction Card
    private View layoutPredContent;
    private TextView tvPredPrice;
    private TextView tvPredChange;
    private TextView tvPredDatesModel;
    private TextView tvPredEmpty;

    // Evaluation Card
    private View layoutEvalContent;
    private TextView tvEvalWeek;
    private TextView tvEvalPredVsActual;
    private TextView tvEvalErrorPct;
    private TextView tvEvalEmpty;

    // Key Statistics
    private TextView tvStatMax;
    private TextView tvStatMin;
    private TextView tvStatMean;
    private TextView tvStatStdDev;
    private TextView tvStatMa4;
    private TextView tvStatMa12;
    private TextView tvStatRsi;
    private TextView tvStatPosWeeks;
    private TextView tvStatBestWeek;
    private TextView tvStatWorstWeek;
    private TextView tvStatVolumeActivity;

    private View btnOpenPredictions;
    private View btnBuyStock;
    private View btnSellStock;

    private String instrumentId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.d(TAG, "onCreate() appelé");
        androidx.activity.EdgeToEdge.enable(this);
        setContentView(R.layout.activity_stock_details);

        androidx.core.view.ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            androidx.core.graphics.Insets systemBars = insets.getInsets(androidx.core.view.WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        if (getIntent() != null) {
            instrumentId = getIntent().getStringExtra(EXTRA_INSTRUMENT_ID);
        }

        if (instrumentId == null || instrumentId.trim().isEmpty()) {
            Toast.makeText(this, "Identifiant de l'action manquant.", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        initViews();
        setupToolbar();
        setupChartStyle();

        viewModel = new ViewModelProvider(this).get(StockDetailsViewModel.class);
        viewModel.setInstrumentId(instrumentId);

        setupListeners();
        observeViewModel();
    }

    private void initViews() {
        toolbar = findViewById(R.id.toolbar);
        pbLoading = findViewById(R.id.pb_details_loading);
        layoutError = findViewById(R.id.layout_details_error);
        tvErrorMsg = findViewById(R.id.tv_details_error_msg);
        btnRetry = findViewById(R.id.btn_details_retry);
        scrollDetails = findViewById(R.id.scroll_details);

        tvName = findViewById(R.id.tv_detail_name);
        tvSourceFreq = findViewById(R.id.tv_detail_source_freq);
        tvPrice = findViewById(R.id.tv_detail_price);
        tvChange = findViewById(R.id.tv_detail_change);
        ivChangeIcon = findViewById(R.id.iv_detail_change_icon);
        pillChange = findViewById(R.id.pill_detail_change);
        tvObsDate = findViewById(R.id.tv_detail_obs_date);

        priceChart = findViewById(R.id.chart_price_history);
        tvChartEmpty = findViewById(R.id.tv_chart_empty);

        layoutPredContent = findViewById(R.id.layout_pred_content);
        tvPredPrice = findViewById(R.id.tv_pred_price);
        tvPredChange = findViewById(R.id.tv_pred_change);
        tvPredDatesModel = findViewById(R.id.tv_pred_dates_model);
        tvPredEmpty = findViewById(R.id.tv_pred_empty);

        layoutEvalContent = findViewById(R.id.layout_eval_content);
        tvEvalWeek = findViewById(R.id.tv_eval_week);
        tvEvalPredVsActual = findViewById(R.id.tv_eval_predicted_vs_actual);
        tvEvalErrorPct = findViewById(R.id.tv_eval_error_percentage);
        tvEvalEmpty = findViewById(R.id.tv_eval_empty);

        tvStatMax = findViewById(R.id.tv_stat_max);
        tvStatMin = findViewById(R.id.tv_stat_min);
        tvStatMean = findViewById(R.id.tv_stat_mean);
        tvStatStdDev = findViewById(R.id.tv_stat_std_dev);
        tvStatMa4 = findViewById(R.id.tv_stat_ma4);
        tvStatMa12 = findViewById(R.id.tv_stat_ma12);
        tvStatRsi = findViewById(R.id.tv_stat_rsi);
        tvStatPosWeeks = findViewById(R.id.tv_stat_pos_weeks);
        tvStatBestWeek = findViewById(R.id.tv_stat_best_week);
        tvStatWorstWeek = findViewById(R.id.tv_stat_worst_week);
        tvStatVolumeActivity = findViewById(R.id.tv_stat_volume_activity);

        btnOpenPredictions = findViewById(R.id.btn_open_predictions_activity);
        btnBuyStock = findViewById(R.id.btn_buy_stock);
        btnSellStock = findViewById(R.id.btn_sell_stock);
    }

    private void setupToolbar() {
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());
    }

    private void setupListeners() {
        btnRetry.setOnClickListener(v -> viewModel.retry());

        btnOpenPredictions.setOnClickListener(v -> {
            Intent intent = new Intent(StockDetailsActivity.this, PredictionsActivity.class);
            intent.putExtra(PredictionsActivity.EXTRA_INSTRUMENT_ID, instrumentId);
            startActivity(intent);
        });

        if (btnBuyStock != null) {
            btnBuyStock.setOnClickListener(v -> {
                Intent intent = new Intent(StockDetailsActivity.this, com.casabourse.mobile.ui.trading.TradeOrderActivity.class);
                intent.putExtra(com.casabourse.mobile.ui.trading.TradeOrderActivity.EXTRA_INSTRUMENT_ID, instrumentId);
                intent.putExtra(com.casabourse.mobile.ui.trading.TradeOrderActivity.EXTRA_ORDER_TYPE, "ACHAT");
                startActivity(intent);
            });
        }

        if (btnSellStock != null) {
            btnSellStock.setOnClickListener(v -> {
                Intent intent = new Intent(StockDetailsActivity.this, com.casabourse.mobile.ui.trading.TradeOrderActivity.class);
                intent.putExtra(com.casabourse.mobile.ui.trading.TradeOrderActivity.EXTRA_INSTRUMENT_ID, instrumentId);
                intent.putExtra(com.casabourse.mobile.ui.trading.TradeOrderActivity.EXTRA_ORDER_TYPE, "VENTE");
                startActivity(intent);
            });
        }
    }

    private void setupChartStyle() {
        priceChart.setDrawGridBackground(false);
        priceChart.getDescription().setEnabled(false);
        priceChart.setTouchEnabled(true);
        priceChart.setDragEnabled(true);
        priceChart.setScaleEnabled(true);
        priceChart.setPinchZoom(true);
        priceChart.getLegend().setEnabled(false);

        XAxis xAxis = priceChart.getXAxis();
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setTextColor(ContextCompat.getColor(this, R.color.text_secondary));
        xAxis.setGridColor(ContextCompat.getColor(this, R.color.divider));
        xAxis.setGranularity(1f);

        YAxis leftAxis = priceChart.getAxisLeft();
        leftAxis.setTextColor(ContextCompat.getColor(this, R.color.text_secondary));
        leftAxis.setGridColor(ContextCompat.getColor(this, R.color.divider));

        YAxis rightAxis = priceChart.getAxisRight();
        rightAxis.setEnabled(false);
    }

    private void observeViewModel() {
        viewModel.getOverview().observe(this, resource -> {
            if (resource == null) return;
            switch (resource.status) {
                case LOADING:
                    pbLoading.setVisibility(View.VISIBLE);
                    layoutError.setVisibility(View.GONE);
                    break;
                case SUCCESS:
                    pbLoading.setVisibility(View.GONE);
                    layoutError.setVisibility(View.GONE);
                    scrollDetails.setVisibility(View.VISIBLE);
                    bindOverview(resource.data);
                    break;
                case ERROR:
                    pbLoading.setVisibility(View.GONE);
                    scrollDetails.setVisibility(View.GONE);
                    layoutError.setVisibility(View.VISIBLE);
                    tvErrorMsg.setText(resource.message != null ? resource.message : "Erreur de chargement des données");
                    break;
            }
        });

        viewModel.getPriceHistory().observe(this, resource -> {
            if (resource == null) return;
            if (resource.status == Resource.Status.SUCCESS && resource.data != null && !resource.data.isEmpty()) {
                priceChart.setVisibility(View.VISIBLE);
                tvChartEmpty.setVisibility(View.GONE);
                bindChartData(resource.data);
            } else {
                priceChart.setVisibility(View.GONE);
                tvChartEmpty.setVisibility(View.VISIBLE);
                if (resource.message != null) {
                    tvChartEmpty.setText(resource.message);
                }
            }
        });

        viewModel.getPrediction().observe(this, resource -> {
            if (resource != null && resource.status == Resource.Status.SUCCESS && resource.data != null) {
                layoutPredContent.setVisibility(View.VISIBLE);
                tvPredEmpty.setVisibility(View.GONE);
                bindPrediction(resource.data);
            } else {
                layoutPredContent.setVisibility(View.GONE);
                tvPredEmpty.setVisibility(View.VISIBLE);
            }
        });

        viewModel.getEvaluations().observe(this, resource -> {
            if (resource != null && resource.status == Resource.Status.SUCCESS && resource.data != null && !resource.data.isEmpty()) {
                layoutEvalContent.setVisibility(View.VISIBLE);
                tvEvalEmpty.setVisibility(View.GONE);
                bindEvaluation(resource.data.get(0));
            } else {
                layoutEvalContent.setVisibility(View.GONE);
                tvEvalEmpty.setVisibility(View.VISIBLE);
            }
        });

        viewModel.getStatistics().observe(this, resource -> {
            if (resource != null && resource.status == Resource.Status.SUCCESS && resource.data != null) {
                bindStatistics(resource.data);
            }
        });
    }

    private void bindOverview(OverviewDto overview) {
        if (overview == null) return;

        String titleStr = (overview.getName() != null ? overview.getName() : "") +
                (overview.getSymbol() != null ? " (" + overview.getSymbol() + ")" : "");
        tvName.setText(titleStr);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(overview.getSymbol() != null ? overview.getSymbol() : "Action");
        }

        String freqStr = "Source : " + (overview.getSource() != null ? overview.getSource() : "Bourse de Casablanca") +
                " • Fréquence : " + (overview.getFrequency() != null ? overview.getFrequency() : "WEEKLY");
        tvSourceFreq.setText(freqStr);

        double price = overview.getLastObservedPrice() != null ? overview.getLastObservedPrice() : 0.0;
        String curr = overview.getCurrency() != null ? overview.getCurrency() : "MAD";
        tvPrice.setText(FormatUtils.formatPrice(price, curr));

        double change = overview.getChangePercent() != null ? overview.getChangePercent() : 0.0;
        tvChange.setText(FormatUtils.formatChangePercent(change) + " (Hebdo)");

        if (change >= 0) {
            int green = ContextCompat.getColor(this, R.color.green_up);
            tvChange.setTextColor(green);
            ivChangeIcon.setImageResource(R.drawable.ic_arrow_up);
            ivChangeIcon.setImageTintList(ColorStateList.valueOf(green));
            pillChange.setBackgroundResource(R.drawable.bg_pill_up);
        } else {
            int red = ContextCompat.getColor(this, R.color.red_down);
            tvChange.setTextColor(red);
            ivChangeIcon.setImageResource(R.drawable.ic_arrow_down);
            ivChangeIcon.setImageTintList(ColorStateList.valueOf(red));
            pillChange.setBackgroundResource(R.drawable.bg_pill_down);
        }

        tvObsDate.setText("Dernière observation publiée : " + (overview.getLastObservedDate() != null ? overview.getLastObservedDate() : "N/A"));
    }

    private void bindChartData(List<PriceHistoryDto> priceHistory) {
        List<Entry> entries = new ArrayList<>();
        List<String> dates = new ArrayList<>();

        for (int i = 0; i < priceHistory.size(); i++) {
            PriceHistoryDto item = priceHistory.get(i);
            if (item.getLastPrice() != null) {
                entries.add(new Entry(i, item.getLastPrice().floatValue()));
                dates.add(item.getDate() != null ? item.getDate() : "");
            }
        }

        if (entries.isEmpty()) {
            priceChart.setVisibility(View.GONE);
            tvChartEmpty.setVisibility(View.VISIBLE);
            return;
        }

        LineDataSet dataSet = new LineDataSet(entries, "Prix de clôture");
        dataSet.setColor(ContextCompat.getColor(this, R.color.primary_blue));
        dataSet.setLineWidth(2.5f);
        dataSet.setCircleColor(ContextCompat.getColor(this, R.color.primary_blue));
        dataSet.setCircleRadius(3.5f);
        dataSet.setDrawCircleHole(false);
        dataSet.setDrawValues(false);
        dataSet.setMode(LineDataSet.Mode.LINEAR);

        LineData lineData = new LineData(dataSet);
        priceChart.setData(lineData);

        XAxis xAxis = priceChart.getXAxis();
        xAxis.setValueFormatter(new IndexAxisValueFormatter(dates));

        priceChart.invalidate();
    }

    private void bindPrediction(PredictionDto pred) {
        if (pred == null) return;

        double predPrice = pred.getPredictedPrice() != null ? pred.getPredictedPrice() : 0.0;
        tvPredPrice.setText(FormatUtils.formatPrice(predPrice, "MAD"));

        double change = pred.getPredictedChangePercent() != null ? pred.getPredictedChangePercent() : 0.0;
        tvPredChange.setText(FormatUtils.formatChangePercent(change));

        if (change >= 0) {
            tvPredChange.setTextColor(ContextCompat.getColor(this, R.color.green_up));
        } else {
            tvPredChange.setTextColor(ContextCompat.getColor(this, R.color.red_down));
        }

        String info = "Semaine cible : " + (pred.getTargetWeek() != null ? pred.getTargetWeek() : "N/A") +
                " • Généré le : " + (pred.getGeneratedAt() != null ? pred.getGeneratedAt() : "N/A") +
                " • Modèle : " + (pred.getModelName() != null ? pred.getModelName() : "ML Engine") +
                " (" + (pred.getModelVersion() != null ? pred.getModelVersion() : "v1.0") + ")";
        tvPredDatesModel.setText(info);
    }

    private void bindEvaluation(PredictionEvaluationDto eval) {
        if (eval == null) return;

        tvEvalWeek.setText("Semaine évaluée : " + (eval.getTargetWeek() != null ? eval.getTargetWeek() : "N/A"));

        double predPrice = eval.getPredictedPrice() != null ? eval.getPredictedPrice() : 0.0;
        double actualPrice = eval.getActualPrice() != null ? eval.getActualPrice() : 0.0;
        tvEvalPredVsActual.setText(String.format(Locale.getDefault(), "Prédit : %.2f MAD • Réel : %.2f MAD", predPrice, actualPrice));

        double errorPct = eval.getAbsolutePercentageError() != null ? eval.getAbsolutePercentageError() : 0.0;
        tvEvalErrorPct.setText(String.format(Locale.getDefault(), "Erreur : %.2f%%", errorPct));
    }

    private void bindStatistics(StatisticsDto stats) {
        if (stats == null) return;

        tvStatMax.setText(FormatUtils.formatPrice(stats.getMaximum() != null ? stats.getMaximum() : 0.0, "MAD"));
        tvStatMin.setText(FormatUtils.formatPrice(stats.getMinimum() != null ? stats.getMinimum() : 0.0, "MAD"));
        tvStatMean.setText(FormatUtils.formatPrice(stats.getMean() != null ? stats.getMean() : 0.0, "MAD"));
        tvStatStdDev.setText(FormatUtils.formatPrice(stats.getStandardDeviation() != null ? stats.getStandardDeviation() : 0.0, "MAD"));

        tvStatMa4.setText(FormatUtils.formatPrice(stats.getMovingAverage4() != null ? stats.getMovingAverage4() : 0.0, "MAD"));
        tvStatMa12.setText(FormatUtils.formatPrice(stats.getMovingAverage12() != null ? stats.getMovingAverage12() : 0.0, "MAD"));

        tvStatRsi.setText(stats.getRsi14() != null ? String.format(Locale.getDefault(), "%.1f", stats.getRsi14()) : "N/A");
        tvStatPosWeeks.setText(stats.getPositiveWeeksPercent() != null ? String.format(Locale.getDefault(), "%.1f%%", stats.getPositiveWeeksPercent()) : "N/A");

        tvStatBestWeek.setText(stats.getBestWeeklyReturn() != null ? FormatUtils.formatChangePercent(stats.getBestWeeklyReturn()) : "N/A");
        tvStatWorstWeek.setText(stats.getWorstWeeklyReturn() != null ? FormatUtils.formatChangePercent(stats.getWorstWeeklyReturn()) : "N/A");

        String volStr = "Volume : " + (stats.getWeeklyVolume() != null ? FormatUtils.formatPrice(stats.getWeeklyVolume(), "MAD") : "N/A") +
                " • Séances : " + (stats.getTradedSessions() != null ? stats.getTradedSessions() : "N/A");
        tvStatVolumeActivity.setText(volStr);
    }

    @Override
    protected void onStart() {
        super.onStart();
        Log.d(TAG, "onStart() appelé");
    }

    @Override
    protected void onResume() {
        super.onResume();
        Log.d(TAG, "onResume() appelé");
    }

    @Override
    protected void onPause() {
        super.onPause();
        Log.d(TAG, "onPause() appelé");
    }

    @Override
    protected void onStop() {
        super.onStop();
        Log.d(TAG, "onStop() appelé");
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        Log.d(TAG, "onDestroy() appelé");
    }
}