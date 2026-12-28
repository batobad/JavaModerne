package io.github.batobad.module00.lambdas;

import io.github.batobad.module00.donnees.Donnees;
import io.github.batobad.module00.modele.Depense;
import java.util.ArrayList;
import java.util.List;

public class Probleme {

    public static void main(String[] args) {
        List<Depense> depenses = Donnees.depenses();
        System.out.println("Grosses : " + grosses(depenses));
        System.out.println("Informatique : " + informatique(depenses));
    }

    static List<Depense> grosses(List<Depense> depenses) {
        List<Depense> resultat = new ArrayList<>();
        for (Depense depense : depenses) {
            if (depense.getMontant() > 1000) {
                resultat.add(depense);
            }
        }
        return resultat;
    }

    static List<Depense> informatique(List<Depense> depenses) {
        List<Depense> resultat = new ArrayList<>();
        for (Depense depense : depenses) {
            if (depense.getDepartement().equals("Informatique")) {
                resultat.add(depense);
            }
        }
        return resultat;
    }
}
