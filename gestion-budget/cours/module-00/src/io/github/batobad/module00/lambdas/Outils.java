package io.github.batobad.module00.lambdas;

import io.github.batobad.module00.modele.Depense;
import java.util.function.BinaryOperator;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;

public class Outils {

    public static void main(String[] args) {
        Depense salon = new Depense("Salon", "Commercial", 6200);

        Predicate<Depense> grosse = depense -> depense.getMontant() > 1000;
        Function<Depense, String> libelle = depense -> depense.getLibelle();
        Consumer<Depense> afficher = depense -> System.out.println("Consumer : " + depense);
        Supplier<Depense> vide = () -> new Depense("À compléter", "RH", 0);
        BinaryOperator<Integer> additionner = (a, b) -> a + b;

        System.out.println("Predicate : " + grosse.test(salon));
        System.out.println("Function : " + libelle.apply(salon));
        afficher.accept(salon);
        System.out.println("Supplier : " + vide.get());
        System.out.println("BinaryOperator : " + additionner.apply(4800, 1500));
    }
}
