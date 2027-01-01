public class Application {

    public static void main(String[] args) {
        Depense salon = new Depense();
        salon.libelle = "Salon";
        salon.departement = "Commercial";
        salon.montant = 6200;

        Depense brochures = new Depense();
        brochures.libelle = "Brochures";
        brochures.departement = "Commercial";
        brochures.montant = 780;

        System.out.println(salon.libelle + " : " + salon.montant);
        System.out.println(brochures.libelle + " : " + brochures.montant);
    }
}
