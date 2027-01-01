import java.util.Scanner;

public class Application {

    static Depense lireDepense(Scanner clavier) {
        while (true) {
            System.out.print("Libellé : ");
            String libelle = clavier.nextLine();
            System.out.print("Montant : ");
            String montant = clavier.nextLine();
            try {
                return new Depense(libelle, Integer.parseInt(montant));
            } catch (NumberFormatException e) {
                System.out.println("« " + montant + " » n'est pas un nombre entier.");
            } catch (IllegalArgumentException e) {
                System.out.println(e.getMessage());
            }
        }
    }

    public static void main(String[] args) {
        Depense depense = lireDepense(new Scanner(System.in));
        System.out.println("Enregistrée : " + depense.getMontant());
    }
}
