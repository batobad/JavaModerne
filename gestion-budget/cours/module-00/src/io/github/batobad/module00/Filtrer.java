package io.github.batobad.module00;

import io.github.batobad.module00.donnees.Donnees;
import io.github.batobad.module00.modele.Depense;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class Filtrer {

    public static void main(String[] args) {
        List<Depense> depenses = Donnees.depenses();
        System.out.println("Avant : " + avant(depenses));
        System.out.println("Après : " + apres(depenses));
    }

    static List<Depense> avant(List<Depense> depenses) {
        List<Depense> resultat = new ArrayList<>();
        for (Depense depense : depenses) {
            if (depense.getMontant() > 1000) {
                resultat.add(depense);
            }
        }
        return resultat;
    }

    static List<Depense> apres(List<Depense> depenses) {
        return depenses.stream()
                .filter(depense -> depense.getMontant() > 1000)
                .collect(Collectors.toList());
    }
}
