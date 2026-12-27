package io.github.batobad.module00;

import io.github.batobad.module00.donnees.Donnees;
import io.github.batobad.module00.modele.Depense;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

public class Regrouper {

    public static void main(String[] args) {
        List<Depense> depenses = Donnees.depenses();
        System.out.println("Avant : " + avant(depenses));
        System.out.println("Après : " + apres(depenses));
    }

    static Map<String, Integer> avant(List<Depense> depenses) {
        Map<String, Integer> totaux = new TreeMap<>();
        for (Depense depense : depenses) {
            Integer total = totaux.get(depense.getDepartement());
            if (total == null) {
                total = 0;
            }
            totaux.put(depense.getDepartement(), total + depense.getMontant());
        }
        return totaux;
    }

    static Map<String, Integer> apres(List<Depense> depenses) {
        return depenses.stream()
                .collect(Collectors.groupingBy(
                        Depense::getDepartement,
                        TreeMap::new,
                        Collectors.summingInt(Depense::getMontant)));
    }
}
