package io.github.batobad.budget;

import java.time.LocalDate;
import java.util.Objects;

/// Un déplacement remboursé au kilomètre.
public record NoteDeFrais(String id, String libelle, LocalDate date, String departement,
        int kilometres, String employe, String devise) implements Depense {

    public NoteDeFrais {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(libelle, "libelle");
        Objects.requireNonNull(date, "date");
        Objects.requireNonNull(departement, "departement");
        Objects.requireNonNull(devise, "devise");
        if (kilometres <= 0) {
            throw new IllegalArgumentException("La distance doit être positive");
        }
    }
}
