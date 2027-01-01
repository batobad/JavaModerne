import java.util.Scanner;

public class Saisie {

    public static void main(String[] args) {
        Scanner clavier = new Scanner(System.in);

        System.out.print("Libellé : ");
        String libelle = clavier.nextLine();

        System.out.print("Montant : ");
        int montant = Integer.parseInt(clavier.nextLine());

        System.out.println(libelle + " : " + montant);
    }
}
