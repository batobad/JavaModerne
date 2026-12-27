package io.github.batobad.budget;

import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Currency;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class Application {

    public static void main(String[] args) throws IOException {
        // La devise d'affichage est le premier paramètre : EUR, XOF ou USD, par exemple.
        String code = args.length > 0 ? args[0] : "EUR";

        List<Depense> depenses;
        try (InputStream source = Application.class.getResourceAsStream("/depenses.csv")) {
            depenses = new LecteurDepenses().lire(source);
        }

        Map<String, BigDecimal> budgets = new HashMap<>();
        budgets.put("Informatique", new BigDecimal("12000"));
        budgets.put("Commercial", new BigDecimal("7000"));
        budgets.put("RH", new BigDecimal("2000"));

        ServiceTaux taux = new TauxSimules(100);
        Monnaie monnaie = new Monnaie(Currency.getInstance(code), taux.tauxVersEuro(code), Locale.FRANCE);
        Map<Depense, BigDecimal> montants = new Convertisseur(taux).enEuros(depenses);
        Rapports rapports = new Rapports();
        Map<String, BigDecimal> totaux = rapports.totalParDepartement(montants);

        System.out.println("Dépenses");
        for (Map.Entry<Depense, BigDecimal> entree : montants.entrySet()) {
            Depense depense = entree.getKey();
            System.out.println("  " + depense.getId() + " " + rapports.decrire(depense)
                    + " : " + monnaie.formater(entree.getValue()));
        }
        System.out.println("Totaux");
        for (Map.Entry<String, BigDecimal> entree : totaux.entrySet()) {
            System.out.println("  " + entree.getKey() + " : " + monnaie.formater(entree.getValue()));
        }
        System.out.println("Dépassements");
        for (Map.Entry<String, BigDecimal> entree : rapports.depassements(totaux, budgets).entrySet()) {
            System.out.println("  " + entree.getKey() + " : " + monnaie.formater(entree.getValue()));
        }
        System.out.println("Moyennes glissantes sur 3 dépenses");
        for (BigDecimal moyenne : rapports.moyennesGlissantes(new ArrayList<>(montants.values()), 3)) {
            System.out.println("  " + monnaie.formater(moyenne));
        }
        System.out.print(rapports.enJson("Informatique",
                monnaie.convertir(totaux.get("Informatique")), monnaie.convertir(budgets.get("Informatique"))));
    }
}
