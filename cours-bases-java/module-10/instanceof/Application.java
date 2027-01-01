import java.util.List;

public class Application {

    public static void main(String[] args) {
        List<Depense> depenses = List.of(
            new Achat("Ordinateurs", "Informatique", 4800),
            new Abonnement("Messagerie", "Informatique", 100, 12),
            new Abonnement("Téléphones", "Commercial", 80, 6)
        );

        int mois = 0;
        for (Depense depense : depenses) {
            if (depense instanceof Abonnement) {
                Abonnement abonnement = (Abonnement) depense;
                mois += abonnement.getMois();
            }
        }
        System.out.println("Mois d'abonnement : " + mois);
    }
}
