package minibudget;

import java.io.BufferedReader;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import minibudget.modele.Depense;

public class LecteurDepenses {

    public List<Depense> lire(Path fichier) throws IOException {
        try (BufferedReader lecteur = Files.newBufferedReader(fichier, StandardCharsets.UTF_8)) {
            return lire(lecteur);
        }
    }

    public List<Depense> lire(BufferedReader lecteur) throws IOException {
        List<Depense> depenses = new ArrayList<>();
        int numero = 0;
        String ligne = lecteur.readLine();
        while (ligne != null) {
            numero++;
            if (!ligne.trim().isEmpty()) {
                depenses.add(lireLigne(numero, ligne));
            }
            ligne = lecteur.readLine();
        }
        return depenses;
    }

    private Depense lireLigne(int numero, String ligne) {
        String[] morceaux = ligne.split(";");
        if (morceaux.length != 4) {
            String raison = "4 valeurs attendues, " + morceaux.length + " trouvées";
            throw new LigneInvalideException(numero, raison, null);
        }
        try {
            LocalDate date = LocalDate.parse(morceaux[0]);
            BigDecimal montant = new BigDecimal(morceaux[3]);
            return new Depense(date, morceaux[1], morceaux[2], montant);
        } catch (DateTimeException e) {
            throw new LigneInvalideException(numero, "date incorrecte : " + morceaux[0], e);
        } catch (NumberFormatException e) {
            throw new LigneInvalideException(numero, "montant incorrect : " + morceaux[3], e);
        } catch (IllegalArgumentException e) {
            throw new LigneInvalideException(numero, e.getMessage(), e);
        }
    }
}
