package io.github.batobad.module00;

import io.github.batobad.module00.donnees.Donnees;
import io.github.batobad.module00.modele.Depense;
import io.github.batobad.module00.modele.Monnaie;
import java.util.List;
import java.util.stream.Collectors;

public class Devises {

    public static void main(String[] args) {
        List<Depense> depenses = Donnees.depenses();
        System.out.println("France     : " + afficher(depenses, new Monnaie("EUR", "1", "fr-FR")));
        System.out.println("Sénégal    : " + afficher(depenses, new Monnaie("XOF", "655.957", "fr-SN")));
        System.out.println("États-Unis : " + afficher(depenses, new Monnaie("USD", "1.11", "en-US")));
    }

    static String afficher(List<Depense> depenses, Monnaie monnaie) {
        return depenses.stream()
                .filter(depense -> depense.getMontant() > 1000)
                .map(depense -> monnaie.formater(depense.getMontant()))
                .collect(Collectors.joining(" | "));
    }
}
