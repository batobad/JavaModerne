package minibudget;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import minibudget.modele.Depense;

public class Application {

    public static void main(String[] args) {
        List<Depense> depenses = List.of(
            new Depense("Ordinateurs", "Informatique", 4800),
            new Depense("Salon", "Commercial", 6200),
            new Depense("Écrans", "Informatique", 1500),
            new Depense("Brochures", "Commercial", 780),
            new Depense("Forum emploi", "RH", 120)
        );

        Map<String, Integer> plafonds = new HashMap<>();
        plafonds.put("Informatique", 12000);
        plafonds.put("Commercial", 6000);
        plafonds.put("RH", 2000);

        Rapport.afficher(depenses, plafonds);
    }
}
