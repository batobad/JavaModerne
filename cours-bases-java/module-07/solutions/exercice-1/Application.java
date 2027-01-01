public class Application {

    public static void main(String[] args) {
        Depense[] depenses = {
            new Depense("Ordinateurs", "Informatique", 4800),
            new Depense("Salon", "Commercial", 6200),
            new Depense("Écrans", "Informatique", 1500),
            new Depense("Brochures", "Commercial", 780),
            new Depense("Forum emploi", "RH", 120)
        };

        int total = 0;
        for (Depense depense : depenses) {
            if (depense.departement.equals("Commercial")) {
                total += depense.montant;
            }
        }
        System.out.println("Commercial : " + total);
    }
}
