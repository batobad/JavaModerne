package io.github.batobad.module00.lambdas;

import io.github.batobad.module00.donnees.Donnees;
import io.github.batobad.module00.modele.Depense;
import java.util.List;

public class Etapes {

    public static void main(String[] args) {
        List<Depense> depenses = Donnees.depenses();

        // Étape 1 : une classe dans son propre fichier.
        System.out.println("Classe : " + Selection.garder(depenses, new GrosseDepense()));

        // Étape 2 : une classe anonyme, écrite sur place et sans nom.
        System.out.println("Anonyme : " + Selection.garder(depenses, new Condition() {
            @Override
            public boolean accepte(Depense depense) {
                return depense.getMontant() > 1000;
            }
        }));

        // Étape 3 : une lambda.
        System.out.println("Lambda : " + Selection.garder(depenses, depense -> depense.getMontant() > 1000));

        // Une autre condition ? Une autre lambda, et rien d'autre à écrire.
        System.out.println("RH : " + Selection.garder(depenses, depense -> depense.getDepartement().equals("RH")));
    }
}
