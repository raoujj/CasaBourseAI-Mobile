/*
 * Fichier : FavoritesFragment.java
 * Responsable : AYOUB ENNEJAR
 * Rôle : Fragment de consultation et de gestion des actions favorites de l'utilisateur
 * Projet : CasaBourseAI - Application Android Java/XML
 */
package com.casabourse.mobile.ui.favorites;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.casabourse.mobile.R;
import com.casabourse.mobile.common.Resource;
import com.casabourse.mobile.data.model.Instrument;
import com.casabourse.mobile.ui.details.StockDetailsActivity;
import com.casabourse.mobile.ui.markets.InstrumentAdapter;

import java.util.List;

public class FavoritesFragment extends Fragment implements InstrumentAdapter.OnInstrumentClickListener {

    private FavoritesViewModel viewModel;
    private InstrumentAdapter adapter;
    private RecyclerView rvFavorites;
    private LinearLayout layoutEmpty;
    private ProgressBar pbFav;

    public static FavoritesFragment newInstance() {
        return new FavoritesFragment();
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_favorites, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(this).get(FavoritesViewModel.class);

        rvFavorites = view.findViewById(R.id.rv_favorites);
        layoutEmpty = view.findViewById(R.id.layout_fav_empty);
        pbFav = view.findViewById(R.id.pb_fav);

        adapter = new InstrumentAdapter(this);
        rvFavorites.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvFavorites.setAdapter(adapter);

        loadFavorites();
    }

    @Override
    public void onResume() {
        super.onResume();
        loadFavorites();
    }

    private void loadFavorites() {
        viewModel.getFavorites().observe(getViewLifecycleOwner(), resource -> {
            if (resource == null) return;
            pbFav.setVisibility(resource.status == Resource.Status.LOADING ? View.VISIBLE : View.GONE);
            if (resource.status == Resource.Status.SUCCESS && resource.data != null) {
                List<Instrument> favorites = resource.data;
                if (favorites.isEmpty()) {
                    layoutEmpty.setVisibility(View.VISIBLE);
                    rvFavorites.setVisibility(View.GONE);
                } else {
                    layoutEmpty.setVisibility(View.GONE);
                    rvFavorites.setVisibility(View.VISIBLE);
                    adapter.setInstruments(favorites);
                }
            }
        });
    }

    @Override
    public void onInstrumentClick(Instrument instrument) {
        if (instrument != null) {
            Intent intent = new Intent(requireContext(), StockDetailsActivity.class);
            intent.putExtra(StockDetailsActivity.EXTRA_INSTRUMENT_ID, instrument.getId());
            intent.putExtra(StockDetailsActivity.EXTRA_SYMBOL, instrument.getSymbol());
            startActivity(intent);
        }
    }

    @Override
    public void onFavoriteClick(Instrument instrument) {
        viewModel.toggleFavorite(instrument);
        loadFavorites();
        Toast.makeText(requireContext(), instrument.getSymbol() + " retiré des favoris", Toast.LENGTH_SHORT).show();
    }
}