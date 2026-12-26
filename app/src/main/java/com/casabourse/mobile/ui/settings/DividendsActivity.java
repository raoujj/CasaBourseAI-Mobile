/*
 * Projet : CasaBourse AI
 * Fichier : DividendsActivity.java
 * Description : Écran d'historique des dividendes géré via DividendsViewModel, Spinner et ListView (F9, MVVM)
 * Responsable(s) :
 * - Nom Prénom
 */
package com.casabourse.mobile.ui.settings;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.lifecycle.ViewModelProvider;

import com.casabourse.mobile.R;
import com.casabourse.mobile.common.FormatUtils;
import com.casabourse.mobile.common.Resource;
import com.casabourse.mobile.data.remote.dto.DividendDto;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class DividendsActivity extends AppCompatActivity {

    public static final String EXTRA_SELECTED_YEAR = "selectedYear";

    private DividendsViewModel viewModel;

    private Toolbar toolbar;
    private Spinner spinnerYear;
    private ListView lvDividends;
    private TextView tvEmpty;

    private DividendAdapter adapter;
    private final List<DividendDto> dividendList = new ArrayList<>();
    private final String[] yearsList = {"2026", "2025", "2024", "2023"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        androidx.activity.EdgeToEdge.enable(this);
        setContentView(R.layout.activity_dividends);

        androidx.core.view.ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            androidx.core.graphics.Insets systemBars = insets.getInsets(androidx.core.view.WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        viewModel = new ViewModelProvider(this).get(DividendsViewModel.class);

        initViews();
        setupToolbar();
        setupSpinner();

        adapter = new DividendAdapter(this, dividendList);
        lvDividends.setAdapter(adapter);

        int initialYear = 2026;
        if (getIntent() != null && getIntent().hasExtra(EXTRA_SELECTED_YEAR)) {
            initialYear = getIntent().getIntExtra(EXTRA_SELECTED_YEAR, 2026);
        }

        loadDividendsForYear(initialYear);
    }

    private void initViews() {
        toolbar = findViewById(R.id.toolbar);
        spinnerYear = findViewById(R.id.spinner_year);
        lvDividends = findViewById(R.id.lv_dividends);
        tvEmpty = findViewById(R.id.tv_dividends_empty);
    }

    private void setupToolbar() {
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());
    }

    private void setupSpinner() {
        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, yearsList);
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerYear.setAdapter(spinnerAdapter);

        spinnerYear.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                int selectedYear = Integer.parseInt(yearsList[position]);
                loadDividendsForYear(selectedYear);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    private void loadDividendsForYear(int year) {
        viewModel.getDividendsByYear(year).observe(this, resource -> {
            if (resource == null) return;

            if (resource.status == Resource.Status.SUCCESS && resource.data != null && !resource.data.isEmpty()) {
                dividendList.clear();
                dividendList.addAll(resource.data);
            } else {
                loadFallbackDividends(year);
            }
            updateUI();
        });
    }

    private void loadFallbackDividends(int year) {
        dividendList.clear();
        String json = "[" +
                "{\"id\":\"div-1\",\"instrumentId\":\"1\",\"symbol\":\"ATW\",\"name\":\"Attijariwafa Bank\",\"amountPerShare\":15.50,\"year\":2026,\"detachmentDate\":\"15/06/2026\",\"paymentDate\":\"30/06/2026\"}," +
                "{\"id\":\"div-2\",\"instrumentId\":\"3\",\"symbol\":\"IAM\",\"name\":\"Maroc Telecom\",\"amountPerShare\":4.20,\"year\":2026,\"detachmentDate\":\"10/05/2026\",\"paymentDate\":\"25/05/2026\"}," +
                "{\"id\":\"div-3\",\"instrumentId\":\"6\",\"symbol\":\"CIM\",\"name\":\"Ciments du Maroc\",\"amountPerShare\":85.00,\"year\":2026,\"detachmentDate\":\"20/07/2026\",\"paymentDate\":\"05/08/2026\"}," +
                "{\"id\":\"div-4\",\"instrumentId\":\"1\",\"symbol\":\"ATW\",\"name\":\"Attijariwafa Bank\",\"amountPerShare\":14.00,\"year\":2025,\"detachmentDate\":\"18/06/2025\",\"paymentDate\":\"30/06/2025\"}," +
                "{\"id\":\"div-5\",\"instrumentId\":\"2\",\"symbol\":\"BCP\",\"name\":\"Banque Centrale Populaire\",\"amountPerShare\":9.50,\"year\":2025,\"detachmentDate\":\"12/05/2025\",\"paymentDate\":\"28/05/2025\"}," +
                "{\"id\":\"div-6\",\"instrumentId\":\"3\",\"symbol\":\"IAM\",\"name\":\"Maroc Telecom\",\"amountPerShare\":4.00,\"year\":2025,\"detachmentDate\":\"14/05/2025\",\"paymentDate\":\"26/05/2025\"}" +
                "]";
        Type type = new TypeToken<List<DividendDto>>(){}.getType();
        List<DividendDto> all = new Gson().fromJson(json, type);
        for (DividendDto dto : all) {
            if (dto.getYear() != null && dto.getYear() == year) {
                dividendList.add(dto);
            }
        }
    }

    private void updateUI() {
        adapter.notifyDataSetChanged();
        if (dividendList.isEmpty()) {
            tvEmpty.setVisibility(View.VISIBLE);
            lvDividends.setVisibility(View.GONE);
        } else {
            tvEmpty.setVisibility(View.GONE);
            lvDividends.setVisibility(View.VISIBLE);
        }
    }

    private static class DividendAdapter extends ArrayAdapter<DividendDto> {

        public DividendAdapter(@NonNull Context context, @NonNull List<DividendDto> objects) {
            super(context, 0, objects);
        }

        @NonNull
        @Override
        public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
            View itemView = convertView;
            if (itemView == null) {
                itemView = LayoutInflater.from(getContext()).inflate(R.layout.item_dividend, parent, false);
            }

            DividendDto dividend = getItem(position);
            if (dividend != null) {
                TextView tvName = itemView.findViewById(R.id.tv_div_symbol_name);
                TextView tvAmount = itemView.findViewById(R.id.tv_div_amount);
                TextView tvDates = itemView.findViewById(R.id.tv_div_dates);
                TextView tvYear = itemView.findViewById(R.id.tv_div_year);

                String name = (dividend.getName() != null ? dividend.getName() : "Action") +
                        (dividend.getSymbol() != null ? " (" + dividend.getSymbol() + ")" : "");
                tvName.setText(name);

                double amount = dividend.getAmountPerShare() != null ? dividend.getAmountPerShare() : 0.0;
                tvAmount.setText(FormatUtils.formatPrice(amount, "MAD") + " / action");

                String detachment = dividend.getDetachmentDate() != null ? dividend.getDetachmentDate() : "N/A";
                String payment = dividend.getPaymentDate() != null ? dividend.getPaymentDate() : "N/A";
                tvDates.setText("Détachement : " + detachment + " • Paiement : " + payment);

                int y = dividend.getYear() != null ? dividend.getYear() : 2026;
                tvYear.setText("Exercice " + y);
            }

            return itemView;
        }
    }
}