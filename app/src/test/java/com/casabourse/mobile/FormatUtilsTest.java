/*
 * Fichier : FormatUtilsTest.java
 * Responsable : RACHID
 * Rôle : Tests unitaires automatisés pour le formatage des prix et pourcentages
 * Projet : CasaBourseAI - Application Android Java/XML
 */
package com.casabourse.mobile;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import com.casabourse.mobile.common.FormatUtils;

import org.junit.Test;

public class FormatUtilsTest {

    @Test
    public void formatPrice_validValue_returnsFormattedString() {
        String formatted = FormatUtils.formatPrice(512.00, "MAD");
        assertTrue(formatted.contains("512"));
        assertTrue(formatted.contains("MAD"));
    }

    @Test
    public void formatPrice_nanValue_returnsNotAvailable() {
        String formatted = FormatUtils.formatPrice(Double.NaN, "MAD");
        assertEquals("N/A", formatted);
    }

    @Test
    public void formatChangePercent_positiveValue_returnsPlusSign() {
        String formatted = FormatUtils.formatChangePercent(1.58);
        assertTrue(formatted.startsWith("+"));
        assertTrue(formatted.contains("1.58") || formatted.contains("1,58"));
    }

    @Test
    public void formatChangePercent_negativeValue_returnsMinusSign() {
        String formatted = FormatUtils.formatChangePercent(-0.65);
        assertTrue(formatted.startsWith("-"));
        assertTrue(formatted.contains("0.65") || formatted.contains("0,65"));
    }

    @Test
    public void formatChangePercent_nanValue_returnsNA() {
        String formatted = FormatUtils.formatChangePercent(Double.NaN);
        assertEquals("N/A", formatted);
    }
}