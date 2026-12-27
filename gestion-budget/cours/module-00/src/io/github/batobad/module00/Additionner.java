package io.github.batobad.module00;

import io.github.batobad.module00.donnees.Donnees;
import io.github.batobad.module00.modele.Depense;
import java.util.List;

public class Additionner {

    public static void main(String[] args) {
        List<Depense> depenses = Donnees.depenses();
        System.out.println("Avant : " + avant(depenses));
        System.out.println("Après : " + apres(depenses));
    }

    static int avant(List<Depense> depenses) {
        int total = 0;
        for (Depense depense : depenses) {
            total = total + depense.getMontant();
        }
        return total;
    }

    static int apres(List<Depense> depenses) {
        return depenses.stream()
                .mapToInt(Depense::getMontant)
                .sum();
    }
}
