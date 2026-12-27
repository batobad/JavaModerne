package io.github.batobad.module00;

import io.github.batobad.module00.donnees.Donnees;
import io.github.batobad.module00.modele.Depense;
import java.util.List;

public class Chercher {

    public static void main(String[] args) {
        List<Depense> depenses = Donnees.depenses();
        System.out.println("Avant : " + avant(depenses));
        System.out.println("Après : " + apres(depenses));
    }

    static String avant(List<Depense> depenses) {
        for (Depense depense : depenses) {
            if (depense.getDepartement().equals("Juridique")) {
                return depense.getLibelle();
            }
        }
        return "Aucune dépense";
    }

    static String apres(List<Depense> depenses) {
        return depenses.stream()
                .filter(depense -> depense.getDepartement().equals("Juridique"))
                .findFirst()
                .map(Depense::getLibelle)
                .orElse("Aucune dépense");
    }
}
