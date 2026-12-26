/*
 * Projet : CasaBourse AI
 * Fichier : HeatmapAdapter.java
 * Description : Adaptateur ArrayAdapter<Instrument> personnalisé pour la Carte de Chaleur (Market Heatmap - F1 & TP1)
 * Responsable(s) :
 * - Nom Prénom
 */
package com.casabourse.mobile.ui.markets;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.casabourse.mobile.R;
import com.casabourse.mobile.common.FormatUtils;
import com.casabourse.mobile.data.model.Instrument;

import java.util.List;

public class HeatmapAdapter extends ArrayAdapter<Instrument> {

    public HeatmapAdapter(@NonNull Context context, @NonNull List<Instrument> objects) {
        super(context, 0, objects);
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        View itemView = convertView;
        if (itemView == null) {
            itemView = LayoutInflater.from(getContext()).inflate(R.layout.item_heatmap_cell, parent, false);
        }

        Instrument instrument = getItem(position);
        if (instrument != null) {
            TextView tvSymbol = itemView.findViewById(R.id.tv_heatmap_symbol);
            TextView tvChange = itemView.findViewById(R.id.tv_heatmap_change);
            TextView tvPrice = itemView.findViewById(R.id.tv_heatmap_price);
            LinearLayout layoutBg = itemView.findViewById(R.id.layout_heatmap_cell_bg);

            tvSymbol.setText(instrument.getSymbol());
            tvPrice.setText(FormatUtils.formatPrice(instrument.getLastPrice(), instrument.getCurrency()));

            double change = instrument.getChangePercent();
            tvChange.setText(FormatUtils.formatChangePercent(change));

            int cellColor = getDivergentColor(change);
            layoutBg.setBackgroundColor(cellColor);
        }

        return itemView;
    }

    public static int getDivergentColor(double changePercent) {
        if (Double.isNaN(changePercent) || Math.abs(changePercent) < 0.05) {
            return Color.parseColor("#1E293B"); // Slate Neutre
        } else if (changePercent >= 3.0) {
            return Color.parseColor("#065F46"); // Vert Très Foncé / Fort
        } else if (changePercent >= 1.0) {
            return Color.parseColor("#047857"); // Vert Moyen
        } else if (changePercent > 0) {
            return Color.parseColor("#064E3B"); // Vert Léger
        } else if (changePercent <= -3.0) {
            return Color.parseColor("#991B1B"); // Rouge Très Foncé / Fort
        } else if (changePercent <= -1.0) {
            return Color.parseColor("#B91C1C"); // Rouge Moyen
        } else {
            return Color.parseColor("#7F1D1D"); // Rouge Léger
        }
    }
}