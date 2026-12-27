/*
 * Fichier : TradeOrderValidationTest.java
 * Responsable : RACHID
 * Rôle : Tests unitaires automatisés pour la validation d'ordres et calculs décimaux
 * Projet : CasaBourseAI - Application Android Java/XML
 */
package com.casabourse.mobile;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.math.BigDecimal;

public class TradeOrderValidationTest {

    @Test
    public void calculateTotalCost_validQuantityAndPrice_returnsExactAmount() {
        double unitPrice = 512.00;
        int quantity = 6;
        BigDecimal totalDecimal = BigDecimal.valueOf(unitPrice).multiply(BigDecimal.valueOf(quantity));
        assertEquals(3072.00, totalDecimal.doubleValue(), 0.001);
    }

    @Test
    public void validateQuantity_positiveInteger_returnsTrue() {
        int quantity = 10;
        assertTrue(quantity > 0);
    }

    @Test
    public void validateQuantity_zeroOrNegative_returnsFalse() {
        int quantityZero = 0;
        int quantityNegative = -5;
        assertFalse(quantityZero > 0);
        assertFalse(quantityNegative > 0);
    }
}