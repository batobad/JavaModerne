package io.github.batobad.module07;

import io.github.batobad.module07.modele.Monnaie;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.Currency;
import java.util.List;
import java.util.Locale;

public class Montants {

    void main() {
        BigDecimal budget = new BigDecimal("12000");

        List<Monnaie> monnaies = List.of(
                new Monnaie(Currency.getInstance("EUR"), new BigDecimal("1"), Locale.of("fr", "FR")),
                new Monnaie(Currency.getInstance("XOF"), new BigDecimal("655.957"), Locale.of("fr", "SN")),
                new Monnaie(Currency.getInstance("USD"), new BigDecimal("1.11"), Locale.of("en", "US")));

        for (Monnaie monnaie : monnaies) {
            IO.println(monnaie.pays().getDisplayCountry(Locale.FRENCH) + " : " + monnaie.formater(budget));
        }

        NumberFormat court = NumberFormat.getCompactNumberInstance(Locale.FRENCH, NumberFormat.Style.LONG);
        court.setMaximumFractionDigits(1);
        IO.println("Version courte : " + court.format(7_871_484));
    }
}
