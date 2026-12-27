/*
 * Fichier : TradingFragment.java
 * Responsable : AYOUB ENNEJAR
 * Rôle : Fragment du portefeuille simulé affichant le bilan financier et les positions actives
 * Projet : CasaBourseAI - Application Android Java/XML
 */
package com.casabourse.mobile.ui.trading;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.casabourse.mobile.R;
import com.casabourse.mobile.common.FormatUtils;
import com.casabourse.mobile.common.Resource;
import com.casabourse.mobile.data.remote.ApiService;
import com.casabourse.mobile.data.remote.NetworkClient;
import com.casabourse.mobile.data.remote.dto.InstrumentDto;
import com.casabourse.mobile.data.remote.dto.PortfolioDto;
import com.casabourse.mobile.data.remote.dto.PortfolioPositionDto;
import com.google.android.material.button.MaterialButton;

import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class TradingFragment extends Fragment {

    private TradingViewModel viewModel;

    private TextView tvTotal;
    private TextView tvPnl;
    private TextView tvInvested;
    private TextView tvCash;
    private LinearLayout containerPositions;
    private TextView tvPositionsEmpty;
    private MaterialButton btnPassOrder;
    private MaterialButton btnHistory;

    private ActivityResultLauncher<Intent> tradeOrderLauncher;
    private final Map<String, String> instrumentNameMap = new HashMap<>();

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
        containerPositions = view.findViewById(R.id.container_positions);
        tvPositionsEmpty = view.findViewById(R.id.tv_positions_empty);

        btnPassOrder = view.findViewById(R.id.btn_pass_order);
        btnHistory = view.findViewById(R.id.btn_history);

        if (btnPassOrder != null) {
            btnPassOrder.setOnClickListener(v -> showInstrumentPickerDialog());
        }

        if (btnHistory != null) {
            btnHistory.setOnClickListener(v -> {
                Intent intent = new Intent(requireContext(), TradingHistoryActivity.class);
                intent.putExtra(TradingHistoryActivity.EXTRA_PORTFOLIO_ID, "p1");
                startActivity(intent);
            });
        }

        loadInstrumentsMap();
        loadPortfolioData();
    }

    @Override
    public void onResume() {
        super.onResume();
        loadInstrumentsMap();
        loadPortfolioData();
    }

    private void loadInstrumentsMap() {
        ApiService apiService = NetworkClient.getApiService();
        apiService.getInstruments().enqueue(new Callback<List<InstrumentDto>>() {
            @Override
            public void onResponse(@NonNull Call<List<InstrumentDto>> call, @NonNull Response<List<InstrumentDto>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    instrumentNameMap.clear();
                    for (InstrumentDto dto : response.body()) {
                        if (dto.getId() != null) {
                            String displayName = (dto.getName() != null && !dto.getName().isEmpty()) ? dto.getName() : dto.getSymbol();
                            if (dto.getSymbol() != null && !dto.getSymbol().isEmpty() && !displayName.contains(dto.getSymbol())) {
                                displayName += " (" + dto.getSymbol() + ")";
                            }
                            instrumentNameMap.put(dto.getId(), displayName != null ? displayName : dto.getId());
                        }
                    }
                    loadPortfolioData();
                }
            }

            @Override
            public void onFailure(@NonNull Call<List<InstrumentDto>> call, @NonNull Throwable t) {}
        });
    }

    private void loadPortfolioData() {
        if (viewModel != null) {
            viewModel.getPortfolio().observe(getViewLifecycleOwner(), resource -> {
                if (resource == null) return;

                if (resource.status == Resource.Status.SUCCESS && resource.data != null) {
                    bindPortfolio(resource.data);
                } else if (resource.status == Resource.Status.ERROR) {
                    bindDefaultPortfolio();
                }
            });
        }
    }

    private void bindPortfolio(PortfolioDto portfolio) {
        double total = portfolio.getTotalValue();
        double invested = portfolio.getInvestedValue();
        double cash = portfolio.getCashBalance();
        double pnl = portfolio.getDailyPnl();
        double pnlPct = portfolio.getDailyPnlPercent();
        String currency = portfolio.getCurrency();

        tvTotal.setText(FormatUtils.formatPrice(total, currency));
        tvInvested.setText(FormatUtils.formatPrice(invested, currency));
        tvCash.setText(FormatUtils.formatPrice(cash, currency));

        String pnlStr = String.format(Locale.getDefault(), "%s (%s) aujourd'hui",
                FormatUtils.formatChangeAmount(pnl, currency),
                FormatUtils.formatChangePercent(pnlPct));
        tvPnl.setText(pnlStr);

        // Positions
        containerPositions.removeAllViews();
        List<PortfolioPositionDto> positions = portfolio.getPositions();
        if (positions == null || positions.isEmpty()) {
            if (tvPositionsEmpty != null) {
                tvPositionsEmpty.setVisibility(View.VISIBLE);
                containerPositions.addView(tvPositionsEmpty);
            }
        } else {
            if (tvPositionsEmpty != null) {
                tvPositionsEmpty.setVisibility(View.GONE);
            }
            for (PortfolioPositionDto pos : positions) {
                View posView = LayoutInflater.from(requireContext()).inflate(R.layout.item_portfolio_position, containerPositions, false);
                TextView tvTitle = posView.findViewById(R.id.tv_pos_title);
                TextView tvSubtitle = posView.findViewById(R.id.tv_pos_subtitle);
                TextView tvMarketValue = posView.findViewById(R.id.tv_pos_market_value);
                TextView tvPnlVal = posView.findViewById(R.id.tv_pos_pnl);

                String resolvedName = instrumentNameMap.get(pos.getInstrumentId());
                if (resolvedName == null || resolvedName.isEmpty()) {
                    resolvedName = (pos.getName() != null ? pos.getName() : pos.getInstrumentId());
                    if (pos.getSymbol() != null && !pos.getSymbol().isEmpty() && !resolvedName.contains(pos.getSymbol())) {
                        resolvedName += " (" + pos.getSymbol() + ")";
                    }
                }
                tvTitle.setText(resolvedName);

                int qty = pos.getQuantity() != null ? pos.getQuantity() : 0;
                double avg = pos.getAveragePrice() != null ? pos.getAveragePrice() : (pos.getLastPrice() != null ? pos.getLastPrice() : 0.0);
                tvSubtitle.setText(String.format(Locale.getDefault(), "%d actions • PRU: %.2f MAD", qty, avg));

                double mVal = pos.getMarketValue() != null ? pos.getMarketValue() : (qty * avg);
                tvMarketValue.setText(FormatUtils.formatPrice(mVal, currency));

                double posPnl = pos.getPnl() != null ? pos.getPnl() : 0.0;
                tvPnlVal.setText(FormatUtils.formatChangeAmount(posPnl, currency));
                if (posPnl >= 0) {
                    tvPnlVal.setTextColor(ContextCompat.getColor(requireContext(), R.color.green_up));
                } else {
                    tvPnlVal.setTextColor(ContextCompat.getColor(requireContext(), R.color.red_down));
                }

                containerPositions.addView(posView);
            }
        }
    }

    private void bindDefaultPortfolio() {
        tvTotal.setText("100 000,00 MAD");
        tvInvested.setText("0,00 MAD");
        tvCash.setText("100 000,00 MAD");
        tvPnl.setText("+0,00 MAD (0.00%) aujourd'hui");
        if (tvPositionsEmpty != null) {
            tvPositionsEmpty.setVisibility(View.VISIBLE);
            containerPositions.removeAllViews();
            containerPositions.addView(tvPositionsEmpty);
        }
    }

    private void showInstrumentPickerDialog() {
        ApiService apiService = NetworkClient.getApiService();
        apiService.getInstruments().enqueue(new Callback<List<InstrumentDto>>() {
            @Override
            public void onResponse(@NonNull Call<List<InstrumentDto>> call, @NonNull Response<List<InstrumentDto>> response) {
                List<InstrumentDto> list = response.body();
                if (list == null || list.isEmpty()) {
                    Toast.makeText(requireContext(), "Aucun instrument disponible", Toast.LENGTH_SHORT).show();
                    return;
                }

                String[] displayItems = new String[list.size()];
                for (int i = 0; i < list.size(); i++) {
                    InstrumentDto dto = list.get(i);
                    String name = (dto.getName() != null && !dto.getName().isEmpty()) ? dto.getName() : dto.getSymbol();
                    double price = dto.getLastPrice() != null ? dto.getLastPrice() : 0.0;
                    displayItems[i] = name + " (" + (dto.getSymbol() != null ? dto.getSymbol() : "") + ") - " + FormatUtils.formatPrice(price, dto.getCurrency());
                }

                new AlertDialog.Builder(requireContext())
                        .setTitle("Choisir une action pour trader")
                        .setItems(displayItems, (dialog, which) -> {
                            InstrumentDto selected = list.get(which);
                            Intent intent = new Intent(requireContext(), TradeOrderActivity.class);
                            intent.putExtra(TradeOrderActivity.EXTRA_INSTRUMENT_ID, selected.getId());
                            intent.putExtra(TradeOrderActivity.EXTRA_ORDER_TYPE, "ACHAT");
                            tradeOrderLauncher.launch(intent);
                        })
                        .show();
            }

            @Override
            public void onFailure(@NonNull Call<List<InstrumentDto>> call, @NonNull Throwable t) {
                Toast.makeText(requireContext(), "Erreur réseau lors de la récupération des instruments", Toast.LENGTH_SHORT).show();
            }
        });
    }
}