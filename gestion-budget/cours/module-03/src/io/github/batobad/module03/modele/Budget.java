package io.github.batobad.module03.modele;

import java.util.Objects;

public record Budget(String departement, int plafond) {

    public Budget {
        Objects.requireNonNull(departement, "departement");
        if (plafond <= 0) {
            throw new IllegalArgumentException("Le plafond doit être positif");
        }
    }

    public int reste(int depenses) {
        return plafond - depenses;
    }
}
