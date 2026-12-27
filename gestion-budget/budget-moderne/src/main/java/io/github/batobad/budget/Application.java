package io.github.batobad.budget;

import module java.base;

public class Application {

    void main(String[] args) throws IOException {
        // La devise d'affichage est le premier paramètre : EUR, XOF ou USD, par exemple.
        var code = args.length > 0 ? args[0] : "EUR";

        ScopedValue.where(Rapports.DEMANDEUR, "la direction").call(() -> {
            afficherRapport(code);
            return null;
        });
    }

    private void afficherRapport(String code) throws IOException {
        List<Depense> depenses;
        try (var source = Application.class.getResourceAsStream("/depenses.csv")) {
            depenses = new LecteurDepenses().lire(source);
        }

        var budgets = Map.of(
                "Informatique", new BigDecimal("12000"),
                "Commercial", new BigDecimal("7000"),
                "RH", new BigDecimal("2000"));

        var taux = new TauxSimules(Duration.ofMillis(100));
        var monnaie = new Monnaie(Currency.getInstance(code), taux.tauxVersEuro(code), Locale.FRANCE);
        var converties = new Convertisseur(taux).enEuros(depenses);
        var rapports = new Rapports();
        var totaux = rapports.totalParDepartement(converties);

        IO.println(rapports.entete());
        for (var convertie : converties) {
            IO.println("  %s %s : %s".formatted(convertie.depense().id(),
                    rapports.decrire(convertie.depense()), monnaie.formater(convertie.euros())));
        }
        IO.println("Totaux");
        totaux.forEach((departement, total) ->
                IO.println("  " + departement + " : " + monnaie.formater(total)));
        IO.println("Dépassements");
        rapports.depassements(totaux, budgets).forEach((departement, montant) ->
                IO.println("  " + departement + " : " + monnaie.formater(montant)));
        IO.println("Moyennes glissantes sur 3 dépenses");
        rapports.moyennesGlissantes(converties.stream().map(DepenseConvertie::euros).toList(), 3)
                .forEach(moyenne -> IO.println("  " + monnaie.formater(moyenne)));
        IO.print(rapports.enJson("Informatique",
                monnaie.convertir(totaux.get("Informatique")), monnaie.convertir(budgets.get("Informatique"))));
    }
}
