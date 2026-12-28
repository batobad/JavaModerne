package io.github.batobad.module09;

import io.github.batobad.module09.modele.Depense;
import io.github.batobad.module09.service.Calcul;
import io.github.batobad.module09.service.Generateur;
import java.time.Duration;
import java.time.Instant;
import java.util.List;

public class RapportLent {

    void main() {
        List<Depense> depenses = Generateur.creer(300_000);

        Instant debut = Instant.now();
        int nombre = Calcul.compterAvecListe(depenses);
        Duration duree = Duration.between(debut, Instant.now());

        IO.println("Départements : " + nombre);
        IO.println("Durée : " + duree.toMillis() + " ms");
    }
}
