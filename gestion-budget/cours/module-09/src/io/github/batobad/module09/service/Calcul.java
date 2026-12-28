package io.github.batobad.module09.service;

import io.github.batobad.module09.modele.Depense;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class Calcul {

    // Lent : contains() parcourt toute la liste à chaque appel.
    public static int compterAvecListe(List<Depense> depenses) {
        List<String> departements = new ArrayList<>();
        for (Depense depense : depenses) {
            if (!departements.contains(depense.departement())) {
                departements.add(depense.departement());
            }
        }
        return departements.size();
    }

    // Rapide : un Set trouve un élément presque directement.
    public static int compterAvecSet(List<Depense> depenses) {
        Set<String> departements = new HashSet<>();
        for (Depense depense : depenses) {
            departements.add(depense.departement());
        }
        return departements.size();
    }
}
