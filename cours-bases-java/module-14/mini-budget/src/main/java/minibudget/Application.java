package minibudget;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.NoSuchFileException;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import minibudget.modele.Depense;

public class Application {
    private static final Map<String, BigDecimal> PLAFONDS = new HashMap<>();

    static {
        PLAFONDS.put("Informatique", new BigDecimal("12000.00"));
        PLAFONDS.put("Commercial", new BigDecimal("6000.00"));
        PLAFONDS.put("RH", new BigDecimal("2000.00"));
    }

    public static void main(String[] args) throws IOException {
        if (args.length != 1) {
            System.out.println("Indiquez le fichier des dépenses, par exemple depenses.csv");
            return;
        }
        try {
            List<Depense> depenses = new LecteurDepenses().lire(Paths.get(args[0]));
            afficher(new Rapport(depenses));
        } catch (NoSuchFileException e) {
            System.out.println("Fichier introuvable : " + e.getMessage());
        } catch (LigneInvalideException e) {
            System.out.println(e.getMessage());
        }
    }

    private static void afficher(Rapport rapport) {
        for (Map.Entry<String, BigDecimal> ligne : rapport.totalParDepartement().entrySet()) {
            System.out.println(String.format("%-14s %10s", ligne.getKey(), ligne.getValue()));
        }
        System.out.println(String.format("%-14s %10s", "Total", rapport.total()));

        for (Map.Entry<String, BigDecimal> ligne : rapport.depassements(PLAFONDS).entrySet()) {
            System.out.println(ligne.getKey() + " dépasse son plafond de " + ligne.getValue());
        }
    }
}
