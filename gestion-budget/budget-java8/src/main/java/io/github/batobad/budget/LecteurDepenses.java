package io.github.batobad.budget;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Lit les dépenses depuis un fichier CSV séparé par des points-virgules. */
public class LecteurDepenses {

    public List<Depense> lire(InputStream source) throws IOException {
        List<Depense> depenses = new ArrayList<>();
        try (BufferedReader lecteur = new BufferedReader(new InputStreamReader(source, StandardCharsets.UTF_8))) {
            String ligne;
            while ((ligne = lecteur.readLine()) != null) {
                if (!ligne.trim().isEmpty() && !ligne.startsWith("#")) {
                    depenses.add(lireLigne(ligne));
                }
            }
        }
        return Collections.unmodifiableList(depenses);
    }

    Depense lireLigne(String ligne) {
        String[] c = ligne.split(";");
        if (c.length != 8) {
            throw new IllegalArgumentException("Ligne invalide : " + ligne);
        }
        LocalDate date = LocalDate.parse(c[3]);
        Depense depense;
        switch (c[0]) {
            case "ACHAT":
                depense = new Achat(c[1], c[2], date, c[4], new BigDecimal(c[5]), c[6], c[7]);
                break;
            case "ABONNEMENT":
                depense = new Abonnement(c[1], c[2], date, c[4], new BigDecimal(c[5]), Integer.parseInt(c[6]), c[7]);
                break;
            case "FRAIS":
                depense = new NoteDeFrais(c[1], c[2], date, c[4], Integer.parseInt(c[5]), c[6], c[7]);
                break;
            default:
                throw new IllegalArgumentException("Type de dépense inconnu : " + c[0]);
        }
        return depense;
    }
}
