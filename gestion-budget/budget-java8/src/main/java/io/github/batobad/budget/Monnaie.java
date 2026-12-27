package io.github.batobad.budget;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.NumberFormat;
import java.util.Currency;
import java.util.Locale;

/** Devise choisie pour l'affichage. Les calculs restent en euros. */
public class Monnaie {

    private final Currency devise;
    private final BigDecimal tauxVersEuro;
    private final Locale langue;

    public Monnaie(Currency devise, BigDecimal tauxVersEuro, Locale langue) {
        this.devise = devise;
        this.tauxVersEuro = tauxVersEuro;
        this.langue = langue;
    }

    /** Convertit un montant en euros, arrondi selon la devise : deux décimales en euros, aucune en francs CFA. */
    public BigDecimal convertir(BigDecimal euros) {
        return euros.divide(tauxVersEuro, devise.getDefaultFractionDigits(), RoundingMode.HALF_UP);
    }

    public String formater(BigDecimal euros) {
        NumberFormat format = NumberFormat.getCurrencyInstance(langue);
        format.setCurrency(devise);
        // setCurrency ne change pas le nombre de décimales.
        format.setMinimumFractionDigits(devise.getDefaultFractionDigits());
        format.setMaximumFractionDigits(devise.getDefaultFractionDigits());
        return format.format(convertir(euros));
    }
}
