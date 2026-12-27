package io.github.batobad.budget;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;

/** Calcule les indicateurs du budget à partir des montants en euros. */
public class Rapports {

    public Map<String, BigDecimal> totalParDepartement(Map<Depense, BigDecimal> montants) {
        Map<String, BigDecimal> totaux = new TreeMap<>();
        for (Map.Entry<Depense, BigDecimal> entree : montants.entrySet()) {
            String departement = entree.getKey().getDepartement();
            BigDecimal total = totaux.get(departement);
            if (total == null) {
                total = BigDecimal.ZERO;
            }
            totaux.put(departement, total.add(entree.getValue()));
        }
        return totaux;
    }

    /** Montant dépassé pour chaque département au-dessus de son budget. */
    public Map<String, BigDecimal> depassements(Map<String, BigDecimal> totaux, Map<String, BigDecimal> budgets) {
        Map<String, BigDecimal> resultat = new TreeMap<>();
        for (Map.Entry<String, BigDecimal> entree : totaux.entrySet()) {
            BigDecimal budget = budgets.get(entree.getKey());
            if (budget != null && entree.getValue().compareTo(budget) > 0) {
                resultat.put(entree.getKey(), entree.getValue().subtract(budget));
            }
        }
        return resultat;
    }

    /** Moyenne de chaque groupe de {@code taille} montants consécutifs. */
    public List<BigDecimal> moyennesGlissantes(List<BigDecimal> montants, int taille) {
        if (taille < 1) {
            throw new IllegalArgumentException("La taille doit être positive");
        }
        List<BigDecimal> moyennes = new ArrayList<>();
        for (int debut = 0; debut + taille <= montants.size(); debut++) {
            BigDecimal somme = BigDecimal.ZERO;
            for (int i = debut; i < debut + taille; i++) {
                somme = somme.add(montants.get(i));
            }
            moyennes.add(somme.divide(BigDecimal.valueOf(taille), 2, RoundingMode.HALF_UP));
        }
        return moyennes;
    }

    public Optional<Depense> derniereDepense(List<Depense> depenses) {
        if (depenses.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(depenses.get(depenses.size() - 1));
    }

    public String decrire(Depense depense) {
        if (depense instanceof Achat) {
            Achat achat = (Achat) depense;
            return "Achat chez " + achat.getFournisseur();
        } else if (depense instanceof Abonnement) {
            Abonnement abonnement = (Abonnement) depense;
            if (abonnement.getMois() >= 12) {
                return "Abonnement annuel";
            }
            return "Abonnement de " + abonnement.getMois() + " mois";
        } else if (depense instanceof NoteDeFrais) {
            NoteDeFrais note = (NoteDeFrais) depense;
            return "Déplacement de " + note.getEmploye() + " (" + note.getKilometres() + " km)";
        }
        throw new IllegalArgumentException("Type de dépense inconnu : " + depense.getClass());
    }

    public String enJson(String departement, BigDecimal total, BigDecimal budget) {
        return "{\n"
                + "  \"departement\": \"" + departement + "\",\n"
                + "  \"total\": " + total + ",\n"
                + "  \"budget\": " + budget + "\n"
                + "}\n";
    }
}
