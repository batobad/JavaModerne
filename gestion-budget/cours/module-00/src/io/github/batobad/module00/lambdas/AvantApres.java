package io.github.batobad.module00.lambdas;

import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class AvantApres {

    public static void main(String[] args) {
        List<String> departements = Arrays.asList("Informatique", "RH", "Commercial");

        // Avant Java 8 : trier du nom le plus court au plus long.
        Collections.sort(departements, new Comparator<String>() {
            @Override
            public int compare(String a, String b) {
                return Integer.compare(a.length(), b.length());
            }
        });
        System.out.println("Avant : " + departements);

        // Depuis Java 8 : le même tri.
        departements.sort((a, b) -> Integer.compare(a.length(), b.length()));
        System.out.println("Après : " + departements);
    }
}
