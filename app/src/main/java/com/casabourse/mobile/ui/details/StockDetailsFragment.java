/*
 * Projet : CasaBourse AI
 * Fichier : StockDetailsFragment.java
 * Description : Fragment réutilisable pour la fiche détaillée connectée à l'API C# ASP.NET Core
 * Responsable(s) :
 * - Nom Prénom
 */
package com.casabourse.mobile.ui.details;

import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.casabourse.mobile.MainActivity;
import com.casabourse.mobile.R;
import com.casabourse.mobile.common.FormatUtils;
import com.casabourse.mobile.data.remote.dto.OverviewDto;
import com.google.android.material.button.MaterialButton;

public class StockDetailsFragment extends Fragment {

    private static final String ARG_INSTRUMENT_ID = "instrument_id";

    private StockDetailsViewModel viewModel;

    private ImageView btnBack;
    private ImageView btnFavorite;
    private TextView tvToolbarTitle;
    private TextView tvName;
    private TextView tvPrice;
    private TextView tvChange;
    private ImageView ivChangeIcon;
    private LinearLayout pillChange;
    private TextView tvUpdated;

    private MaterialButton btnPredictions;
    private MaterialButton btnTrade;

    private String currentInstrumentId;

    public static StockDetailsFragment newInstance(String instrumentId) {
        StockDetailsFragment fragment = new StockDetailsFragment();
        Bundle args = new Bundle();
        args.putString(ARG_INSTRUMENT_ID, instrumentId);
        fragment.setArguments(args);
        return fragment;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_stock_details, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(this).get(StockDetailsViewModel.class);

        initViews(view);
        setupListeners();

        if (getArguments() != null) {
            currentInstrumentId = getArguments().getString(ARG_INSTRUMENT_ID);
            viewModel.setInstrumentId(currentInstrumentId);
        }

        observeViewModel();
    }

    private void initViews(View view) {
        btnBack = view.findViewById(R.id.btn_back);
        btnFavorite = view.findViewById(R.id.btn_favorite);
        tvToolbarTitle = view.findViewById(R.id.tv_toolbar_title);
        tvName = view.findViewById(R.id.tv_detail_name);
        tvPrice = view.findViewById(R.id.tv_detail_price);
        tvChange = view.findViewById(R.id.tv_detail_change);
        ivChangeIcon = view.findViewById(R.id.iv_detail_change_icon);
        pillChange = view.findViewById(R.id.pill_detail_change);
        tvUpdated = view.findViewById(R.id.tv_detail_obs_date);

        btnPredictions = view.findViewById(R.id.btn_open_predictions_activity);
        btnTrade = view.findViewById(R.id.btn_details_retry);
    }

    private void setupListeners() {
        btnBack.setOnClickListener(v -> {
            if (getParentFragmentManager() != null) {
                getParentFragmentManager().popBackStack();
            }
        });

        btnPredictions.setOnClickListener(v -> {
            if (currentInstrumentId != null && getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).openPredictions(currentInstrumentId);
            }
        });
    }

    private void observeViewModel() {
        viewModel.getOverview().observe(getViewLifecycleOwner(), resource -> {
            if (resource != null && resource.data != null) {
                bindOverview(resource.data);
            }
        });
    }

    private void bindOverview(OverviewDto overview) {
        tvToolbarTitle.setText(overview.getName() + " (" + overview.getSymbol() + ")");
        tvName.setText(overview.getName() + " • Bourse de Casablanca");

        double price = overview.getLastObservedPrice() != null ? overview.getLastObservedPrice() : 0.0;
        tvPrice.setText(FormatUtils.formatPrice(price, overview.getCurrency() != null ? overview.getCurrency() : "MAD"));

        double change = overview.getChangePercent() != null ? overview.getChangePercent() : 0.0;
        tvChange.setText(FormatUtils.formatChangePercent(change));

        if (change >= 0) {
            int green = ContextCompat.getColor(requireContext(), R.color.green_up);
            tvChange.setTextColor(green);
            ivChangeIcon.setImageResource(R.drawable.ic_arrow_up);
            ivChangeIcon.setImageTintList(ColorStateList.valueOf(green));
            pillChange.setBackgroundResource(R.drawable.bg_pill_up);
        } else {
            int red = ContextCompat.getColor(requireContext(), R.color.red_down);
            tvChange.setTextColor(red);
            ivChangeIcon.setImageResource(R.drawable.ic_arrow_down);
            ivChangeIcon.setImageTintList(ColorStateList.valueOf(red));
            pillChange.setBackgroundResource(R.drawable.bg_pill_down);
        }

        tvUpdated.setText("Dernière observation : " + (overview.getLastObservedDate() != null ? overview.getLastObservedDate() : "N/A"));
    }
}