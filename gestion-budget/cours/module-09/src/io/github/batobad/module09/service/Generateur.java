package io.github.batobad.module09.service;

import io.github.batobad.module09.modele.Depense;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Generateur {

    public static List<Depense> creer(int nombre) {
        Random hasard = new Random(42);
        List<Depense> depenses = new ArrayList<>();
        for (int i = 0; i < nombre; i++) {
            depenses.add(new Depense("Département " + hasard.nextInt(5_000), hasard.nextInt(1, 5_000)));
        }
        return depenses;
    }
}
