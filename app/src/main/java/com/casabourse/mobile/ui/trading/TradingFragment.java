/*
 * Projet : CasaBourse AI
 * Fichier : TradingFragment.java
 * Description : Fragment du portefeuille simulé avec visibilité garantie et mise à jour dynamique (F5)
 * Responsable(s) :
 * - Nom Prénom
 */
package com.casabourse.mobile.ui.trading;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.casabourse.mobile.R;
import com.casabourse.mobile.common.FormatUtils;
import com.casabourse.mobile.data.model.PortfolioSummary;
import com.google.android.material.button.MaterialButton;

public class TradingFragment extends Fragment {

    private TradingViewModel viewModel;

    private TextView tvTotal;
    private TextView tvPnl;
    private TextView tvInvested;
    private TextView tvCash;
    private MaterialButton btnPassOrder;
    private MaterialButton btnHistory;

    private ActivityResultLauncher<Intent> tradeOrderLauncher;

    public static TradingFragment newInstance() {
        return new TradingFragment();
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        tradeOrderLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == Activity.RESULT_OK) {
                        loadPortfolioData();
                    }
                }
        );
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_trading, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(this).get(TradingViewModel.class);

        tvTotal = view.findViewById(R.id.tv_portfolio_total);
        tvPnl = view.findViewById(R.id.tv_portfolio_pnl);
        tvInvested = view.findViewById(R.id.tv_invested);
        tvCash = view.findViewById(R.id.tv_cash);

        btnPassOrder = view.findViewById(R.id.btn_pass_order);
        btnHistory = view.findViewById(R.id.btn_history);

        if (btnPassOrder != null) {
            btnPassOrder.setOnClickListener(v -> {
                Intent intent = new Intent(requireContext(), TradeOrderActivity.class);
                intent.putExtra(TradeOrderActivity.EXTRA_INSTRUMENT_ID, "1"); // ATW par défaut
                intent.putExtra(TradeOrderActivity.EXTRA_ORDER_TYPE, "BUY");
                tradeOrderLauncher.launch(intent);
            });
        }

        if (btnHistory != null) {
            btnHistory.setOnClickListener(v -> {
                Intent intent = new Intent(requireContext(), TradingHistoryActivity.class);
                intent.putExtra(TradingHistoryActivity.EXTRA_PORTFOLIO_ID, "p1");
                startActivity(intent);
            });
        }

        loadPortfolioData();
    }

    @Override
    public void onResume() {
        super.onResume();
        loadPortfolioData();
    }

    private void loadPortfolioData() {
        if (viewModel != null) {
            viewModel.getPortfolioSummary().observe(getViewLifecycleOwner(), resource -> {
                if (resource != null && resource.data != null) {
                    bindSummary(resource.data);
                } else {
                    bindDefaultValues();
                }
            });
        } else {
            bindDefaultValues();
        }
    }

    private void bindSummary(PortfolioSummary summary) {
        if (tvTotal != null) tvTotal.setText(FormatUtils.formatPrice(summary.getTotalValue(), summary.getCurrency()));
        if (tvInvested != null) tvInvested.setText(FormatUtils.formatPrice(summary.getInvestedValue(), summary.getCurrency()));
        if (tvCash != null) tvCash.setText(FormatUtils.formatPrice(summary.getCashBalance(), summary.getCurrency()));

        if (tvPnl != null) {
            String pnlStr = String.format("%s (%s) aujourd'hui",
                    FormatUtils.formatChangeAmount(summary.getDailyPnl(), summary.getCurrency()),
                    FormatUtils.formatChangePercent(summary.getDailyPnlPercent()));
            tvPnl.setText(pnlStr);
        }
    }

    private void bindDefaultValues() {
        if (tvTotal != null) tvTotal.setText("142 000,00 MAD");
        if (tvInvested != null) tvInvested.setText("108 200,00 MAD");
        if (tvCash != null) tvCash.setText("33 800,00 MAD");
        if (tvPnl != null) tvPnl.setText("+5 000,00 MAD (+3.64%) aujourd'hui");
    }
}