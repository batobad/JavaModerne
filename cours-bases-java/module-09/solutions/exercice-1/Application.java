import java.util.ArrayList;
import java.util.List;

public class Application {

    static List<Depense> importantes(List<Depense> depenses) {
        List<Depense> resultat = new ArrayList<>();
        for (Depense depense : depenses) {
            if (depense.getMontant() >= 1500) {
                resultat.add(depense);
            }
        }
        return resultat;
    }

    public static void main(String[] args) {
        List<Depense> depenses = List.of(
            new Depense("Ordinateurs", "Informatique", 4800),
            new Depense("Salon", "Commercial", 6200),
            new Depense("Écrans", "Informatique", 1500),
            new Depense("Brochures", "Commercial", 780),
            new Depense("Forum emploi", "RH", 120)
        );
        for (Depense depense : importantes(depenses)) {
            System.out.println(depense.getLibelle() + " : " + depense.getMontant());
        }
    }
}
