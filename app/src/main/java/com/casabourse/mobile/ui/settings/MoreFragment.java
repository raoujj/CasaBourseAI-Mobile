/*
 * Projet : CasaBourse AI
 * Fichier : MoreFragment.java
 * Description : Fragment Plus avec accès aux dividendes, vérification de l'état de santé du serveur C# et informations du projet
 * Responsable(s) :
 * - Nom Prénom
 */
package com.casabourse.mobile.ui.settings;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.casabourse.mobile.R;
import com.casabourse.mobile.data.remote.ApiService;
import com.casabourse.mobile.data.remote.NetworkClient;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MoreFragment extends Fragment {

    private SettingsViewModel viewModel;
    private MaterialCardView cardDividends;
    private MaterialButton btnCheckHealth;
    private TextView tvServerStatus;

    public static MoreFragment newInstance() {
        return new MoreFragment();
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_more, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(this).get(SettingsViewModel.class);

        cardDividends = view.findViewById(R.id.card_dividends);
        btnCheckHealth = view.findViewById(R.id.btn_check_health);
        tvServerStatus = view.findViewById(R.id.tv_server_status);

        if (cardDividends != null) {
            cardDividends.setOnClickListener(v -> {
                Intent intent = new Intent(requireContext(), DividendsActivity.class);
                intent.putExtra(DividendsActivity.EXTRA_SELECTED_YEAR, 2026);
                startActivity(intent);
            });
        }

        if (btnCheckHealth != null) {
            btnCheckHealth.setOnClickListener(v -> checkServerHealth());
        }
    }

    private void checkServerHealth() {
        if (tvServerStatus != null) {
            tvServerStatus.setText("Vérification en cours...");
            tvServerStatus.setTextColor(ContextCompat.getColor(requireContext(), R.color.text_secondary));
        }

        ApiService apiService = NetworkClient.getApiService();
        apiService.checkHealth().enqueue(new Callback<ResponseBody>() {
            @Override
            public void onResponse(@NonNull Call<ResponseBody> call, @NonNull Response<ResponseBody> response) {
                if (!isAdded()) return;
                String timeStr = new SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(new Date());
                if (response.isSuccessful()) {
                    tvServerStatus.setText("Serveur connecté (Vérifié à " + timeStr + ")");
                    tvServerStatus.setTextColor(ContextCompat.getColor(requireContext(), R.color.green_up));
                } else {
                    tvServerStatus.setText("Serveur injoignable (HTTP " + response.code() + " à " + timeStr + ")");
                    tvServerStatus.setTextColor(ContextCompat.getColor(requireContext(), R.color.red_down));
                }
            }

            @Override
            public void onFailure(@NonNull Call<ResponseBody> call, @NonNull Throwable t) {
                if (!isAdded()) return;
                String timeStr = new SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(new Date());
                tvServerStatus.setText("Serveur injoignable (" + timeStr + ")");
                tvServerStatus.setTextColor(ContextCompat.getColor(requireContext(), R.color.red_down));
            }
        });
    }
}