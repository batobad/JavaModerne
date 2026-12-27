package io.github.batobad.budget;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;

/// Un abonnement payé chaque mois.
public record Abonnement(String id, String libelle, LocalDate date, String departement,
        BigDecimal mensualite, int mois, String devise) implements Depense {

    public Abonnement {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(libelle, "libelle");
        Objects.requireNonNull(date, "date");
        Objects.requireNonNull(departement, "departement");
        Objects.requireNonNull(devise, "devise");
        if (mensualite.signum() <= 0 || mois <= 0) {
            throw new IllegalArgumentException("La mensualité et la durée doivent être positives");
        }
    }
}
