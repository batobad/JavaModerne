package io.github.batobad.module00.lambdas;

import io.github.batobad.module00.modele.Depense;

public class Moment {

    public static void main(String[] args) {
        System.out.println("1. J'écris la lambda");
        Condition grosse = depense -> {
            System.out.println("3. La lambda s'exécute");
            return depense.getMontant() > 1000;
        };

        System.out.println("2. La lambda est rangée dans une variable");
        boolean reponse = grosse.accepte(new Depense("Salon", "Commercial", 6200));

        System.out.println("4. Réponse : " + reponse);
    }
}
