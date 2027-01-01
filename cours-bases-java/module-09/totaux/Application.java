import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public class Application {

    static Map<String, Integer> totalParDepartement(List<Depense> depenses) {
        Map<String, Integer> totaux = new TreeMap<>();
        for (Depense depense : depenses) {
            String departement = depense.getDepartement();
            int dejaVu = totaux.getOrDefault(departement, 0);
            totaux.put(departement, dejaVu + depense.getMontant());
        }
        return totaux;
    }

    public static void main(String[] args) {
        List<Depense> depenses = List.of(
            new Depense("Ordinateurs", "Informatique", 4800),
            new Depense("Salon", "Commercial", 6200),
            new Depense("Écrans", "Informatique", 1500),
            new Depense("Brochures", "Commercial", 780),
            new Depense("Forum emploi", "RH", 120)
        );
        System.out.println(totalParDepartement(depenses));
    }
}
