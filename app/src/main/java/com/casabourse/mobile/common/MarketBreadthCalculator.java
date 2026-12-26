/*
 * Projet : CasaBourse AI
 * Fichier : MarketBreadthCalculator.java
 * Description : Classe utilitaire de calcul réactif de la Largeur du Marché (Market Breadth) sur les données réelles
 * Responsable(s) :
 * - Nom Prénom
 */
package com.casabourse.mobile.common;

import com.casabourse.mobile.data.model.Instrument;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class MarketBreadthCalculator {

    public static class BreadthResult {
        public final int totalCount;
        public final int gainerCount;
        public final int loserCount;
        public final int unchangedCount;
        public final double gainerPercent;
        public final double loserPercent;
        public final double medianChangePercent;
        public final Instrument topGainer;
        public final Instrument topLoser;

        public BreadthResult(int totalCount, int gainerCount, int loserCount, int unchangedCount,
                             double gainerPercent, double loserPercent, double medianChangePercent,
                             Instrument topGainer, Instrument topLoser) {
            this.totalCount = totalCount;
            this.gainerCount = gainerCount;
            this.loserCount = loserCount;
            this.unchangedCount = unchangedCount;
            this.gainerPercent = gainerPercent;
            this.loserPercent = loserPercent;
            this.medianChangePercent = medianChangePercent;
            this.topGainer = topGainer;
            this.topLoser = topLoser;
        }
    }

    public static BreadthResult calculate(List<Instrument> instruments) {
        if (instruments == null || instruments.isEmpty()) {
            return new BreadthResult(0, 0, 0, 0, 0.0, 0.0, 0.0, null, null);
        }

        int gainers = 0;
        int losers = 0;
        int unchanged = 0;
        Instrument topGainer = null;
        Instrument topLoser = null;

        List<Double> changes = new ArrayList<>();

        for (Instrument inst : instruments) {
            double change = inst.getChangePercent();
            if (Double.isNaN(change)) continue;

            changes.add(change);

            if (change > 0) {
                gainers++;
                if (topGainer == null || change > topGainer.getChangePercent()) {
                    topGainer = inst;
                }
            } else if (change < 0) {
                losers++;
                if (topLoser == null || change < topLoser.getChangePercent()) {
                    topLoser = inst;
                }
            } else {
                unchanged++;
            }
        }

        int validSize = changes.size();
        if (validSize == 0) {
            return new BreadthResult(0, 0, 0, 0, 0.0, 0.0, 0.0, null, null);
        }

        double gainerPct = (gainers * 100.0) / validSize;
        double loserPct = (losers * 100.0) / validSize;

        Collections.sort(changes);
        double median;
        if (validSize % 2 == 1) {
            median = changes.get(validSize / 2);
        } else {
            median = (changes.get(validSize / 2 - 1) + changes.get(validSize / 2)) / 2.0;
        }

        return new BreadthResult(validSize, gainers, losers, unchanged, gainerPct, loserPct, median, topGainer, topLoser);
    }
}