package io.github.batobad.budget;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;

/// Un achat ponctuel auprès d'un fournisseur.
public record Achat(String id, String libelle, LocalDate date, String departement,
        BigDecimal prix, String fournisseur, String devise) implements Depense {

    public Achat {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(libelle, "libelle");
        Objects.requireNonNull(date, "date");
        Objects.requireNonNull(departement, "departement");
        Objects.requireNonNull(devise, "devise");
        if (prix.signum() <= 0) {
            throw new IllegalArgumentException("Le prix doit être positif");
        }
    }
}
