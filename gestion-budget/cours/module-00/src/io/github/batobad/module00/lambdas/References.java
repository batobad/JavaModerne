package io.github.batobad.module00.lambdas;

import io.github.batobad.module00.donnees.Donnees;
import io.github.batobad.module00.modele.Depense;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.Function;

public class References {

    public static void main(String[] args) {
        List<Depense> depenses = new ArrayList<>(Donnees.depenses());

        Function<Depense, String> avecLambda = depense -> depense.getLibelle();
        Function<Depense, String> avecReference = Depense::getLibelle;
        System.out.println(avecLambda.apply(depenses.get(0)));
        System.out.println(avecReference.apply(depenses.get(0)));

        depenses.sort(Comparator.comparing(Depense::getMontant));
        depenses.forEach(System.out::println);
    }
}
