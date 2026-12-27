package io.github.batobad.budget;

import java.math.BigDecimal;

/// Donne le taux de conversion d'une devise vers l'euro.
@FunctionalInterface
public interface ServiceTaux {

    BigDecimal tauxVersEuro(String devise);
}
