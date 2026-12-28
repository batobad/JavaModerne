package io.github.batobad.module00.donnees;

import io.github.batobad.module00.modele.Depense;
import java.util.List;

public class Donnees {

    public static List<Depense> depenses() {
        return List.of(
                new Depense("Ordinateurs", "Informatique", 4800),
                new Depense("Salon", "Commercial", 6200),
                new Depense("Écrans", "Informatique", 1500),
                new Depense("Brochures", "Commercial", 780),
                new Depense("Forum emploi", "RH", 120));
    }
}
