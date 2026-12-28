package io.github.batobad.module00.lambdas;

import io.github.batobad.module00.modele.Depense;
import java.util.ArrayList;
import java.util.List;

public class Selection {

    public static List<Depense> garder(List<Depense> depenses, Condition condition) {
        List<Depense> resultat = new ArrayList<>();
        for (Depense depense : depenses) {
            if (condition.accepte(depense)) {
                resultat.add(depense);
            }
        }
        return resultat;
    }
}
