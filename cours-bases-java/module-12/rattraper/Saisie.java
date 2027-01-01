import java.util.Scanner;

public class Saisie {

    static int lireMontant(Scanner clavier) {
        while (true) {
            System.out.print("Montant : ");
            String texte = clavier.nextLine();
            try {
                int montant = Integer.parseInt(texte.trim());
                if (montant > 0) {
                    return montant;
                }
                System.out.println("Le montant doit être plus grand que 0.");
            } catch (NumberFormatException e) {
                System.out.println("« " + texte + " » n'est pas un nombre entier.");
            }
        }
    }

    public static void main(String[] args) {
        Scanner clavier = new Scanner(System.in);
        System.out.println("Montant accepté : " + lireMontant(clavier));
    }
}
