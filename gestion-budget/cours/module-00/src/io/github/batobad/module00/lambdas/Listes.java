package io.github.batobad.module00.lambdas;

import io.github.batobad.module00.donnees.Donnees;
import io.github.batobad.module00.modele.Depense;
import java.util.ArrayList;
import java.util.List;

public class Listes {

    public static void main(String[] args) {
        List<Depense> depenses = new ArrayList<>(Donnees.depenses());

        // Enlever les dépenses de moins de 1 000.
        depenses.removeIf(depense -> depense.getMontant() < 1000);

        // Trier de la plus petite à la plus grande.
        depenses.sort((a, b) -> Integer.compare(a.getMontant(), b.getMontant()));

        // Afficher chaque dépense.
        depenses.forEach(depense -> System.out.println("- " + depense));
    }
}
