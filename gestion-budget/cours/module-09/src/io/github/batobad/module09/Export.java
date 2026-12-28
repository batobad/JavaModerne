package io.github.batobad.module09;

import io.github.batobad.module09.modele.Depense;
import io.github.batobad.module09.service.Generateur;
import java.time.Duration;
import java.time.Instant;
import java.util.List;

public class Export {

    void main() {
        List<Depense> depenses = Generateur.creer(30_000);

        Instant debut = Instant.now();
        String texte = exporter(depenses);
        Duration duree = Duration.between(debut, Instant.now());

        IO.println("Taille : " + texte.length() + " caractères");
        IO.println("Durée : " + duree.toMillis() + " ms");
    }

    static String exporter(List<Depense> depenses) {
        String texte = "";
        for (Depense depense : depenses) {
            texte = texte + depense.departement() + ";" + depense.montant() + "\n";
        }
        return texte;
    }
}
