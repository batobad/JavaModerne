public class Application {

    public static void main(String[] args) {
        Depense salon = new Depense("Salon", "Commercial", 6200);
        System.out.println(salon.getLibelle() + " : " + salon.getMontant());
    }
}
