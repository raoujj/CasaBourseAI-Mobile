/*
 * Fichier : MarketsFragment.java
 * Responsable : ALI RAOUJ
 * Rôle : Fragment de consultation de la liste des marchés avec recherche, filtres et PopupMenu
 * Projet : CasaBourseAI - Application Android Java/XML
 */
package com.casabourse.mobile.ui.markets;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.casabourse.mobile.R;
import com.casabourse.mobile.common.Resource;
import com.casabourse.mobile.data.model.Instrument;
import com.casabourse.mobile.ui.details.StockDetailsActivity;
import com.google.android.material.button.MaterialButton;

import java.util.List;

public class MarketsFragment extends Fragment implements InstrumentAdapter.OnInstrumentClickListener {

    private MarketsViewModel viewModel;
    private InstrumentAdapter adapter;

    private SwipeRefreshLayout swipeRefresh;
    private RecyclerView rvInstruments;
    private ProgressBar pbLoading;
    private LinearLayout layoutEmpty;
    private LinearLayout layoutError;
    private TextView tvErrorMessage;
    private MaterialButton btnRetry;
    private MaterialButton btnOpenHeatmap;
    private EditText etSearch;

    private TextView chipAll;
    private TextView chipGainers;
    private TextView chipLosers;

    public static MarketsFragment newInstance() {
        return new MarketsFragment();
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_markets, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(this).get(MarketsViewModel.class);

        initViews(view);
        setupRecyclerView();
        setupListeners();
        observeViewModel();
    }

    @Override
    public void onResume() {
        super.onResume();
        refreshData();
    }

    public void refreshData() {
        if (viewModel != null) {
            viewModel.loadInstruments();
        }
    }

    private void initViews(View view) {
        swipeRefresh = view.findViewById(R.id.swipe_refresh);
        rvInstruments = view.findViewById(R.id.rv_instruments);
        pbLoading = view.findViewById(R.id.pb_loading);
        layoutEmpty = view.findViewById(R.id.layout_empty);
        layoutError = view.findViewById(R.id.layout_error);
        tvErrorMessage = view.findViewById(R.id.tv_error_message);
        btnRetry = view.findViewById(R.id.btn_retry);
        btnOpenHeatmap = view.findViewById(R.id.btn_open_heatmap);
        etSearch = view.findViewById(R.id.et_search);

        chipAll = view.findViewById(R.id.chip_filter_all);
        chipGainers = view.findViewById(R.id.chip_filter_gainers);
        chipLosers = view.findViewById(R.id.chip_filter_losers);
    }

    private void setupRecyclerView() {
        adapter = new InstrumentAdapter(this);
        rvInstruments.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvInstruments.setAdapter(adapter);
    }

    private void setupListeners() {
        swipeRefresh.setOnRefreshListener(() -> viewModel.loadInstruments());

        btnRetry.setOnClickListener(v -> viewModel.loadInstruments());

        if (btnOpenHeatmap != null) {
            btnOpenHeatmap.setOnClickListener(v -> {
                Intent intent = new Intent(requireContext(), HeatmapActivity.class);
                startActivity(intent);
            });
        }

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                viewModel.setSearchQuery(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        chipAll.setOnClickListener(v -> selectChip(chipAll, MarketsViewModel.FilterType.ALL));
        chipGainers.setOnClickListener(v -> selectChip(chipGainers, MarketsViewModel.FilterType.GAINERS));
        chipLosers.setOnClickListener(v -> selectChip(chipLosers, MarketsViewModel.FilterType.LOSERS));
    }

    private void selectChip(TextView selectedChip, MarketsViewModel.FilterType filterType) {
        resetChip(chipAll);
        resetChip(chipGainers);
        resetChip(chipLosers);

        selectedChip.setBackgroundResource(R.drawable.bg_chip_selected);
        selectedChip.setTextColor(ContextCompat.getColor(requireContext(), R.color.text_primary));
        selectedChip.setTypeface(null, android.graphics.Typeface.BOLD);

        viewModel.setFilter(filterType);
    }

    private void resetChip(TextView chip) {
        chip.setBackgroundResource(R.drawable.bg_chip_unselected);
        chip.setTextColor(ContextCompat.getColor(requireContext(), R.color.text_secondary));
        chip.setTypeface(null, android.graphics.Typeface.NORMAL);
    }

    private void observeViewModel() {
        viewModel.getInstruments().observe(getViewLifecycleOwner(), resource -> {
            if (resource == null) return;

            swipeRefresh.setRefreshing(resource.status == Resource.Status.LOADING);

            switch (resource.status) {
                case LOADING:
                    if (adapter.getItemCount() == 0) {
                        pbLoading.setVisibility(View.VISIBLE);
                    }
                    layoutError.setVisibility(View.GONE);
                    layoutEmpty.setVisibility(View.GONE);
                    break;

                case SUCCESS:
                    pbLoading.setVisibility(View.GONE);
                    layoutError.setVisibility(View.GONE);
                    List<Instrument> instruments = resource.data;
                    if (instruments == null || instruments.isEmpty()) {
                        layoutEmpty.setVisibility(View.VISIBLE);
                        rvInstruments.setVisibility(View.GONE);
                    } else {
                        layoutEmpty.setVisibility(View.GONE);
                        rvInstruments.setVisibility(View.VISIBLE);
                        adapter.setInstruments(instruments);
                    }
                    break;

                case ERROR:
                    pbLoading.setVisibility(View.GONE);
                    if (adapter.getItemCount() == 0) {
                        layoutError.setVisibility(View.VISIBLE);
                        tvErrorMessage.setText(resource.message != null ? resource.message : getString(R.string.error_loading));
                    } else {
                        Toast.makeText(requireContext(), resource.message, Toast.LENGTH_SHORT).show();
                    }
                    break;
            }
        });
    }

    @Override
    public void onInstrumentClick(Instrument instrument) {
        if (instrument != null) {
            Intent intent = new Intent(requireContext(), StockDetailsActivity.class);
            intent.putExtra(StockDetailsActivity.EXTRA_INSTRUMENT_ID, instrument.getId());
            intent.putExtra(StockDetailsActivity.EXTRA_SYMBOL, instrument.getSymbol());
            startActivity(intent);
        }
    }

    @Override
    public void onFavoriteClick(Instrument instrument) {
        viewModel.toggleFavorite(instrument);
        String msg = instrument.isFavorite() ? "Retiré des favoris" : "Ajouté aux favoris";
        Toast.makeText(requireContext(), instrument.getSymbol() + " : " + msg, Toast.LENGTH_SHORT).show();
    }
}