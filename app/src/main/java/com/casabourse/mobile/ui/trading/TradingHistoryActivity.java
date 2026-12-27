/*
 * Projet : CasaBourse AI
 * Fichier : TradingHistoryActivity.java
 * Description : Écran d'historique des ordres simulés avec résolution des noms d'instruments et formatage de date (F7)
 * Responsable(s) :
 * - Nom Prénom
 */
package com.casabourse.mobile.ui.trading;

import android.content.Context;
import android.os.Bundle;
import android.util.Log;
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
import com.casabourse.mobile.data.remote.ApiService;
import com.casabourse.mobile.data.remote.NetworkClient;
import com.casabourse.mobile.data.remote.dto.InstrumentDto;
import com.casabourse.mobile.data.remote.dto.TradeOrderDto;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class TradingHistoryActivity extends AppCompatActivity {

    public static final String EXTRA_PORTFOLIO_ID = "portfolioId";
    private static final String TAG = "CASABOURSE_HISTORY";

    private TradingHistoryViewModel viewModel;
    private Toolbar toolbar;
    private ListView lvHistory;
    private TextView tvEmpty;
    private TradeOrderAdapter adapter;
    private final List<TradeOrderDto> ordersList = new ArrayList<>();
    private final Map<String, String> instrumentNameMap = new HashMap<>();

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

        adapter = new TradeOrderAdapter(this, ordersList, instrumentNameMap);
        lvHistory.setAdapter(adapter);

        setupListeners();
        loadInstrumentsMapAndHistory();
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

    private void loadInstrumentsMapAndHistory() {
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
                }
                loadHistory();
            }

            @Override
            public void onFailure(@NonNull Call<List<InstrumentDto>> call, @NonNull Throwable t) {
                loadHistory();
            }
        });
    }

    private void loadHistory() {
        viewModel.getTradeOrders().observe(this, resource -> {
            if (resource == null) return;

            if (resource.status == Resource.Status.SUCCESS && resource.data != null) {
                ordersList.clear();
                ordersList.addAll(resource.data);
                Log.d(TAG, "Historique chargé avec succès : " + ordersList.size() + " ordres");
                adapter.notifyDataSetChanged();

                if (ordersList.isEmpty()) {
                    tvEmpty.setVisibility(View.VISIBLE);
                    tvEmpty.setText("Aucun ordre pour le moment");
                    lvHistory.setVisibility(View.GONE);
                } else {
                    tvEmpty.setVisibility(View.GONE);
                    lvHistory.setVisibility(View.VISIBLE);
                }
            } else if (resource.status == Resource.Status.ERROR) {
                Log.e(TAG, "Erreur chargement historique : " + resource.message);
                tvEmpty.setVisibility(View.VISIBLE);
                tvEmpty.setText(resource.message != null ? resource.message : "Aucun ordre pour le moment");
                lvHistory.setVisibility(View.GONE);
            }
        });
    }

    private void showOrderDetailsDialog(TradeOrderDto order) {
        double total = order.getTotalAmount() != null ? order.getTotalAmount() :
                (order.getPrice() != null && order.getQuantity() != null ? order.getPrice() * order.getQuantity() : 0.0);

        String resolvedName = instrumentNameMap.get(order.getInstrumentId());
        if (resolvedName == null || resolvedName.isEmpty()) {
            resolvedName = order.getName() != null ? order.getName() : order.getInstrumentId();
        }

        String details = String.format(Locale.getDefault(),
                "ID Ordre : %s\nInstrument : %s\nType d'ordre : %s\nQuantité : %d actions\nPrix unitaire : %.2f MAD\nMontant Total : %.2f MAD\nDate & Heure : %s\nStatut : %s",
                order.getId() != null ? order.getId() : "N/A",
                resolvedName,
                order.getOrderType() != null ? order.getOrderType() : "ACHAT",
                order.getQuantity() != null ? order.getQuantity() : 0,
                order.getPrice() != null ? order.getPrice() : 0.0,
                total,
                formatTimestamp(order.getTimestamp()),
                order.getStatus() != null ? order.getStatus() : "EXECUTED");

        new AlertDialog.Builder(this)
                .setTitle("Récépissé d'Ordre Simulé")
                .setMessage(details)
                .setPositiveButton("Fermer", null)
                .show();
    }

    public static String formatTimestamp(String rawTimestamp) {
        if (rawTimestamp == null || rawTimestamp.isEmpty()) return "N/A";
        // Parse ISO or SQL date format and format to dd/MM/yyyy HH:mm
        String[] parsers = {"yyyy-MM-dd'T'HH:mm:ss", "yyyy-MM-dd HH:mm:ss", "yyyy-MM-dd'T'HH:mm:ss.SSS", "yyyy-MM-dd"};
        for (String pattern : parsers) {
            try {
                SimpleDateFormat sdfInput = new SimpleDateFormat(pattern, Locale.getDefault());
                Date date = sdfInput.parse(rawTimestamp);
                if (date != null) {
                    SimpleDateFormat sdfOutput = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
                    return sdfOutput.format(date);
                }
            } catch (ParseException ignored) {}
        }
        return rawTimestamp;
    }

    private static class TradeOrderAdapter extends ArrayAdapter<TradeOrderDto> {

        private final Map<String, String> nameMap;

        public TradeOrderAdapter(@NonNull Context context, @NonNull List<TradeOrderDto> objects, Map<String, String> nameMap) {
            super(context, 0, objects);
            this.nameMap = nameMap;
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

                String resolvedName = nameMap.get(order.getInstrumentId());
                if (resolvedName == null || resolvedName.isEmpty()) {
                    resolvedName = order.getName() != null ? order.getName() : order.getInstrumentId();
                }
                tvTitle.setText(resolvedName);

                int qty = order.getQuantity() != null ? order.getQuantity() : 0;
                double pr = order.getPrice() != null ? order.getPrice() : 0.0;
                tvDetails.setText(String.format(Locale.getDefault(), "%d actions • %.2f MAD / action", qty, pr));
                tvDate.setText(formatTimestamp(order.getTimestamp()));

                double total = order.getTotalAmount() != null ? order.getTotalAmount() : qty * pr;
                tvTotal.setText(FormatUtils.formatPrice(total, "MAD"));
            }

            return itemView;
        }
    }
}