/*
 * Fichier : FormatUtils.java
 * Responsable : ALI RAOUJ
 * Rôle : Classe utilitaire de formatage des prix en MAD et des pourcentages avec protection anti-NaN
 * Projet : CasaBourseAI - Application Android Java/XML
 */
package com.casabourse.mobile.common;

import java.util.Locale;

public class FormatUtils {

    public static String formatPrice(double price, String currency) {
        if (Double.isNaN(price)) {
            return "N/A";
        }
        return String.format(Locale.getDefault(), "%.2f %s", price, currency != null ? currency : "MAD");
    }

    public static String formatChangePercent(double percent) {
        if (Double.isNaN(percent)) {
            return "N/A";
        }
        if (percent > 0) {
            return String.format(Locale.getDefault(), "+%.2f%%", percent);
        } else {
            return String.format(Locale.getDefault(), "%.2f%%", percent);
        }
    }

    public static String formatChangeAmount(double amount, String currency) {
        if (Double.isNaN(amount)) {
            return "N/A";
        }
        if (amount > 0) {
            return String.format(Locale.getDefault(), "+%.2f %s", amount, currency != null ? currency : "MAD");
        } else {
            return String.format(Locale.getDefault(), "%.2f %s", amount, currency != null ? currency : "MAD");
        }
    }
}