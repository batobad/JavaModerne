package io.github.batobad.budget;

import module java.base;

public class Application {

    void main() throws IOException {
        ScopedValue.where(Rapports.DEMANDEUR, "la direction").call(() -> {
            afficherRapport();
            return null;
        });
    }

    private void afficherRapport() throws IOException {
        List<Depense> depenses;
        try (var source = Application.class.getResourceAsStream("/depenses.csv")) {
            depenses = new LecteurDepenses().lire(source);
        }

        var budgets = Map.of(
                "Informatique", new BigDecimal("12000"),
                "Commercial", new BigDecimal("7000"),
                "RH", new BigDecimal("2000"));

        var converties = new Convertisseur(new TauxSimules(Duration.ofMillis(100))).enEuros(depenses);
        var rapports = new Rapports();
        var totaux = rapports.totalParDepartement(converties);

        IO.println(rapports.entete());
        for (var convertie : converties) {
            IO.println("  %s %s : %s EUR".formatted(
                    convertie.depense().id(), rapports.decrire(convertie.depense()), convertie.euros()));
        }
        IO.println("Totaux : " + totaux);
        IO.println("Dépassements : " + rapports.depassements(totaux, budgets));
        IO.println("Moyennes glissantes sur 3 dépenses : "
                + rapports.moyennesGlissantes(converties.stream().map(DepenseConvertie::euros).toList(), 3));
        IO.print(rapports.enJson("Informatique", totaux.get("Informatique"), budgets.get("Informatique")));
    }
}
