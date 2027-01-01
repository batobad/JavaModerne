package minibudget;

import minibudget.modele.Depense;
import minibudget.modele.Priorite;

public class Application {

    public static void main(String[] args) {
        Depense[] depenses = {
            new Depense("Ordinateurs", "Informatique", 4800, Priorite.HAUTE),
            new Depense("Salon", "Commercial", 6200, Priorite.NORMALE),
            new Depense("Écrans", "Informatique", 1500, Priorite.NORMALE),
            new Depense("Brochures", "Commercial", 780, Priorite.BASSE),
            new Depense("Forum emploi", "RH", 120, Priorite.HAUTE)
        };

        for (Depense depense : depenses) {
            if (depense.estUrgente()) {
                System.out.println(depense.getLibelle() + " : " + depense.getMontant());
            }
        }
    }
}
