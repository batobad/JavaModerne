package minibudget;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import minibudget.modele.Depense;

/** Les calculs de mini-budget. Cette classe n'affiche rien. */
public class Rapport {
    private final List<Depense> depenses;

    public Rapport(List<Depense> depenses) {
        this.depenses = depenses;
    }

    public BigDecimal total() {
        BigDecimal total = BigDecimal.ZERO;
        for (Depense depense : depenses) {
            total = total.add(depense.getMontant());
        }
        return total;
    }

    public Map<String, BigDecimal> totalParDepartement() {
        Map<String, BigDecimal> totaux = new TreeMap<>();
        for (Depense depense : depenses) {
            String departement = depense.getDepartement();
            BigDecimal dejaVu = totaux.getOrDefault(departement, BigDecimal.ZERO);
            totaux.put(departement, dejaVu.add(depense.getMontant()));
        }
        return totaux;
    }

    /** Rend seulement les départements qui dépassent leur plafond, avec le montant dépassé. */
    public Map<String, BigDecimal> depassements(Map<String, BigDecimal> plafonds) {
        Map<String, BigDecimal> resultat = new TreeMap<>();
        for (Map.Entry<String, BigDecimal> ligne : totalParDepartement().entrySet()) {
            BigDecimal plafond = plafonds.getOrDefault(ligne.getKey(), BigDecimal.ZERO);
            if (ligne.getValue().compareTo(plafond) > 0) {
                resultat.put(ligne.getKey(), ligne.getValue().subtract(plafond));
            }
        }
        return resultat;
    }
}
