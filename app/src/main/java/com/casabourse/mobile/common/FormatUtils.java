/*
 * Projet : CasaBourse AI
 * Fichier : FormatUtils.java
 * Description : Classe utilitaire pour le formatage des prix en MAD et des pourcentages de variation
 * Responsable(s) :
 * - Nom Prénom
 */
package com.casabourse.mobile.common;

import java.util.Locale;

public class FormatUtils {

    public static String formatPrice(double price, String currency) {
        return String.format(Locale.getDefault(), "%.2f %s", price, currency != null ? currency : "MAD");
    }

    public static String formatChangePercent(double percent) {
        if (percent > 0) {
            return String.format(Locale.getDefault(), "+%.2f%%", percent);
        } else {
            return String.format(Locale.getDefault(), "%.2f%%", percent);
        }
    }

    public static String formatChangeAmount(double amount, String currency) {
        if (amount > 0) {
            return String.format(Locale.getDefault(), "+%.2f %s", amount, currency);
        } else {
            return String.format(Locale.getDefault(), "%.2f %s", amount, currency);
        }
    }
}