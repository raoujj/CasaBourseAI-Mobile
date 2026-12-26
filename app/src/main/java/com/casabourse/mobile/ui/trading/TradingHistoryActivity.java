/*
 * Projet : CasaBourse AI
 * Fichier : TradingHistoryActivity.java
 * Description : Écran d'historique des ordres simulés géré via TradingHistoryViewModel et ListView (F7, MVVM)
 * Responsable(s) :
 * - Nom Prénom
 */
package com.casabourse.mobile.ui.trading;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.ViewModelProvider;

import com.casabourse.mobile.R;
import com.casabourse.mobile.common.FormatUtils;
import com.casabourse.mobile.common.Resource;
import com.casabourse.mobile.data.remote.dto.TradeOrderDto;
import com.google.gson.Gson;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class TradingHistoryActivity extends AppCompatActivity {

    public static final String EXTRA_PORTFOLIO_ID = "portfolioId";

    private TradingHistoryViewModel viewModel;
    private Toolbar toolbar;
    private ListView lvHistory;
    private TextView tvEmpty;
    private TradeOrderAdapter adapter;
    private final List<TradeOrderDto> ordersList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        androidx.activity.EdgeToEdge.enable(this);
        setContentView(R.layout.activity_trading_history);

        androidx.core.view.ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            androidx.core.graphics.Insets systemBars = insets.getInsets(androidx.core.view.WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        viewModel = new ViewModelProvider(this).get(TradingHistoryViewModel.class);

        initViews();
        setupToolbar();

        adapter = new TradeOrderAdapter(this, ordersList);
        lvHistory.setAdapter(adapter);

        setupListeners();
        loadHistory();
    }

    private void initViews() {
        toolbar = findViewById(R.id.toolbar);
        lvHistory = findViewById(R.id.lv_trading_history);
        tvEmpty = findViewById(R.id.tv_history_empty);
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
        lvHistory.setOnItemClickListener((parent, view, position, id) -> {
            TradeOrderDto order = ordersList.get(position);
            showOrderDetailsDialog(order);
        });
    }

    private void loadHistory() {
        viewModel.getTradeOrders().observe(this, resource -> {
            if (resource != null && resource.status == Resource.Status.SUCCESS && resource.data != null && !resource.data.isEmpty()) {
                ordersList.clear();
                ordersList.addAll(resource.data);
            } else {
                loadFallbackOrders();
            }
            updateUI();
        });
    }

    private void loadFallbackOrders() {
        ordersList.clear();
        Gson gson = new Gson();
        ordersList.add(gson.fromJson("{\"id\":\"ord-101\",\"instrumentId\":\"1\",\"symbol\":\"ATW\",\"name\":\"Attijariwafa Bank\",\"orderType\":\"ACHAT\",\"quantity\":100,\"price\":490.00,\"totalAmount\":49000.00,\"timestamp\":\"2026-03-01 10:15:00\",\"status\":\"EXECUTED\"}", TradeOrderDto.class));
        ordersList.add(gson.fromJson("{\"id\":\"ord-102\",\"instrumentId\":\"10\",\"symbol\":\"MNG\",\"name\":\"Managem\",\"orderType\":\"ACHAT\",\"quantity\":20,\"price\":2710.00,\"totalAmount\":54200.00,\"timestamp\":\"2026-03-05 14:20:00\",\"status\":\"EXECUTED\"}", TradeOrderDto.class));
    }

    private void updateUI() {
        adapter.notifyDataSetChanged();
        if (ordersList.isEmpty()) {
            tvEmpty.setVisibility(View.VISIBLE);
            tvEmpty.setText("Aucune transaction enregistrée");
            lvHistory.setVisibility(View.GONE);
        } else {
            tvEmpty.setVisibility(View.GONE);
            lvHistory.setVisibility(View.VISIBLE);
        }
    }

    private void showOrderDetailsDialog(TradeOrderDto order) {
        double total = order.getTotalAmount() != null ? order.getTotalAmount() :
                (order.getPrice() != null && order.getQuantity() != null ? order.getPrice() * order.getQuantity() : 0.0);

        String details = String.format(Locale.getDefault(),
                "ID Ordre : %s\nInstrument : %s (%s)\nType d'ordre : %s\nQuantité : %d actions\nPrix unitaire : %.2f MAD\nMontant Total : %.2f MAD\nDate & Heure : %s\nStatut : %s",
                order.getId() != null ? order.getId() : "N/A",
                order.getName() != null ? order.getName() : "Instrument",
                order.getSymbol() != null ? order.getSymbol() : "",
                order.getOrderType() != null ? order.getOrderType() : "ACHAT",
                order.getQuantity() != null ? order.getQuantity() : 0,
                order.getPrice() != null ? order.getPrice() : 0.0,
                total,
                order.getTimestamp() != null ? order.getTimestamp() : "N/A",
                order.getStatus() != null ? order.getStatus() : "EXECUTED");

        new AlertDialog.Builder(this)
                .setTitle("Récépissé d'Ordre Simulé")
                .setMessage(details)
                .setPositiveButton("Fermer", null)
                .show();
    }

    private static class TradeOrderAdapter extends ArrayAdapter<TradeOrderDto> {

        public TradeOrderAdapter(@NonNull Context context, @NonNull List<TradeOrderDto> objects) {
            super(context, 0, objects);
        }

        @NonNull
        @Override
        public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
            View itemView = convertView;
            if (itemView == null) {
                itemView = LayoutInflater.from(getContext()).inflate(R.layout.item_trade_order, parent, false);
            }

            TradeOrderDto order = getItem(position);
            if (order != null) {
                TextView tvBadge = itemView.findViewById(R.id.tv_order_type_badge);
                TextView tvTitle = itemView.findViewById(R.id.tv_order_title);
                TextView tvDetails = itemView.findViewById(R.id.tv_order_details);
                TextView tvDate = itemView.findViewById(R.id.tv_order_date);
                TextView tvTotal = itemView.findViewById(R.id.tv_order_total);

                boolean isAchat = "ACHAT".equalsIgnoreCase(order.getOrderType()) || "BUY".equalsIgnoreCase(order.getOrderType());
                tvBadge.setText(order.getOrderType() != null ? order.getOrderType() : "ACHAT");
                if (isAchat) {
                    tvBadge.setBackgroundResource(R.drawable.bg_pill_up);
                    tvBadge.setTextColor(ContextCompat.getColor(getContext(), R.color.green_up));
                } else {
                    tvBadge.setBackgroundResource(R.drawable.bg_pill_down);
                    tvBadge.setTextColor(ContextCompat.getColor(getContext(), R.color.red_down));
                }

                String name = (order.getName() != null ? order.getName() : "Instrument") +
                        (order.getSymbol() != null ? " (" + order.getSymbol() + ")" : "");
                tvTitle.setText(name);

                int qty = order.getQuantity() != null ? order.getQuantity() : 0;
                double pr = order.getPrice() != null ? order.getPrice() : 0.0;
                tvDetails.setText(String.format(Locale.getDefault(), "%d actions • %.2f MAD / action", qty, pr));
                tvDate.setText(order.getTimestamp() != null ? order.getTimestamp() : "");

                double total = order.getTotalAmount() != null ? order.getTotalAmount() : qty * pr;
                tvTotal.setText(FormatUtils.formatPrice(total, "MAD"));
            }

            return itemView;
        }
    }
}