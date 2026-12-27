/*
 * Fichier : InstrumentAdapter.java
 * Responsable : ALI RAOUJ
 * Rôle : Adaptateur RecyclerView avec ViewHolder pour l'affichage des cartes d'actions
 * Projet : CasaBourseAI - Application Android Java/XML
 */
package com.casabourse.mobile.ui.markets;

import android.content.Context;
import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.widget.PopupMenu;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.casabourse.mobile.R;
import com.casabourse.mobile.common.FormatUtils;
import com.casabourse.mobile.data.model.Instrument;

import java.util.ArrayList;
import java.util.List;

public class InstrumentAdapter extends RecyclerView.Adapter<InstrumentAdapter.InstrumentViewHolder> {

    public interface OnInstrumentClickListener {
        void onInstrumentClick(Instrument instrument);
        void onFavoriteClick(Instrument instrument);
    }

    private final List<Instrument> instruments = new ArrayList<>();
    private final OnInstrumentClickListener listener;

    public InstrumentAdapter(OnInstrumentClickListener listener) {
        this.listener = listener;
    }

    public void setInstruments(List<Instrument> newInstruments) {
        this.instruments.clear();
        if (newInstruments != null) {
            this.instruments.addAll(newInstruments);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public InstrumentViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_instrument, parent, false);
        return new InstrumentViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull InstrumentViewHolder holder, int position) {
        Instrument instrument = instruments.get(position);
        holder.bind(instrument, listener);
    }

    @Override
    public int getItemCount() {
        return instruments.size();
    }

    static class InstrumentViewHolder extends RecyclerView.ViewHolder {
        private final TextView tvSymbolBadge;
        private final TextView tvName;
        private final TextView tvSymbol;
        private final TextView tvLastPrice;
        private final TextView tvChangePercent;
        private final ImageView ivChangeIcon;
        private final LinearLayout pillChange;
        private final ImageView btnFavorite;
        private final ImageView btnOverflow;

        public InstrumentViewHolder(@NonNull View itemView) {
            super(itemView);
            tvSymbolBadge = itemView.findViewById(R.id.tv_symbol_badge);
            tvName = itemView.findViewById(R.id.tv_instrument_name);
            tvSymbol = itemView.findViewById(R.id.tv_instrument_symbol);
            tvLastPrice = itemView.findViewById(R.id.tv_last_price);
            tvChangePercent = itemView.findViewById(R.id.tv_change_percent);
            ivChangeIcon = itemView.findViewById(R.id.iv_change_icon);
            pillChange = itemView.findViewById(R.id.pill_change);
            btnFavorite = itemView.findViewById(R.id.btn_favorite);
            btnOverflow = itemView.findViewById(R.id.btn_overflow);
        }

        public void bind(Instrument instrument, OnInstrumentClickListener listener) {
            Context context = itemView.getContext();
            tvSymbolBadge.setText(instrument.getSymbol());
            tvName.setText(instrument.getName());
            tvSymbol.setText(instrument.getSymbol() + " • Cap: " + instrument.getMarketCap());
            tvLastPrice.setText(FormatUtils.formatPrice(instrument.getLastPrice(), instrument.getCurrency()));

            boolean isUp = instrument.isPositive();
            tvChangePercent.setText(FormatUtils.formatChangePercent(instrument.getChangePercent()));

            if (isUp) {
                int colorGreen = ContextCompat.getColor(context, R.color.green_up);
                tvChangePercent.setTextColor(colorGreen);
                ivChangeIcon.setImageResource(R.drawable.ic_arrow_up);
                ivChangeIcon.setImageTintList(ColorStateList.valueOf(colorGreen));
                pillChange.setBackgroundResource(R.drawable.bg_pill_up);
            } else {
                int colorRed = ContextCompat.getColor(context, R.color.red_down);
                tvChangePercent.setTextColor(colorRed);
                ivChangeIcon.setImageResource(R.drawable.ic_arrow_down);
                ivChangeIcon.setImageTintList(ColorStateList.valueOf(colorRed));
                pillChange.setBackgroundResource(R.drawable.bg_pill_down);
            }

            btnFavorite.setImageResource(instrument.isFavorite() ? R.drawable.ic_star_filled : R.drawable.ic_star_outline);

            itemView.setOnClickListener(v -> {
                if (listener != null) listener.onInstrumentClick(instrument);
            });

            btnFavorite.setOnClickListener(v -> {
                if (listener != null) listener.onFavoriteClick(instrument);
            });

            btnOverflow.setOnClickListener(v -> {
                PopupMenu popup = new PopupMenu(context, v);
                popup.inflate(R.menu.popup_instrument_menu);
                popup.setOnMenuItemClickListener(item -> {
                    int id = item.getItemId();
                    if (id == R.id.action_view_details) {
                        if (listener != null) listener.onInstrumentClick(instrument);
                        return true;
                    } else if (id == R.id.action_toggle_favorite) {
                        if (listener != null) listener.onFavoriteClick(instrument);
                        return true;
                    }
                    return false;
                });
                popup.show();
            });
        }
    }
}