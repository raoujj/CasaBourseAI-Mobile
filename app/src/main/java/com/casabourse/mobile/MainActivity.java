/*
 * Projet : CasaBourse AI
 * Fichier : MainActivity.java
 * Description : Activité principale hébergeant la BottomNavigationView, la Toolbar avec Options Menu et la navigation par Fragments
 * Responsable(s) :
 * - Nom Prénom
 */
package com.casabourse.mobile;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import com.casabourse.mobile.data.model.Instrument;
import com.casabourse.mobile.ui.details.StockDetailsActivity;
import com.casabourse.mobile.ui.favorites.FavoritesFragment;
import com.casabourse.mobile.ui.markets.MarketsFragment;
import com.casabourse.mobile.ui.news.NewsFragment;
import com.casabourse.mobile.ui.predictions.PredictionsActivity;
import com.casabourse.mobile.ui.settings.MoreFragment;
import com.casabourse.mobile.ui.trading.TradingFragment;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class MainActivity extends AppCompatActivity {

    private Toolbar toolbar;
    private BottomNavigationView bottomNavigationView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        toolbar = findViewById(R.id.toolbar_main);
        setSupportActionBar(toolbar);

        bottomNavigationView = findViewById(R.id.bottom_navigation);
        setupBottomNavigation();

        if (savedInstanceState == null) {
            loadFragment(new MarketsFragment(), false, "markets");
        }
    }

    private void setupBottomNavigation() {
        bottomNavigationView.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            Fragment selectedFragment = null;
            String tag = "";

            if (id == R.id.nav_markets) {
                selectedFragment = new MarketsFragment();
                tag = "markets";
            } else if (id == R.id.nav_news) {
                selectedFragment = new NewsFragment();
                tag = "news";
            } else if (id == R.id.nav_favorites) {
                selectedFragment = new FavoritesFragment();
                tag = "favorites";
            } else if (id == R.id.nav_trading) {
                selectedFragment = new TradingFragment();
                tag = "trading";
            } else if (id == R.id.nav_more) {
                selectedFragment = new MoreFragment();
                tag = "more";
            }

            if (selectedFragment != null) {
                getSupportFragmentManager().popBackStack(null, FragmentManager.POP_BACK_STACK_INCLUSIVE);
                loadFragment(selectedFragment, false, tag);
                return true;
            }
            return false;
        });
    }

    private void loadFragment(Fragment fragment, boolean addToBackStack, String tag) {
        FragmentTransaction transaction = getSupportFragmentManager().beginTransaction();
        transaction.replace(R.id.nav_host_fragment, fragment, tag);
        if (addToBackStack) {
            transaction.addToBackStack(tag);
        }
        transaction.commit();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.options_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_refresh) {
            Toast.makeText(this, "Actualisation des données de marché...", Toast.LENGTH_SHORT).show();
            Fragment current = getSupportFragmentManager().findFragmentById(R.id.nav_host_fragment);
            if (current instanceof MarketsFragment) {
                ((MarketsFragment) current).refreshData();
            }
            return true;
        } else if (id == R.id.action_about) {
            showAboutDialog();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void showAboutDialog() {
        new AlertDialog.Builder(this)
                .setTitle("À propos de CasaBourse AI")
                .setMessage("Projet : CasaBourse AI (TP1 Android)\n" +
                        "Module : Développement Mobile — EMSI\n" +
                        "Année Universitaire : 2026–2027\n" +
                        "Enseignante : Mme OUSSAHI Salma\n\n" +
                        "Application native de simulation boursière et de prévisions par Intelligence Artificielle (Bourse de Casablanca).")
                .setPositiveButton("Fermer", null)
                .show();
    }

    public void openStockDetails(Instrument instrument) {
        if (instrument != null) {
            Intent intent = new Intent(this, StockDetailsActivity.class);
            intent.putExtra(StockDetailsActivity.EXTRA_INSTRUMENT_ID, instrument.getId());
            intent.putExtra(StockDetailsActivity.EXTRA_SYMBOL, instrument.getSymbol());
            startActivity(intent);
        }
    }

    public void openPredictions(String instrumentId) {
        if (instrumentId != null) {
            Intent intent = new Intent(this, PredictionsActivity.class);
            intent.putExtra(PredictionsActivity.EXTRA_INSTRUMENT_ID, instrumentId);
            startActivity(intent);
        }
    }
}