/*
 * Projet : CasaBourse AI
 * Fichier : TradeOrderActivity.java
 * Description : Écran d'exécution d'un ordre d'achat ou de vente transmis à l'API C# ASP.NET Core (F6)
 * Responsable(s) :
 * - Nom Prénom
 */
package com.casabourse.mobile.ui.trading;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;

import com.casabourse.mobile.R;
import com.casabourse.mobile.common.FormatUtils;
import com.casabourse.mobile.common.Resource;
import com.casabourse.mobile.data.remote.dto.OverviewDto;
import com.casabourse.mobile.data.repository.StockDetailsRepository;
import com.casabourse.mobile.data.repository.TradingRepository;
import com.google.android.material.button.MaterialButton;

import java.math.BigDecimal;
import java.util.Locale;

public class TradeOrderActivity extends AppCompatActivity {

    public static final String EXTRA_INSTRUMENT_ID = "instrumentId";
    public static final String EXTRA_ORDER_TYPE = "orderType"; // "BUY" ou "SELL"

    private StockDetailsRepository stockRepository;
    private TradingRepository tradingRepository;

    private Toolbar toolbar;
    private TextView tvName;
    private TextView tvTypeBadge;
    private TextView tvPrice;
    private TextView tvUserAvailableInfo;
    private EditText etQuantity;
    private TextView tvTotalAmount;
    private MaterialButton btnConfirm;
    private MaterialButton btnCancel;

    private String instrumentId;
    private String orderType;
    private double unitPrice = 0.0;
    private String instrumentSymbol = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        androidx.activity.EdgeToEdge.enable(this);
        setContentView(R.layout.activity_trade_order);

        androidx.core.view.ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            androidx.core.graphics.Insets systemBars = insets.getInsets(androidx.core.view.WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        stockRepository = new StockDetailsRepository();
        tradingRepository = new TradingRepository();

        if (getIntent() != null) {
            instrumentId = getIntent().getStringExtra(EXTRA_INSTRUMENT_ID);
            orderType = getIntent().getStringExtra(EXTRA_ORDER_TYPE);
        }

        if (instrumentId == null) instrumentId = "1";
        if (orderType == null) orderType = "BUY";

        initViews();
        setupToolbar();
        loadInstrumentData();
        setupListeners();
    }

    private void initViews() {
        toolbar = findViewById(R.id.toolbar);
        tvName = findViewById(R.id.tv_order_instrument_name);
        tvTypeBadge = findViewById(R.id.tv_order_type_badge);
        tvPrice = findViewById(R.id.tv_order_price);
        tvUserAvailableInfo = findViewById(R.id.tv_user_available_info);
        etQuantity = findViewById(R.id.et_order_quantity);
        tvTotalAmount = findViewById(R.id.tv_order_total_amount);
        btnConfirm = findViewById(R.id.btn_confirm_order);
        btnCancel = findViewById(R.id.btn_cancel_order);
    }

