package io.github.batobad.module00;

import io.github.batobad.module00.donnees.Donnees;
import io.github.batobad.module00.modele.Depense;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class Transformer {

    public static void main(String[] args) {
        List<Depense> depenses = Donnees.depenses();
        System.out.println("Avant : " + avant(depenses));
        System.out.println("Après : " + apres(depenses));
    }

    static List<String> avant(List<Depense> depenses) {
        List<String> resultat = new ArrayList<>();
        for (Depense depense : depenses) {
            resultat.add(depense.getLibelle());
        }
        return resultat;
    }

    static List<String> apres(List<Depense> depenses) {
        return depenses.stream()
                .map(depense -> depense.getLibelle())
                .collect(Collectors.toList());
    }
}
