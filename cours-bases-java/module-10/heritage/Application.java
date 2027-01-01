import java.util.List;

public class Application {

    public static void main(String[] args) {
        List<Depense> depenses = List.of(
            new Achat("Ordinateurs", "Informatique", 4800),
            new Abonnement("Messagerie", "Informatique", 100, 12),
            new NoteDeFrais("Visite client", "Commercial", 240)
        );

        int total = 0;
        for (Depense depense : depenses) {
            System.out.println(depense);
            total += depense.montant();
        }
        System.out.println("Total : " + total);
    }
}
