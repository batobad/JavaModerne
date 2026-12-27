package io.github.batobad.module05;

import io.github.batobad.module05.modele.Depense;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public class Flux {

    void main() {
        List<Depense> depenses = List.of(
                new Depense("Ordinateurs", "Informatique", 4800),
                new Depense("Salon", "Commercial", 6200),
                new Depense("Écrans", "Informatique", 1500),
                new Depense("Brochures", "Commercial", 780));

        List<String> libelles = depenses.stream()
                .map(Depense::libelle)
                .toList();
        IO.println(libelles);

        List<Depense> grosses = depenses.stream()
                .sorted(Comparator.comparingInt(Depense::montant).reversed())
                .takeWhile(depense -> depense.montant() > 2000)
                .toList();
        IO.println(grosses.size() + " dépenses de plus de 2000 EUR");

        String bilan = depenses.stream()
                .collect(Collectors.teeing(
                        Collectors.counting(),
                        Collectors.summingInt(Depense::montant),
                        (nombre, total) -> nombre + " dépenses, " + total + " EUR"));
        IO.println(bilan);
    }
}
