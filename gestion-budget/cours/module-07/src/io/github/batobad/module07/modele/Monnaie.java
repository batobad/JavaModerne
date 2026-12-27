package io.github.batobad.module07.modele;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.NumberFormat;
import java.util.Currency;
import java.util.Locale;

public record Monnaie(Currency devise, BigDecimal valeurDUnEuro, Locale pays) {

    public String formater(BigDecimal euros) {
        int decimales = devise.getDefaultFractionDigits();
        BigDecimal montant = euros.multiply(valeurDUnEuro).setScale(decimales, RoundingMode.HALF_UP);

        NumberFormat format = NumberFormat.getCurrencyInstance(pays);
        format.setCurrency(devise);
        format.setMinimumFractionDigits(decimales);
        format.setMaximumFractionDigits(decimales);
        return format.format(montant);
    }
}
