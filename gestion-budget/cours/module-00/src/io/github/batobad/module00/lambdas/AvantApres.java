package io.github.batobad.module00.lambdas;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class AvantApres {

    public static void main(String[] args) {
        List<String> departements = List.of("Informatique", "RH", "Commercial");

        // Avant Java 8 : trier du nom le plus court au plus long.
        List<String> avant = new ArrayList<>(departements);
        Collections.sort(avant, new Comparator<String>() {
            @Override
            public int compare(String a, String b) {
                return Integer.compare(a.length(), b.length());
            }
        });
        System.out.println("Avant : " + avant);

        // Depuis Java 8 : le même tri.
        List<String> apres = new ArrayList<>(departements);
        apres.sort((a, b) -> Integer.compare(a.length(), b.length()));
        System.out.println("Après : " + apres);
    }
}
