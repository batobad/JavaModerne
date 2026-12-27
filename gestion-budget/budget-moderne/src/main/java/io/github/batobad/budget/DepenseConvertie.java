package io.github.batobad.budget;

import java.math.BigDecimal;

/// Une dépense accompagnée de son montant en euros.
public record DepenseConvertie(Depense depense, BigDecimal euros) {
}
