/*
 * Projet : CasaBourse AI
 * Fichier : DividendsActivity.java
 * Description : Écran de consultation des dividendes par année connecté à l'API C# ASP.NET Core (F9)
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

import com.casabourse.mobile.R;
import com.casabourse.mobile.common.FormatUtils;
import com.casabourse.mobile.common.Resource;
import com.casabourse.mobile.data.remote.dto.DividendDto;
import com.casabourse.mobile.data.repository.DividendsRepository;

import java.util.ArrayList;
import java.util.List;

public class DividendsActivity extends AppCompatActivity {

    public static final String EXTRA_SELECTED_YEAR = "selectedYear";

    private DividendsRepository repository;
    private Toolbar toolbar;
    private Spinner spinnerYear;
    private ListView lvDividends;
    private TextView tvEmpty;

    private final List<String> yearsList = new ArrayList<>();
    private final List<DividendDto> dividendsList = new ArrayList<>();
    private DividendAdapter adapter;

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

        repository = new DividendsRepository();

        initViews();
        setupToolbar();
        setupSpinner();

        adapter = new DividendAdapter(this, dividendsList);
        lvDividends.setAdapter(adapter);

        int initialYear = 2026;
        if (getIntent() != null && getIntent().hasExtra(EXTRA_SELECTED_YEAR)) {
            initialYear = getIntent().getIntExtra(EXTRA_SELECTED_YEAR, 2026);
        }

        int yearIndex = yearsList.indexOf(String.valueOf(initialYear));
        if (yearIndex >= 0) {
            spinnerYear.setSelection(yearIndex);
        }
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
        yearsList.clear();
        yearsList.add("2026");
        yearsList.add("2025");
        yearsList.add("2024");
        yearsList.add("2023");

        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, yearsList);
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerYear.setAdapter(spinnerAdapter);

        spinnerYear.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                try {
                    int selectedYear = Integer.parseInt(yearsList.get(position));
                    loadDividendsForYear(selectedYear);
                } catch (NumberFormatException e) {
                    loadDividendsForYear(2026);
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    private void loadDividendsForYear(int year) {
        repository.getDividendsByYear(year).observe(this, resource -> {
            if (resource == null) return;

            if (resource.status == Resource.Status.SUCCESS && resource.data != null) {
                dividendsList.clear();
                dividendsList.addAll(resource.data);
                adapter.notifyDataSetChanged();

                if (dividendsList.isEmpty()) {
                    tvEmpty.setVisibility(View.VISIBLE);
                    tvEmpty.setText("Aucun dividende disponible pour l'année " + year);
                    lvDividends.setVisibility(View.GONE);
                } else {
                    tvEmpty.setVisibility(View.GONE);
                    lvDividends.setVisibility(View.VISIBLE);
                }
            } else if (resource.status == Resource.Status.ERROR) {
                tvEmpty.setVisibility(View.VISIBLE);
                tvEmpty.setText(resource.message != null ? resource.message : "Dividendes indisponibles (Serveur C# non connecté)");
                lvDividends.setVisibility(View.GONE);
            }
        });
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
                TextView tvSymbolName = itemView.findViewById(R.id.tv_div_symbol_name);
                TextView tvDates = itemView.findViewById(R.id.tv_div_dates);
                TextView tvAmount = itemView.findViewById(R.id.tv_div_amount);
                TextView tvYear = itemView.findViewById(R.id.tv_div_year);

                String name = (dividend.getName() != null ? dividend.getName() : "") +
                        (dividend.getSymbol() != null ? " (" + dividend.getSymbol() + ")" : "");
                tvSymbolName.setText(name);

                String dates = "Détachement : " + (dividend.getDetachmentDate() != null ? dividend.getDetachmentDate() : "N/A") +
                        " • Paiement : " + (dividend.getPaymentDate() != null ? dividend.getPaymentDate() : "N/A");
                tvDates.setText(dates);

                double amount = dividend.getAmountPerShare() != null ? dividend.getAmountPerShare() : 0.0;
                tvAmount.setText(FormatUtils.formatPrice(amount, "MAD") + " / action");
                tvYear.setText("Exercice " + (dividend.getYear() != null ? dividend.getYear() : ""));
            }

            return itemView;
        }
    }
}