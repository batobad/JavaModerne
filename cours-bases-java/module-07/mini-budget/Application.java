public class Application {

    public static void main(String[] args) {
        Depense[] depenses = {
            new Depense("Ordinateurs", "Informatique", 4800),
            new Depense("Salon", "Commercial", 6200),
            new Depense("Brochures", "Commercial", 780)
        };

        Depense echange = depenses[0];
        depenses[0] = depenses[2];
        depenses[2] = echange;

        for (Depense depense : depenses) {
            System.out.println(depense.description());
            if (depense.estImportante()) {
                System.out.println("  À valider par la direction");
            }
        }
    }
}
