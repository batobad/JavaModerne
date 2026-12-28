package io.github.batobad.module00.lambdas;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Function;

public class Transfert {

    public static void main(String[] args) {
        int montant = 25000;

        // Chaque formule a son propre calcul des frais.
        Map<String, Function<Integer, Integer>> formules = new LinkedHashMap<>();
        formules.put("Gratuit", somme -> 0);
        formules.put("Un pour cent", somme -> somme / 100);
        formules.put("Forfait", somme -> 200);
        formules.put("Avec plafond", somme -> Math.min(somme / 50, 400));

        formules.forEach((nom, calcul) ->
                System.out.println(nom + " : " + calcul.apply(montant) + " de frais"));
    }
}
