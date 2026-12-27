package io.github.batobad.budget;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.Map;

/// Taux fictifs, avec une attente qui imite un appel réseau.
public record TauxSimules(Duration attente) implements ServiceTaux {

    private static final Map<String, BigDecimal> TAUX = Map.of(
            "EUR", BigDecimal.ONE,
            "USD", new BigDecimal("0.90"),
            "GBP", new BigDecimal("1.20"),
            // Parité fixe : 1 euro vaut 655,957 francs CFA.
            "XOF", new BigDecimal("0.00152449017"));

    @Override
    public BigDecimal tauxVersEuro(String devise) {
        try {
            Thread.sleep(attente);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Appel interrompu", e);
        }
        var taux = TAUX.get(devise);
        if (taux == null) {
            throw new IllegalArgumentException("Devise inconnue : " + devise);
        }
        return taux;
    }
}
