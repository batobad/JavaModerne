package io.github.batobad.module00;

import io.github.batobad.module00.donnees.Donnees;
import io.github.batobad.module00.modele.Depense;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

public class Enchainer {

    public static void main(String[] args) {
        List<Depense> depenses = Donnees.depenses();
        System.out.println("Avant : " + avant(depenses));
        System.out.println("Après : " + apres(depenses));
    }

    static String avant(List<Depense> depenses) {
        List<String> libelles = new ArrayList<>();
        for (Depense depense : depenses) {
            if (depense.getMontant() > 1000) {
                libelles.add(depense.getLibelle().toUpperCase());
            }
        }
        Collections.sort(libelles);
        return String.join(", ", libelles);
    }

    static String apres(List<Depense> depenses) {
        return depenses.stream()
                .filter(depense -> depense.getMontant() > 1000)
                .map(depense -> depense.getLibelle().toUpperCase())
                .sorted()
                .collect(Collectors.joining(", "));
    }
}