    private void setupToolbar() {
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());
    }

    private void loadInstrumentData() {
        boolean isBuy = "BUY".equalsIgnoreCase(orderType) || "ACHAT".equalsIgnoreCase(orderType);
        String displayType = isBuy ? "ACHAT" : "VENTE";
        tvTypeBadge.setText(displayType);

        if (isBuy) {
            tvTypeBadge.setBackgroundResource(R.drawable.bg_pill_up);
            tvTypeBadge.setTextColor(ContextCompat.getColor(this, R.color.green_up));
        } else {
            tvTypeBadge.setBackgroundResource(R.drawable.bg_pill_down);
            tvTypeBadge.setTextColor(ContextCompat.getColor(this, R.color.red_down));
        }

        stockRepository.getOverview(instrumentId).observe(this, resource -> {
            if (resource != null && resource.status == Resource.Status.SUCCESS && resource.data != null) {
                OverviewDto dto = resource.data;
                unitPrice = dto.getLastObservedPrice() != null ? dto.getLastObservedPrice() : 0.0;
                instrumentSymbol = dto.getSymbol() != null ? dto.getSymbol() : "";
                tvName.setText((dto.getName() != null ? dto.getName() : "") + " (" + instrumentSymbol + ")");
                tvPrice.setText(String.format(Locale.getDefault(), "Prix de simulation : %.2f MAD / action", unitPrice));
                tvUserAvailableInfo.setText("Validation par le serveur C# lors de la transmission");
                calculateTotal();
            } else if (resource != null && resource.status == Resource.Status.ERROR) {
                tvUserAvailableInfo.setText("Erreur : Serveur indisponible pour récupérer le cours");
            }
        });
    }

    private void setupListeners() {
        etQuantity.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                calculateTotal();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        btnConfirm.setOnClickListener(v -> validateAndConfirmOrder());
        btnCancel.setOnClickListener(v -> finish());
    }

    private void calculateTotal() {
        String qtyStr = etQuantity.getText().toString().trim();
        if (qtyStr.isEmpty()) {
            tvTotalAmount.setText("0,00 MAD");
            return;
        }

        try {
            int qty = Integer.parseInt(qtyStr);
            if (qty <= 0) {
                tvTotalAmount.setText("0,00 MAD");
                return;
            }
            BigDecimal totalDecimal = BigDecimal.valueOf(unitPrice).multiply(BigDecimal.valueOf(qty));
            tvTotalAmount.setText(FormatUtils.formatPrice(totalDecimal.doubleValue(), "MAD"));
        } catch (NumberFormatException e) {
            tvTotalAmount.setText("0,00 MAD");
        }
    }

    private void validateAndConfirmOrder() {
        String qtyStr = etQuantity.getText().toString().trim();
        if (qtyStr.isEmpty()) {
            etQuantity.setError("Veuillez saisir une quantité.");
            return;
        }

        int quantity;
        try {
            quantity = Integer.parseInt(qtyStr);
            if (quantity <= 0) {
                etQuantity.setError("La quantité doit être supérieure à zéro.");
                return;
            }
        } catch (NumberFormatException e) {
            etQuantity.setError("Quantité invalide.");
            return;
        }

        boolean isBuy = "BUY".equalsIgnoreCase(orderType) || "ACHAT".equalsIgnoreCase(orderType);
        BigDecimal totalCostDecimal = BigDecimal.valueOf(unitPrice).multiply(BigDecimal.valueOf(quantity));
        double totalCost = totalCostDecimal.doubleValue();

        String displayType = isBuy ? "l'ACHAT" : "la VENTE";
        String message = String.format(Locale.getDefault(),
                "Transmettre %s de %d actions de %s au prix unitaire de %.2f MAD au serveur C# ?\n\nMontant total : %.2f MAD",
                displayType, quantity, instrumentSymbol, unitPrice, totalCost);

        new AlertDialog.Builder(this)
                .setTitle("Confirmation de transmission d'Ordre")
                .setMessage(message)
                .setPositiveButton("Transmettre au Serveur", (dialog, which) -> {
                    String apiType = isBuy ? "ACHAT" : "VENTE";
                    tradingRepository.submitTradeOrder(instrumentId, apiType, quantity, unitPrice).observe(TradeOrderActivity.this, res -> {
                        if (res == null) return;
                        if (res.status == Resource.Status.SUCCESS) {
                            Toast.makeText(TradeOrderActivity.this, "Ordre validé et exécuté par le serveur C# !", Toast.LENGTH_LONG).show();
                            setResult(RESULT_OK);
                            finish();
                        } else if (res.status == Resource.Status.ERROR) {
                            new AlertDialog.Builder(TradeOrderActivity.this)
                                    .setTitle("Échec de l'Ordre")
                                    .setMessage(res.message != null ? res.message : "Erreur de transmission d'ordre au serveur")
                                    .setPositiveButton("OK", null)
                                    .show();
                        }
                    });
                })
                .setNegativeButton("Annuler", null)
                .show();
    }
}