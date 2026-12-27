package io.github.batobad.module00.modele;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.NumberFormat;
import java.util.Currency;
import java.util.Locale;

public class Monnaie {

    private final Currency devise;
    private final BigDecimal valeurDUnEuro;
    private final Locale pays;

    public Monnaie(String code, String valeurDUnEuro, String pays) {
        this.devise = Currency.getInstance(code);
        this.valeurDUnEuro = new BigDecimal(valeurDUnEuro);
        this.pays = Locale.forLanguageTag(pays);
    }

    public String formater(int euros) {
        int decimales = devise.getDefaultFractionDigits();
        BigDecimal montant = BigDecimal.valueOf(euros)
                .multiply(valeurDUnEuro)
                .setScale(decimales, RoundingMode.HALF_UP);

        NumberFormat format = NumberFormat.getCurrencyInstance(pays);
        format.setCurrency(devise);
        format.setMinimumFractionDigits(decimales);
        format.setMaximumFractionDigits(decimales);
        return format.format(montant);
    }
}
