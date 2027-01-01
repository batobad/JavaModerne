import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class Application {

    static List<Depense> sansDoublon(List<Depense> depenses) {
        Set<Depense> dejaVues = new HashSet<>();
        List<Depense> resultat = new ArrayList<>();
        for (Depense depense : depenses) {
            if (dejaVues.add(depense)) {
                resultat.add(depense);
            }
        }
        return resultat;
    }

    public static void main(String[] args) {
        List<Depense> depenses = List.of(
            new Depense("Salon", 6200),
            new Depense("Écrans", 1500),
            new Depense("Salon", 6200),
            new Depense("Brochures", 780)
        );
        System.out.println(sansDoublon(depenses));
    }
}
