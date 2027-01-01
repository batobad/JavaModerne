public class Application {

    static Depense creerSalon() {
        return new Depense("Salon", -500);
    }

    public static void main(String[] args) {
        Depense salon = creerSalon();
        System.out.println("Montant : " + salon.getMontant());
    }
}
