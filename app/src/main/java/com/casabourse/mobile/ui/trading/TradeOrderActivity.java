/*
 * Projet : CasaBourse AI
 * Fichier : TradeOrderActivity.java
 * Description : Écran d'exécution d'un ordre d'achat/vente avec traçabilité Logcat, vérification de solde et ID d'instrument réel (F6)
 * Responsable(s) :
 * - Nom Prénom
 */
package com.casabourse.mobile.ui.trading;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.ViewModelProvider;

import com.casabourse.mobile.R;
import com.casabourse.mobile.common.FormatUtils;
import com.casabourse.mobile.common.Resource;
import com.casabourse.mobile.data.remote.dto.OverviewDto;
import com.google.android.material.button.MaterialButton;

import java.math.BigDecimal;
import java.util.Locale;

public class TradeOrderActivity extends AppCompatActivity {

    public static final String EXTRA_INSTRUMENT_ID = "instrumentId";
    public static final String EXTRA_ORDER_TYPE = "orderType"; // "ACHAT" ou "VENTE"
    private static final String TAG = "CASABOURSE_ORDER";

    private TradeOrderViewModel viewModel;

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
    private String instrumentName = "";
    private double availableCash = 100000.0; // Par défaut, mis à jour par le portefeuille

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

        viewModel = new ViewModelProvider(this).get(TradeOrderViewModel.class);

        if (getIntent() != null) {
            instrumentId = getIntent().getStringExtra(EXTRA_INSTRUMENT_ID);
            orderType = getIntent().getStringExtra(EXTRA_ORDER_TYPE);
        }

        if (instrumentId == null) instrumentId = "1";
        if (orderType == null) orderType = "ACHAT";

        // Normalisation en majuscules strictes demandées par le backend
        if ("BUY".equalsIgnoreCase(orderType)) orderType = "ACHAT";
        if ("SELL".equalsIgnoreCase(orderType)) orderType = "VENTE";

        initViews();
        setupToolbar();
        loadInstrumentData();
        loadPortfolioCash();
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

    private void loadPortfolioCash() {
        viewModel.getPortfolio().observe(this, resource -> {
            if (resource != null && resource.status == Resource.Status.SUCCESS && resource.data != null) {
                availableCash = resource.data.getCashBalance();
            }
        });
    }

    private void loadInstrumentData() {
        boolean isBuy = "ACHAT".equalsIgnoreCase(orderType);
        tvTypeBadge.setText(orderType);

        if (isBuy) {
            tvTypeBadge.setBackgroundResource(R.drawable.bg_pill_up);
            tvTypeBadge.setTextColor(ContextCompat.getColor(this, R.color.green_up));
        } else {
            tvTypeBadge.setBackgroundResource(R.drawable.bg_pill_down);
            tvTypeBadge.setTextColor(ContextCompat.getColor(this, R.color.red_down));
        }

        Log.d(TAG, "Chargement overview pour instrumentId = " + instrumentId);

        viewModel.getOverview(instrumentId).observe(this, resource -> {
            if (resource != null && resource.status == Resource.Status.SUCCESS && resource.data != null) {
                OverviewDto dto = resource.data;
                unitPrice = dto.getLastObservedPrice() != null ? dto.getLastObservedPrice() : 0.0;
                instrumentSymbol = dto.getSymbol() != null ? dto.getSymbol() : "";
                instrumentName = dto.getName() != null ? dto.getName() : "";
                updateUI();
            } else if (resource != null && resource.status == Resource.Status.ERROR) {
                Log.e(TAG, "Erreur chargement overview : " + resource.message);
                tvUserAvailableInfo.setText("Erreur : Serveur indisponible pour récupérer le cours");
            }
        });
    }

    private void updateUI() {
        String displayName = instrumentName;
        if (!instrumentSymbol.isEmpty()) {
            displayName += " (" + instrumentSymbol + ")";
        }
        tvName.setText(displayName);
        tvPrice.setText(String.format(Locale.getDefault(), "Prix de simulation : %.2f MAD / action (Estimation)", unitPrice));
        tvUserAvailableInfo.setText(String.format(Locale.getDefault(), "Liquidités disponibles : %.2f MAD", availableCash));
        calculateTotal();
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
            BigDecimal totalDecimal = BigDecimal.valueOf(unitPrice).multiply(BigDecimal.valueOf(quantityDouble(qty)));
            tvTotalAmount.setText(FormatUtils.formatPrice(totalDecimal.doubleValue(), "MAD"));
        } catch (NumberFormatException e) {
            tvTotalAmount.setText("0,00 MAD");
        }
    }

    private double quantityDouble(int qty) {
        return (double) qty;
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
            if (quantity <= 0 || quantity > 1000000) {
                etQuantity.setError("La quantité doit être comprise entre 1 et 1 000 000.");
                return;
            }
        } catch (NumberFormatException e) {
            etQuantity.setError("Quantité invalide.");
            return;
        }

        BigDecimal totalCostDecimal = BigDecimal.valueOf(unitPrice).multiply(BigDecimal.valueOf(quantity));
        double totalCost = totalCostDecimal.doubleValue();

        // Bug 5 : Vérification de solde côté client pour Achat
        boolean isBuy = "ACHAT".equalsIgnoreCase(orderType);
        if (isBuy && totalCost > availableCash) {
            new AlertDialog.Builder(this)
                    .setTitle("Fonds Insuffisants")
                    .setMessage(String.format(Locale.getDefault(), "Le montant total estimé (%.2f MAD) dépasse vos liquidités disponibles (%.2f MAD).", totalCost, availableCash))
                    .setPositiveButton("OK", null)
                    .show();
            return;
        }

        String displayType = isBuy ? "l'ACHAT" : "la VENTE";
        String message = String.format(Locale.getDefault(),
                "Transmettre %s de %d actions de %s au prix estimé de %.2f MAD ?\n\nMontant total estimé : %.2f MAD",
                displayType, quantity, !instrumentSymbol.isEmpty() ? instrumentSymbol : instrumentName, unitPrice, totalCost);

        new AlertDialog.Builder(this)
                .setTitle("Confirmation de transmission d'Ordre")
                .setMessage(message)
                .setPositiveButton("Transmettre au Serveur", (dialog, which) -> executeOrder(quantity))
                .setNegativeButton("Annuler", null)
                .show();
    }

    private void executeOrder(int quantity) {
        Log.d(TAG, "Transmission ordre vers le backend : instrumentId=" + instrumentId + ", orderType=" + orderType + ", quantity=" + quantity);

        viewModel.submitTradeOrder(instrumentId, orderType, quantity).observe(this, res -> {
            if (res == null) return;

            if (res.status == Resource.Status.SUCCESS && res.data != null) {
                Log.d(TAG, "Ordre exécuté avec succès par le serveur ! ID = " + res.data.getId());
                Toast.makeText(TradeOrderActivity.this, "Ordre validé et exécuté par le serveur !", Toast.LENGTH_LONG).show();
                setResult(RESULT_OK);
                finish();
            } else if (res.status == Resource.Status.ERROR) {
                String serverErr = res.message != null ? res.message : "Erreur de transmission d'ordre au serveur";
                Log.e(TAG, "Échec de l'ordre retourné par le serveur : " + serverErr);
                new AlertDialog.Builder(TradeOrderActivity.this)
                        .setTitle("Échec de l'Ordre")
                        .setMessage(serverErr)
                        .setPositiveButton("OK", null)
                        .show();
            }
        });
    }
}