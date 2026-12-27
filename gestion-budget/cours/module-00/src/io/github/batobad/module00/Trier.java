package io.github.batobad.module00;

import io.github.batobad.module00.donnees.Donnees;
import io.github.batobad.module00.modele.Depense;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public class Trier {

    public static void main(String[] args) {
        List<Depense> depenses = Donnees.depenses();
        System.out.println("Avant : " + avant(depenses));
        System.out.println("Après : " + apres(depenses));
    }

    static List<Depense> avant(List<Depense> depenses) {
        List<Depense> copie = new ArrayList<>(depenses);
        Collections.sort(copie, new Comparator<Depense>() {
            @Override
            public int compare(Depense a, Depense b) {
                return Integer.compare(a.getMontant(), b.getMontant());
            }
        });
        return copie.subList(0, 2);
    }

    static List<Depense> apres(List<Depense> depenses) {
        return depenses.stream()
                .sorted(Comparator.comparing(Depense::getMontant))
                .limit(2)
                .collect(Collectors.toList());
    }
}
