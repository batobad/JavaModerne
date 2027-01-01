package minibudget;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import minibudget.modele.Depense;

public class Rapport {

    public static Map<String, Integer> totalParDepartement(List<Depense> depenses) {
        Map<String, Integer> totaux = new TreeMap<>();
        for (Depense depense : depenses) {
            String departement = depense.getDepartement();
            int dejaVu = totaux.getOrDefault(departement, 0);
            totaux.put(departement, dejaVu + depense.getMontant());
        }
        return totaux;
    }

    public static void afficher(List<Depense> depenses, Map<String, Integer> plafonds) {
        for (Map.Entry<String, Integer> ligne : totalParDepartement(depenses).entrySet()) {
            String departement = ligne.getKey();
            int total = ligne.getValue();
            int plafond = plafonds.getOrDefault(departement, 0);

            String message = departement + " : " + total;
            if (total > plafond) {
                message += ", dépassement de " + (total - plafond);
            }
            System.out.println(message);
        }
    }
}
