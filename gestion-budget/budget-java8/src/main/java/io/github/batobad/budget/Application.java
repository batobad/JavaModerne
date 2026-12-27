package io.github.batobad.budget;

import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Application {

    public static void main(String[] args) throws IOException {
        List<Depense> depenses;
        try (InputStream source = Application.class.getResourceAsStream("/depenses.csv")) {
            depenses = new LecteurDepenses().lire(source);
        }

        Map<String, BigDecimal> budgets = new HashMap<>();
        budgets.put("Informatique", new BigDecimal("12000"));
        budgets.put("Commercial", new BigDecimal("7000"));
        budgets.put("RH", new BigDecimal("2000"));

        Map<Depense, BigDecimal> montants = new Convertisseur(new TauxSimules(100)).enEuros(depenses);
        Rapports rapports = new Rapports();
        Map<String, BigDecimal> totaux = rapports.totalParDepartement(montants);

        System.out.println("Dépenses");
        for (Map.Entry<Depense, BigDecimal> entree : montants.entrySet()) {
            Depense depense = entree.getKey();
            System.out.println("  " + depense.getId() + " " + rapports.decrire(depense)
                    + " : " + entree.getValue() + " EUR");
        }
        System.out.println("Totaux : " + totaux);
        System.out.println("Dépassements : " + rapports.depassements(totaux, budgets));
        System.out.println("Moyennes glissantes sur 3 dépenses : "
                + rapports.moyennesGlissantes(new ArrayList<>(montants.values()), 3));
        System.out.print(rapports.enJson("Informatique", totaux.get("Informatique"), budgets.get("Informatique")));
    }
}
