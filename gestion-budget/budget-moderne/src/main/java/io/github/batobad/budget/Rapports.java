package io.github.batobad.budget;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import java.util.stream.Collectors;
import java.util.stream.Gatherers;

/// Calcule les indicateurs du budget à partir des montants en euros.
public class Rapports {

    /// Personne qui demande le rapport, partagée sans paramètre ni `ThreadLocal`.
    public static final ScopedValue<String> DEMANDEUR = ScopedValue.newInstance();

    public String entete() {
        return "Rapport de budget demandé par " + DEMANDEUR.orElse("un inconnu");
    }

    public Map<String, BigDecimal> totalParDepartement(List<DepenseConvertie> depenses) {
        return depenses.stream().collect(Collectors.groupingBy(
                d -> d.depense().departement(),
                TreeMap::new,
                Collectors.reducing(BigDecimal.ZERO, DepenseConvertie::euros, BigDecimal::add)));
    }

    /// Montant dépassé pour chaque département au-dessus de son budget.
    public Map<String, BigDecimal> depassements(Map<String, BigDecimal> totaux, Map<String, BigDecimal> budgets) {
        var resultat = new TreeMap<String, BigDecimal>();
        totaux.forEach((departement, total) -> {
            var budget = budgets.get(departement);
            if (budget != null && total.compareTo(budget) > 0) {
                resultat.put(departement, total.subtract(budget));
            }
        });
        return resultat;
    }

    /// Moyenne de chaque groupe de `taille` montants consécutifs.
    public List<BigDecimal> moyennesGlissantes(List<BigDecimal> montants, int taille) {
        return montants.stream()
                .gather(Gatherers.windowSliding(taille))
                // S'il y a moins de montants que demandé, windowSliding renvoie une fenêtre incomplète.
                .filter(fenetre -> fenetre.size() == taille)
                .map(fenetre -> fenetre.stream()
                        .reduce(BigDecimal.ZERO, BigDecimal::add)
                        .divide(BigDecimal.valueOf(taille), 2, RoundingMode.HALF_UP))
                .toList();
    }

    public Optional<Depense> derniereDepense(List<Depense> depenses) {
        return depenses.isEmpty() ? Optional.empty() : Optional.of(depenses.getLast());
    }

    public String decrire(Depense depense) {
        return switch (depense) {
            case Achat(_, _, _, _, _, var fournisseur, _) -> "Achat chez " + fournisseur;
            case Abonnement a when a.mois() >= 12 -> "Abonnement annuel";
            case Abonnement a -> "Abonnement de " + a.mois() + " mois";
            case NoteDeFrais n -> "Déplacement de " + n.employe() + " (" + n.kilometres() + " km)";
        };
    }

    public String enJson(String departement, BigDecimal total, BigDecimal budget) {
        return """
                {
                  "departement": "%s",
                  "total": %s,
                  "budget": %s
                }
                """.formatted(departement, total, budget);
    }
}
