package io.github.batobad.module05;

import io.github.batobad.module05.modele.Depense;
import java.util.List;
import java.util.Optional;

public class Recherche {

    private final List<Depense> depenses = List.of(
            new Depense("Écrans", "Informatique", 1500),
            new Depense("Brochures", "Commercial", 780));

    void main() {
        chercher("Écrans").ifPresentOrElse(
                depense -> IO.println("Trouvé : " + depense.montant() + " EUR"),
                () -> IO.println("Rien trouvé"));

        chercher("Bureau").ifPresentOrElse(
                depense -> IO.println("Trouvé : " + depense.montant() + " EUR"),
                () -> IO.println("Rien trouvé"));

        Depense choix = chercher("Bureau")
                .or(() -> chercher("Brochures"))
                .orElseThrow();
        IO.println(choix.libelle());
    }

    Optional<Depense> chercher(String libelle) {
        return depenses.stream()
                .filter(depense -> depense.libelle().equals(libelle))
                .findFirst();
    }
}
