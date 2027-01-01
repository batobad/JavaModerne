public class Application {

    public static void main(String[] args) {
        Depense salon = new Depense("Salon", 6200);
        Depense copie = salon;
        copie.montant = 100;
        System.out.println("Montant de salon : " + salon.montant);

        Depense a = new Depense("Salon", 6200);
        Depense b = new Depense("Salon", 6200);
        System.out.println("a == b : " + (a == b));
    }
}
