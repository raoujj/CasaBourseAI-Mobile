/*
 * Fichier : MarketBreadthCalculatorTest.java
 * Responsable : RACHID
 * Rôle : Tests unitaires automatisés pour le calcul de la Largeur du Marché
 * Projet : CasaBourseAI - Application Android Java/XML
 */
package com.casabourse.mobile;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

import com.casabourse.mobile.common.MarketBreadthCalculator;
import com.casabourse.mobile.data.model.Instrument;

import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

public class MarketBreadthCalculatorTest {

    @Test
    public void calculate_validInstruments_returnsCorrectCounts() {
        List<Instrument> list = new ArrayList<>();
        list.add(new Instrument("1", "Attijariwafa Bank", "ATW", 512.00, 1.58, "MAD", ""));
        list.add(new Instrument("2", "Banque Centrale Populaire", "BCP", 305.00, -0.65, "MAD", ""));
        list.add(new Instrument("3", "Managem", "MNG", 2850.00, 5.16, "MAD", ""));

        MarketBreadthCalculator.BreadthResult result = MarketBreadthCalculator.calculate(list);

        assertEquals(3, result.totalCount);
        assertEquals(2, result.gainerCount);
        assertEquals(1, result.loserCount);
        assertNotNull(result.topGainer);
        assertEquals("MNG", result.topGainer.getSymbol());
        assertNotNull(result.topLoser);
        assertEquals("BCP", result.topLoser.getSymbol());
    }

    @Test
    public void calculate_oddNumberOfChanges_returnsCorrectMedian() {
        List<Instrument> list = new ArrayList<>();
        list.add(new Instrument("1", "A", "A", 100, 1.0, "MAD", ""));
        list.add(new Instrument("2", "B", "B", 100, 3.0, "MAD", ""));
        list.add(new Instrument("3", "C", "C", 100, 5.0, "MAD", ""));

        MarketBreadthCalculator.BreadthResult result = MarketBreadthCalculator.calculate(list);

        assertEquals(3.0, result.medianChangePercent, 0.001);
    }

    @Test
    public void calculate_nullOrEmptyList_returnsZeroResult() {
        MarketBreadthCalculator.BreadthResult result = MarketBreadthCalculator.calculate(null);
        assertEquals(0, result.totalCount);
    }
}