public class Application {

    public static void main(String[] args) {
        Depense salon = new Depense("Salon", 6200);
        Depense brochures = new Depense("Brochures", 780);

        System.out.println("Créées : " + Depense.getNombre());
        System.out.println("Seuil : " + Depense.SEUIL_IMPORTANT);
        System.out.println("Salon importante : " + salon.estImportante());
    }
}
