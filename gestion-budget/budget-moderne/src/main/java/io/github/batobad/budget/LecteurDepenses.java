package io.github.batobad.budget;

import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;

/// Lit les dépenses depuis un fichier CSV séparé par des points-virgules.
public class LecteurDepenses {

    public List<Depense> lire(InputStream source) throws IOException {
        return new String(source.readAllBytes(), StandardCharsets.UTF_8)
                .lines()
                .filter(ligne -> !ligne.isBlank() && !ligne.startsWith("#"))
                .map(this::lireLigne)
                .toList();
    }

    Depense lireLigne(String ligne) {
        var c = ligne.split(";");
        if (c.length != 8) {
            throw new LigneInvalideException(ligne, "8 colonnes attendues");
        }
        var date = LocalDate.parse(c[3]);
        return switch (c[0]) {
            case "ACHAT" -> new Achat(c[1], c[2], date, c[4], new BigDecimal(c[5]), c[6], c[7]);
            case "ABONNEMENT" ->
                new Abonnement(c[1], c[2], date, c[4], new BigDecimal(c[5]), Integer.parseInt(c[6]), c[7]);
            case "FRAIS" -> new NoteDeFrais(c[1], c[2], date, c[4], Integer.parseInt(c[5]), c[6], c[7]);
            default -> throw new LigneInvalideException(ligne, "type inconnu");
        };
    }
}
