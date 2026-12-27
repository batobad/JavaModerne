package io.github.batobad.module00;

import io.github.batobad.module00.donnees.Donnees;
import io.github.batobad.module00.modele.Depense;
import java.util.function.Predicate;

public class Lambdas {

    public static void main(String[] args) {
        Depense premiere = Donnees.depenses().get(0);

        // Avant : une classe anonyme.
        Predicate<Depense> grosseAvant = new Predicate<Depense>() {
            @Override
            public boolean test(Depense depense) {
                return depense.getMontant() > 1000;
            }
        };

        // Après : une lambda.
        Predicate<Depense> grosseApres = depense -> depense.getMontant() > 1000;

        System.out.println("Avant : " + grosseAvant.test(premiere));
        System.out.println("Après : " + grosseApres.test(premiere));
    }
}
