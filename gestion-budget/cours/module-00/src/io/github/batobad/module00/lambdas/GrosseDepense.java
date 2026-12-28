package io.github.batobad.module00.lambdas;

import io.github.batobad.module00.modele.Depense;

public class GrosseDepense implements Condition {

    @Override
    public boolean accepte(Depense depense) {
        return depense.getMontant() > 1000;
    }
}
